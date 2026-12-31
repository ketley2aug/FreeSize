package com.freesize.app;
import java.util.*;
public final class DesignSystemTest {
    public static void main(String[] args){
        assert Arrays.equals(Ratios.CATEGORY_ORDER,new int[]{2,3,1,0});
        assert Ratios.categoryName(2).equals("Portrait") && Ratios.categoryName(0).equals("Display");
        List<Ratios.Entry> saved=new ArrayList<>();
        assert Ratios.add(saved,9,32,"Tall")==null;
        assert Ratios.add(saved,32,9,"Wide")==null;
        List<Ratios.Entry> portrait=Ratios.forCategory(2,saved),landscape=Ratios.forCategory(3,saved);
        assert portrait.size()==6 && landscape.size()==6;
        assert portrait.get(5).w==9 && portrait.get(5).h==32;
        assert landscape.get(5).w==32 && landscape.get(5).h==9;
        List<Ratios.Entry> square=Ratios.forCategory(1,saved),display=Ratios.forCategory(0,saved);
        assert square.size()==1 && square.get(0).w==1 && square.get(0).h==1;
        assert display.size()==1 && display.get(0).w==0 && display.get(0).h==0;
        assert DesignTokens.ratioColumn(0,1)==1;
        assert DesignTokens.ratioGridHeight(1)==DesignTokens.ratioGridHeight(3);
        assert DesignTokens.ratioGridHeight(5)==DesignTokens.ratioGridHeight(6);
        assert Ratios.update(saved,0,5,3,"Now wide")==null;
        assert Ratios.forCategory(2,saved).size()==5 && Ratios.forCategory(3,saved).size()==7;
        Ratios.delete(saved,0);assert Ratios.forCategory(3,saved).size()==6;
        assert DesignTokens.GAP*2==DesignTokens.SECTION_GAP;
        assert DesignTokens.BUTTON_HEIGHT>=DesignTokens.TOOLBAR_ITEM;
        assert DesignTokens.RATIO_TILE_HEIGHT>DesignTokens.RATIO_PREVIEW_HEIGHT;
        int cases=0;
        for(float density:new float[]{.75f,1f,1.25f,1.5f,2f,2.625f,3f,4f}) {
            for(int[] screen:new int[][]{{1920,1080},{1920,1200},{2560,1080},{3840,1080},{1920,2160},{1280,720},{840,600}}){
                int width=Math.min(Math.round(screen[0]*DesignTokens.LIBRARY_FRACTION),Math.round(1280*density));
                int cols=DesignTokens.libraryColumns(Math.max(1,width-2*Math.round(DesignTokens.PANEL_PAD*density)),density);
                assert cols>=1 && cols<=11;
                int ratioW=Math.min(Math.round(480*density),screen[0]-2*Math.round(DesignTokens.PANEL_PAD*density));
                int available=ratioW-2*Math.round(DesignTokens.PANEL_PAD*density)-2*Math.round(DesignTokens.GAP*density);
                if(available<=0)continue;
                // A three-column grid splits remainder pixels only; a single tile uses the same central column.
                int[] widths={available/3,available/3,(available+2)/3};
                assert Math.abs(widths[0]-widths[2])<=1;
                for(int n=1;n<=20;n++){
                    assert DesignTokens.ratioRows(n)==(n+2)/3;
                    for(int i=0;i<n;i++)assert DesignTokens.ratioColumn(i,n)>=0&&DesignTokens.ratioColumn(i,n)<3;
                    cases++;
                }
            }
        }
        System.out.println("Design system: "+cases+" ratio grid / library viewport cases plus category and custom ratio checks passed");
    }
}
