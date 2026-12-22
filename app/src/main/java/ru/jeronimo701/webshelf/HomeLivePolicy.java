package ru.jeronimo701.webshelf;
/** Live preview is a visible same-site page, never a captured or cached dynamic code. */
final class HomeLivePolicy {
 static boolean route(String base,String url){
  if(!(base!=null&&url!=null&&!url.isEmpty()&&Policies.validUrl(base)&&Policies.validUrl(url)&&!Policies.bankOrigin(base)&&!Policies.bankOrigin(url)&&Policies.origin(base).equals(Policies.origin(url))&&Policies.visualLivePage(base,url)))return false;
  try{java.net.URI uri=java.net.URI.create(url);String fragment=uri.getFragment(),query=uri.getQuery();String extra=(String.valueOf(fragment)+"?"+String.valueOf(query)).toLowerCase(java.util.Locale.ROOT);return !extra.matches(".*(?:auth|token|session|secret|signature|credential|passwd|password|otp|captcha|login|signin|checkout|payment|(?:[?&#]|^)code=).*");}catch(Exception e){return false;}
 }
 static boolean start(boolean explicitHome,boolean isolated,boolean external,boolean navigationOnly,boolean known,String base,String url){return explicitHome&&isolated&&!external&&!navigationOnly&&known&&route(base,url);}
 static int panelHeight(int height,int density){int available=Math.max(1,height-Math.max(1,density)*24);return Math.min(available,Math.max(Math.min(available,360*Math.max(1,density)),Math.round(height*.78f)));}
 static boolean supportsPanel(int width,int height,float fontScale){if(width<280||height<260||!Float.isFinite(fontScale))return false;float scale=Math.max(1,Math.min(2.5f,fontScale));int header=Math.round(40*scale+60);return panelHeight(height,1)>=header+144;}
 static boolean permittedManual(boolean matched,boolean recognized){return matched&&recognized;}
}
