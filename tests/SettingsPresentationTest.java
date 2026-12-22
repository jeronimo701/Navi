package ru.jeronimo701.webshelf;
public class SettingsPresentationTest{
 static int n;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){
  c(!SettingsPresentation.advanced("simple"));c(!SettingsPresentation.advanced(""));c(!SettingsPresentation.advanced(null));c(!SettingsPresentation.advanced("unsafe"));c(SettingsPresentation.advanced("advanced"));
  for(boolean extended:new boolean[]{false,true}){c(SettingsPresentation.advanced(SettingsPresentation.mode(extended))==extended);c(SettingsPresentation.title(extended).equals(extended?"Расширенные":"Простые"));}
  for(boolean site:new boolean[]{false,true})for(boolean external:new boolean[]{false,true})for(boolean login:new boolean[]{false,true})for(boolean allowed:new boolean[]{false,true}){
   c(SettingsPresentation.ordinary(site,external)==(site&&!external));c(SettingsPresentation.actions(site,external,login,allowed)==(site&&!external&&!login&&allowed));c(SettingsPresentation.authoring(site,external,login)==(site&&!external&&!login));
  }
  System.out.println("PASS "+n+" settings mode and protected menu presentation combinations");
 }
}
