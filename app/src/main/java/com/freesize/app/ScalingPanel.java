package com.freesize.app;

import android.widget.TextView;

/** Shares the same semantic slider as toolbar scaling, with additional density information. */
final class ScalingPanel extends Overlay {
    private final HostActivity host;
    private final QuickAdjust.ScaleSelector selector;
    private final TextView note;
    ScalingPanel(HostActivity host){
        super(host,440);this.host=host;
        subHeader("App Content Scaling","Changes text and icons, not window dimensions.",v->host.backToPanel());
        selector=new QuickAdjust.ScaleSelector(host);content.addView(selector,Ui.fill());
        note=Ui.note(host,"");content.addView(note,Ui.fillGap(host));
    }
    void cancelPending(){}
    @Override protected void onShow(){refresh();}
    void refresh(){selector.refresh();note.setText("Display density "+host.displayDpi()+" dpi · App density "+
        Density.dpi(host.displayDpi(),host.percent(),host.densityMode(),host.densityValue())+" dpi. Apps may respond differently to density changes.");}
}
