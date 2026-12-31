package com.freesize.app;

import android.app.Dialog;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Small anchored controls. Geometry/density is committed on release, not for every pointer frame. */
final class QuickAdjust {
    static LinearLayout root(HostActivity host,String title){
        LinearLayout root=new LinearLayout(host);root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(Ui.glass(host,Ui.R_PANEL));
        int p=Ui.dp(host,14);root.setPadding(p,p,p,p);
        root.addView(Ui.title(host,title),Ui.fillGap(host));return root;
    }
    static void show(HostActivity host,Dialog d,LinearLayout root,int width){
        d.setContentView(root);
        d.getWindow().setLayout(Math.max(1,Math.min(Ui.dp(host,width),
                host.getWindowManager().getCurrentWindowMetrics().getBounds().width()-Ui.dp(host,28))),-2);
        Ui.showDialog(host,d);
    }
    static void size(HostActivity host){
        Dialog d=new Dialog(host,R.style.FreeSizeDialog);
        LinearLayout root=root(host,"Window size");
        Ui.SliderRow size=new Ui.SliderRow(host,"Size",Sizing.MIN_PERCENT,Sizing.MAX_PERCENT).unit("%");
        size.setValue(host.percent());
        size.listen(new Ui.Slider.Listener(){
            public void onChange(int v,boolean user){}
            public void onStop(int v){
                if(v==host.percent())return;
                int rw=host.ratioW(),rh=host.ratioH();
                size.setValue(host.percent());
                host.guarded(rw,rh,v,()->{host.setWindow(rw,rh,v);size.setValue(host.percent());});
            }
        });
        root.addView(size,Ui.fill());
        View close=Ui.button(host,"Done",0,false);close.setOnClickListener(v->d.dismiss());root.addView(close,Ui.fillGap(host));
        show(host,d,root,340);
    }
    static void scaling(HostActivity host){
        Dialog d=new Dialog(host,R.style.FreeSizeDialog);
        LinearLayout root=root(host,"Content scaling");
        root.addView(new ScaleSelector(host),Ui.fill());
        View close=Ui.button(host,"Done",0,false);close.setOnClickListener(v->d.dismiss());root.addView(close,Ui.fillGap(host));
        show(host,d,root,430);
    }
    static final class ScaleSelector extends LinearLayout {
        private final HostActivity host;
        private final Ui.Slider slider;
        private final TextView value;
        ScaleSelector(HostActivity host){
            super(host);this.host=host;setOrientation(VERTICAL);
            value=Ui.title(host,"");addView(value,Ui.fill());
            slider=new Ui.Slider(host,0,ScaleStops.MAX);
            slider.useScaleStops();slider.setStep(1);
            slider.setContentDescription("Content scaling: Automatic, 50 to 150 percent, Original at 100 percent");
            addView(slider,new LayoutParams(-1,Ui.dp(host,Ui.SLIDER_TARGET)));
            View labels=new View(host){
                private final android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(android.graphics.Canvas c){
                    paint.setTextSize(Ui.dp(host,11));paint.setColor(Ui.TEXT2);
                    float pad=Ui.dp(host,10),span=getWidth()-2*pad;
                    String[] names={"Auto","50%","Original","150%"};
                    int[] points={0,ScaleStops.FIRST,ScaleStops.ORIGINAL,ScaleStops.MAX};
                    for(int i=0;i<names.length;i++){
                        float x=pad+span*points[i]/ScaleStops.MAX;
                        float half=paint.measureText(names[i])/2;
                        paint.setTextAlign(android.graphics.Paint.Align.CENTER);
                        c.drawText(names[i],Math.max(half,Math.min(getWidth()-half,x)),Ui.dp(host,13),paint);
                    }
                }
            };
            addView(labels,new LayoutParams(-1,Ui.dp(host,20)));
            slider.setListener(new Ui.Slider.Listener(){
                public void onChange(int v,boolean user){label(v);}
                public void onStop(int v){host.setDensity(ScaleStops.mode(v),ScaleStops.percent(v));refresh();}
            });
            View reset=Ui.button(host,"Reset scaling",R.drawable.ic_visual_reload,false);
            reset.setOnClickListener(v->{host.setDensity(Density.AUTO,100);refresh();});addView(reset,Ui.fillGap(host));
            refresh();
        }
        private void label(int v){value.setText(v==0?"Automatic":ScaleStops.percent(v)==100?"Original · 100%":ScaleStops.percent(v)+"%");}
        void refresh(){int v=ScaleStops.value(host.densityMode(),host.densityValue());slider.setValue(v);label(v);}
    }
}
