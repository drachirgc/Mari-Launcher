package es.mari.inicio;

import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;

final class Panel {
    final Inicio a;
    final float d;
    private static final int MATCH=-1, WRAP=-2;
    private static final int BLANCO=0xfff7f8ff,CREMA=0xffffe2bf, SUAVE=0xffb7c5d8;
    private FrameLayout sombra;
    private LinearLayout contenido;
    private Runnable anterior;
    private View previo;
    private int esperando=-2;
    private final Map<String,Drawable.ConstantState> dibujos=new LinkedHashMap<String,Drawable.ConstantState>(){
        protected boolean removeEldestEntry(Map.Entry<String,Drawable.ConstantState> e){return size()>35;}
    };

    Panel(Inicio inicio){a=inicio; d=a.getResources().getDisplayMetrics().density;}
    int dp(float n){return Math.round(n*d);}
    boolean abierto(){return sombra!=null;}
    void atras(){if(anterior!=null)anterior.run();else cerrar();}
    void listaCargada(){dibujos.clear();if(abierto()&&esperando!=-2)aplicaciones(esperando);}
    void cerrar(){
        if(sombra!=null){
            ((ViewGroup)sombra.getParent()).removeView(sombra);
            sombra=null;contenido=null;anterior=null;esperando=-2;
            a.portada.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
            a.portada.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
            if(previo!=null&&!a.portada.isInTouchMode())previo.requestFocus();
            previo=null;
        }
    }
    private GradientDrawable caja(int color,int radio,int borde){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radio));
        if(borde!=0)g.setStroke(dp(borde==CREMA?2:1),borde);
        return g;
    }
    private void pulsable(View v,Runnable r){
        StateListDrawable s=new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed},caja(0xff3d506b,13,CREMA));
        s.addState(new int[]{android.R.attr.state_focused},caja(0xff263c55,13,CREMA));
        s.addState(new int[]{},caja(0xff18273a,13,0x334a6480));
        v.setBackground(s);v.setDefaultFocusHighlightEnabled(false);v.setFocusable(true);
        v.setOnClickListener(t->r.run());
    }
    private TextView texto(String s,int size,int color){
        TextView t=new TextView(a);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);t.setIncludeFontPadding(false);return t;
    }
    private TextView boton(String s,Runnable r){
        TextView t=texto(s,16,BLANCO);t.setTypeface(Portada.MEDIA);
        t.setPadding(dp(16),dp(10),dp(16),dp(10));t.setMinHeight(dp(50));
        t.setSingleLine(true);t.setEllipsize(TextUtils.TruncateAt.END);
        pulsable(t,r);return t;
    }
    private void pagina(String titulo,String nota,boolean ancha,Runnable volver){
        esperando=-2;anterior=volver;
        boolean nueva=sombra==null;
        if(nueva){
            previo=a.getCurrentFocus();
            a.portada.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
            a.portada.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            sombra=new FrameLayout(a);
            sombra.setBackgroundColor(0xa5010713);
            sombra.setOnClickListener(v->cerrar());
            sombra.setFocusable(false);
            a.addContentView(sombra,new ViewGroup.LayoutParams(MATCH,MATCH));
        }else sombra.removeAllViews();
        LinearLayout hoja=new LinearLayout(a);
        hoja.setOrientation(LinearLayout.VERTICAL);
        hoja.setBackground(caja(0xfc0c192a,24,0x65587993));
        hoja.setPadding(dp(20),dp(17),dp(20),dp(16));
        hoja.setClickable(true);hoja.setFocusable(false);
        int ancho=Math.min(dp(ancha?1050:710),(int)(a.portada.getWidth()*.92f));
        int alto=Math.min(dp(ancha?650:510),(int)(a.portada.getHeight()*.84f));
        FrameLayout.LayoutParams centro=new FrameLayout.LayoutParams(ancho,alto,Gravity.CENTER);
        sombra.addView(hoja,centro);
        LinearLayout cabecera=new LinearLayout(a);cabecera.setGravity(Gravity.CENTER_VERTICAL);
        TextView tt=texto(titulo,24,BLANCO);tt.setTypeface(Portada.GRUESA);
        tt.setSingleLine();tt.setEllipsize(TextUtils.TruncateAt.END);
        cabecera.addView(tt,new LinearLayout.LayoutParams(0,WRAP,1));
        TextView cerrar=boton(volver==null?"Cerrar":"Volver",this::atras);
        cerrar.setGravity(Gravity.CENTER);cabecera.addView(cerrar);
        hoja.addView(cabecera,new LinearLayout.LayoutParams(MATCH,WRAP));
        TextView pie=texto(nota,14,SUAVE);
        pie.setPadding(0,dp(6),0,dp(10));pie.setMaxLines(2);pie.setEllipsize(TextUtils.TruncateAt.END);
        hoja.addView(pie,new LinearLayout.LayoutParams(MATCH,WRAP));
        contenido=new LinearLayout(a);
        contenido.setOrientation(LinearLayout.VERTICAL);
        if(ancha)hoja.addView(contenido,new LinearLayout.LayoutParams(MATCH,0,1));
        else{
            ScrollView scroll=new ScrollView(a);scroll.setFillViewport(false);
            scroll.addView(contenido,new ScrollView.LayoutParams(MATCH,WRAP));
            hoja.addView(scroll,new LinearLayout.LayoutParams(MATCH,0,1));
        }
        hoja.setAlpha(0f);hoja.animate().alpha(1).setDuration(125).start();
        tt.setAccessibilityHeading(true);
    }
    private void foco(View v){
        v.post(()->{if(v.isAttachedToWindow()&&!v.isInTouchMode())v.requestFocus();});
    }
    private void fila(View v){
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(MATCH,WRAP);
        params.topMargin=dp(7);contenido.addView(v,params);
    }
    private TextView accion(String n,Runnable r){
        TextView v=boton(n,r);fila(v);return v;
    }
    void ajustes(){
        pagina("Ajustes de Mari","Todo se guarda en la tablet. Mari funciona sin acceso a Internet.",false,null);
        foco(accion("Cambiar fondo de pantalla",a::elegirFondo));
        if(a.tieneFoto())accion("Recuperar el paisaje del Roque Nublo",a::restaurarFondo);
        accion("Editar favoritas",()->editar(0));
        accion("Elegir inicio · Mari o Inicio de One UI",()->a.ajustes(Settings.ACTION_HOME_SETTINGS));
        accion("Wi-Fi",()->a.ajustes(Settings.ACTION_WIFI_SETTINGS));
        accion("Ajustes de Android",()->a.ajustes(Settings.ACTION_SETTINGS));
        TextView t=texto("Mari 1.0   ·   Para Mariesmy",14,CREMA);
        t.setGravity(Gravity.CENTER);t.setPadding(0,dp(8),0,dp(10));fila(t);
    }
    void editar(int elegido){
        pagina("Editar favoritas","Toca un nombre para elegir otra app. Las flechas cambian el orden.",false,null);
        for(int i=0;i<4;i++){
            int pos=i;
            LinearLayout fila=new LinearLayout(a);fila.setGravity(Gravity.CENTER_VERTICAL);
            TextView titulo=boton((pos+1)+"     "+a.nombre(a.favoritas[pos]),()->aplicaciones(pos));
            titulo.setContentDescription("Cambiar favorita "+(pos+1)+", "+a.nombre(a.favoritas[pos]));
            fila.addView(titulo,new LinearLayout.LayoutParams(0,WRAP,1));
            if(pos==elegido)foco(titulo);
            for(int paso:new int[]{-1,1}){
                int destino=pos+paso;
                TextView mover=boton(paso<0?"←":"→",()->{a.mover(pos,destino);editar(destino);});
                mover.setGravity(Gravity.CENTER);mover.setTextSize(21);
                mover.setContentDescription((paso<0?"Mover a la izquierda, ":"Mover a la derecha, ")+a.nombre(a.favoritas[pos]));
                if(destino<0||destino>3){mover.setVisibility(View.INVISIBLE);mover.setFocusable(false);}
                LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(dp(64),dp(51));params.leftMargin=dp(8);
                fila.addView(mover,params);
            }
            fila(fila);
        }
        accion("Restablecer las cuatro favoritas",this::confirmar);
    }
    private void confirmar(){
        pagina("Restablecer favoritas","Volverás a tener YouTube, Netflix, HBO Max y Prime Video en la portada.",false,()->editar(0));
        foco(accion("Conservar las que tengo",()->editar(0)));
        accion("Restablecer favoritas",()->{a.reiniciarFavoritas();cerrar();});
    }
    void falta(int posicion){
        String p=a.favoritas[posicion];
        pagina(a.nombre(p),"Esta aplicación no se pudo abrir. Puedes buscarla en Google Play o elegir otro acceso.",false,null);
        foco(accion("Ver en Google Play",()->a.tienda(p)));
        accion("Cambiar esta favorita",()->aplicaciones(posicion));
        if(Inicio.marca(p)==2){
            TextView nota=texto("Si Play Store no la ofrece para tu dispositivo, revisa las actualizaciones oficiales de Samsung.",14,SUAVE);
            nota.setPadding(dp(8),dp(10),dp(8),0);fila(nota);
        }
    }
    void aplicaciones(int pos){
        boolean todas=pos<0;
        pagina(todas?"Todas las apps":"Elegir favorita "+(pos+1),
                todas?"Elige una aplicación para abrirla.":"Si eliges otra favorita, ambas intercambiarán su posición.",
                true,todas?null:()->editar(pos));
        if(!a.explorado){esperando=pos;fila(texto("Leyendo aplicaciones…",16,SUAVE));return;}
        List<Inicio.Ficha> copia=new ArrayList<>(a.lista);
        if(copia.isEmpty()){
            fila(texto("No se han encontrado aplicaciones disponibles.",15,SUAVE));
            accion("Ajustes de Android",()->a.ajustes(Settings.ACTION_SETTINGS));return;
        }
        GridView grid=new GridView(a);
        grid.setNumColumns(Math.max(2,Math.min(6,(int)(a.portada.getWidth()*.9f/d/148))));
        grid.setVerticalSpacing(dp(9));grid.setHorizontalSpacing(dp(9));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setSelector(caja(0xff28435f,14,CREMA));
        grid.setPadding(dp(3),dp(3),dp(3),dp(3));
        grid.setAdapter(new BaseAdapter(){
            public int getCount(){return copia.size();}
            public Object getItem(int i){return copia.get(i);}
            public long getItemId(int i){return i;}
            public View getView(int i,View antiguo,ViewGroup parent){
                Inicio.Ficha f=copia.get(i);
                TextView v=(TextView)antiguo;
                if(v==null){
                    v=texto("",14,BLANCO);
                    v.setBackground(caja(0x581b2f48,13,0));
                    v.setGravity(Gravity.CENTER);v.setSingleLine();v.setEllipsize(TextUtils.TruncateAt.END);
                    v.setPadding(dp(7),dp(12),dp(7),dp(12));v.setCompoundDrawablePadding(dp(6));
                    v.setLayoutParams(new AbsListView.LayoutParams(MATCH,dp(96)));
                }
                v.setText(f.titulo);v.setContentDescription(f.titulo);
                Drawable.ConstantState estado=dibujos.get(f.pkg);
                Drawable ico=estado==null?a.icono(f.pkg):estado.newDrawable(a.getResources());
                if(ico!=null){
                    if(estado==null&&ico.getConstantState()!=null)dibujos.put(f.pkg,ico.getConstantState());
                    ico.setBounds(0,0,dp(44),dp(44));
                }
                v.setCompoundDrawables(null,ico,null,null);return v;
            }
        });
        grid.setOnItemClickListener((parent,v,i,id)->{
            String pkg=copia.get(i).pkg;
            if(todas)a.abrir(pkg,-1);
            else {a.cambiar(pos,pkg);editar(pos);}
        });
        contenido.addView(grid,new LinearLayout.LayoutParams(MATCH,MATCH));
        foco(grid);
    }
}
