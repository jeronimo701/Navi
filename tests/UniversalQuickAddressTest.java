package ru.jeronimo701.webshelf;
public class UniversalQuickAddressTest {
 static int n=0;static void c(boolean v){if(!v)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){
  for(String site:new String[]{"https://my.magnit.ru/","https://dixy.ru/club/","https://www.ozon.ru/","https://example.org/"}){
   String o=Policies.origin(site);for(String path:new String[]{"/","/club","/loyalty/cards","/profile","/catalog?view=grid","/orders/12345"}){String p=Policies.navigationBookmark(site,o+path);c(p.equals(path));c(Policies.bookmarkRoute(site,o+p).equals(p));}
   for(String path:new String[]{"/login","/checkout","/account?token=abc","/orders?code=123","/orders/delete","/card/qr-code/123"})c(Policies.navigationBookmark(site,o+path).isEmpty());
   c(Policies.navigationBookmark(site,"https://example.net/").isEmpty());c(Policies.navigationBookmark(site,"http://"+o.substring(8)+"/").isEmpty());
  }
  c(Policies.navigationBookmark("https://online.mkb.ru/","https://online.mkb.ru/").isEmpty());c(Policies.navigationBookmark("https://www.ozon.ru/","https://www.ozon.ru/my/orderlist/barcode?showItems=true").equals("/my/orderlist/barcode?showItems=true"));
  System.out.println("PASS "+n+" universal direct address policy checks");
 }
}
