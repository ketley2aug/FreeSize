package com.freesize.app;
/** Semantic Auto detent followed by a separated 50–150 numeric range. */
final class ScaleStops {
    static final int FIRST=16, ORIGINAL=66, MAX=116;
    static int pointer(int v){
        if(v<FIRST)return v<FIRST/2?0:FIRST;
        return Math.abs(v-ORIGINAL)<=3?ORIGINAL:Math.min(MAX,v);
    }
    static int key(int v,int direction){
        if(v==0 && direction>0)return FIRST;
        if(v==FIRST && direction<0)return 0;
        return Math.max(0,Math.min(MAX,v+direction));
    }
    static int mode(int v){return v==0?Density.AUTO:v==ORIGINAL?Density.ORIGINAL:Density.CUSTOM;}
    static int percent(int v){return v==0?100:Density.clampPct(50+v-FIRST);}
    static int value(int mode,int pct){return mode==Density.AUTO?0:mode==Density.ORIGINAL?ORIGINAL:FIRST+Density.clampPct(pct)-50;}
}
