package ru.jeronimo701.webshelf;
/** Geometry in dp; minimum 48dp touch targets. */
final class SiteMenuLayout {
 static boolean twoColumns(int width){return width>=300;}
 static boolean pairButtons(int width){return width>=200;}
 static int navSize(int width){return Math.max(48,Math.min(56,(width-16)/3));}
 static boolean scrollNav(int width){return width<3*48+16;}
 static boolean drawerFallback(int width,boolean auth,boolean touchExplore){return auth||touchExplore||width<180;}
 static int key(int width){return (twoColumns(width)?1:0)|(pairButtons(width)?2:0)|(scrollNav(width)?4:0)|(drawerFallback(width,false,false)?8:0)|(navSize(width)<<8);}
}
