package ru.jeronimo701.webshelf;
/** Stable dimensions of native-only UI; labels grow naturally with Android font scale. */
final class NativeLayoutPolicy{
 static final int GROUP_GAP=CategorySpacingPolicy.GROUP_GAP,ITEM_GAP=7,OUTER=16,MENU_GAP=6,TOUCH=48;
 static boolean framedGroup(boolean folder){return folder;}
 static int heading(boolean folder){return folder?16:20;}
 static boolean stackedMenu(int width,float scale){return width<300||scale>1.35f;}
 static int navSize(int width){return Math.max(48,Math.min(60,(width-20)/3));}
}
