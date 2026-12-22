package ru.jeronimo701.webshelf;
public class BrightnessStateTest{
 public static void main(String[] args){int n=0;for(float prior:new float[]{-1f,0f,.1f,.35f,.8f,1f}){WindowBrightness.State s=new WindowBrightness.State();if(s.enable(prior)!=1f||!s.active||s.enable(.7f)!=1f||s.disable(1f)!=prior||s.active||s.disable(.4f)!=.4f)throw new AssertionError(prior);n+=6;}System.out.println("PASS "+n+" exact baseline restoration including system default, repeated enable and double close");}
}
