package com.freesize.app;

import android.content.Context;
import android.graphics.drawable.BitmapDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.PopupMenu;
import android.view.MenuItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Main floating control panel. Everything fits on one compact panel without scrolling on the target 1920x1080
 * display: header, window size, aspect-ratio dropdown, scaling, position / input / shortcuts, and backup actions.
 */
final class ControlPanel extends Overlay {
    // Exact grouping and order requested; 0:0 = Standard Screen (shape of the display).
    private static final String[] GROUPS = {"General", "Portrait", "Landscape"};
    private static final int[][][] RATIOS = {
            {{0, 0}, {1, 1}},
            {{9, 21}, {9, 18}, {9, 16}, {2, 3}, {3, 4}},
            {{21, 9}, {18, 9}, {16, 9}, {3, 2}, {4, 3}}};

    private final HostActivity host;
    private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final TextView name,subtitle;
    private final ImageView appIcon;
    void cancelPending(){handler.removeCallbacks(apply);}
    private final Ui.SliderRow size;
    private final View ratioChoice, scalingChoice;
    private int pendingPct;
    private final Runnable apply = new Runnable() {
        @Override public void run() {
            host.requestWindow(host.ratioW(), host.ratioH(), pendingPct);
        }
    };

    ControlPanel(final HostActivity host) {
        super(host, 560);
        this.host = host;
        Context c = host;

        // ---- header: app icon, name, "75% · 16:9 · Center", close panel ----
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        appIcon = new ImageView(c);
        if (host.appIcon() != null) {
            int px = Ui.dp(c, 34);
            appIcon.setImageDrawable(new BitmapDrawable(c.getResources(), AppIcons.circle(host.appIcon(), px * 2)));
        }
        row.addView(appIcon, new LinearLayout.LayoutParams(Ui.dp(c, 34), Ui.dp(c, 34)));
        LinearLayout titles = new LinearLayout(c);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(Ui.dp(c, 10), 0, 0, 0);
        name = Ui.title(c, host.appLabel());
        name.setSingleLine();
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        subtitle = Ui.note(c, "");
        subtitle.setPadding(0, Ui.dp(c, 2), 0, 0);
        titles.addView(name);
        titles.addView(subtitle);
        row.addView(titles, new LinearLayout.LayoutParams(0, -2, 1f));
        View close = Ui.iconButton(c, R.drawable.ic_fs_cross);
        close.setContentDescription("Close panel");
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { hide(); }
        });
        ((LinearLayout.LayoutParams)close.getLayoutParams()).leftMargin = Ui.dp(c, Ui.GAP);
        row.addView(close);
        header.addView(row, Ui.fill());

        // ---- window size ----
        size = new Ui.SliderRow(c, "Window size", Sizing.MIN_PERCENT, Sizing.MAX_PERCENT).unit("%");
        size.listen(new Ui.Slider.Listener() {
            @Override public void onChange(int v, boolean fromUser) {
                pendingPct = v;
                handler.removeCallbacks(apply);
                // Apply on release; avoids repeated resize and fullscreen warnings.
            }
            @Override public void onStop(int v) {
                handler.removeCallbacks(apply);
                pendingPct = v;
                apply.run();
            }
        });
        content.addView(size, Ui.fill());

        // ---- one compact dropdown; all built-in and saved custom ratios retained ----
        ratioChoice=Ui.button(c,"Aspect ratio ▾",0,false);
        ratioChoice.setContentDescription("Aspect ratio");
        ratioChoice.setOnClickListener(v->chooseRatio());
        LinearLayout.LayoutParams ratioRow = Ui.fillGap(c);
        content.addView(ratioChoice, ratioRow);

        LinearLayout scaling=new LinearLayout(c);
        scalingChoice=button(c,"Content Scaling",R.drawable.ic_v22_text,false,host::openScalingPanel);
        scaling.addView(scalingChoice,Ui.cell(c,0,1,-2));
        content.addView(scaling,Ui.fillGap(c));
        LinearLayout settings=new LinearLayout(c);
        settings.addView(button(c,"Window Position",R.drawable.ic_visual_move,false,host::openPositionPanel),Ui.cell(c,0,2,-2));
        settings.addView(button(c,"App Controls",R.drawable.ic_visual_sliders,false,host::openInputMenu),Ui.cell(c,1,2,-2));
        content.addView(settings,Ui.fillGap(c));
        LinearLayout more=new LinearLayout(c);
        more.addView(button(c,"Workspace Settings",R.drawable.ic_visual_panels,false,host::workspace),Ui.cell(c,0,2,-2));
        more.addView(button(c,"Additional Settings",R.drawable.ic_visual_cog,false,host::additionalSettings),Ui.cell(c,1,2,-2));
        content.addView(more,Ui.fillGap(c));
        name.setOnClickListener(v->host.choose());
        appIcon.setOnClickListener(v->host.choose());
        View add=Ui.button(c,"Add app",R.drawable.ic_fs_grid,false);
        add.setOnClickListener(v->host.library());
        row.addView(add,row.getChildCount()-1);

        // Backup controls for remote/touch; frequent actions live in the window toolbar or dock.
        LinearLayout actions=new LinearLayout(c);
        // Manual recovery for both hover surfaces, as equal primary targets.
        actions.addView(button(c,"Window Toolbar",R.drawable.ic_visual_sliders,false,host::openWindowToolbar),Ui.cell(c,0,2,-2));
        actions.addView(button(c,"Workspace Dock",R.drawable.ic_visual_panels,false,host::openWorkspaceDock),Ui.cell(c,1,2,-2));
        content.addView(actions,Ui.fillGap(c));
        content.addView(button(c,"App actions",0,false,this::showAppActions),Ui.fill());
    }

    private void showAppActions(){
        // The backup menu uses the same tested HostActivity actions as the window toolbar.
        Ui.dialog(host,host.appLabel(),null,new String[]{"Back","Restart app","Maximize / Restore","Window border","Close app","Cancel"},
            new Runnable[]{()->{hide();host.sendBack();},()->{hide();host.restartApp();},
                host::toggleMaximize,host::cycleSelectedBorder,host::closeSelected,null},4);
    }

    private void chooseRatio(){cancelPending();RatioChooser.show(host);}
    private static View button(Context c, String label, int icon, boolean danger, final Runnable r) {
        View b = Ui.button(c, label, icon, danger);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { r.run(); }
        });
        return b;
    }

    @Override protected void onShow() { refresh(); }

    static boolean isBuiltIn(int w, int h) { return Ratios.isBuiltIn(w, h); }

    static String ratioName(int w, int h) { return w == 0 ? "Match display ratio" : w + ":" + h; }

    void refresh() {
        name.setText(host.appLabel()+"  ▾");
        if(host.appIcon()!=null)appIcon.setImageDrawable(new BitmapDrawable(ctx.getResources(),
                AppIcons.circle(host.appIcon(),Ui.dp(ctx,68))));
        else appIcon.setImageDrawable(null);
        int p = host.percent();
        size.setValue(p);
        Ui.setLabel(scalingChoice,"Content scaling: "+(host.densityMode()==Density.CUSTOM?host.densityValue()+"%":Density.modeName(host.densityMode())));
        subtitle.setText(p + "% · " + ratioName(host.ratioW(), host.ratioH()) + " · " + host.positionName());
        Ui.setLabel(ratioChoice,"Aspect ratio: "+ratioName(host.ratioW(),host.ratioH())+"  ▾");
        ratioChoice.setContentDescription("Aspect ratio: "+ratioName(host.ratioW(),host.ratioH()));
    }
}
