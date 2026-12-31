package com.freesize.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.app.Activity;
import android.app.Dialog;

/** Draws static window rectangles. No screenshots, bitmap allocation, or live app rendering. */
final class WorkspacePreview extends View {
    private final Workspace.Box[] boxes;
    private final int width, height;
    private int active;
    private OverviewActions overview;
    private float mapScale,mapLeft,mapTop,downX,downY,grabX,grabY;
    private boolean dragging,grabbed;
    private final RectF viewport;
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();

    WorkspacePreview(Context c, Workspace.Box[] boxes, int w, int h, int active, RectF viewport) {
        super(c);
        this.boxes = boxes;
        width = Math.max(1, w);
        height = Math.max(1, h);
        this.active = active;
        this.viewport = viewport;
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override protected void onDraw(Canvas c) {
        float pad = Ui.dp(getContext(), 5);
        float availW = Math.max(1, getWidth() - 2 * pad), availH = Math.max(1, getHeight() - 2 * pad);
        float s = Math.min(availW / width, availH / height);
        float left = (getWidth() - width * s) / 2, top = (getHeight() - height * s) / 2;
        mapScale=s;mapLeft=left;mapTop=top;
        float radius = Ui.dp(getContext(), 2);
        ink.setStyle(Paint.Style.FILL);
        ink.setColor(0xCC08090A);
        c.drawRoundRect(left, top, left + width * s, top + height * s, radius, radius, ink);
        for (int i = 0; i < boxes.length; i++) {
            Workspace.Box b = boxes[i];
            r.set(left + b.x * s, top + b.y * s, left + (b.x + b.w) * s, top + (b.y + b.h) * s);
            ink.setColor(i == active ? Ui.ACCENT : 0xFF555D69);
            c.drawRoundRect(r, radius, radius, ink);
            if (viewport != null && r.width() > Ui.dp(getContext(), 12) && r.height() > Ui.dp(getContext(), 12)) {
                ink.setColor(0xFF12161C);
                ink.setTextAlign(Paint.Align.CENTER);
                ink.setTextSize(Ui.dp(getContext(), 10));
                c.drawText(Integer.toString(i + 1), r.centerX(), r.centerY() - (ink.ascent() + ink.descent()) / 2f, ink);
            }
        }
        if (viewport != null) {
            ink.setColor(Ui.TEXT);
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeWidth(Ui.dp(getContext(), 1.5f));
            c.drawRect(left + viewport.left * s, top + viewport.top * s,
                    left + viewport.right * s, top + viewport.bottom * s, ink);
            ink.setStyle(Paint.Style.FILL);
        }
    }

    static Workspace.Box[] copy(Workspace.Box[] src) {
        Workspace.Box[] copy = new Workspace.Box[src.length];
        for (int i = 0; i < src.length; ++i) {
            Workspace.Box b = src[i];
            copy[i] = new Workspace.Box(b.w, b.h);
            copy[i].x = b.x;
            copy[i].y = b.y;
        }
        return copy;
    }

    static void layouts(Activity a, Workspace.Box[] boxes, int w, int h, int gap, int margin,
                        boolean center, int selected, float singleX, float singleY,
                        WorkspaceDialog.Choice choice) {
        Dialog dialog = new Dialog(a, R.style.FreeSizeDialog);
        LinearLayout root = root(a, "Choose a layout");
        ScrollView scroll = new ScrollView(a);
        LinearLayout list = new LinearLayout(a);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll);
        String[] descriptions = {"", "Windows side by side", "Windows above and below", "", "", "One centred above two", "Two above one centred"};
        for (int mode : Workspace.choices(boxes.length)) {
            final int option = mode;
            Workspace.Box[] trial = copy(boxes);
            Workspace canvas = new Workspace();
            canvas.layout(trial, Math.max(1, w), Math.max(1, h), gap, margin, mode, center);
            if (trial.length == 1 && mode != Workspace.FREEFORM) {
                int[] pos = Position.origin(Math.max(1, w), Math.max(1, h), trial[0].w, trial[0].h, singleX, singleY);
                trial[0].x = pos[0]; trial[0].y = pos[1];
                canvas.width = Math.max(1, w); canvas.height = Math.max(1, h);
            }
            LinearLayout row = new LinearLayout(a);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Ui.dp(a, 6), Ui.dp(a, 4), Ui.dp(a, 6), Ui.dp(a, 4));
            row.setBackground(Ui.control(a, Ui.R_CARD, false, Ui.FILL));
            row.setSelected(mode == selected);
            row.setFocusable(true);
            String desc = descriptions[mode];
            row.setContentDescription(Workspace.MODES[mode] + ". " + desc);
            row.addView(new WorkspacePreview(a, trial, canvas.width, canvas.height, -1, null),
                    new LinearLayout.LayoutParams(Ui.dp(a, 86), Ui.dp(a, 48)));
            LinearLayout labels = new LinearLayout(a);
            labels.setOrientation(LinearLayout.VERTICAL);
            labels.addView(Ui.title(a, Workspace.MODES[mode]));
            labels.addView(Ui.note(a, desc));
            row.addView(labels, Ui.weight(a, 1, 3));
            row.setOnClickListener(v -> { dialog.dismiss(); choice.pick(option); });
            list.addView(row, Ui.fillGap(a));
        }
        show(a, dialog, root, 390);
    }

    interface OverviewActions {
        RectF pan(int left,int top);
        RectF center(int index);
        void finish();
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(overview==null || mapScale<=0)return false;
        float x=(e.getX()-mapLeft)/mapScale,y=(e.getY()-mapTop)/mapScale;
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                downX=e.getX();downY=e.getY();dragging=false;
                grabbed=viewport.contains(x,y);
                grabX=grabbed?x-viewport.left:viewport.width()/2;
                grabY=grabbed?y-viewport.top:viewport.height()/2;return true;
            case MotionEvent.ACTION_MOVE:
                if(Math.hypot(e.getX()-downX,e.getY()-downY)>android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop())dragging=true;
                if(dragging){viewport.set(overview.pan(Math.round(x-grabX),Math.round(y-grabY)));invalidate();}
                return true;
            case MotionEvent.ACTION_UP:
                if(dragging){overview.finish();}
                if(!dragging){for(int i=0;i<boxes.length;i++){
                    Workspace.Box b=boxes[i];
                    if(x>=b.x && x<=b.x+b.w && y>=b.y && y<=b.y+b.h){
                        active=i;viewport.set(overview.center(i));invalidate();performClick();return true;
                    }
                }}
                return true;
            case MotionEvent.ACTION_CANCEL:overview.finish();return true;
            default:return true;
        }
    }
    static void overview(Activity a, Workspace.Box[] boxes, int w, int h, int active,
                         RectF viewport, String[] names, OverviewActions actions) {
        Dialog dialog=new Dialog(a,R.style.FreeSizeDialog);
        LinearLayout root=root(a,"Workspace Overview");
        root.addView(Ui.note(a,"Drag the map to pan. Select a window to centre it."),Ui.fillGap(a));
        WorkspacePreview preview=new WorkspacePreview(a,boxes,w,h,active,viewport);
        preview.overview=actions;preview.setClickable(true);
        preview.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        preview.setContentDescription("Workspace map. Drag to pan or select an app below.");
        root.addView(preview,new LinearLayout.LayoutParams(-1,Ui.dp(a,180)));
        LinearLayout apps=new LinearLayout(a);
        for(int i=0;i<names.length;i++){
            final int n=i;
            View b=Ui.button(a,(i+1)+". "+names[i],0,false);
            b.setOnClickListener(v->{preview.active=n;viewport.set(actions.center(n));preview.invalidate();});
            apps.addView(b,Ui.weight(a,1,2));
        }
        root.addView(apps,Ui.fillGap(a));
        View done=Ui.button(a,"Done",0,false);done.setOnClickListener(v->dialog.dismiss());root.addView(done,Ui.fillGap(a));
        dialog.setOnDismissListener(d->actions.finish());
        show(a,dialog,root,560);
    }

    private static LinearLayout root(Activity a, String title) {
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(Ui.glass(a, Ui.R_PANEL));
        int p = Ui.dp(a, 12);
        root.setPadding(p, p, p, p);
        root.addView(Ui.title(a, title), Ui.fillGap(a));
        return root;
    }

    private static void show(Activity a, Dialog d, LinearLayout root, int maxDp) {
        d.setContentView(root);
        int width = a.getWindowManager().getCurrentWindowMetrics().getBounds().width();
        d.getWindow().setLayout(Math.min(Ui.dp(a, maxDp), Math.max(1, width - Ui.dp(a, 24))), -2);
        Ui.showDialog(a, d);
    }
}
