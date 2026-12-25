package es.mari.inicio;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.*;
import java.util.Locale;

/** El fondo se decodifica una sola vez. No hay un bucle de renderizado. */
final class Portada extends FrameLayout {
    static final Typeface FINA=Typeface.create(Typeface.SANS_SERIF,170,false);
    static final Typeface LIGERA=Typeface.create(Typeface.SANS_SERIF,300,false);
    static final Typeface MEDIA=Typeface.create(Typeface.SANS_SERIF,510,false);
    static final Typeface GRUESA=Typeface.create(Typeface.SANS_SERIF,740,false);
    static final Typeface COND=Typeface.create(Typeface.create("sans-serif-condensed",0),800,false);
    final Inicio app;
    final Tarjeta[] botones=new Tarjeta[7];
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    final Drawable marca;
    final RectF destino=new RectF();
    Bitmap foto;
    boolean elegida;
    Shader sombra;
    String reloj="",dia="";
    boolean wifi;
    int nivel=-1;
    int ultimo;
    float u;
    int w,h;

    Portada(Inicio a){
        super(a);
        app=a; marca=a.getDrawable(R.drawable.brisa);
        setWillNotDraw(false);setClipChildren(false);
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
        setFocusable(false);
        for(int i=0;i<botones.length;i++){
            int n=i;
            Tarjeta b=new Tarjeta(a,n);
            botones[i]=b;
            b.setId(View.generateViewId());
            b.setOnClickListener(v->{
                if(n<4)app.abrir(app.favoritas[n],n);
                if(n==4)app.panel.aplicaciones(-1);
                if(n==5)app.panel.editar(0);
                if(n==6)app.panel.ajustes();
            });
            if(i<4)b.setOnLongClickListener(v->{app.panel.aplicaciones(n);return true;});
            addView(b);
        }
        for(int i=0;i<7;i++){
            Tarjeta b=botones[i];
            b.setNextFocusLeftId(botones[i>0&&i<5?i-1:i].getId());
            b.setNextFocusRightId(botones[i<4?i+1:i].getId());
            b.setNextFocusUpId(botones[i<5?5:6].getId());
            b.setNextFocusDownId(botones[i<5?i:(i==6?5:0)].getId());
        }
        actualizar();
    }
    void primerFoco(){
        ultimo=0;
        botones[0].requestFocus();
        for(Tarjeta b:botones)b.invalidate();
    }
    void actualizar(){
        for(Tarjeta b:botones)b.actualizar();
    }
    void fondo(Bitmap f,boolean propio){
        foto=f;elegida=propio;geometria();invalidate();
    }
    void estado(String hora,String fecha,int bateria,boolean red){
        reloj=hora;dia=fecha;nivel=bateria;wifi=red;
        invalidate();
    }
    private void geometria(){
        if(w==0||h==0)return;
        if(foto!=null){
            float escala=Math.max((float)w/foto.getWidth(),(float)h/foto.getHeight());
            float x=(w-escala*foto.getWidth())/2;
            float y=(h-escala*foto.getHeight())/2;
            destino.set(x,y,w-x,h-y);
        }
        sombra=new LinearGradient(0,0,0,h,elegida
                ?new int[]{0x8c030b17,0x51030b17,0x23020a12,0xb6040a14,0xde020813}
                :new int[]{0x1e03122b,0x0b02132b,0x04041124,0x73020a14,0xa9020812},
                new float[]{0f,.26f,.45f,.68f,1f},Shader.TileMode.CLAMP);
    }
    @Override protected void onMeasure(int ws,int hs){
        w=MeasureSpec.getSize(ws);h=MeasureSpec.getSize(hs);
        setMeasuredDimension(w,h);
        u=Math.min(w/1620f,h/972f);
        int cardW=Math.round(w*.176f),cardH=Math.round(Math.min(w*.108f,h*.172f));
        int touch=Math.round(Math.max(80*u,48*getResources().getDisplayMetrics().density));
        for(int i=0;i<7;i++){
            int bw=i<5?cardW:i==5?Math.max((int)(154*u),touch):touch;
            int bh=i<5?cardH:touch;
            botones[i].measure(MeasureSpec.makeMeasureSpec(bw,MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(bh,MeasureSpec.EXACTLY));
        }
    }
    @Override protected void onSizeChanged(int x,int y,int oldX,int oldY) {geometria();}
    @Override protected void onLayout(boolean cambio,int l,int t,int r,int b){
        for(int i=0;i<7;i++){
            View v=botones[i];
            int x=Math.round(i<5?w*(.037f+.1875f*i):i==5?w*.966f-v.getMeasuredWidth():w*.956f-v.getMeasuredWidth()/2f);
            int y=Math.round(i<5?h*.819f-v.getMeasuredHeight()/2f:i==5?h*.678f-v.getMeasuredHeight()/2f:
                    Math.max(0,h*.063f-v.getMeasuredHeight()/2f));
            v.layout(x,y,x+v.getMeasuredWidth(),y+v.getMeasuredHeight());
        }
    }
    private void texto(Canvas c,String s,float x,float y,float tam,Typeface fuente,Paint.Align a){
        p.setColor(Color.WHITE);p.setTextAlign(a);p.setTypeface(fuente);p.setTextSize(tam*u);
        p.setShadowLayer(7*u,0,1.5f*u,0x40000000);
        c.drawText(s,x,y,p);p.clearShadowLayer();
    }
    @Override protected void onDraw(Canvas c){
        if(foto!=null)c.drawBitmap(foto,null,destino,p);
        p.setShader(sombra);c.drawRect(0,0,w,h,p);p.setShader(null);
        float top=h*.063f,left=w*.041f;
        marca.setBounds((int)left,(int)(top-24*u),(int)(left+96*u),(int)(top+24*u));marca.draw(c);
        texto(c,"Mari",left+106*u,top+15*u,48,LIGERA,Paint.Align.LEFT);
        texto(c,reloj,w*.050f,h*.354f,162,FINA,Paint.Align.LEFT);
        texto(c,dia,w*.053f,h*.408f,38,LIGERA,Paint.Align.LEFT);
        texto(c,"Favoritas",left,h*.696f,42,GRUESA,Paint.Align.LEFT);
        float right=w*.956f-56*u;
        if(nivel>=0&&nivel<=100){
            String z=nivel+"%";
            texto(c,z,right,top+8*u,25,MEDIA,Paint.Align.RIGHT);
            right-=p.measureText(z)+13*u;
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.6f*u);
            c.drawRoundRect(right-34*u,top-10*u,right,top+10*u,4*u,4*u,p);
            p.setStyle(Paint.Style.FILL);c.drawRoundRect(right+2*u,top-3*u,right+5*u,top+3*u,1*u,1*u,p);
            if(nivel<=15)p.setColor(0xffffaa92);
            c.drawRoundRect(right-30*u,top-6*u,right-30*u+26*u*nivel/100,top+6*u,2*u,2*u,p);
            right-=70*u;
        }
        if(wifi){
            p.setColor(Color.WHITE);
            float y=top+9*u;
            c.drawCircle(right,y,2.7f*u,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3.4f*u);p.setStrokeCap(Paint.Cap.ROUND);
            for(float q:new float[]{9.5f*u,17*u,24*u})c.drawArc(right-q,y-q,right+q,y+q,228,84,false,p);
            p.setStyle(Paint.Style.FILL);p.setStrokeCap(Paint.Cap.BUTT);
        }
    }

    private final class Tarjeta extends View {
        final int n;
        final Paint pincel=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path=new Path();
        final Rect caja=new Rect();
        Drawable icon;
        LinearGradient capa;
        String nombre;
        int marcaApp=-1;
        Tarjeta(Inicio a,int index){
            super(a);n=index;
            setFocusable(true);setClickable(true);
            setDefaultFocusHighlightEnabled(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        }
        @Override public CharSequence getAccessibilityClassName(){return Button.class.getName();}
        void actualizar(){
            if(n<4){
                String pkg=app.favoritas[n];
                marcaApp=Inicio.marca(pkg);
                nombre=app.nombre(pkg);
                icon=marcaApp<0?app.icono(pkg):null;
            }else if(n==4)nombre="Todas las apps";
            else if(n==5){nombre="Editar";icon=app.getDrawable(R.drawable.lapiz);}
            else {nombre="Ajustes de Mari";icon=app.getDrawable(R.drawable.rueda);}
            setContentDescription(nombre);
            capa=null;invalidate();
        }
        @Override protected void onFocusChanged(boolean f,int dir,Rect anterior){
            super.onFocusChanged(f,dir,anterior);
            if(f){
                if(n<5){ultimo=n;botones[5].setNextFocusDownId(getId());}
                for(Tarjeta v:botones)if(v!=null)v.invalidate();
            }
            animar();
        }
        @Override protected void drawableStateChanged(){
            super.drawableStateChanged();animar();
        }
        void animar(){
            if(!isLaidOut())return;
            float z=isPressed()?.966f:isFocused()&&n<5?1.026f:1f;
            animate().scaleX(z).scaleY(z).setDuration(125).start();
            invalidate();
        }
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){capa=null;}
        private void centrado(Canvas c,String s,float x,float y,float max,float size,Typeface font,int col){
            Paint q=pincel;
            q.setStyle(Paint.Style.FILL);q.setColor(col);q.setTextAlign(Paint.Align.CENTER);
            q.setTypeface(font);q.setTextSize(size);q.setTextScaleX(1);
            float largo=q.measureText(s);
            if(largo>max)q.setTextSize(size*max/largo);
            c.drawText(s,x,y-(q.ascent()+q.descent())/2,q);
        }
        private void pictograma(Canvas c,Drawable d,float x,float y,float size){
            if(d==null)return;
            d.setBounds(Math.round(x-size/2),Math.round(y-size/2),Math.round(x+size/2),Math.round(y+size/2));
            d.draw(c);
        }
        @Override protected void onDraw(Canvas c){
            float ancho=getWidth(),alto=getHeight();
            Paint q=pincel;
            q.setStyle(Paint.Style.FILL);q.setColor(Color.WHITE);
            boolean marcado=isPressed()||isFocused()||(!Portada.this.hasFocus()&&n==ultimo);
            if(n>=5){
                float x=ancho/2,y=alto/2;
                q.setColor(marcado?0x9a35516f:0x7d071221);
                if(n==6)c.drawCircle(x,y,32*u,q);
                else if(marcado)c.drawRoundRect(3*u,y-32*u,ancho-3*u,y+32*u,24*u,24*u,q);
                if(marcado){
                    q.setStyle(Paint.Style.STROKE);q.setStrokeWidth(2.5f*u);q.setColor(0xfffff3e5);
                    if(n==6)c.drawCircle(x,y,32*u,q);
                    else c.drawRoundRect(3*u,y-32*u,ancho-3*u,y+32*u,24*u,24*u,q);
                    q.setStyle(Paint.Style.FILL);
                }
                pictograma(c,icon,n==6?x:x-39*u,y,34*u);
                if(n==5)centrado(c,nombre,x+23*u,y,83*u,26*u,LIGERA,Color.WHITE);
                return;
            }
            float radio=alto*.129f;
            if(capa==null){
                int hi=marcaApp==3?0xec10253e:marcaApp==1?0xea171b28:0xd91b2233;
                int lo=marcaApp==3?0xf009192d:marcaApp==1?0xef090b12:0xef0d1320;
                capa=new LinearGradient(0,0,ancho,alto,hi,lo,Shader.TileMode.CLAMP);
            }
            q.setShader(capa);c.drawRoundRect(2,2,ancho-2,alto-2,radio,radio,q);q.setShader(null);
            q.setStyle(Paint.Style.STROKE);q.setStrokeWidth(Math.max(1.3f,(marcado?3:1.35f)*u));
            q.setColor(marcado?0xfffff7ee:0x7796a7c3);
            c.drawRoundRect(2,2,ancho-2,alto-2,radio,radio,q);q.setStyle(Paint.Style.FILL);
            float tam=Math.min(ancho/286,alto/166);
            c.save();c.translate(ancho/2,alto/2);c.scale(tam,tam);
            if(n==4){
                q.setColor(Color.WHITE);
                for(int fila=-1;fila<2;fila++) for(int col=-1;col<2;col++)
                    c.drawRoundRect(col*22-7,fila*20-23,col*22+7,fila*20-9,3,3,q);
                centrado(c,nombre,0,36,246,26,Typeface.DEFAULT,Color.WHITE);
            }else if(marcaApp==0){
                q.setColor(0xffff0702);c.drawRoundRect(-110,-24,-40,24,12,12,q);
                path.reset();path.moveTo(-81,-11);path.lineTo(-81,11);path.lineTo(-62,0);path.close();
                q.setColor(Color.WHITE);c.drawPath(path,q);
                centrado(c,"YouTube",39,0,143,45,COND,Color.WHITE);
            }else if(marcaApp==1){
                q.setTypeface(COND);q.setTextAlign(Paint.Align.CENTER);q.setTextSize(59);
                q.setTextScaleX(181/q.measureText("NETFLIX"));q.setColor(0xffed0718);
                c.drawText("NETFLIX",0,20,q);q.setTextScaleX(1);
            }else if(marcaApp==2){
                q.setLetterSpacing(-.063f);centrado(c,"HBO Max",0,0,220,53,
                        Typeface.create(Typeface.SANS_SERIF,880,false),Color.WHITE);q.setLetterSpacing(0);
            }else if(marcaApp==3){
                q.setTypeface(GRUESA);q.setTextAlign(Paint.Align.LEFT);q.setTextSize(42);
                q.setLetterSpacing(-.04f);
                float ip=-q.measureText("prime video")/2;
                q.setColor(0xff08b9f1);c.drawText("prime",ip,0,q);
                q.setColor(Color.WHITE);c.drawText("video",ip+q.measureText("prime "),0,q);
                q.setLetterSpacing(0);q.setColor(0xff08b9f1);
                path.reset();path.moveTo(-58,13);path.cubicTo(-27,29,9,32,45,16);
                path.cubicTo(51,14,50,19,46,22);path.cubicTo(18,42,-30,39,-60,15);path.close();
                c.drawPath(path,q);path.reset();path.moveTo(32,14);path.quadTo(45,5,60,11);
                path.quadTo(60,25,48,31);path.lineTo(53,15);path.close();c.drawPath(path,q);
            }else{
                pictograma(c,icon,0,-18,65);
                CharSequence corto=android.text.TextUtils.ellipsize(nombre,
                        tipo(25),240,android.text.TextUtils.TruncateAt.END);
                centrado(c,corto.toString(),0,icon==null?0:38,242,25,MEDIA,Color.WHITE);
            }
            c.restore();
        }
        private android.text.TextPaint tipo(int size){
            android.text.TextPaint t=new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
            t.setTextSize(size);t.setTypeface(MEDIA);return t;
        }
    }
}
