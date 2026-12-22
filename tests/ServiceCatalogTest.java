package ru.jeronimo701.webshelf;
import java.util.*;
public class ServiceCatalogTest{
 static int n;static void c(boolean ok){if(!ok)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){
  for(boolean saved:new boolean[]{false,true})for(boolean pending:new boolean[]{false,true})c(ServiceCatalog.showWelcome(saved,pending)==(!saved||pending));
  Set<String> urls=new HashSet<>(),origins=new HashSet<>();int banks=0,ready=0,x5=0,bristol=0,pyat=0;
  for(ServiceCatalog.Entry e:ServiceCatalog.ENTRIES){
   c(urls.add(e.url));c(origins.add(Policies.origin(e.url)));c(Policies.validUrl(e.url));c(ServiceCatalog.GROUPS.contains(e.group));c(e.matches(""));c(e.matches(e.title.toUpperCase(Locale.ROOT)));c(e.matches(ServiceCatalog.groupName(e.group)));c(!e.matches("unrelated.example"));c(ServiceCatalog.sameService(e,e.url));c(!ServiceCatalog.sameService(e,"https://evil.example/"));
   if(e.ready)ready++;
   if(e.group.equals("bank")){banks++;c(!e.scripts);c(Policies.officialBank(e.url));}
   if(e.url.equals("https://x5club.ru/")){x5++;c(e.group.equals("loyalty"));c(e.matches("ПЯТЁРОЧКА"));c(!e.scripts);c(!e.ready);}
   if(e.url.equals("https://5ka.ru/")){pyat++;c(e.title.equals("Пятёрочка"));c(e.ready);c(!e.scripts);c(!ServiceCatalog.sameService(e,"https://x5club.ru/"));c(Policies.publicIconOrigin(e.url));}
   if(e.url.equals("https://bristol.ru/")){bristol++;c(e.group.equals("loyalty"));c(!e.scripts);}
   if(e.title.equals("Т-Банк"))c(ServiceCatalog.sameService(e,"https://id.tbank.ru/"));
  }
  c(banks==BankPolicy.CATALOG.size());c(ready==18);c(x5==1);c(bristol==1);c(pyat==1);c(!Policies.publicIconOrigin("https://5ka.ru.evil.example/"));c(!Policies.publicIconOrigin("http://5ka.ru/"));for(String glyph:ServiceCatalog.GLYPHS)c(ServiceCatalog.glyph(glyph).equals(glyph));c(ServiceCatalog.glyph("🐈").equals("🐈"));c(ServiceCatalog.glyph("hello").isEmpty());c(ServiceCatalog.glyph("x\ny").isEmpty());c(ServiceCatalog.glyph(null).isEmpty());
  System.out.println("PASS "+n+" service catalogue, search, migration and glyph policy checks");
 }
}
