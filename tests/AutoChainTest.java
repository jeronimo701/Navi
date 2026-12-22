package ru.jeronimo701.webshelf;
public class AutoChainTest {
 public static void main(String[] args) {
 String site="https://www.ozon.ru/",a="body > div:nth-of-type(1) > a:nth-of-type(1)",b="body > button:nth-of-type(1)",kind="manual-1234abcd";int n=0;
 for(String good:new String[]{"/my/main","/my/orders","/my/order/12345","/profile","/catalog","/club/cards"}){assert Policies.autoNavRoute(site,good).equals(good);n++;}
 for(String bad:new String[]{"/delete","/purchase","/checkout","/my/orders?token=x","/my/orders?orderId=1","/my/code/12345","/my/orders#code","/some/unknown","//evil.com"}){assert Policies.autoNavRoute(site,bad).isEmpty():bad;n++;}
 assert Policies.validAutoChainStep(site,"/",a,kind,"@live","nav-link","/my/main");n++;
 assert Policies.validAutoChainStep(site,"/",a,kind,"/my/main","nav-link","/my/main");n++;
 assert !Policies.validAutoChainStep(site,"/",a,kind,"/my/orders","nav-link","/my/main");n++;
 assert !Policies.validAutoChainStep(site,"@live",a,kind,"@live","nav-link","/my/main");n++;
 assert !Policies.validAutoChainStep(site,"/",b,kind,"@live","nav-link","/my/main");n++;
 assert Policies.validAutoChainStep(site,"/",b,kind,"@live","show-barcode","");n++;
 assert !Policies.validAutoChainStep("https://example.com/","/",b,kind,"@live","show-barcode","");n++;
 assert Policies.validAutoChainStep("https://example.com/","/",b,kind,"@live","my-orders","");n++;
 assert !Policies.validAutoChainStep("https://online.mkb.ru/","/",b,kind,"@live","my-orders","");n++;
 assert !Policies.validAutoChainStep(site,"/",b,kind,"@live","pay","");n++;
 System.out.println("PASS "+n+" verified automatic route/label/negative policy checks");
 }
}
