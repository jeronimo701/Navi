package ru.jeronimo701.webshelf;
public class OzonBarcodeRouteTest{
 public static void main(String[] args){String site="https://www.ozon.ru/",base="/my/orderlist/barcode",origin="https://www.ozon.ru";int n=0;
 for(String value:new String[]{"true","false"}){String route=base+"?showItems="+value,url=origin+route;
 assert Policies.ozonBarcodeRoute(site,url).equals(route);n++;
 assert Policies.extraQuickRoute(site,url).equals(route);n++;
 assert Policies.bookmarkRoute(site,url).equals(route);n++;
 assert Policies.autoNavRoute(site,route).equals(route);n++;
 assert Policies.extraQuickScope(site,url,origin,true,false,false,true).equals("orders");n++;
 assert Policies.quickRouteMatches(site,route,url,true);n++;
 assert Policies.liveChainRoute(site,url).equals(route);n++;
 assert Policies.ozonOpenerRoute(site,url).equals(route);n++;
 assert Policies.editedQuickScope(site,"account",url,origin).equals("orders");n++;
 String selector="body > a:nth-of-type(1)";assert Policies.validVisualChainStep(site,"/",selector,"nav-link",route);n++;
 assert Policies.validAutoChainStep(site,"/",selector,"manual-1234abcd","@live","nav-link",route);n++;
 assert Policies.editedQuickScope(site,"orders",url,origin).equals("orders");n++;
 assert Policies.editedQuickScope(site,"unknown",url,origin).isEmpty();n++;
 assert Policies.editedQuickScope(site,"account",url,"https://evil.com").isEmpty();n++;
 }
 for(String bad:new String[]{"","?showItems=True","?showItems=1","?showItems=","?showItems=true&showItems=false","?showItems=true&id=123","?showItems=false&token=x","?showItems=true#fragment","?id=123","?showItems=true&","?%73howItems=true","?showItems=t%72ue"}){String url=origin+base+bad;assert Policies.ozonBarcodeRoute(site,url).isEmpty():bad;n++;assert Policies.extraQuickRoute(site,url).isEmpty():bad;n++;assert Policies.bookmarkRoute(site,url).isEmpty():bad;n++;}
 for(String bad:new String[]{"http://www.ozon.ru","https://ozon.ru","https://www.ozon.ru.evil.test","https://user@www.ozon.ru","https://www.ozon.ru:444"}){assert Policies.ozonBarcodeRoute(site,bad+base+"?showItems=true").isEmpty();n++;}
 assert Policies.ozonBarcodeRoute("https://market.yandex.ru/",origin+base+"?showItems=true").isEmpty();n++;
 assert Policies.ozonBarcodeRoute(site,origin+"/my/orderlist/barcode/123?showItems=true").isEmpty();n++;
 assert Policies.bookmarkRoute(site,origin+"/my/other?showItems=true").isEmpty();n++;
 assert Policies.extraQuickScope(site,origin+base+"?showItems=true",origin,true,true,false,true).isEmpty();n++;
 assert Policies.extraQuickScope(site,origin+base+"?showItems=true",origin,true,false,true,true).isEmpty();n++;
 assert !DownloadPolicy.target(origin+base+"?showItems=true");n++;
 assert Policies.editedQuickScope(site,"account",origin+"/my/orders",origin).isEmpty();n++;
 System.out.println("PASS "+n+" exact Ozon barcode display route/negative scope checks");
 }
}
