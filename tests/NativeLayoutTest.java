package ru.jeronimo701.webshelf;
public class NativeLayoutTest{
 public static void main(String[] args){int n=0;for(int width=320;width<=1000;width+=8){int size=NativeLayoutPolicy.navSize(width-32);if(size<48||size>60||size*3+20>width-32)throw new AssertionError(width);n++;}if(NativeLayoutPolicy.GROUP_GAP<6||NativeLayoutPolicy.GROUP_GAP>8||NativeLayoutPolicy.ITEM_GAP<6||NativeLayoutPolicy.ITEM_GAP>8||NativeLayoutPolicy.framedGroup(false)||!NativeLayoutPolicy.framedGroup(true)||!NativeLayoutPolicy.stackedMenu(320,1.5f))throw new AssertionError();System.out.println("PASS "+n+" native navigation width, spacing, touch targets and scalable grouping cases");}
}
