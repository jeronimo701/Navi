package ru.jeronimo701.webshelf;
public class NavigationBookmarkTest{
 static int n=0;static void c(boolean v){if(!v)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){String site="https://www.ozon.ru/",origin="https://www.ozon.ru";
 for(String good:new String[]{"/","/my/main","/my/orderlist/barcode?showItems=true","/my/orderlist/barcode?showItems=false","/my/order/12345","/catalog","/products?category=books","/catalog#items"})c(Policies.navigationBookmark(site,origin+good).equals(good));
 for(String bad:new String[]{"/my/orderlist/barcode?showItems=true&token=x","/my/orderlist/barcode?showItems=1","/login","/checkout","/payment","/my/order?token=x","/unsubscribe","/orders/cancel","/delete","/transfer","/account/update","/catalog?mode=send","/catalog#confirm","/credentials","/my/orderlist/barcode/123","/oauth"})c(Policies.navigationBookmark(site,origin+bad).isEmpty());
 for(String url:new String[]{"http://www.ozon.ru/","https://www.ozon.ru.evil.com/catalog","https://user@www.ozon.ru/catalog","https://www.ozon.ru:444/catalog","https://online.mkb.ru/"}){c(Policies.copyableAddress(site,url,false).isEmpty());c(Policies.navigationBookmark(site,url).isEmpty());}
 String auth=origin+"/login?token=synthetic";c(Policies.copyableAddress(site,auth,false).equals(auth));c(Policies.sensitiveAddress(site,auth));c(Policies.sensitiveAddress(site,origin+"/my/order/12345"));c(Policies.sensitiveAddress(site,origin+"/my/orderlist/barcode?showItems=true"));c(!Policies.sensitiveAddress(site,origin+"/catalog"));c(Policies.copyableAddress(site,origin+"/catalog",true).isEmpty());c(Policies.navigationBookmark(site,auth).isEmpty());c(Policies.copyableAddress("https://online.mkb.ru/","https://online.mkb.ru/",false).isEmpty());c(Policies.quickIcon("link").equals("link"));
 System.out.println("PASS "+n+" direct navigation, copy sensitive address and negative scope checks");
 }
}
