package com.freesize.app;

/** Single source of truth for FreeSize UI roles. Logical dp/sp, never device pixels. */
final class DesignTokens {
    private DesignTokens() {}
    static final int GAP=8, SECTION_GAP=16, PANEL_PAD=16, CARD_PAD=12;
    static final int PANEL_RADIUS=18, CARD_RADIUS=12, CONTROL_RADIUS=10, TILE_RADIUS=12;
    static final int BUTTON_HEIGHT=44, CHIP_HEIGHT=36, ROW_HEIGHT=44, ICON=20, APP_ICON=40;
    static final int TOOLBAR_ITEM=40, DOCK_ITEM=44, TOOLBAR_PAD=5, DOCK_PAD=6, TOOLBAR_GAP=3, DOCK_GAP=6;
    static final int TITLE_SP=20, PANEL_TITLE_SP=16, BODY_SP=14, SECONDARY_SP=12, SECTION_SP=12;
    static final int RATIO_COLUMNS=3, CATEGORY_COUNT=4, RATIO_TILE_HEIGHT=96, RATIO_PREVIEW_HEIGHT=44;
    static final int SLIDER_TRACK=2, SLIDER_THUMB=14, SLIDER_TARGET=48;
    static final float LIBRARY_FRACTION=.84f;
    static final int LIBRARY_MAX_COLS=11, LIBRARY_MIN_CELL=90, LIBRARY_SEARCH=260;
    // All ratio tiles occupy one third, even when a category contains a single item.
    static int ratioColumn(int index,int count){return count==1?1:index%RATIO_COLUMNS;}
    static int ratioRows(int count){return Math.max(1,(count+RATIO_COLUMNS-1)/RATIO_COLUMNS);}
    static int ratioGridHeight(int count){int rows=ratioRows(count);return rows*RATIO_TILE_HEIGHT+(rows-1)*GAP;}
    static int libraryColumns(int gridPx,float density){
        return Math.max(1,Math.min(LIBRARY_MAX_COLS,(int)(gridPx/(LIBRARY_MIN_CELL*density))));
    }
}
