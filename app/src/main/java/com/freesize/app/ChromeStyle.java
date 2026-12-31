package com.freesize.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

/** Shared native capsule styling, confined to workspace and window chrome. No blur or extra rendering. */
final class ChromeStyle {
    static View button(Context c,int resource,int size,boolean danger) {
        LinearLayout button=new LinearLayout(c);
        button.setGravity(Gravity.CENTER);
        button.setBackground(Ui.control(c,Ui.R_CONTROL,danger,0));
        button.setFocusable(true);
        button.setClickable(true);
        ImageView icon=Ui.icon(c,resource,danger?Ui.DANGER:Ui.TEXT,Ui.ICON);
        icon.setDuplicateParentStateEnabled(true);
        if(danger)icon.setImageTintList(new ColorStateList(new int[][]{
                {android.R.attr.state_pressed},{android.R.attr.state_hovered},{android.R.attr.state_focused},{}},
                new int[]{Ui.DANGER,Ui.DANGER,Ui.DANGER,Ui.DANGER}));
        button.addView(icon);
        return button;
    }

    static View separator(LinearLayout row,int gap) {
        Context c=row.getContext();
        View line=new View(c);
        line.setBackgroundColor(0x36FFFFFF);
        line.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        line.setFocusable(false);
        line.setClickable(false);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(
                Math.max(1,Ui.dp(c,ChromeMetrics.SEPARATOR)),Ui.dp(c,ChromeMetrics.SEPARATOR_HEIGHT));
        lp.leftMargin=gap;
        row.addView(line,lp);
        return line;
    }
}
