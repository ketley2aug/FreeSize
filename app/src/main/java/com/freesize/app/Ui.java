package com.freesize.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * FreeSize design system. EVERY screen takes its sizes, colours and components from here so that
 * controls of the same kind look identical everywhere. Dark smoked glass, restrained outlines, rounded controls, pill switches and thin sliders. Plain Android views; no blur, no shaders.
 */
final class Ui {
    // ---- palette ----
    static final int BG = 0xFF000000;
    static final int TEXT = 0xFFF2F4F7;
    static final int TEXT2 = 0xFFAEB5C2;
    static int ACCENT = 0xFF8DB8F2;            // muted blue by default; user-selectable (Appearance)
    static final int DANGER = 0xFFFF8F86;      // subtle red
    static final int GLASS_TOP_RGB = 0x242930, GLASS_BOTTOM_RGB = 0x1B1F26;
    static int GLASS_TOP = 0xF7242930;         // alpha follows Appearance.opacity (default 97%)
    static int GLASS_BOTTOM = 0xF71B1F26;

    /** Re-reads accent and panel opacity from Appearance. Views built afterwards use the new values. */
    static void refreshPalette() {
        ACCENT = Appearance.accent();
        GLASS_TOP = Appearance.withOpacity(GLASS_TOP_RGB, Appearance.opacity);
        GLASS_BOTTOM = Appearance.withOpacity(GLASS_BOTTOM_RGB, Appearance.opacity);
    }

    static int lighten(int c, float f) {
        int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        r += Math.round((255 - r) * f); g += Math.round((255 - g) * f); b += Math.round((255 - b) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
    static final int BORDER = 0x24FFFFFF;      // translucent white hairline
    static final int FILL = 0x12FFFFFF;        // idle control fill
    static final int FILL_HOVER = 0x2BFFFFFF;
    static final int FILL_PRESS = 0x45FFFFFF;
    static final int TRACK = 0x33FFFFFF;

    // ---- type scale (sp) ----
    static final float T_TITLE=DesignTokens.TITLE_SP, T_HEAD=DesignTokens.PANEL_TITLE_SP, T_BODY=DesignTokens.BODY_SP, T_SMALL=DesignTokens.SECONDARY_SP, T_LABEL=DesignTokens.SECTION_SP;

    // ---- sizes (dp) ----
    static final float R_PANEL=DesignTokens.PANEL_RADIUS,R_CARD=DesignTokens.CARD_RADIUS,R_CONTROL=DesignTokens.CONTROL_RADIUS,R_TILE=DesignTokens.TILE_RADIUS;
    static final float H_BUTTON=DesignTokens.BUTTON_HEIGHT,H_ROW=DesignTokens.ROW_HEIGHT,H_TILE=DesignTokens.RATIO_TILE_HEIGHT;
    static final float ICON=DesignTokens.ICON,ICON_APP=DesignTokens.APP_ICON;
    static final float PAD_PANEL=DesignTokens.PANEL_PAD,PAD_CARD=DesignTokens.CARD_PAD,GAP=DesignTokens.GAP,GAP_SECTION=DesignTokens.SECTION_GAP;
    static final float SLIDER_TRACK=DesignTokens.SLIDER_TRACK,SLIDER_THUMB=DesignTokens.SLIDER_THUMB,SLIDER_TARGET=DesignTokens.SLIDER_TARGET;
    static final float SWITCH_W = 36, SWITCH_H = 20;
    static final int ANIM_IN = 170, ANIM_OUT = 120;

    static int dp(Context c, float v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    static GradientDrawable shape(Context c, float rDp, int fill, int stroke, float strokeDp) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(c, rDp));
        g.setColor(fill);
        if (strokeDp > 0) g.setStroke(Math.max(1, dp(c, strokeDp)), stroke);
        return g;
    }

    /** Simulated frosted glass: vertical translucent gradient + hairline border. Static; nothing is captured or blurred. */
    static Drawable glass(Context c, float rDp) { return glass(c, rDp, Appearance.opacity); }

    /** Same glass at an explicit opacity (used by the live Appearance preview). */
    static Drawable glass(Context c, float rDp, int opacityPct) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Appearance.withOpacity(GLASS_TOP_RGB, opacityPct), Appearance.withOpacity(GLASS_BOTTOM_RGB, opacityPct)});
        g.setCornerRadius(dp(c, rDp));
        g.setStroke(Math.max(1, dp(c, 1)), BORDER);
        return g;
    }

    /** Inner section card used inside panels and settings pages. */
    static Drawable card(Context c) { return shape(c, R_CARD, 0x09FFFFFF, 0, 0); }

    /**
     * Interactive surface: idle / hover / pressed / D-pad focus / selected, all sharing one look.
     * Selected = muted blue tint + blue hairline; focus = white ring; hover = brighter fill.
     */
    static StateListDrawable control(Context c, float rDp, boolean danger, int idleFill) {
        int acc = danger ? DANGER : ACCENT;
        int accFill = (acc & 0x00FFFFFF) | 0x38000000;
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, shape(c, rDp, FILL_PRESS, 0, 0));
        s.addState(new int[]{android.R.attr.state_selected, android.R.attr.state_focused}, shape(c, rDp, accFill, 0xFFFFFFFF, 2));
        s.addState(new int[]{android.R.attr.state_focused}, shape(c, rDp, FILL_HOVER, 0xFFFFFFFF, 2));
        s.addState(new int[]{android.R.attr.state_selected, android.R.attr.state_hovered}, shape(c, rDp, accFill | 0x10000000, acc, 1.5f));
        s.addState(new int[]{android.R.attr.state_hovered}, shape(c, rDp, danger ? accFill : FILL_HOVER, danger ? acc : 0x55FFFFFF, 1));
        s.addState(new int[]{android.R.attr.state_selected}, shape(c, rDp, accFill, acc, 1.5f));
        s.addState(new int[]{}, shape(c, rDp, idleFill, 0, 0));
        s.setEnterFadeDuration(60);
        s.setExitFadeDuration(120);
        return s;
    }

    // ---- text ----
    static TextView text(Context c, float sp, int color, boolean medium) {
        TextView t = new TextView(c);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(Typeface.create(medium?"sans-serif-medium":"sans-serif", Typeface.NORMAL));
        t.setIncludeFontPadding(false);
        return t;
    }

    static TextView title(Context c, String s) {
        TextView t = text(c, T_HEAD, TEXT, true);
        t.setText(s);
        return t;
    }

    static TextView body(Context c, String s) {
        TextView t = text(c, T_BODY, TEXT, false);
        t.setText(s);
        t.setLineSpacing(0, 1.08f);
        return t;
    }

    static TextView note(Context c, String s) {
        TextView t = text(c, T_SMALL, TEXT2, false);
        t.setText(s);
        t.setLineSpacing(0, 1.08f);
        return t;
    }

    /** Small caps section label. */
    static TextView section(Context c, String s) {
        TextView t = text(c, T_LABEL, TEXT2, true);
        t.setText(s);
        t.setLetterSpacing(0.025f);
        t.setPadding(0, dp(c, GAP_SECTION), 0, dp(c, GAP));
        return t;
    }

    static ImageView icon(Context c, int res, int tint, float sizeDp) {
        ImageView v = new ImageView(c);
        v.setImageResource(res);
        v.setImageTintList(ColorStateList.valueOf(tint));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return v;
    }

    // ---- buttons ----
    /** Fixed-height controls reserve two lines; increase the entire role together for accessibility font scaling. */
    static int roleHeight(Context c,float base,float sp) {
        float textPx=android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,sp,c.getResources().getDisplayMetrics());
        return Math.max(dp(c,base),Math.round(textPx*2.35f)+dp(c,8));
    }
    private static LinearLayout fixedControl(Context c,float base,float sp) {
        return new LinearLayout(c){
            @Override protected void onMeasure(int w,int h){
                int wanted=roleHeight(c,base,sp);
                int height=resolveSize(wanted,h);
                super.onMeasure(w,MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));
            }
        };
    }
    static void wrapLabel(TextView t,int lines) {
        t.setMaxLines(lines);t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.setGravity(Gravity.CENTER);
    }
    /** Rounded action button: optional icon + label. */
    static View button(Context c, String label, int iconRes, boolean danger) {
        LinearLayout b = fixedControl(c,H_BUTTON,T_BODY);
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setGravity(Gravity.CENTER);
        b.setMinimumHeight(dp(c, H_BUTTON));
        b.setPadding(dp(c, 10), dp(c, 4), dp(c, 10), dp(c, 4));
        b.setBackground(control(c, R_CONTROL, danger, FILL));
        b.setFocusable(true);
        b.setClickable(true);
        int color = danger ? DANGER : TEXT;
        if (iconRes != 0) {
            ImageView i = icon(c, iconRes, color, ICON);
            ((LinearLayout.LayoutParams) i.getLayoutParams()).rightMargin = dp(c, 6);
            b.addView(i);
        }
        TextView t = text(c, T_BODY, color, true);
        t.setText(label);
        wrapLabel(t,2);
        b.addView(t,new LinearLayout.LayoutParams(-2,-2));
        b.setTag(t);
        return b;
    }

    /** Round icon-only button (close, back). */
    static View iconButton(Context c, int iconRes) {
        return iconButton(c, iconRes, false);
    }

    static void changeIcon(View button, int res) {
        ((ImageView)((LinearLayout)button).getChildAt(0)).setImageResource(res);
    }

    static View iconButton(Context c, int iconRes, boolean danger) {
        LinearLayout b = new LinearLayout(c);
        b.setGravity(Gravity.CENTER);
        b.setBackground(control(c, R_CONTROL, danger, FILL));
        b.setFocusable(true);
        b.setClickable(true);
        b.addView(icon(c, iconRes, danger?DANGER:TEXT, ICON));
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(c, H_BUTTON), dp(c, H_BUTTON)));
        return b;
    }

    static void setLabel(View button, String s) { ((TextView) button.getTag()).setText(s); }

    /** Selectable row: title + short description; setSelected shows the choice. */
    static LinearLayout option(Context c, String title, String desc) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 8));
        row.setMinimumHeight(dp(c, H_ROW));
        row.setBackground(control(c, R_CONTROL, false, FILL));
        row.setFocusable(true);
        row.setClickable(true);
        TextView t = text(c, T_BODY, TEXT, true);
        t.setText(title);
        row.addView(t);
        if (desc != null) {
            TextView d = note(c, desc);
            d.setPadding(0, dp(c, 2), 0, 0);
            row.addView(d);
        }
        return row;
    }

    /** Compact choice card with stable group height and reserved title/description areas. */
    static LinearLayout choiceCard(Context c,String title,String description,boolean grid){
        float spPx=android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,T_BODY,c.getResources().getDisplayMetrics());
        int h=Math.max(dp(c,grid?76:64),Math.round(spPx*(grid?4.2f:3.2f))+dp(c,12));
        LinearLayout row=new LinearLayout(c){
            @Override protected void onMeasure(int w,int hs){
                super.onMeasure(w,MeasureSpec.makeMeasureSpec(resolveSize(h,hs),MeasureSpec.EXACTLY));
            }
        };
        row.setOrientation(LinearLayout.VERTICAL);row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(c,12),dp(c,6),dp(c,12),dp(c,6));
        row.setBackground(control(c,R_CONTROL,false,FILL));row.setFocusable(true);row.setClickable(true);
        TextView label=text(c,T_BODY,TEXT,true);label.setText(title);label.setMaxLines(grid?2:1);
        label.setEllipsize(android.text.TextUtils.TruncateAt.END);row.addView(label);
        TextView desc=note(c,description);desc.setMaxLines(2);desc.setEllipsize(android.text.TextUtils.TruncateAt.END);
        desc.setPadding(0,dp(c,2),0,0);row.addView(desc);
        row.setContentDescription(title+". "+description);return row;
    }

    static void gap(LinearLayout parent, float dpValue) {
        View v = new View(parent.getContext());
        parent.addView(v, new LinearLayout.LayoutParams(1, dp(parent.getContext(), dpValue)));
    }

    static LinearLayout.LayoutParams fill() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** Full-width row item with a bottom gap. */
    static LinearLayout.LayoutParams fillGap(Context c) {
        LinearLayout.LayoutParams lp = fill();
        lp.bottomMargin = dp(c, GAP);
        return lp;
    }

    static LinearLayout.LayoutParams weight(Context c, float w, float marginDp) {
        // Old callers pass 2 or 3; use one shared gutter. Zero weight is a wrap-content action.
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w==0?-2:0, ViewGroup.LayoutParams.WRAP_CONTENT, w);
        lp.setMargins(dp(c,GAP/2),0,dp(c,GAP/2),0);
        return lp;
    }

    /** Exact shared column widths, including empty placeholders; no side inset on the first/last cell. */
    static LinearLayout.LayoutParams cell(Context c,int column,int columns,int height) {
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,height,1f);
        lp.leftMargin=column==0?0:dp(c,GAP);
        return lp;
    }
    /** Within a row all descriptive option cards measure to the tallest natural sibling. */
    static LinearLayout equalRow(Context c) {
        return new LinearLayout(c){
            @Override protected void onMeasure(int w,int h){
                super.onMeasure(w,h);
                int max=0;
                for(int i=0;i<getChildCount();i++){View child=getChildAt(i);if(child.getVisibility()!=GONE)max=Math.max(max,child.getMeasuredHeight());}
                for(int i=0;i<getChildCount();i++){View child=getChildAt(i);if(child.getVisibility()!=GONE)child.measure(MeasureSpec.makeMeasureSpec(child.getMeasuredWidth(),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(max,MeasureSpec.EXACTLY));}
            }
        };
    }
    /** Settings list action: left-aligned label, optional value and one shared trailing action icon. */
    static View settingAction(Context c,String title,String value,int iconRes,boolean danger){
        LinearLayout row=fixedControl(c,56,T_BODY);
        row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(c,12),dp(c,6),dp(c,12),dp(c,6));
        row.setMinimumHeight(dp(c,56));row.setFocusable(true);row.setClickable(true);
        row.setBackground(control(c,R_CONTROL,danger,0));
        LinearLayout labels=new LinearLayout(c);labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(textLabel(c,title,danger?DANGER:TEXT));
        if(value!=null&&!value.isEmpty())labels.addView(note(c,value));
        row.addView(labels,new LinearLayout.LayoutParams(0,-2,1f));
        if(iconRes!=0){ImageView i=icon(c,iconRes,danger?DANGER:TEXT2,ICON);((LinearLayout.LayoutParams)i.getLayoutParams()).leftMargin=dp(c,GAP);row.addView(i);}
        row.setContentDescription(title+(value==null||value.isEmpty()?"":", "+value));
        return row;
    }
    private static TextView textLabel(Context c,String s,int color){TextView t=text(c,T_BODY,color,true);t.setText(s);return t;}
    static View rule(Context c){View v=new View(c);v.setBackgroundColor(BORDER);v.setLayoutParams(new LinearLayout.LayoutParams(-1,Math.max(1,dp(c,1))));return v;}


    // ---- pill switch ----
    static final class Switch extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        boolean on;

        Switch(Context c) { super(c); }

        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(dp(getContext(), SWITCH_W), dp(getContext(), SWITCH_H));
        }

        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), pad = h * 0.12f, k = h - 2 * pad;
            paint.setColor(on ? ACCENT : TRACK);
            r.set(0, 0, w, h);
            canvas.drawRoundRect(r, h / 2, h / 2, paint);
            paint.setColor(on ? 0xFFFFFFFF : 0xFFC4CAD4);
            float left = on ? w - pad - k : pad;
            r.set(left, pad, left + k, pad + k);
            canvas.drawOval(r, paint);
        }
    }

    /** Compact toggle row: title + short description on the left, pill switch on the right. */
    static final class Toggle extends LinearLayout {
        interface OnChange { void onChange(boolean on); }
        private final Switch sw;
        private boolean on;
        private OnChange listener;

        Toggle(Context c, String title, String desc) {
            super(c);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(dp(c, 12), dp(c, 7), dp(c, 12), dp(c, 7));
            setMinimumHeight(dp(c, H_ROW));
            setBackground(control(c, R_CONTROL, false, FILL));
            setFocusable(true);
            setClickable(true);
            LinearLayout col = new LinearLayout(c);
            col.setOrientation(VERTICAL);
            TextView t = text(c, T_BODY, TEXT, true);
            t.setText(title);
            col.addView(t);
            if (desc != null) {
                TextView d = note(c, desc);
                d.setPadding(0, dp(c, 2), 0, 0);
                col.addView(d);
            }
            addView(col, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            sw = new Switch(c);
            LayoutParams slp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.leftMargin = dp(c, 10);
            addView(sw, slp);
            setOnClickListener(new OnClickListener() {
                @Override public void onClick(View v) {
                    set(!on);
                    if (listener != null) listener.onChange(on);
                }
            });
            set(false);
        }

        void setListener(OnChange l) { listener = l; }

        void set(boolean value) {
            on = value;
            sw.on = value;
            sw.invalidate();
        }

        boolean isOn() { return on; }
    }

    // ---- thin slider ----
    /**
     * Thin rounded track (3.5 dp), small circular thumb (14 dp) and a 44 dp tall touch target so the visually
     * slim control stays easy to hit with the air mouse. Left/Right keys step it; releasing reports onStop.
     */
    static final class Slider extends View {
        interface Listener {
            void onChange(int value, boolean fromUser);
            void onStop(int value);
        }

        private final int min, max;
        private int value, step;
        private boolean scaleStops;
        private Listener listener;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final float density;

        Slider(Context c, int min, int max) {
            super(c);
            this.min = min;
            this.max = max;
            this.step = Math.max(1, (max - min) / 50);
            this.value = min;
            density = c.getResources().getDisplayMetrics().density;
            setFocusable(true);
            setClickable(true); // required so hover reaches the view
            setMinimumHeight(dp(c, SLIDER_TARGET));
        }

        void setListener(Listener l) { listener = l; }
        void useScaleStops(){scaleStops=true;invalidate();}
        void setStep(int s) { step = Math.max(1, s); }
        int getValue() { return value; }

        void setValue(int v) {
            v = Math.max(min, Math.min(max, v));
            if (v != value) {
                value = v;
                invalidate();
            }
        }

        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(resolveSize(dp(getContext(), 120), w),
                    resolveSize(Math.max(dp(getContext(), SLIDER_TARGET), getSuggestedMinimumHeight()), h));
        }

        private float inset() { return SLIDER_THUMB * density / 2f + 3 * density; }

        @Override protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            float in = inset(), cy = getHeight() / 2f, tw = getWidth() - 2 * in;
            float track = SLIDER_TRACK * density, frac = max == min ? 0 : (value - min) / (float) (max - min);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(TRACK);
            r.set(in, cy - track / 2, in + tw, cy + track / 2);
            canvas.drawRoundRect(r, track / 2, track / 2, paint);
            paint.setColor(isPressed() || isHovered() ? lighten(ACCENT, 0.3f) : ACCENT);
            r.set(in, cy - track / 2, in + tw * frac, cy + track / 2);
            canvas.drawRoundRect(r, track / 2, track / 2, paint);
            if(scaleStops){
                // The Auto stop is separated from the numerical range, with an Original detent.
                float first=in+tw*ScaleStops.FIRST/max,original=in+tw*ScaleStops.ORIGINAL/max;
                paint.setColor(0xFF242932);canvas.drawRect(in+3*density,cy-track,first-3*density,cy+track,paint);
                paint.setColor(ACCENT);canvas.drawCircle(in,cy,2.5f*density,paint);
                canvas.drawCircle(original,cy,3*density,paint);
            }
            float tr = SLIDER_THUMB * density / 2f * (isPressed() ? 1.15f : 1f), cx = in + tw * frac;
            if (isFocused()) {
                paint.setColor(0x55FFFFFF);
                canvas.drawCircle(cx, cy, tr + 4 * density, paint);
            } else if (isHovered()) {
                paint.setColor(0x33FFFFFF);
                canvas.drawCircle(cx, cy, tr + 3 * density, paint);
            }
            paint.setColor(0xFFFFFFFF);
            canvas.drawCircle(cx, cy, tr, paint);
        }

        private void fromX(float x) {
            float in = inset(), tw = Math.max(1, getWidth() - 2 * in);
            float f = Math.max(0f, Math.min(1f, (x - in) / tw));
            int v = min + Math.round(f * (max - min));
            if(scaleStops)v=ScaleStops.pointer(v);
            if (v != value) {
                value = v;
                invalidate();
                if (listener != null) listener.onChange(value, true);
            }
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (!isEnabled()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    setPressed(true);
                    fromX(e.getX());
                    return true;
                case MotionEvent.ACTION_MOVE:
                    fromX(e.getX());
                    return true;
                case MotionEvent.ACTION_UP:
                    fromX(e.getX());
                    setPressed(false);
                    if (listener != null) listener.onStop(value);
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    setPressed(false);
                    if (listener != null) listener.onStop(value);
                    return true;
                default:
                    return true;
            }
        }

        @Override public boolean onKeyDown(int code, KeyEvent e) {
            if (code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT) {
                int nv = Math.max(min, Math.min(max, value + (code == KeyEvent.KEYCODE_DPAD_RIGHT ? step : -step)));
                if(scaleStops)nv=ScaleStops.key(value,code==KeyEvent.KEYCODE_DPAD_RIGHT?1:-1);
                if (nv != value) {
                    value = nv;
                    invalidate();
                    if (listener != null) listener.onChange(value, true);
                }
                return true;
            }
            return super.onKeyDown(code, e);
        }

        @Override public boolean onKeyUp(int code, KeyEvent e) {
            if (code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT) {
                if (listener != null) listener.onStop(value);
                return true;
            }
            return super.onKeyUp(code, e);
        }
    }

    /** Label on the left, current value on the right, thin slider underneath. */
    static final class SliderRow extends LinearLayout {
        final Slider slider;
        private final TextView label, valueView;
        private String unit = "";

        SliderRow(Context c, String name, int min, int max) {
            super(c);
            setOrientation(VERTICAL);
            LinearLayout top = new LinearLayout(c);
            top.setGravity(Gravity.CENTER_VERTICAL);
            label = text(c, T_BODY, TEXT, false);
            label.setText(name);
            top.addView(label, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            valueView = text(c, T_BODY, ACCENT, true);
            top.addView(valueView);
            top.setPadding(dp(c, 4), 0, dp(c, 4), 0);
            addView(top, fill());
            slider = new Slider(c, min, max);
            addView(slider, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, SLIDER_TARGET)));
        }

        SliderRow unit(String u) { unit = u; return this; }

        void setValue(int v) {
            slider.setValue(v);
            showValue(v);
        }

        void showValue(int v) { valueView.setText(v + unit); }

        SliderRow listen(final Slider.Listener l) {
            slider.setListener(new Slider.Listener() {
                @Override public void onChange(int v, boolean user) { showValue(v); l.onChange(v, user); }
                @Override public void onStop(int v) { l.onStop(v); }
            });
            return this;
        }
    }

    /** Host dialogs and overlays share the same inset-free anchor. */
    static void showDialog(Activity a, Dialog d) {
        if (a instanceof HostActivity) ((HostActivity)a).anchorDialog(d.getWindow());
        d.show();
    }

    /** Modal dialog in the same glass style, compact stacked capsule buttons. Actions may be null. */
    static void dialog(Activity a, String title, String message, final String[] labels,
                       final Runnable[] actions, int dangerIndex) {
        final Dialog d = new Dialog(a, R.style.FreeSizeDialog);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(a, PAD_PANEL + 4), dp(a, PAD_PANEL + 2), dp(a, PAD_PANEL + 4), dp(a, PAD_PANEL));
        box.setBackground(glass(a, R_PANEL));
        TextView t = title(a, title);
        t.setTextSize(T_HEAD + 2);
        box.addView(t);
        if (message != null) {
            TextView m = note(a, message);
            m.setTextSize(T_BODY);
            m.setPadding(0, dp(a, 6), 0, dp(a, 10));
            box.addView(m);
        }
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            View b = button(a, labels[i], 0, i == dangerIndex);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    d.dismiss();
                    if (actions != null && actions[idx] != null) actions[idx].run();
                }
            });
            LinearLayout.LayoutParams lp = fill();
            lp.topMargin = dp(a, GAP);
            box.addView(b, lp);
        }
        d.setContentView(box);
        int w = Math.min(a.getResources().getDisplayMetrics().widthPixels - dp(a, 32), dp(a, 400));
        d.getWindow().setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT);
        showDialog(a, d);
        if (box.getChildCount() > 0) box.getChildAt(box.getChildCount() - 1).requestFocus();
    }

    /** Compact selectable capsule ("chip") for option rows. Use setSelected to show the choice. */
    static View chip(Context c, String label) {
        LinearLayout b = fixedControl(c,DesignTokens.CHIP_HEIGHT,T_SMALL);
        b.setGravity(Gravity.CENTER);
        b.setMinimumHeight(dp(c, DesignTokens.CHIP_HEIGHT));
        b.setPadding(dp(c, 10), dp(c, 3), dp(c, 10), dp(c, 3));
        b.setBackground(control(c, R_CONTROL, false, FILL));
        b.setFocusable(true);
        b.setClickable(true);
        TextView t = text(c, T_SMALL, TEXT, true);
        t.setText(label);
        wrapLabel(t,2);
        b.addView(t);
        b.setTag(t);
        return b;
    }

    /** Small round colour swatch; selected ring shows the choice. */
    static View swatch(Context c, final int color) {
        View v = new View(c) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void drawableStateChanged() { super.drawableStateChanged(); invalidate(); }
            @Override protected void onDraw(Canvas cv) {
                float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy);
                float d = getResources().getDisplayMetrics().density;
                if (isSelected() || isFocused() || isHovered()) {
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(2 * d);
                    p.setColor(isSelected() ? 0xFFFFFFFF : 0x88FFFFFF);
                    cv.drawCircle(cx, cy, r - d, p);
                }
                p.setStyle(Paint.Style.FILL);
                p.setColor(color);
                cv.drawCircle(cx, cy, r - 5 * d, p);
            }
        };
        v.setFocusable(true);
        v.setClickable(true);
        return v;
    }

    /** Thin text field in the shared style (numbers or short names). */
    static android.widget.EditText field(Context c, String hint, boolean numeric, int maxChars) {
        android.widget.EditText e = new android.widget.EditText(c);
        e.setHint(hint);
        e.setHintTextColor(TEXT2);
        e.setTextColor(TEXT);
        e.setTextSize(T_BODY);
        e.setSingleLine();
        e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(maxChars)});
        if (numeric) e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        e.setGravity(Gravity.CENTER_VERTICAL);
        e.setPadding(dp(c, 12), 0, dp(c, 12), 0);
        e.setBackground(control(c, R_CONTROL, false, FILL));
        return e;
    }

    /** Dialog with one text field and OK / Cancel. onOk receives the trimmed text. */
    static void prompt(Activity a, String title, String initial, String hint, final TextCallback onOk) {
        final Dialog d = new Dialog(a, R.style.FreeSizeDialog);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(a, PAD_PANEL + 4), dp(a, PAD_PANEL + 2), dp(a, PAD_PANEL + 4), dp(a, PAD_PANEL));
        box.setBackground(glass(a, R_PANEL));
        TextView t = title(a, title);
        t.setTextSize(T_HEAD + 2);
        box.addView(t);
        final android.widget.EditText input = field(a, hint, false, Presets.NAME_MAX);
        input.setText(initial);
        input.setSelection(input.getText().length());
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(-1, dp(a, H_BUTTON + 4));
        ilp.topMargin = dp(a, 10);
        box.addView(input, ilp);
        LinearLayout row = new LinearLayout(a);
        View ok = button(a, "OK", 0, false), cancel = button(a, "Cancel", 0, false);
        ok.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { d.dismiss(); onOk.text(input.getText().toString().trim()); }
        });
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { d.dismiss(); }
        });
        row.addView(cancel, weight(a, 1f, 3));
        row.addView(ok, weight(a, 1f, 3));
        LinearLayout.LayoutParams rlp = fill();
        rlp.topMargin = dp(a, 12);
        box.addView(row, rlp);
        d.setContentView(box);
        int w = Math.min(a.getResources().getDisplayMetrics().widthPixels - dp(a, 32), dp(a, 400));
        d.getWindow().setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT);
        d.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        showDialog(a, d);
        input.requestFocus();
    }

    interface TextCallback { void text(String s); }
}
