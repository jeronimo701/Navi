package ru.jeronimo701.webshelf;
/** Compact until explicitly expanded or dragged; preserve the saved fraction for expanded mode. */
final class DockOpeningPolicy{
 static int height(int available,int handle,int minWeb,int minPanel,float fraction,int actual,boolean expanded){
  if(expanded)return BottomDockPolicy.expanded(available,handle,minWeb,minPanel,fraction);
  int upper=BottomDockPolicy.expanded(available,handle,minWeb,minPanel,fraction);
  return Math.min(upper,Math.max(0,actual));
 }
}
