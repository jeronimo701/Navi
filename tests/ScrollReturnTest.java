package ru.jeronimo701.webshelf;
import java.util.*;
public class ScrollReturnTest{
public static void main(String[] args){int n=0;HashMap<String,Integer> pages=new HashMap<>();
pages.put("Оформление",350);pages.put("site:id-one",130);pages.put("Скрипты",640);
if(Policies.restoredScroll(pages.getOrDefault("Оформление",0),1000,400)!=350)throw new AssertionError("same screen");n++;
if(Policies.restoredScroll(pages.getOrDefault("site:id-two",0),1000,400)!=0)throw new AssertionError("different site");n++;
if(Policies.restoredScroll(pages.getOrDefault("Скрипты",0),700,400)!=300)throw new AssertionError("clamp parent");n++;
for(int y:new int[]{-100,0,50,1000})for(int c:new int[]{0,100,1000})for(int v:new int[]{100,400,1200}){int out=Policies.restoredScroll(y,c,v);if(out<0||out>Math.max(0,c-v)||out!=Math.max(0,Math.min(y,Math.max(0,c-v))))throw new AssertionError("clamp");n++;}
String site="https://www.ozon.ru/";
for(String url:new String[]{"https://www.ozon.ru/my/orders","https://www.ozon.ru/catalog/?q=phone","https://www.ozon.ru/my/order/123456789?tab=pickup"}){if(!Policies.safeResumeUrl(site,url))throw new AssertionError(url);n++;}
for(String url:new String[]{"http://www.ozon.ru/","https://evil.com/","https://www.ozon.ru/login","https://www.ozon.ru/my/payment","https://www.ozon.ru/checkout","https://www.ozon.ru/my/order?token=abc","https://www.ozon.ru/#auth","https://www.ozon.ru/?code=1234"}){if(Policies.safeResumeUrl(site,url))throw new AssertionError(url);n++;}
for(String u:new String[]{"https://www.ozon.ru/","https://www.ozon.ru/catalog/","https://www.ozon.ru/my/orders?tab=pickup"}){if(!Policies.quickWidgetAllowed(site,u,false,false))throw new AssertionError("button "+u);n++;}
for(String u:new String[]{"https://www.ozon.ru/login","https://www.ozon.ru/checkout","https://www.ozon.ru/my/payment","https://evil.com/"}){if(Policies.quickWidgetAllowed(site,u,false,false))throw new AssertionError("denied button "+u);n++;}
if(Policies.quickWidgetAllowed(site,site,true,false)||Policies.quickWidgetAllowed(site,site,false,true))throw new AssertionError("protected");
System.out.println("PASS "+n+" scroll restoration/transient return/button policy checks");
}}
