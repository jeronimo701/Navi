package ru.jeronimo701.webshelf;
public class VisualChainTest{
 static int n=0;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){String site="https://example.com/",manual="manual-1234abcd",div="body > div:nth-of-type(1) > svg:nth-of-type(1)",a="body > div:nth-of-type(1) > a:nth-of-type(1)";
 for(String p:new String[]{"","catalog","category/office-supplies","news/index.html"})c(Policies.visualChainRoute(site,site+p).equals("/"+p));
 for(String p:new String[]{"login","payment","profile","account","orders","checkout","catalog/12345","catalog/abcdef0123456789abcd0123456789ab","catalog?token=sample","catalog#secret","catalog?tab=public","catalog/session","confirm","delete","logout","catalog/../other","chat","private"})c(Policies.visualChainRoute(site,site+p).isEmpty());
 c(Policies.visualChainRoute(site,"https://evil.com/catalog").isEmpty());c(Policies.visualChainRoute("https://web.alfabank.ru/","https://web.alfabank.ru/").isEmpty());
 c(Policies.visualChainRoute("https://web.telegram.org/","https://web.telegram.org/k/").isEmpty());
 for(String[] pair:new String[][]{{"https://www.wildberries.ru","/lk/myorders"},{"https://my.magnit.ru","/club/cards"},{"https://market.yandex.ru","/my/orders"},{"https://www.ozon.ru","/my/main"}}){c(Policies.visualChainRoute(pair[0]+"/",pair[0]+pair[1]).equals(pair[1]));c(Policies.validVisualChainStep(pair[0]+"/",pair[1],div,manual,pair[1]));}
 c(Policies.validVisualChainStep(site,"/",a,"nav-link","/catalog"));c(!Policies.validVisualChainStep(site,"/",div,"nav-link","/catalog"));c(!Policies.validVisualChainStep(site,"/",a,"nav-link","/"));c(Policies.validVisualChainStep(site,"/catalog",div,manual,"/catalog"));
 c(!Policies.validVisualChainStep(site,"/",a,"profile","/catalog"));c(Policies.validVisualChainStep("https://www.ozon.ru/","/",a,"profile","/my/main"));c(!Policies.validVisualChainStep(site,"/",a,"nav-link","/checkout"));c(Policies.validVisualChainStep(site,"/",div,manual,"/catalog/12345"));
 System.out.println("PASS "+n+" visual chain named route, scope and legacy checks");
 }
}
