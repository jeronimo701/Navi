package ru.jeronimo701.webshelf;
import java.util.*;
public class SitePermissionsTest{
 static int n=0;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){String site="https://example.com/",current=site+"map",origin="https://example.com",other="https://evil.example";
 c(SitePermissions.resourceMask(new String[]{SitePermissions.VIDEO})==1);c(SitePermissions.resourceMask(new String[]{SitePermissions.AUDIO})==2);c(SitePermissions.resourceMask(new String[]{SitePermissions.VIDEO,SitePermissions.AUDIO})==3);
 for(String[] r:new String[][]{null,{},{"android.webkit.resource.PROTECTED_MEDIA_ID"},{"android.webkit.resource.MIDI_SYSEX"},{SitePermissions.VIDEO,SitePermissions.VIDEO},{SitePermissions.VIDEO,"unknown"},{SitePermissions.VIDEO,SitePermissions.AUDIO,"unknown"}})c(SitePermissions.resourceMask(r)==0);
 c(SitePermissions.requested(3,true,true,true));c(!SitePermissions.requested(3,true,false,true));c(!SitePermissions.requested(3,false,true,true));c(!SitePermissions.requested(4,true,true,false));c(SitePermissions.requested(4,false,false,true));c(!SitePermissions.requested(0,true,true,true));c(!SitePermissions.requested(8,true,true,true));
 c(SitePermissions.eligible(site,current,site+"committed",origin,true,false,false,false));
 c(!SitePermissions.eligible(site,current,site+"committed",other,true,false,false,false));c(!SitePermissions.eligible(site,current,other,origin,true,false,false,false));c(!SitePermissions.eligible(site,current,"",origin,true,false,false,false));c(!SitePermissions.eligible(site,current,site,origin,false,false,false,false));c(!SitePermissions.eligible(site,current,site,origin,true,true,false,false));c(!SitePermissions.eligible(site,current,site,origin,true,false,true,false));c(!SitePermissions.eligible(site,current,site,origin,true,false,false,true));
 c(!SitePermissions.eligible(site,"https://sub.example.com/map",site,origin,true,false,false,false));c(!SitePermissions.eligible(site,current,site,"http://example.com",true,false,false,false));c(!SitePermissions.eligible(site,current,site,"https://example.com:8443",true,false,false,false));c(!SitePermissions.eligible(site,current,site,"https://user@example.com",true,false,false,false));
 for(String p:new String[]{"login","checkout","payment","otp","map?token=x","authorization","cart","auth"})c(!SitePermissions.eligible(site,site+p,site,origin,true,false,false,false));
 for(BankPolicy.Entry e:BankPolicy.CATALOG)c(!SitePermissions.eligible(e.url(),e.url(),e.url(),e.origin,true,false,false,false));
 c(!SitePermissions.eligible("https://web.telegram.org/k/","https://web.telegram.org/k/","https://web.telegram.org/k/","https://web.telegram.org",true,false,false,false));
 c(SitePermissions.eligible("https://www.ozon.ru/","https://www.ozon.ru/product/42","https://www.ozon.ru/","https://www.ozon.ru",true,false,false,false));
 Set<String> coarse=Collections.singleton("android.permission.ACCESS_COARSE_LOCATION"),fine=Collections.singleton("android.permission.ACCESS_FINE_LOCATION");
 c(SitePermissions.platformGranted(4,coarse));c(SitePermissions.platformGranted(4,fine));c(!SitePermissions.platformGranted(4,Collections.emptySet()));c(!SitePermissions.platformGranted(3,Collections.singleton("android.permission.CAMERA")));c(SitePermissions.platformGranted(3,new HashSet<>(Arrays.asList("android.permission.CAMERA","android.permission.RECORD_AUDIO"))));
 c(Arrays.asList(SitePermissions.platform(4)).contains("android.permission.ACCESS_COARSE_LOCATION"));c(Arrays.asList(SitePermissions.platform(4)).contains("android.permission.ACCESS_FINE_LOCATION"));c(!Arrays.asList(SitePermissions.platform(7)).contains("android.permission.ACCESS_BACKGROUND_LOCATION"));
 System.out.println("PASS "+n+" site permission scope, resource masks, OS grants and revoked state policy");
 }}
