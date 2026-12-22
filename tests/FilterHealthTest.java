package ru.jeronimo701.webshelf;
public class FilterHealthTest{
 static int n;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){long now=1800000000000L,old=now-FilterHealth.FRESH_MS-1;
 c(FilterHealth.state(FilterCatalog.OFF,true,now,now,"",false,now).equals(FilterHealth.OFF));
 c(FilterHealth.state(FilterCatalog.OFF,false,0,now,"HTTP 503",false,now).equals(FilterHealth.OFF));
 c(FilterHealth.state(FilterCatalog.ACTIVE,true,now,now,"",true,now).equals(FilterHealth.BUSY));
 c(FilterHealth.state(FilterCatalog.ACTIVE,true,now,now,"",false,now).equals(FilterHealth.FRESH));
 c(FilterHealth.state(FilterCatalog.ACTIVE,true,old,old,"",false,now).equals(FilterHealth.STALE));
 c(FilterHealth.state(FilterCatalog.ACTIVE,true,0,0,"",false,now).equals(FilterHealth.STALE));
 c(FilterHealth.state(FilterCatalog.ACTIVE,true,now+3600001,now,"",false,now).equals(FilterHealth.STALE));
 c(FilterHealth.state(FilterCatalog.ACTIVE,true,old,now,"HTTP 503",false,now).equals(FilterHealth.ERROR));
 c(FilterHealth.state(FilterCatalog.MISSING,false,0,now,"HTTP 503",false,now).equals(FilterHealth.ERROR));
 c(FilterHealth.state(FilterCatalog.ACTIVE,true,now,old,"HTTP 503",false,now).equals(FilterHealth.FRESH));
 c(FilterHealth.state(FilterCatalog.MISSING,false,0,0,"",false,now).equals(FilterHealth.MISSING));
 c(FilterHealth.state(FilterCatalog.LIMIT,true,now,now,"",false,now).equals(FilterHealth.LIMIT));
 c(FilterHealth.state(FilterCatalog.INCLUDED,false,0,0,"",false,now).equals(FilterHealth.INCLUDED));
 c(FilterHealth.label(FilterHealth.ERROR,true).contains("прежняя копия"));c(FilterHealth.label(FilterHealth.ERROR,false).contains("Не работает"));c(FilterHealth.label(FilterHealth.OFF,true).contains("Не активирован"));
 c(FilterHealth.safeError("HTTP 503").equals("HTTP 503"));c(FilterHealth.safeError("https://secret.example/a").equals("Сеть или TLS"));c(FilterHealth.safeError("Неверный формат фильтра").equals("Неверный формат фильтра"));c(FilterHealth.safeError(null).equals("Сеть или TLS"));
 for(String mode:new String[]{"dark","light","amoled","amber","lavender","sand","mint","system"})for(boolean system:new boolean[]{false,true}){ThemeColors p=ThemeColors.get(mode,system);for(int trans=0;trans<=30;trans+=5)for(String state:new String[]{FilterHealth.BUSY,FilterHealth.OFF,FilterHealth.MISSING,FilterHealth.STALE,FilterHealth.FRESH,FilterHealth.ERROR,FilterHealth.LIMIT,FilterHealth.INCLUDED}){int actual=ThemeColors.over(ThemeColors.appSurface(p.panel,p.ink,p.muted,p.accent,trans),p.bg);c(ThemeColors.contrast(FilterHealth.color(state,p,trans),actual)>=4.5);c(!FilterHealth.label(state,true).isEmpty());}}
 System.out.println("PASS "+n+" filter freshness, error categories, activation and per-theme contrast checks");}
}
