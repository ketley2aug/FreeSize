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
import java.util.List;

/** Single design-token grid: category changes only browse; a tile explicitly applies the ratio. */
final class RatioChooser {
    private final HostActivity host;
    private final Dialog dialog;
    private final LinearLayout root,tiles;
    private final ScrollView scroll;
    private final View[] categories=new View[DesignTokens.CATEGORY_COUNT];
    private int category;
    private RatioChooser(HostActivity host){
        this.host=host;dialog=new Dialog(host,R.style.FreeSizeDialog);
        root=QuickAdjust.root(host,"Aspect ratio");
        category=Ratios.category(host.ratioW(),host.ratioH());
        LinearLayout tabs=new LinearLayout(host);
        for(int i=0;i<Ratios.CATEGORY_ORDER.length;i++){
            final int code=Ratios.CATEGORY_ORDER[i];
            View button=Ui.chip(host,Ratios.categoryName(code));
            button.setOnClickListener(v->{category=code;refresh();});
            tabs.addView(button,Ui.cell(host,i,DesignTokens.CATEGORY_COUNT,-2));categories[code]=button;
        }
        root.addView(tabs,Ui.fillGap(host));
        scroll=new ScrollView(host);scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        tiles=new LinearLayout(host);tiles.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(tiles);root.addView(scroll,Ui.fillGap(host));
        View manage=Ui.settingAction(host,"Manage custom ratios",null,R.drawable.ic_visual_sliders,false);
        manage.setOnClickListener(v->{dialog.dismiss();host.openRatioManagerFromChooser();});
        root.addView(manage,Ui.fill());
        refresh();QuickAdjust.show(host,dialog,root,480);
    }
    static void show(HostActivity host){new RatioChooser(host);}
    private void apply(int w,int h){dialog.dismiss();host.requestWindow(w,h,host.percent());}
    private void refresh(){
        for(int i=0;i<categories.length;i++)categories[i].setSelected(i==category);
        tiles.removeAllViews();
        List<Ratios.Entry> list=Ratios.forCategory(category,host.savedRatios());
        int cols=DesignTokens.RATIO_COLUMNS, rows=DesignTokens.ratioRows(list.size());
        int tileHeight=tileHeight(host);
        for(int r=0;r<rows;r++){
            LinearLayout row=new LinearLayout(host);
            for(int col=0;col<cols;col++){
                int idx=r*cols+col;
                if(list.size()==1)idx=col==DesignTokens.ratioColumn(0,1)?0:-1;
                View v=new View(host);
                if(idx>=0&&idx<list.size()){
                    Ratios.Entry e=list.get(idx);
                    boolean custom=!Ratios.isBuiltIn(e.w,e.h);
                    v=tile(host,e,custom,e.w==0?host.displayAspect():(float)e.w/e.h);
                    v.setSelected(Ratios.equivalent(e.w,e.h,host.ratioW(),host.ratioH()));
                    v.setOnClickListener(clicked->apply(e.w,e.h));
                }
                row.addView(v,Ui.cell(host,col,cols,tileHeight));
            }
            LinearLayout.LayoutParams lp=Ui.fill();if(r>0)lp.topMargin=Ui.dp(host,Ui.GAP);
            tiles.addView(row,lp);
        }
        // Only the ratio grid scrolls, growing to its natural height with a two-row cap on small displays.
        int wanted=rows*tileHeight+(rows-1)*Ui.dp(host,Ui.GAP);
        int vh=host.getWindowManager().getCurrentWindowMetrics().getBounds().height();
        int cap=Math.max(tileHeight,Math.min(3*tileHeight+2*Ui.dp(host,Ui.GAP),vh-Ui.dp(host,210)));
        LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)scroll.getLayoutParams();
        lp.height=Math.min(wanted,cap);scroll.setLayoutParams(lp);
        scroll.scrollTo(0,0);
    }
    private static int tileHeight(Context c){
        return Math.max(Ui.dp(c,DesignTokens.RATIO_TILE_HEIGHT),
                Ui.dp(c,DesignTokens.RATIO_PREVIEW_HEIGHT+16)+Ui.roleHeight(c,36,Ui.T_SMALL));
    }
    private static LinearLayout tile(Context c,Ratios.Entry e,boolean custom,float ratio){
        String name=e.w==0?"Match display ratio":e.w+":"+e.h;
        LinearLayout t=new LinearLayout(c);t.setOrientation(LinearLayout.VERTICAL);t.setGravity(Gravity.CENTER);
        int p=Ui.dp(c,6);t.setPadding(p,p,p,p);
        t.setBackground(Ui.control(c,Ui.R_CONTROL,false,Ui.FILL));t.setFocusable(true);t.setClickable(true);
        View preview=new View(c){
            private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas){
                float w=Math.min(getWidth()-Ui.dp(c,12),(getHeight()-Ui.dp(c,8))*ratio);
                float h=w/ratio,x=(getWidth()-w)/2,y=(getHeight()-h)/2;
                if(w<=0||h<=0)return;
                ink.setStyle(Paint.Style.FILL);ink.setColor((Ui.ACCENT&0xffffff)|0x24000000);
                canvas.drawRoundRect(x,y,x+w,y+h,Ui.dp(c,3),Ui.dp(c,3),ink);
                ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(Math.max(1,Ui.dp(c,1.2f)));ink.setColor(Ui.ACCENT);
                canvas.drawRoundRect(x,y,x+w,y+h,Ui.dp(c,3),Ui.dp(c,3),ink);
                if(custom){ink.setStyle(Paint.Style.FILL);canvas.drawCircle(getWidth()-Ui.dp(c,4),Ui.dp(c,5),Ui.dp(c,2.5f),ink);}
            }
        };
        t.addView(preview,new LinearLayout.LayoutParams(-1,Ui.dp(c,DesignTokens.RATIO_PREVIEW_HEIGHT)));
        TextView label=Ui.text(c,Ui.T_SMALL,Ui.TEXT,true);
        label.setText(name+(custom?"\n"+(e.name.isEmpty()?"Custom":e.name):""));
        // Both standard and custom reserve an identical two-line label box.
        Ui.wrapLabel(label,2);
        t.addView(label,new LinearLayout.LayoutParams(-1,0,1f));
        t.setContentDescription(name+(custom?", custom ratio"+(e.name.isEmpty()?"":", "+e.name):""));
        return t;
    }
}
