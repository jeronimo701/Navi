package ru.jeronimo701.webshelf;
/** Horizontal sibling controls share one spacing budget and stack when labels need more room. */
final class LayoutGapPolicy{
 static final int GAP=8;
 static int columns(int available,int count,float scale,int baseWidth){float f=Float.isFinite(scale)?Math.max(1,Math.min(2.5f,scale)):1;int need=Math.max(48,Math.round(baseWidth*f));int fit=Math.max(1,(Math.max(1,available)+GAP)/(need+GAP));if(count==4&&fit<4)return fit>=2?2:1;return Math.max(1,Math.min(count,fit));}
}
