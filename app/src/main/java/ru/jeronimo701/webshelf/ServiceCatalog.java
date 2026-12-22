package ru.jeronimo701.webshelf;
import java.util.*;
/** Public, opt-in preset catalogue. It never mutates the user's active configuration. */
final class ServiceCatalog {
 static final class Entry {
  final String title,url,group,icon;final int color;final boolean scripts,ready;
  Entry(String title,String url,String group,String icon,int color,boolean scripts,boolean ready){this.title=title;this.url=url;this.group=group;this.icon=icon;this.color=color;this.scripts=scripts;this.ready=ready;}
  boolean matches(String query){return (title+" "+url+" "+groupName(group)).toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));}
 }
 static final List<String> GROUPS=Collections.unmodifiableList(Arrays.asList("market","work","bank","loyalty","social","road","other"));
 static String groupName(String group){switch(group){case "market":return "Маркетплейсы";case "work":return "Работа";case "bank":return "Банки";case "loyalty":return "Лояльность";case "social":return "Соцсети";case "road":return "Дорога";default:return "Другое";}}
 static final List<Entry> ENTRIES;
 static {
  ArrayList<Entry> a=new ArrayList<>();
  a.add(new Entry("Ozon","https://www.ozon.ru/","market","O",0xff2566ff,true,true));
  a.add(new Entry("Wildberries","https://www.wildberries.ru/","market","W",0xffb93aae,true,true));
  a.add(new Entry("Яндекс Маркет","https://market.yandex.ru/","market","Я",0xfff4bf37,true,true));
  a.add(new Entry("POScenter Files","https://fs.poscenter.org/","work","P",0xff6fa7a7,true,true));
  for(BankPolicy.Entry b:BankPolicy.CATALOG){boolean ready=Arrays.asList("Альфа-Банк","Т-Банк","МКБ","Озон Банк").contains(b.title);a.add(new Entry(b.title,b.url(),"bank",b.title.substring(0,1),0xffad9fd4,false,ready));}
  a.add(new Entry("Магнит","https://my.magnit.ru/","loyalty","М",0xffe62831,false,true));
  a.add(new Entry("Дикси","https://dixy.ru/club/","loyalty","Д",0xfff47924,false,true));
  a.add(new Entry("Пятёрочка","https://5ka.ru/","loyalty","5",0xffe63b35,false,true));
  a.add(new Entry("X5 Клуб · Пятёрочка и другие","https://x5club.ru/","loyalty","X5",0xffe63b35,false,false));
  a.add(new Entry("Бристоль","https://bristol.ru/","loyalty","Б",0xffe44f42,false,true));
  a.add(new Entry("Telegram Web K","https://web.telegram.org/k/","social","✈",0xff2598d2,true,true));
  a.add(new Entry("ВКонтакте","https://m.vk.com/","social","VK",0xff087af2,true,true));
  a.add(new Entry("Метро Москвы","https://transport.mos.ru/metro/map","road","М",0xffd44141,false,true));
  a.add(new Entry("Туту · электрички","https://www.tutu.ru/prigorod/","road","Т",0xff2e5599,false,true));
  a.add(new Entry("Nakarte","https://nakarte.me/#m=11/55.72730/37.70542&l=O","road","N",0xff396c56,false,true));
  a.add(new Entry("РЖД","https://ticket.rzd.ru/main","road","Р",0xffbd2528,false,true));
  ENTRIES=Collections.unmodifiableList(a);
 }
 static boolean showWelcome(boolean hadConfiguration,boolean pending){return !hadConfiguration||pending;}
 static boolean sameService(Entry entry,String url){String a=Policies.origin(entry.url),b=Policies.origin(url);return !a.isEmpty()&&(a.equals(b)||"bank".equals(entry.group)&&!BankPolicy.origin(entry.url).isEmpty()&&BankPolicy.origin(entry.url).equals(BankPolicy.origin(url)));}
 static final String[] GLYPHS={"★","♥","⌂","☰","▦","▤","◆","●","✿","✈","☕","♪","5","О","М","Д","Б","Я","VK","WB","N","P","₽","✓"};
 static String glyph(String input){if(input==null)return "";String value=input.trim();return value.codePointCount(0,value.length())<=4&&!value.matches("(?s).*[\\p{Cntrl}].*")?value:"";}
}
