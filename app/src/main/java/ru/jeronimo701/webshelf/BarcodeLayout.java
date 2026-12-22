package ru.jeronimo701.webshelf;
/** Geometry of authentic unscaled modules, integer pixel scale; never crop. */
final class BarcodeLayout {
 final int x,y,scale,barHeight,width,height;final boolean twoD;
 BarcodeLayout(int x,int y,int scale,int barHeight,int width,int height,boolean twoD){this.x=x;this.y=y;this.scale=scale;this.barHeight=barHeight;this.width=width;this.height=height;this.twoD=twoD;}
 static BarcodeLayout fit(int modulesW,int modulesH,boolean twoD,int viewW,int viewH){
  if(modulesW<1||modulesH<1||viewW<30||viewH<30)return null;
  int quiet=twoD?4:10; // additional white space in modules; ZXing margin retained as well
  int scale=viewW/(modulesW+2*quiet);
  if(twoD)scale=Math.min(scale,viewH/(modulesH+2*quiet));
  if(scale<1)return null;
  int w=modulesW*scale,h=twoD?modulesH*scale:viewH-2*Math.max(8,scale*3);
  if(h<12||w>viewW||h>viewH)return null;
  return new BarcodeLayout((viewW-w)/2,(viewH-h)/2,scale,h,w,h,twoD);
 }
}
