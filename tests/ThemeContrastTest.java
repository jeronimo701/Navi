package ru.jeronimo701.webshelf;
import java.util.*;
public class ThemeContrastTest {
 static int n=0;static double min=99,minText=99;static String worst="",worstText="";static void check(String label,int fg,int bg,double threshold){double ratio=ThemeColors.contrast(fg,bg);n++;if(ratio<min){min=ratio;worst=label;}if(threshold>=4.5&&ratio<minText){minText=ratio;worstText=label;}if(ratio+1e-8<threshold)throw new AssertionError(label+" contrast="+ratio);}
 public static void main(String[] args){
  for(String mode:new String[]{"light","dark","lavender","mint","sand","amber","amoled","system-light","system-dark"}){
   ThemeColors p=ThemeColors.get(mode.startsWith("system")?"system":mode,mode.equals("system-light"));
   int[] bases={p.bg,p.panel,p.tint};for(int base:bases){check(mode+" normal",p.ink,base,4.5);check(mode+" hint/status/disabled",p.muted,base,4.5);check(mode+" heading/accent",p.accent,base,4.5);check(mode+" error",p.error,base,4.5);check(mode+" pressed label",p.ink,ThemeColors.over(ThemeColors.alpha(p.accent,0x24),base),4.5);}
   check(mode+" selected edit text",p.ink,p.selection,4.5);check(mode+" cursor",p.ink,p.panel,3);
   for(int back:new int[]{0xff000000,0xffffffff,0xff808080}){
    for(int foreground:new int[]{p.ink,p.muted,p.accent}){
     check(mode+" glass FB/menu/quick over "+Integer.toHexString(back),foreground,ThemeColors.over(ThemeColors.glass(p.light),back),4.5);
     check(mode+" bottom sheet over "+Integer.toHexString(back),foreground,ThemeColors.over(ThemeColors.alpha(p.panel,0xef),back),4.5);
     check(mode+" picker over "+Integer.toHexString(back),foreground,ThemeColors.over(ThemeColors.alpha(p.panel,0xf3),back),4.5);
    }
    int glass=ThemeColors.over(ThemeColors.glass(p.light),back);if(back!=0xff808080&&ThemeColors.contrast(glass,back)<3)check(mode+" glass boundary",ThemeColors.glassEdge(p.light),back,3);
   }
   for(int state:new int[]{p.muted,p.accent}){check(mode+" switch track",state,p.panel,3);check(mode+" switch thumb",p.panel,state,3);check(mode+" checkbox",state,p.bg,3);check(mode+" check mark",ThemeColors.readableText(state),state,3);}
   check(mode+" QR/barcode",0xff000000,0xffffffff,21);
   System.out.println(mode+" OK");
  }
  for(int r=0;r<=255;r+=17)for(int g=0;g<=255;g+=17)for(int b=0;b<=255;b+=17){int c=0xff000000|r<<16|g<<8|b;check("custom icon fallback",ThemeColors.readableText(c),c,4.5);}
  System.out.printf(Locale.ROOT,"PASS %d pairs; minimum text %.3f:1 (%s); minimum graphics %.3f:1 (%s)%n",n,minText,worstText,min,worst);
 }
}
