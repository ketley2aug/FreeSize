package com.freesize.app;

import android.content.Context;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupMenu;

/** Compact native window chrome; no permanent input interception. */
final class WindowToolbar extends LinearLayout {
    static final int MOVE=0, BACK=1, REPLACE=2, RESTART=3, SETTINGS=4, MAXIMIZE=5, CLOSE=6,
            RATIO=7, SIZE=8, SCALE=9, BORDER=10;
    private static final int[] ICONS={R.drawable.ic_visual_move,R.drawable.ic_visual_arrow_left,
            R.drawable.ic_visual_replace,R.drawable.ic_visual_reload,R.drawable.ic_visual_sliders,
            R.drawable.ic_visual_outward,R.drawable.ic_visual_cross,
            R.drawable.ic_v22_ratio,R.drawable.ic_v22_size,R.drawable.ic_v22_text,R.drawable.ic_v22_border};
    private static final String[] LABELS={"Reposition / Swap","Back","Switch app","Restart app",
            "Window settings","Maximize","Close app","Aspect ratio","Window size",
            "Content scaling","Window border"};
    private static final int[] PRIMARY={MOVE,RATIO,SIZE,SCALE,BORDER,MAXIMIZE,REPLACE,RESTART,BACK,CLOSE};
    interface Listener {
        void action(int action);
        boolean move(MotionEvent event);
        void popupVisibility(boolean open);
    }
    private final View[] buttons=new View[LABELS.length];
    private final View more, separator;
    private final Listener listener;
    private final int itemSize,outerPad,gap,separatorWidth;
    WindowChromeGeometry.Anchor anchor;
    private boolean restore,compact,manual;
    private int border=-1;
    WindowToolbar(Context c,Listener listener){
        super(c);this.listener=listener;
        itemSize=Ui.dp(c,ChromeMetrics.WINDOW_ITEM);outerPad=Ui.dp(c,ChromeMetrics.WINDOW_PAD);
        gap=Ui.dp(c,ChromeMetrics.WINDOW_GAP);separatorWidth=Math.max(1,Ui.dp(c,ChromeMetrics.SEPARATOR));
        setOrientation(HORIZONTAL);setGravity(Gravity.CENTER);
        setBackground(Ui.glass(c,Ui.R_PANEL));setPadding(outerPad,outerPad,outerPad,outerPad);
        setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);setVisibility(GONE);
        View divider=null;
        for(int i:PRIMARY){
            final int action=i;
            if(i==REPLACE)divider=ChromeStyle.separator(this,gap);
            View v=ChromeStyle.button(c,ICONS[i],ChromeMetrics.WINDOW_ITEM,i==CLOSE);
            v.setFocusable(false);v.setContentDescription(LABELS[i]);v.setTooltipText(LABELS[i]);
            v.setOnClickListener(view->listener.action(action));
            if(i==MOVE)v.setOnTouchListener((view,event)->listener.move(event));
            LayoutParams lp=new LayoutParams(itemSize,itemSize);
            if(getChildCount()>0)lp.leftMargin=gap;
            addView(v,lp);buttons[i]=v;
        }
        separator=divider;
        more=ChromeStyle.button(c,R.drawable.ic_visual_more,ChromeMetrics.WINDOW_ITEM,false);
        more.setContentDescription("Window controls");more.setTooltipText("Window controls");
        more.setFocusable(false);more.setOnClickListener(v->showMore());
        LayoutParams lp=new LayoutParams(itemSize,itemSize);lp.leftMargin=gap;addView(more,lp);
    }
    int normalWidth(){return ChromeMetrics.width(PRIMARY.length+1,1,itemSize,outerPad,gap,separatorWidth);}
    int compactWidth(){return itemSize+outerPad*2;}
    int toolbarHeight(){return itemSize+outerPad*2;}
    void update(boolean maximized,boolean small,int override){
        if(restore!=maximized){
            restore=maximized;
            Ui.changeIcon(buttons[MAXIMIZE],restore?R.drawable.ic_visual_collapse:ICONS[MAXIMIZE]);
            buttons[MAXIMIZE].setContentDescription(label(MAXIMIZE));buttons[MAXIMIZE].setTooltipText(label(MAXIMIZE));
        }
        if(border!=override){
            border=override;
            Ui.changeIcon(buttons[BORDER],override==WindowPlacement.FORCE_ON?R.drawable.ic_v22_border_on:
                override==WindowPlacement.FORCE_OFF?R.drawable.ic_v22_border_off:ICONS[BORDER]);
            buttons[BORDER].setContentDescription(label(BORDER));buttons[BORDER].setTooltipText(label(BORDER));
        }
        if(compact!=small){
            compact=small;
            for(int i:PRIMARY)buttons[i].setVisibility(compact?GONE:VISIBLE);
            separator.setVisibility(compact?GONE:VISIBLE);
            LayoutParams lp=(LayoutParams)more.getLayoutParams();lp.leftMargin=compact?0:gap;more.setLayoutParams(lp);
        }
    }
    void manualMode(boolean enabled){
        if(manual==enabled)return;
        manual=enabled;
        if(!enabled){View f=findFocus();if(f!=null)f.clearFocus();}
        setDescendantFocusability(enabled?FOCUS_AFTER_DESCENDANTS:FOCUS_BLOCK_DESCENDANTS);
        for(int i:PRIMARY){buttons[i].setFocusable(enabled);buttons[i].setFocusableInTouchMode(enabled);}
        more.setFocusable(enabled);more.setFocusableInTouchMode(enabled);
    }
    void focusManual(){
        if(manual&&getVisibility()==VISIBLE&&findFocus()==null)(compact?more:buttons[PRIMARY[0]]).requestFocus();
    }
    /** Very small/clipped windows still get exactly the same actions without a hover target. */
    void showFallback(android.app.Activity a){
        String[] labels=new String[PRIMARY.length+1];
        for(int i=0;i<PRIMARY.length;i++)labels[i]=label(PRIMARY[i]);
        labels[PRIMARY.length]=label(SETTINGS);
        WorkspaceDialog.show(a,"Window toolbar",labels,PRIMARY.length-1,
            i->listener.action(i==PRIMARY.length?SETTINGS:PRIMARY[i]));
    }
    private String label(int i){
        if(i==MAXIMIZE && restore)return "Restore window";
        if(i==BORDER)return "Window border · "+WindowPlacement.overrideName(border);
        return LABELS[i];
    }
    private void showMore(){
        PopupMenu popup=new PopupMenu(getContext(),more);
        if(compact){int order=0;for(int i:PRIMARY)popup.getMenu().add(0,i,order++,label(i));}
        popup.getMenu().add(1,SETTINGS,20,label(SETTINGS));
        popup.setOnMenuItemClickListener(item->{listener.action(item.getItemId());return true;});
        popup.setOnDismissListener(menu->listener.popupVisibility(false));
        listener.popupVisibility(true);popup.show();
    }
}
