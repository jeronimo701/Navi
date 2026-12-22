package ru.jeronimo701.webshelf;
public class PrivateBookmarkTest{
 static int n=0;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){String o="https://www.ozon.ru",site=o+"/";
 for(String p:new String[]{"/","/my/order/987654321","/my/orders?id=1234","/my/order?orderId=987654321#goods","/my/profile","/catalog/12345"})c(Policies.bookmarkRoute(site,o+p).equals(p));
 for(String p:new String[]{"/login","/payment","/my/order?token=sample","/my/order?code=1234","/my/order?otp=1234","/pickup-code/1234","/my/order/abcdef0123456789abcd0123456789ab","/my/order?redirect=https","/my/order/../other","/confirm","/cart","/my/order#secret"})c(Policies.bookmarkRoute(site,o+p).isEmpty());
 c(Policies.bookmarkRoute(site,"https://evil.example/my/order/1234").isEmpty());c(Policies.bookmarkRoute("https://web.alfabank.ru/","https://web.alfabank.ru/my/order/1234").isEmpty());
 String selector="body > div:nth-of-type(1)";for(int i=0;i<15;i++)selector+=" > div:nth-of-type(1)";selector+=" > svg:nth-of-type(1)";
 c(Policies.validManualOpenerSelector(selector));c(Policies.validVisualChainStep(site,"/","body > div:nth-of-type(1) > svg:nth-of-type(1)","manual-1234abcd","/my/order/987654321"));c(Policies.quickWidgetAllowed(site,o+"/my/order/987654321",false,false));
 System.out.println("PASS "+n+" private bookmark, deep SVG and exact-origin cases");
 }
}
