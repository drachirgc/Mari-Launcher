package es.mari.inicio;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.net.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.text.*;
import java.io.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Actividad HOME y LAUNCHER. No hay servicios, arranque en segundo plano ni conexiones. */
public final class Inicio extends Activity {
    static final String[] BASE = {"com.google.android.youtube", "com.netflix.mediaclient",
            "com.wbd.stream","com.amazon.avod.thirdpartyclient"};
    static final String[] NOMBRES = {"YouTube","Netflix","HBO Max","Prime Video"};
    static final String[] MAX = {"com.wbd.stream","com.wbd.hbomax"};
    final String[] favoritas = BASE.clone();
    final List<Ficha> lista = new ArrayList<>();
    final Map<String,Ficha> indice = new HashMap<>();
    private final ExecutorService tareas = Executors.newSingleThreadExecutor(r -> new Thread(()->{
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
        r.run();
    },"Mari-local"));
    private final AtomicInteger carga = new AtomicInteger();
    private SharedPreferences prefs;
    private static final int ELEGIR_FOTO = 41;
    Portada portada;
    Panel panel;
    boolean visible, explorado;
    private static final Locale ES = new Locale("es", "ES");
    private final SimpleDateFormat hora = new SimpleDateFormat("HH:mm", ES);
    private final SimpleDateFormat fecha = new SimpleDateFormat("EEEE, d 'de' MMMM", ES);
    private int turno, consulta;

    static final class Ficha {
        final String pkg, titulo;
        final ComponentName componente;
        Ficha(ResolveInfo info, PackageManager pm) {
            pkg = info.activityInfo.packageName;
            componente = new ComponentName(pkg,info.activityInfo.name);
            CharSequence et = info.loadLabel(pm);
            titulo = et == null ? pkg : et.toString();
        }
    }

    @Override public void onCreate(Bundle estado) {
        super.onCreate(estado);
        prefs = getSharedPreferences("mari", MODE_PRIVATE);
        for(int i=0;i<4;i++) favoritas[i]=prefs.getString("favorita"+i, BASE[i]);
        portada = new Portada(this);
        panel = new Panel(this);
        setContentView(portada);
        pantalla();
        cargarFondo(null);
    }
    void pantalla() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override public void onWindowFocusChanged(boolean foco) {
        super.onWindowFocusChanged(foco);
        if(foco) pantalla();
    }
    @Override protected void onNewIntent(Intent nuevo) {
        super.onNewIntent(nuevo);
        setIntent(nuevo);
        panel.cerrar();
        portada.primerFoco();
    }
    @Override public void onBackPressed() {
        if(panel.abierto()) panel.atras();
        else if(getIntent().hasCategory(Intent.CATEGORY_HOME)) portada.primerFoco();
        else finish();
    }
    @Override protected void onResume() {
        super.onResume();
        visible=true;
        pulso.run();
        leerApps();
    }
    @Override protected void onPause() {
        visible=false;
        consulta++;
        portada.removeCallbacks(pulso);
        super.onPause();
    }
    @Override protected void onDestroy() {
        turno++;
        carga.incrementAndGet();
        panel.cerrar();
        tareas.shutdownNow();
        super.onDestroy();
    }
    final Runnable pulso = new Runnable(){
        public void run(){
            portada.removeCallbacks(this);
            if(!visible) return;
            Date d = new Date();
            TimeZone z = TimeZone.getDefault();
            hora.setTimeZone(z); fecha.setTimeZone(z);
            String texto = fecha.format(d);
            portada.estado(hora.format(d),texto.substring(0,1).toUpperCase(ES)+texto.substring(1),
                    portada.nivel,portada.wifi);
            // El primer dibujo y la entrada del mando no deben esperar a los servicios del sistema.
            int pedido=++consulta;
            tareas.execute(()->actualizarIndicadores(pedido));
            portada.postDelayed(this, 60050L - System.currentTimeMillis()%60000);
        }
    };

    private void actualizarIndicadores(int pedido){
        boolean red=false;
        int nivel=-1;
        try {
            BatteryManager bat=getSystemService(BatteryManager.class);
            nivel=bat.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        } catch(RuntimeException ignorar) { }
        try {
            ConnectivityManager cm=getSystemService(ConnectivityManager.class);
            Network activa=cm.getActiveNetwork();
            NetworkCapabilities cap=activa==null?null:cm.getNetworkCapabilities(activa);
            red=cap!=null && cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        } catch(RuntimeException ignorar) { }
        final boolean wifi=red;
        final int bateria=nivel;
        runOnUiThread(()->{
            if(!visible || isDestroyed() || pedido!=consulta)return;
            if(portada.nivel!=bateria || portada.wifi!=wifi)
                portada.estado(portada.reloj,portada.dia,bateria,wifi);
        });
    }

    private void leerApps() {
        final int actual=++turno;
        tareas.execute(()->{
            PackageManager pm=getPackageManager();
            ArrayList<Ficha> apps=new ArrayList<>();
            Set<String> vistos=new HashSet<>();
            try {
                Intent i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
                for(ResolveInfo r:pm.queryIntentActivities(i,0)){
                    if(r.activityInfo==null || !r.activityInfo.exported) continue;
                    String nombre=r.activityInfo.packageName;
                    if(nombre.equals(getPackageName()) || !vistos.add(nombre)) continue;
                    try{ apps.add(new Ficha(r,pm)); }catch(RuntimeException ignorar){}
                }
                Collator col=Collator.getInstance(ES);
                apps.sort((a,b)->col.compare(a.titulo,b.titulo));
            } catch(RuntimeException e) {return;}
            runOnUiThread(()->{
                if(isDestroyed() || actual!=turno) return;
                lista.clear(); lista.addAll(apps);
                indice.clear();
                for(Ficha f:lista) indice.put(f.pkg,f);
                explorado=true;
                portada.actualizar();
                panel.listaCargada();
            });
        });
    }
    static int marca(String p){
        if(p.equals(MAX[1])) return 2;
        for(int i=0;i<4;i++)if(BASE[i].equals(p))return i;
        return -1;
    }
    Ficha buscar(String p){
        Ficha f=indice.get(p);
        if(f==null && marca(p)==2) for(String alt:MAX)if(indice.containsKey(alt))return indice.get(alt);
        return f;
    }
    String nombre(String p){
        int m=marca(p);
        if(m>=0) return NOMBRES[m];
        Ficha f=buscar(p);
        return f!=null?f.titulo:p.substring(p.lastIndexOf('.')+1);
    }
    Drawable icono(String p){
        try {
            Ficha f=buscar(p);
            if(f!=null)return getPackageManager().getActivityIcon(f.componente);
        }catch(Exception ignorar){}
        return null;
    }
    void abrir(String p,int posicion){
        Ficha f=buscar(p);
        try{
            Intent i = f==null ? getPackageManager().getLaunchIntentForPackage(p)
                     : Intent.makeMainActivity(f.componente);
            if(i!=null){
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                startActivity(i);
                panel.cerrar();
                return;
            }
        }catch(RuntimeException ignorar){}
        if(posicion>=0)panel.falta(posicion);
        else aviso("Esta aplicación ya no está disponible.");
        leerApps();
    }
    void tienda(String p){
        String id = marca(p)>=0? BASE[marca(p)] : p;
        if(!id.matches("[A-Za-z0-9._]+"))return;
        try{
            startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("market://details?id="+id))
                    .setPackage("com.android.vending").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            panel.cerrar();
        }catch(RuntimeException e){aviso("No se pudo abrir Google Play en esta tablet.");}
    }
    void cambiar(int pos,String pkg){
        for(int i=0;i<4;i++){
            if(favoritas[i].equals(pkg) || (marca(pkg)==2 && marca(favoritas[i])==2)) {
                mover(pos,i); return;
            }
        }
        favoritas[pos]=pkg;
        guardar();
    }
    void mover(int a,int b){
        if(a<0||a>=4||b<0||b>=4)return;
        String t=favoritas[a];favoritas[a]=favoritas[b];favoritas[b]=t;
        guardar();
    }
    void reiniciarFavoritas() {
        System.arraycopy(BASE,0,favoritas,0,4);guardar();
    }
    private void guardar(){
        SharedPreferences.Editor ed=prefs.edit();
        for(int i=0;i<4;i++)ed.putString("favorita"+i,favoritas[i]);
        ed.apply();portada.actualizar();
    }
    void ajustes(String destino) {
        try{
            startActivity(new Intent(destino).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            panel.cerrar();
        }catch(RuntimeException e){
            if(!Settings.ACTION_SETTINGS.equals(destino))ajustes(Settings.ACTION_SETTINGS);
            else aviso("Abre Ajustes desde el panel de notificaciones.");
        }
    }
    void elegirFondo(){
        try{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*")
                    .addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i,ELEGIR_FOTO);
        }catch(RuntimeException e){aviso("No se ha encontrado un selector de imágenes.");}
    }
    @Override protected void onActivityResult(int solicitud,int resultado,Intent datos){
        super.onActivityResult(solicitud,resultado,datos);
        if(solicitud==ELEGIR_FOTO&&resultado==RESULT_OK&&datos!=null&&datos.getData()!=null){
            panel.cerrar();
            cargarFondo(datos.getData());
        }
    }
    private File archivo(){return new File(getFilesDir(),"paisaje.jpg");}
    boolean tieneFoto(){return archivo().isFile();}
    void restaurarFondo(){
        carga.incrementAndGet();
        tareas.execute(()->{
            File foto=archivo();
            if(foto.exists()&&!foto.delete()){
                runOnUiThread(()->aviso("No se ha podido restablecer el fondo."));
                return;
            }
            runOnUiThread(()->{if(!isDestroyed()){panel.cerrar();cargarFondo(null);}});
        });
    }
    private Bitmap imagenBase() throws IOException {
        try(InputStream f=getAssets().open("nublo.png")){
            return BitmapFactory.decodeStream(f);
        }
    }
    private void cargarFondo(Uri seleccion){
        int peticion=carga.incrementAndGet();
        tareas.execute(()->{
            try {
                File foto=archivo();
                Bitmap img;
                if(seleccion==null){
                    img=foto.exists()?BitmapFactory.decodeFile(foto.getPath()):null;
                    if(img==null)img=imagenBase();
                } else {
                    ImageDecoder.Source src=ImageDecoder.createSource(getContentResolver(),seleccion);
                    img=ImageDecoder.decodeBitmap(src,(decoder,info,s)->{
                        int w=info.getSize().getWidth(), h=info.getSize().getHeight();
                        float k=Math.min(1f,2304f/Math.max(w,h));
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                        decoder.setTargetSize(Math.max(1,Math.round(k*w)),Math.max(1,Math.round(k*h)));
                    });
                    File tmp=new File(getFilesDir(),"paisaje.tmp");
                    try(FileOutputStream out=new FileOutputStream(tmp)){
                        if(!img.compress(Bitmap.CompressFormat.JPEG,93,out))throw new IOException();
                    }
                    if(carga.get()!=peticion){tmp.delete();return;}
                    if(!tmp.renameTo(foto))throw new IOException();
                }
                Bitmap finalImg=img;
                runOnUiThread(()->{
                    if(carga.get()==peticion&&!isDestroyed())portada.fondo(finalImg,seleccion!=null||foto.exists());
                });
            }catch(IOException|RuntimeException|OutOfMemoryError e){
                runOnUiThread(()->{if(!isDestroyed())aviso("No se pudo cargar el fondo. Prueba otra imagen.");});
            }
        });
    }
    void aviso(String msg){Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}
}
