package com.freesize.app;

import android.content.pm.PackageManager;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import rikka.shizuku.Shizuku;

/** Global settings in compact glass cards: shortcuts, display, window sizes, diagnostics, Shizuku, about. */
public class SettingsActivity extends BaseActivity {
    private static final String[] FOCUS = {"Automatic", "Keep focus on FreeSize", "Let Android manage focus"};
    private static final String[] FOCUS_DESC = {
            "Use the compatibility focus setting on Android 14 and later.",
            "Try this if the physical Home button stops working while an app is open.",
            "Do not change Android’s usual focus handling."};

    private static int savedScroll;
    private boolean advancedOpen;
    private ShortcutSettings shortcuts;
    private final View[] focus = new View[3];
    private Ui.Toggle record, immersive;
    private TextView logInfo, shizuku;
    private ScrollView scrollRef;

    private void rebuild() {
        savedScroll = scrollRef.getScrollY();
        Ui.refreshPalette();
        recreate();
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Prefs.migrate(this);
        Shortcuts.load(this);
        getWindow().setNavigationBarColor(Ui.BG);

        final LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Ui.BG);
        page.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                Insets i = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                v.setPadding(i.left, i.top, i.right, i.bottom);
                return insets;
            }
        });
        int w = Math.min((int) (getResources().getDisplayMetrics().widthPixels * 0.94f), Ui.dp(this, 640));

        // Fixed header: stays visible while the cards scroll underneath.
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 8));
        View back = Ui.iconButton(this, R.drawable.ic_back);
        back.setContentDescription("Back");
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        header.addView(back);
        TextView t = Ui.text(this, Ui.T_TITLE, Ui.TEXT, true);
        t.setText("Global Settings");
        t.setPadding(Ui.dp(this, 12), 0, 0, 0);
        header.addView(t);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(w, -2);
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        page.addView(header, hlp);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(0, 0, 0, Ui.dp(this, 20));
        scroll.addView(col, new ScrollView.LayoutParams(w, -2, Gravity.CENTER_HORIZONTAL));
        scrollRef = scroll;
        scroll.post(new Runnable() { @Override public void run() { scrollRef.scrollTo(0, savedScroll); savedScroll = 0; } });
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        shortcuts = new ShortcutSettings(this, null);

        // ---- display ----
        LinearLayout disp = new LinearLayout(this);
        disp.setOrientation(LinearLayout.VERTICAL);
        immersive = new Ui.Toggle(this, "Immersive mode",
                "Hide Android's status and navigation bars. Swipe from an edge to show them briefly. Firmware may still show a strip.");
        immersive.setListener(new Ui.Toggle.OnChange() {
            @Override public void onChange(boolean on) {
                BaseActivity.setImmersive(SettingsActivity.this, on);
                applyBars();
            }
        });
        disp.addView(immersive, Ui.fillGap(this));
        col.addView(card("Display", disp).root, sectionGap());

        LinearLayout advancedFocus = new LinearLayout(this);
        advancedFocus.setOrientation(LinearLayout.VERTICAL);
        advancedFocus.addView(Ui.section(this, "Keyboard & Remote Focus"));
        LinearLayout fc = Ui.equalRow(this);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            focus[i] = Ui.option(this, FOCUS[i] + (i == Prefs.OWN_FOCUS_DEFAULT ? " (default)" : ""), FOCUS_DESC[i]);
            focus[i].setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Prefs.get(SettingsActivity.this).edit().putInt("ownFocusMode", idx).apply();
                    refresh();
                }
            });
            fc.addView(focus[i],Ui.cell(this,i,3,-2));
        }
        advancedFocus.addView(fc, Ui.fill());
        TextView fn = Ui.note(this, "Focus changes apply the next time you open an app.");
        fn.setPadding(Ui.dp(this, 4), Ui.dp(this, 6), 0, 0);
        advancedFocus.addView(fn, Ui.fill());

        // ---- appearance ----
        col.addView(card("Appearance", PersonalizationCards.appearance(this, new Runnable() {
            @Override public void run() { rebuild(); } })).root, sectionGap());

        // ---- default window settings ----
        col.addView(card("App Window Defaults", PersonalizationCards.defaults(this)).root, sectionGap());

        col.addView(card("Menu shortcuts (global)", shortcuts).root, sectionGap());

        // ---- window geometry and history ----
        LinearLayout ws = new LinearLayout(this);
        ws.setOrientation(LinearLayout.VERTICAL);
        View reset=Ui.settingAction(this,"Reset window sizes",Prefs.DEFAULT_PERCENT+"%",R.drawable.ic_restart,false);
        reset.setOnClickListener(v->confirmResetAll());
        ws.addView(reset,Ui.fill());
        String[] geometry={"Reset aspect ratios","Reset window positions","Reset all window geometry"};
        String[] values={"16:9","Centre","Size, ratio and position"};
        for(int i=0;i<geometry.length;i++){
            final int action=i;
            ws.addView(Ui.rule(this));
            View b=Ui.settingAction(this,geometry[i],values[i],R.drawable.ic_restart,false);
            b.setOnClickListener(v->Ui.dialog(this,geometry[action]+"?",
                "Only the selected window geometry of configured apps is reset. Input, scaling, shortcuts, presets and saved workspaces are retained.",
                new String[]{"Reset","Cancel"},new Runnable[]{()->{
                    int n=Prefs.resetGeometry(this,action==2,action!=1,action!=0);
                    Toast.makeText(this,n+" apps updated",Toast.LENGTH_SHORT).show();
                },null},0));
            ws.addView(b,Ui.fill());
        }
        TextView wn=Ui.note(this,"Resets apply to configured apps. Installed app data and other settings are kept.");
        wn.setPadding(0,Ui.dp(this,Ui.GAP),0,Ui.dp(this,Ui.GAP));
        ws.addView(wn,Ui.fill());
        col.addView(card("Window geometry",ws).root,sectionGap());

        LinearLayout recent=new LinearLayout(this);recent.setOrientation(LinearLayout.VERTICAL);
        View clr=Ui.settingAction(this,"Clear Recent Apps",null,R.drawable.ic_fs_cross,true);
        clr.setOnClickListener(v->Ui.dialog(this,"Clear recent apps?","Only the Recent list is emptied.",
                new String[]{"Clear","Cancel"},new Runnable[]{()->Prefs.get(this).edit().remove("g.recent").apply(),null},0));
        recent.addView(clr,Ui.fill());
        col.addView(card("App history",recent).root,sectionGap());

        // ---- guide and tips ----
        LinearLayout guide = new LinearLayout(this);
        guide.setOrientation(LinearLayout.VERTICAL);
        Ui.Toggle autoTips = new Ui.Toggle(this, "Show helpful tips", "Turn off to skip all future automatic tips; the guide is still available.");
        autoTips.set(Tips.enabled(this));
        autoTips.setListener(on -> Tips.setEnabled(this, on));
        guide.addView(autoTips, Ui.fillGap(this));
        View readGuide = Ui.button(this, "Open Guide & Tips", 0, false);
        readGuide.setOnClickListener(v -> Tips.guide(this, 0));
        guide.addView(readGuide, Ui.fill());
        col.addView(card("Guide & Tips", guide).root, sectionGap());

        // ---- diagnostics ----
        LinearLayout dg = new LinearLayout(this);
        dg.setOrientation(LinearLayout.VERTICAL);
        record = new Ui.Toggle(this, "Record input log", "Off by default. Latest 3000 lines. Never records typed text, passwords or app content.");
        record.setListener(new Ui.Toggle.OnChange() {
            @Override public void onChange(boolean on) {
                Diag.enabled = on;
                Diag.add("MAIN logging on");
                refresh();
            }
        });
        dg.addView(record, Ui.fillGap(this));
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        logInfo = Ui.note(this, "");
        logInfo.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 8), 0);
        row.addView(logInfo, new LinearLayout.LayoutParams(0, -2, 1f));
        View clear = Ui.button(this, "Clear", 0, false);
        clear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { Diag.clear(); refresh(); }
        });
        View save = Ui.button(this, "Export", 0, false);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { LogExport.save(SettingsActivity.this, false); }
        });
        View share = Ui.button(this, "Share", 0, false);
        share.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { LogExport.save(SettingsActivity.this, true); }
        });
        row.addView(clear, wrap());
        row.addView(save, wrap());
        row.addView(share, wrap());
        dg.addView(row, Ui.fill());
        TextView dn = Ui.note(this, "Capture focus state is in an app's panel: App Controls. Logs stay on this device unless you share them.");
        dn.setPadding(Ui.dp(this, 4), Ui.dp(this, 6), 0, 0);
        dg.addView(dn, Ui.fill());
        LinearLayout advanced = new LinearLayout(this);
        advanced.setOrientation(LinearLayout.VERTICAL);
        advancedOpen = state != null && state.getBoolean("advancedOpen");
        View advancedButton = Ui.button(this, advancedOpen ? "Hide Advanced Settings" : "Show Advanced Settings", R.drawable.ic_tune, false);
        advanced.addView(advancedButton, Ui.fillGap(this));
        LinearLayout advancedBody = new LinearLayout(this);
        advancedBody.setOrientation(LinearLayout.VERTICAL);
        advancedBody.addView(advancedFocus, Ui.fillGap(this));
        advancedBody.addView(card("Troubleshooting Logs", dg).root, sectionGap());
        advancedBody.setVisibility(advancedOpen ? View.VISIBLE : View.GONE);
        advanced.addView(advancedBody, Ui.fill());
        advancedButton.setOnClickListener(v -> {
            advancedOpen = !advancedOpen;
            advancedBody.setVisibility(advancedOpen ? View.VISIBLE : View.GONE);
            Ui.setLabel(advancedButton, advancedOpen ? "Hide Advanced Settings" : "Show Advanced Settings");
        });
        col.addView(card("Advanced Settings", advanced).root, sectionGap());

        // ---- shizuku + about ----
        LinearLayout sz = new LinearLayout(this);
        sz.setOrientation(LinearLayout.VERTICAL);
        shizuku = Ui.body(this, "");
        sz.addView(shizuku, Ui.fill());
        TextView about = Ui.body(this, "FreeSize " + versionName() + "  ·  " + getPackageName());
        about.setPadding(0, Ui.dp(this, 8), 0, 0);
        sz.addView(about, Ui.fill());
        TextView dev = Ui.note(this, Build.MANUFACTURER + " " + Build.MODEL + ", Android " + Build.VERSION.RELEASE
                + " (API " + Build.VERSION.SDK_INT + ")");
        dev.setPadding(0, Ui.dp(this, 2), 0, 0);
        sz.addView(dev, Ui.fill());
        col.addView(card("About FreeSize & Shizuku", sz).root, sectionGap());

        setContentView(page);
        refresh();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("advancedOpen", advancedOpen);
    }

    private String versionName() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; }
        catch (PackageManager.NameNotFoundException e) { return ""; }
    }

    private LinearLayout.LayoutParams sectionGap(){LinearLayout.LayoutParams p=Ui.fill();p.bottomMargin=Ui.dp(this,Ui.GAP_SECTION);return p;}

    private LinearLayout.LayoutParams wrap() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = Ui.dp(this, 6);
        return lp;
    }

    private static final class Card { LinearLayout root; }

    /** Glass card with a small caps title. Returns the card (root) so callers can add it to the page. */
    private Card card(String title, View inner) {
        Card k = new Card();
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(Ui.dp(this,Ui.PAD_PANEL),Ui.dp(this,Ui.PAD_CARD),Ui.dp(this,Ui.PAD_PANEL),Ui.dp(this,Ui.PAD_CARD));
        c.setBackground(Ui.glass(this, Ui.R_PANEL));
        TextView h = Ui.section(this, title);
        h.setPadding(0,0,0,Ui.dp(this,Ui.GAP));
        c.addView(h);
        c.addView(inner, new LinearLayout.LayoutParams(-1, -2));
        k.root = c;
        return k;
    }

    private Card card(String title, ShortcutSettings s) { return card(title, s.root); }

    private void confirmResetAll() {
        Ui.dialog(this, "Reset all window sizes?",
                "Every app's window size goes back to " + Prefs.DEFAULT_PERCENT + "%. Aspect ratios, scaling, input, position, global settings and app data are not changed.",
                new String[]{"Reset all sizes", "Cancel"},
                new Runnable[]{new Runnable() { @Override public void run() {
                    int n = Prefs.resetAllSizes(SettingsActivity.this);
                    Diag.add("PREF reset all window sizes to " + Prefs.DEFAULT_PERCENT + "% (" + n + " apps)");
                    Toast.makeText(SettingsActivity.this, n + " app size" + (n == 1 ? "" : "s") + " reset to "
                            + Prefs.DEFAULT_PERCENT + "%", Toast.LENGTH_SHORT).show();
                } }, null}, -1);
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override protected void onDestroy() {
        shortcuts.detach();
        ShortcutLearn.cancel();
        super.onDestroy();
    }

    private void refresh() {
        int mode = Prefs.get(this).getInt("ownFocusMode", Prefs.OWN_FOCUS_DEFAULT);
        for (int i = 0; i < 3; i++) focus[i].setSelected(i == mode);
        immersive.set(BaseActivity.immersive(this));
        record.set(Diag.enabled);
        logInfo.setText("Log lines: " + Diag.size());
        String s;
        try {
            if (!Shizuku.pingBinder()) s = "Shizuku: not running. Open Shizuku and start it.";
            else s = "Shizuku: running (version " + Shizuku.getVersion() + ", uid " + Shizuku.getUid() + "). Permission "
                    + (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED ? "granted." : "not granted.");
        } catch (Throwable t) {
            s = "Shizuku: status unavailable.";
        }
        shizuku.setText(s);
        shortcuts.refresh();
    }
}
