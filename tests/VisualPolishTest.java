package ru.jeronimo701.webshelf;
public class VisualPolishTest {
 public static void main(String[] args){int n=0;for(String mode:new String[]{"light","gray_light","dark","gray_dark","lavender","mint","sand","amber","amoled","eink_light","eink_dark","system"}){ThemeColors c=ThemeColors.get(mode,true);for(int role=0;role<4;role++){int v=ThemeColors.semantic(role,c.panel,c.ink,c.muted,c.accent);for(int alpha=0;alpha<=30;alpha++){int g=ThemeColors.appSurface(v,c.ink,c.muted,c.accent,alpha);if(!ThemeColors.readableSurface(g,c.ink,c.muted,c.accent))throw new AssertionError(mode+" "+role);n++;}}}if(!ThemeColors.eInk("eink_light")||!ThemeColors.eInk("eink_dark")||ThemeColors.eInk("amoled"))throw new AssertionError();System.out.println("PASS "+n+" semantic theme contrast cases");}
}
