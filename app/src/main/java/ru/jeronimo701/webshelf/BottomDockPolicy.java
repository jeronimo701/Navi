package ru.jeronimo701.webshelf;
/** Native bottom control budget: never obscures the WebView; reserve a readable viewport. */
final class BottomDockPolicy{
 static int expanded(int available,int collapsed,int minWeb,int minPanel,float fraction){
  int total=Math.max(0,available),handle=Math.max(0,Math.min(collapsed,total));
  int keep=Math.min(Math.max(0,minWeb),Math.max(0,total/2));
  int upper=Math.max(0,total-keep),lower=Math.min(upper,Math.max(handle,minPanel));
  float f=Float.isFinite(fraction)?Math.max(0,Math.min(1,fraction)):.5f;
  return Math.max(lower,Math.min(upper,Math.round(total*f)));
 }
}
