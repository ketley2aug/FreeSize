package com.freesize.app;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;

/** Per-app input settings. Behaviour of the profiles is unchanged since v1.2; this is only the interface. */
final class InputMenu extends Overlay {
    private static final String[] PROFILE = {"Standard Mouse", "Smart Mouse", "Touch Mode"};
    private static final String[] PROFILE_DESC = {
            "Native mouse and remote events.",
            "Drag to select. Hold for right-click; move after holding to scroll.",
            "Clicks tap and drags swipe. Best for phone-style apps."};
    private static final String[] DPAD = {"Standard D-pad", "D-pad Mouse Scrolling", "D-pad Touch Scrolling", "Vertical Scrolling Only"};
    private static final String[] DPAD_DESC = {
            "Arrows move focus and seek.",
            "Arrows scroll like a mouse wheel.",
            "Arrows swipe the screen.",
            "Up/down scroll; left/right stay native."};

    private final HostActivity host;
    private final View[] profile = new View[3], dpad = new View[4], method = new View[2];
    private final View methodBox, holdRow;
    private final Ui.Toggle wheel, log;
    private final Ui.SliderRow sens, hold;
    private final android.widget.TextView scope;

    InputMenu(final HostActivity host) {
        super(host, 560);
        this.host = host;
        Context c = host;
        scope = subHeader("App Controls", "", new View.OnClickListener() {
            @Override public void onClick(View v) { host.backToPanel(); }
        });

        content.addView(Ui.section(c, "Mouse Mode"));
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            profile[i] = Ui.choiceCard(c,PROFILE[i],(i==InputConfig.TOUCH?"Default · ":"")+PROFILE_DESC[i],false);
            profile[i].setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { host.config().profile = idx; changed(); }
            });
            content.addView(profile[i], Ui.fillGap(c));
        }

        content.addView(Ui.section(c, "D-pad"));
        for (int r = 0; r < 2; r++) {
            LinearLayout line = Ui.equalRow(c);
            for (int k = 0; k < 2; k++) {
                final int idx = r * 2 + k;
                dpad[idx] = Ui.choiceCard(c,DPAD[idx],(idx==InputConfig.DPAD_MOUSE?"Default · ":"")+DPAD_DESC[idx],true);
                dpad[idx].setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { host.config().dpad = idx; changed(); }
                });
                line.addView(dpad[idx],Ui.cell(c,k,2,-2));
            }
            LinearLayout.LayoutParams lp = Ui.fill();
            lp.bottomMargin = Ui.dp(c, Ui.GAP);
            content.addView(line, lp);
        }
        LinearLayout mb = new LinearLayout(c);
        mb.setOrientation(LinearLayout.VERTICAL);
        mb.addView(Ui.section(c, "Vertical scrolling method"));
        LinearLayout mrow = Ui.equalRow(c);
        method[0] = Ui.choiceCard(c,"Mouse wheel","Scroll with wheel events.",true);
        method[1] = Ui.choiceCard(c,"Touch swipe","Scroll with touchscreen swipes.",true);
        for (int i = 0; i < 2; i++) {
            final boolean touch = i == 1;
            method[i].setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { host.config().verticalTouch = touch; changed(); }
            });
            mrow.addView(method[i],Ui.cell(c,i,2,-2));
        }
        mb.addView(mrow, Ui.fillGap(c));
        methodBox = mb;
        content.addView(mb, Ui.fill());

        LinearLayout scrolling=new LinearLayout(c);scrolling.setOrientation(LinearLayout.VERTICAL);scrolling.setVisibility(View.GONE);
        View scrollingButton=Ui.button(c,"Scrolling settings  ▾",0,false);
        scrollingButton.setOnClickListener(v->{boolean open=scrolling.getVisibility()!=View.VISIBLE;scrolling.setVisibility(open?View.VISIBLE:View.GONE);Ui.setLabel(scrollingButton,open?"Scrolling settings  ▴":"Scrolling settings  ▾");});
        content.addView(scrollingButton,Ui.fillGap(c));content.addView(scrolling,Ui.fill());
        sens = new Ui.SliderRow(c, "Scroll sensitivity", 25, 300).unit("%");
        sens.listen(new Ui.Slider.Listener() {
            @Override public void onChange(int v, boolean user) { host.config().sensPct = v; host.inputChanged(); }
            @Override public void onStop(int v) { }
        });
        scrolling.addView(sens, Ui.fill());
        hold = new Ui.SliderRow(c, "Mouse hold duration", 250, 1000).unit(" ms");
        hold.listen(new Ui.Slider.Listener() {
            @Override public void onChange(int v, boolean user) { host.config().holdMs = v; host.inputChanged(); }
            @Override public void onStop(int v) { }
        });
        holdRow = hold;
        scrolling.addView(hold, Ui.fill());
        wheel = new Ui.Toggle(c, "Convert mouse wheel to touch swipes", "Touch Mode only.");
        wheel.setListener(new Ui.Toggle.OnChange() {
            @Override public void onChange(boolean on) { host.config().wheelToTouch = on; changed(); }
        });
        LinearLayout.LayoutParams wl=Ui.fillGap(c);
        content.addView(wheel, wl);

        LinearLayout troubleshooting=new LinearLayout(c);troubleshooting.setOrientation(LinearLayout.VERTICAL);troubleshooting.setVisibility(View.GONE);
        View troubleshootingButton=Ui.button(c,"Troubleshooting & reset  ▾",0,false);
        troubleshootingButton.setOnClickListener(v->{boolean open=troubleshooting.getVisibility()!=View.VISIBLE;troubleshooting.setVisibility(open?View.VISIBLE:View.GONE);Ui.setLabel(troubleshootingButton,open?"Troubleshooting & reset  ▴":"Troubleshooting & reset  ▾");});
        content.addView(troubleshootingButton,Ui.fillGap(c));content.addView(troubleshooting,Ui.fill());
        log = new Ui.Toggle(c, "Record input log", "Off by default. No typed text is recorded.");
        log.setListener(new Ui.Toggle.OnChange() {
            @Override public void onChange(boolean on) {
                if (on != host.logging()) host.toggleLog();
            }
        });
        troubleshooting.addView(log, Ui.fillGap(c));
        LinearLayout acts = new LinearLayout(c);
        View capture = Ui.button(c, "Capture focus state", 0, false);
        capture.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { hide(); host.captureFocusDelayed(); }
        });
        View reset = Ui.button(c, "Reset controls", R.drawable.ic_restart, false);
        reset.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { host.resetInput(); changed(); }
        });
        acts.addView(capture,Ui.cell(c,0,2,-2));
        acts.addView(reset,Ui.cell(c,1,2,-2));
        troubleshooting.addView(acts, Ui.fill());
    }

    @Override protected void onShow() { refresh(); }

    private void changed() {
        host.inputChanged();
        refresh();
    }

    private void refresh() {
        InputConfig c = host.config();
        scope.setText("Applies to this app only: " + host.appLabel());
        for (int i = 0; i < 3; i++) profile[i].setSelected(i == c.profile);
        for (int i = 0; i < 4; i++) dpad[i].setSelected(i == c.dpad);
        method[0].setSelected(!c.verticalTouch);
        method[1].setSelected(c.verticalTouch);
        methodBox.setVisibility(c.dpad == InputConfig.DPAD_VERTICAL ? View.VISIBLE : View.GONE);
        holdRow.setVisibility(c.profile == InputConfig.NATIVE ? View.GONE : View.VISIBLE);
        wheel.setVisibility(c.profile == InputConfig.TOUCH ? View.VISIBLE : View.GONE);
        wheel.set(c.wheelToTouch);
        sens.setValue(c.sensPct);
        hold.setValue(c.holdMs);
        log.set(host.logging());
    }
}
