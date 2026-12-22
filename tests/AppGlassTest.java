package ru.jeronimo701.webshelf;
public class AppGlassTest{
 static int n=0;static double min=99;static void c(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args){
 String[] modes={"light","dark","mint","sand","lavender","amoled","system","system","amber"};int[] backdrops={0xff000000,0xffffffff,0xff777777,0xffca4e73,0xff3f70df,0xffddff00,0xff1a775a,0xffb7e0fa};int transparent=0;
 for(int k=0;k<modes.length;k++){ThemeColors p=ThemeColors.get(modes[k],k==6);int[] bases={p.bg,p.panel,p.tint,HomeLayout.folderSurface("market",p),HomeLayout.folderSurface("bank",p),HomeLayout.folderSurface("work",p),HomeLayout.folderSurface("loyalty",p),HomeLayout.folderSurface("social",p)};
  for(int base:bases)for(int t=0;t<=30;t++){int glass=ThemeColors.appSurface(base,p.ink,p.muted,p.accent,t);c(glass>>>24>=255-Math.round(255*t/100f),"alpha cap");if(t==30&&(glass>>>24)<255)transparent++;
   for(int bg:backdrops)for(int text:new int[]{p.ink,p.muted,p.accent}){double ratio=ThemeColors.contrast(text,ThemeColors.over(glass,bg));min=Math.min(min,ratio);c(ratio>=4.5,modes[k]+" "+t+" "+ratio);}
   c(glass==ThemeColors.computeAppSurface(base,p.ink,p.muted,p.accent,t),"cache exact");
  }
  c(ThemeColors.contrast(p.ink,p.selection)>=4.5,"selected text");c(ThemeColors.contrast(p.accent,p.panel)>=3,"track selected vs idle");c(ThemeColors.contrast(p.muted,p.panel)>=3,"unchecked outline");
 }
 c(transparent>=60,"actual transparency on all palettes/folder presets "+transparent);
 c(ThemeColors.get("mint",true).selection!=ThemeColors.get("sand",true).selection,"different selection");
 c(ThemeColors.get("mint",true).selection!=ThemeColors.get("lavender",true).selection,"different selection 2");
 System.out.println("PASS "+n+" app glass contrast/state cases; min "+String.format(java.util.Locale.ROOT,"%.3f",min)+"; "+transparent+"/72 surfaces translucent at 30%");
 }
}
