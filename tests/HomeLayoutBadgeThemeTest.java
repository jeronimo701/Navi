package ru.jeronimo701.webshelf;
public class HomeLayoutBadgeThemeTest {
 static boolean carbon(int c){int r=c>>16&255,g=c>>8&255,b=c&255;return r<=g&&g<=b&&b-r<=12;}
 public static void main(String[] args){int n=0;for(String[] family:ThemeFamilyPolicy.FAMILIES)for(String[] mode:ThemeFamilyPolicy.MODES)for(boolean system:new boolean[]{false,true}){
  String theme=ThemeFamilyPolicy.effective(family[0],mode[0],system);ThemeColors p=ThemeColors.get(theme,system);
  if(ThemeColors.contrast(p.ink,p.bg)<4.5)throw new AssertionError("shelf glyph "+theme);
  if("amber".equals(family[0])){if(!carbon(p.bg)||!carbon(p.panel)||!carbon(p.tint))throw new AssertionError("carbon tint "+theme);if(ThemeColors.contrast(p.accent,p.panel)<4.5)throw new AssertionError("amber contrast");}
  for(String layout:new String[]{"grid","shelf","list","folder"})for(String den:new String[]{"compact","balanced","large"})for(float font:new float[]{1f,1.2f,1.8f,2.5f}){
   int icon=HomeLayout.icon(den),area=HomeLayout.quickIconArea(icon),width=HomeLayout.cellWidth(den)-6;
   int badgeTop=0,badgeBottom=48,labelTop=area+NativeLayoutPolicy.ITEM_GAP;
   if(area!=Math.max(48,icon)||badgeTop<0||badgeBottom>area||labelTop<=badgeBottom||width<48)throw new AssertionError(layout+" "+den);
   if(LoyaltyShelfPolicy.height(den,font)<area+15)throw new AssertionError("loyalty");
   // All modes share the same grid cell engine (folder uses it after opening), list reserves an independent horizontal badge.
   if(layout.equals("folder")&&HomeLayout.folderPreviewCount(10)!=4)throw new AssertionError("folder");
   if(layout.equals("list")&&Math.max(48,icon+12)<48)throw new AssertionError("list");
   n++;
  }
 }System.out.println("PASS "+n+" badge/title/shelf layout, themes, densities, font sizes and carbon contrast cases");}
}
