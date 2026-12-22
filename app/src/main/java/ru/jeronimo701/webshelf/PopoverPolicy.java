package ru.jeronimo701.webshelf;
/** DP-based geometry, pure and independently tested. */
final class PopoverPolicy {
 static final class Box {final int x,y,w,h;final boolean sheet,above;Box(int x,int y,int w,int h,boolean sheet,boolean above){this.x=x;this.y=y;this.w=w;this.h=h;this.sheet=sheet;this.above=above;}}
 static Box layout(int width,int height,int ax,int ay,int aw,int ah,int contentHeight,float fontScale){
  int margin=8,gap=6,widthAvail=Math.max(1,width-2*margin),heightAvail=Math.max(1,height-2*margin);
  int w=Math.min(widthAvail,Math.max(Math.min(220,widthAvail),Math.min(360,aw)));
  int h=Math.min(Math.max(48,contentHeight),Math.min(440,heightAvail));
  int below=height-margin-ay-ah-gap,above=ay-margin-gap;
  boolean sheet=width<320||fontScale>1.5f||Math.max(below,above)<Math.min(144,h);
  if(sheet){w=widthAvail;h=Math.min(h,heightAvail);return new Box(margin,Math.max(margin,height-margin-h),w,h,true,false);}
  boolean up=below<h&&above>below;int available=up?above:below;h=Math.max(1,Math.min(h,available));int x=Math.max(margin,Math.min(ax,width-margin-w)),y=up?ay-gap-h:ay+ah+gap;
  return new Box(x,Math.max(margin,Math.min(y,height-margin-h)),w,h,false,up);
 }
 static boolean motion(boolean reduce,boolean enabled,boolean eink){return !reduce&&enabled&&!eink;}
}
