package ru.jeronimo701.webshelf;
public class BankDiagnosticsTest{
 public static void main(String[] args){String[] meanings={"ещё","истёк","Имя","не доверена","дата","недействителен"};for(int n=0;n<6;n++)if(!BankPolicy.sslReason(n).contains(meanings[n]))throw new AssertionError(n);if(!BankPolicy.sslReason(-1).contains("не уточнена"))throw new AssertionError();int n=7;for(int w:new int[]{160,240,360,600,1080})for(int h:new int[]{85,180,320,650,1200})for(int x:new int[]{0,w/2,w-54})for(int y:new int[]{0,h/2,h-54}){Policies.BubbleRect r=Policies.bubbleMenu(0,0,w,h,x,y,54,280,232,8);if(r.x<0||r.y<0||r.x+r.w>w||r.y+r.h>h)throw new AssertionError();n++;}System.out.println("PASS "+n+" bank SSL reason and glass menu bounds checks");}
}
