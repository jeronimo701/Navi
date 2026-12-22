package ru.jeronimo701.webshelf;
final class PickerToolbarPolicy {
 static boolean collapsedInitially(int heightDp,float fontScale){return heightDp<240||fontScale>1.45f;}
 static int inset(int widthDp){return widthDp<340?6:10;}
 static int toolbarHeight(int available,int measured){return Math.max(0,Math.min(measured,available));}
 static int top(boolean bottom,int available,int measured,int margin){int h=toolbarHeight(available,measured);return bottom?Math.max(0,available-h-margin):Math.max(0,Math.min(margin,available-h));}
 static boolean covered(int y,boolean bottom,int height,int measured,int margin){int t=top(bottom,height,measured,margin);return y>=t&&y<t+toolbarHeight(height,measured);}
}
