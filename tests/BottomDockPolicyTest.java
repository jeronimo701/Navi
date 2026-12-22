package ru.jeronimo701.webshelf;
public class BottomDockPolicyTest{
 public static void main(String[] args){int n=0;for(int height:new int[]{0,50,120,180,240,320,360,500,720,1080,2200})for(int d:new int[]{1,2,3})for(float f:new float[]{-.1f,.25f,.5f,.8f,1f,Float.NaN}){int actual=BottomDockPolicy.expanded(height,30*d,120*d,96*d,f);if(actual<0||actual>height||height-actual<Math.min(120*d,height/2))throw new AssertionError("dock geometry "+height+" "+actual);n++;}System.out.println("PASS "+n+" reserved dock budgets, including landscape/small viewport");}
}
