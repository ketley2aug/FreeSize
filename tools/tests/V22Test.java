package com.freesize.app;

import java.util.*;
public class V22Test {
    public static void main(String[] args){
        int cases=0;
        for(int[] display:new int[][]{{1920,1080},{1920,1200},{2560,1080},{3840,1080},{1920,2160}})
        for(int layout:new int[]{Workspace.HORIZONTAL,Workspace.VERTICAL,Workspace.GRID_TOP,Workspace.GRID_BOTTOM})
        for(int[] order:new int[][]{{0,1,2},{0,2,1},{1,0,2},{1,2,0},{2,0,1},{2,1,0}})
        for(int pct:new int[]{30,75,100})
        for(boolean center:new boolean[]{true,false}){
            Workspace.Box[] boxes=new Workspace.Box[3];
            for(int i=0;i<3;i++){
                int[] s=Sizing.window(display[0],display[1],order[i]==1?9:16,order[i]==1?16:9,pct);
                boxes[i]=new Workspace.Box(s[0],s[1]);
            }
            Workspace ws=new Workspace();ws.layout(boxes,display[0],display[1],16,16,layout,center);
            for(int i=0;i<3;i++){
                Workspace.Box b=boxes[i];
                assert b.x>=0 && b.y>=0 && b.x+b.w<=ws.width && b.y+b.h<=ws.height;
                for(int k=0;k<i;k++)assert !b.near(boxes[k],16);
            }
            if(layout==Workspace.HORIZONTAL)assert boxes[0].x<boxes[1].x && boxes[1].x<boxes[2].x;
            if(layout==Workspace.VERTICAL)assert boxes[0].y<boxes[1].y && boxes[1].y<boxes[2].y;
            if(layout==Workspace.GRID_TOP){
                assert boxes[0].y+boxes[0].h+16<=Math.min(boxes[1].y,boxes[2].y);
                assert boxes[1].x+boxes[1].w+16==boxes[2].x;
                assert Math.abs((2*boxes[0].x+boxes[0].w)-(boxes[1].x+boxes[2].x+boxes[2].w))<=2;
            }
            if(layout==Workspace.GRID_BOTTOM){
                assert boxes[2].y>=Math.max(boxes[0].y+boxes[0].h,boxes[1].y+boxes[1].h)+16;
                assert boxes[0].x+boxes[0].w+16==boxes[1].x;
                assert Math.abs((2*boxes[2].x+boxes[2].w)-(boxes[0].x+boxes[1].x+boxes[1].w))<=2;
            }
            cases++;
        }
        for(int count=1;count<=3;count++)for(int mode=-1;mode<9;mode++){
            int mapped=Workspace.currentMode(mode,count,1920,1080);
            assert mapped==1 || mapped==2 || count==3 && (mapped==5 || mapped==6);
        }
        assert Workspace.choices(2).length==2 && Workspace.choices(3).length==4;
        assert Workspace.grid(.48f)==.5f && Workspace.grid(-1)==0 && Workspace.grid(2)==1;
        assert ScaleStops.mode(0)==Density.AUTO;
        assert ScaleStops.mode(ScaleStops.ORIGINAL)==Density.ORIGINAL;
        assert ScaleStops.pointer(65)==ScaleStops.ORIGINAL;
        assert ScaleStops.key(0,1)==ScaleStops.FIRST && ScaleStops.key(ScaleStops.FIRST,-1)==0;
        for(int p=50;p<=150;p++)assert ScaleStops.percent(ScaleStops.value(Density.CUSTOM,p))==p;
        assert !WindowPlacement.border(WindowPlacement.FORCE_OFF,WindowPlacement.ALWAYS,true,true);
        assert WindowPlacement.border(WindowPlacement.FORCE_ON,WindowPlacement.OFF,false,false);
        assert WindowPlacement.nextOverride(WindowPlacement.FORCE_OFF)==WindowPlacement.DEFAULT;
        assert Ratios.category(0,0)==0 && Ratios.category(1,1)==1 && Ratios.category(3,5)==2 && Ratios.category(5,3)==3;
        List<Ratios.Entry> saved=new ArrayList<>();
        assert Ratios.add(saved,2,1,"Builtin equivalent")!=null;
        assert Ratios.add(saved,1,2,"Builtin equivalent")!=null;
        assert Ratios.add(saved,16,10,"Wide")==null;
        assert Ratios.category(saved.get(0).w,saved.get(0).h)==3;
        assert Ratios.add(saved,32,20,"Duplicate")!=null;
        assert Ratios.update(saved,0,5,8,"Tall")==null;
        assert Ratios.category(saved.get(0).w,saved.get(0).h)==2;
        Ratios.delete(saved,0);assert saved.isEmpty();
        List<String> order=new ArrayList<>(Arrays.asList("A","B","C"));
        assert Workspace.swapSlots(order,"A","C");
        assert order.equals(Arrays.asList("C","B","A"));
        assert !Workspace.swapSlots(order,"A","A") && !Workspace.swapSlots(order,"A","D");
        for(float density:new float[]{1f,1.5f,2f,3f,4f}){
            int item=Math.round(ChromeMetrics.WINDOW_ITEM*density),pad=Math.round(ChromeMetrics.WINDOW_PAD*density),gap=Math.round(ChromeMetrics.WINDOW_GAP*density),line=Math.max(1,Math.round(density));
            int normal=ChromeMetrics.width(11,1,item,pad,gap,line);
            assert normal==2*pad+11*item+11*gap+line;
            assert WindowChromeGeometry.anchor(0,0,normal,1080,0,0,normal,1080,normal,item+2*pad,item+2*pad,3,10).width==normal;
        }
        System.out.println("FreeSize 2.2: "+cases+" grid/order/size cases plus migration, ratio, border and slider checks passed");
    }
}
