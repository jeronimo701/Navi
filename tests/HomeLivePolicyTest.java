package ru.jeronimo701.webshelf;
public class HomeLivePolicyTest{
 static int n;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){
 String site="https://www.ozon.ru/",route="https://www.ozon.ru/my/orderlist/barcode?showItems=true";
 c(HomeLivePolicy.route(site,route));c(HomeLivePolicy.route(site,site));c(HomeLivePolicy.route(site,"https://www.ozon.ru/catalog/"));
 for(String bad:new String[]{"","about:blank","http://www.ozon.ru/","https://www.ozon.ru.evil.test/","https://m.ozon.ru/","https://finance.ozon.ru/","https://www.ozon.ru/login","https://www.ozon.ru/checkout","https://www.ozon.ru/my/payment","https://www.ozon.ru/my/orders?otp=123","https://www.ozon.ru/pay-card","https://www.ozon.ru/private","https://www.ozon.ru/cart","https://www.ozon.ru/path#auth","https://www.ozon.ru/path?token=abc","https://www.ozon.ru/path?code=abc"})c(!HomeLivePolicy.route(site,bad));
 c(!HomeLivePolicy.route("https://web.alfabank.ru/","https://web.alfabank.ru/"));c(!HomeLivePolicy.route("https://web.telegram.org/k/","https://web.telegram.org/k/"));c(!HomeLivePolicy.route("https://m.vk.com/","https://m.vk.com/im"));
 for(boolean explicit:new boolean[]{false,true})for(boolean isolated:new boolean[]{false,true})for(boolean external:new boolean[]{false,true})for(boolean nav:new boolean[]{false,true})for(boolean saved:new boolean[]{false,true})c(HomeLivePolicy.start(explicit,isolated,external,nav,saved,site,route)==(explicit&&isolated&&!external&&!nav&&saved));
 for(int height:new int[]{100,175,240,360,640,800,1024}){int panel=HomeLivePolicy.panelHeight(height,1);c(panel>0&&panel<=Math.max(1,height-24));}
 System.out.println("PASS "+n+" user-explicit live panel / strict same-origin path / denial / sizing checks");
 }
}
