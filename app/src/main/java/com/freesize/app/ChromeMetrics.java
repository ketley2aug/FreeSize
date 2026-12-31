package com.freesize.app;

/** Pixel-exact chrome sizing: round individual dimensions, then sum as LinearLayout does. */
final class ChromeMetrics {
    static final int WINDOW_ITEM=DesignTokens.TOOLBAR_ITEM, WINDOW_PAD=DesignTokens.TOOLBAR_PAD, WINDOW_GAP=DesignTokens.TOOLBAR_GAP;
    static final int DOCK_ITEM=DesignTokens.DOCK_ITEM, DOCK_PAD=DesignTokens.DOCK_PAD, DOCK_GAP=DesignTokens.DOCK_GAP;
    static final int SEPARATOR=1, SEPARATOR_HEIGHT=20;
    static int width(int items,int separators,int item,int pad,int gap,int line) {
        return 2*pad + items*item + (items-1+separators)*gap + separators*line;
    }
}
