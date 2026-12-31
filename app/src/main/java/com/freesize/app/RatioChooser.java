package com.freesize.app;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/** Visual ratio tiles share the existing global ratio library, never duplicate its storage. */
final class RatioChooser {
    private final HostActivity host;
    private final Dialog dialog;
    private final LinearLayout root,tabs,tiles;
    private final View[] categories=new View[4];
    private int category;
    private RatioChooser(HostActivity host){
        this.host=host;dialog=new Dialog(host,R.style.FreeSizeDialog);
        root=QuickAdjust.root(host,"Aspect ratio");
        category=Ratios.category(host.ratioW(),host.ratioH());
        tabs=new LinearLayout(host);
        String[] names={"Match Display","Square","Portrait","Landscape"};
        float[] shapes={host.displayAspect(),1f,9f/16f,16f/9f};
        for(int i=0;i<4;i++){
            final int k=i;LinearLayout t=tile(host,names[i],shapes[i],false);
            t.setOnClickListener(v->{category=k;refresh();if(k<2)apply(k==0?0:1,k==0?0:1);});
            tabs.addView(t,Ui.weight(host,1,2));categories[i]=t;
        }
        root.addView(tabs,Ui.fillGap(host));
        ScrollView scroll=new ScrollView(host);tiles=new LinearLayout(host);tiles.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(tiles);root.addView(scroll,new LinearLayout.LayoutParams(-1,Ui.dp(host,172)));
        View manage=Ui.button(host,"Manage custom ratios",R.drawable.ic_visual_sliders,false);
        manage.setOnClickListener(v->{dialog.dismiss();host.openRatioManagerFromChooser();});
        root.addView(manage,Ui.fillGap(host));
        refresh();QuickAdjust.show(host,dialog,root,480);
    }
    static void show(HostActivity host){new RatioChooser(host);}
    private void apply(int w,int h){dialog.dismiss();host.requestWindow(w,h,host.percent());}
    private void refresh(){
        for(int i=0;i<4;i++)categories[i].setSelected(i==category);
        tiles.removeAllViews();
        List<Ratios.Entry> list=new ArrayList<>();
        for(int[] r:Ratios.BUILT_IN)if(Ratios.category(r[0],r[1])==category)list.add(new Ratios.Entry(r[0],r[1],""));
        list.sort((a,b)->Float.compare(category==2?(float)a.h/a.w:category==3?(float)a.w/a.h:0,
                category==2?(float)b.h/b.w:category==3?(float)b.w/b.h:0));
        int built=list.size();
        for(Ratios.Entry e:host.savedRatios())if(Ratios.category(e.w,e.h)==category)list.add(e);
        for(int i=0;i<list.size();i+=3){
            LinearLayout row=new LinearLayout(host);
            for(int k=i;k<i+3;k++){
                if(k>=list.size()){row.addView(new View(host),Ui.weight(host,1,2));continue;}
                Ratios.Entry e=list.get(k);
                String name=e.w==0?"Match Display":e.label();
                LinearLayout t=tile(host,name,e.w==0?host.displayAspect():(float)e.w/e.h,k>=built);
                t.setSelected(e.w==host.ratioW() && e.h==host.ratioH());
                t.setOnClickListener(v->apply(e.w,e.h));row.addView(t,Ui.weight(host,1,2));
            }
            tiles.addView(row,Ui.fillGap(host));
        }
    }
    private static LinearLayout tile(Context c,String label,float ratio,boolean custom){
        LinearLayout t=new LinearLayout(c);t.setOrientation(LinearLayout.VERTICAL);t.setGravity(Gravity.CENTER);
        int p=Ui.dp(c,4);t.setPadding(p,p,p,p);
        t.setBackground(Ui.control(c,Ui.R_CARD,false,Ui.FILL));t.setFocusable(true);t.setClickable(true);
        View preview=new View(c){
            private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas){
                float w=Math.min(getWidth()-Ui.dp(c,8),(getHeight()-Ui.dp(c,6))*ratio);
                float h=w/ratio,x=(getWidth()-w)/2,y=(getHeight()-h)/2;
                if(w<=0||h<=0)return;
                ink.setStyle(Paint.Style.FILL);ink.setColor(0x3376A7E8);
                canvas.drawRoundRect(x,y,x+w,y+h,Ui.dp(c,3),Ui.dp(c,3),ink);
                ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(Ui.dp(c,1.3f));ink.setColor(Ui.ACCENT);
                canvas.drawRoundRect(x,y,x+w,y+h,Ui.dp(c,3),Ui.dp(c,3),ink);
            }
        };
        t.addView(preview,new LinearLayout.LayoutParams(-1,Ui.dp(c,40)));
        TextView text=Ui.note(c,label);text.setGravity(Gravity.CENTER);text.setMaxLines(2);t.addView(text,Ui.fill());
        if(custom){TextView badge=Ui.note(c,"Custom");badge.setTextColor(Ui.ACCENT);badge.setGravity(Gravity.CENTER);t.addView(badge,Ui.fill());}
        t.setContentDescription(label+(custom?", custom ratio":""));return t;
    }
}
