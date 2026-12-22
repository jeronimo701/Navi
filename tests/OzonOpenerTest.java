package ru.jeronimo701.webshelf;
public class OzonOpenerTest{
 static int n=0;static void check(boolean b,String why){if(!b)throw new AssertionError(why);n++;}
 public static void main(String[] args){String site="https://www.ozon.ru/",sel="body > div:nth-of-type(1) > button:nth-of-type(1)";
 for(String route:new String[]{"/","/my/order","/my/orders?tab=pickup","/my/orders#pickup"}){check(Policies.ozonOpenerRoute(site, "https://www.ozon.ru"+route).equals(route),route);check(Policies.validOzonOpener(site,route,sel,"pickup-return"),"valid opener");}
 for(String route:new String[]{"/my/order/123456789","/my/orders?token=x","/checkout","/login","/my/orders?code=1","/my/order#secret","/unknown","/?q=abc"})check(Policies.ozonOpenerRoute(site,"https://www.ozon.ru"+route).isEmpty(),route);
 check(!Policies.validOzonOpener("https://evil.com/","/",sel,"pickup-return"),"wrong origin");
 for(String selector:new String[]{"body","body > div:nth-of-type(1) > input:nth-of-type(1)","body > div:nth-of-type(1) > form:nth-of-type(1) > button:nth-of-type(1)","body > button:nth-of-type(1) > div:nth-of-type(1)","body > div:nth-of-type(1) > button:nth-of-type(1),body"})check(!Policies.validOpenerSelector(selector),selector);
 check(!Policies.validOzonOpener(site,"/",sel,"confirm-order"),"never order confirm");check(Policies.ozonOpenerKind("show-barcode"),"known show");check(!Policies.ozonOpenerKind("получить заказ"),"unknown");
 System.out.println("PASS "+n+" Ozon opener scope/type checks");}
}
