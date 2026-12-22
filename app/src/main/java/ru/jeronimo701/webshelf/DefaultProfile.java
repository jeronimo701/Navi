package ru.jeronimo701.webshelf;
import java.util.*;
/** Curated public defaults only. No imported settings document, account data, URLs or custom scripts. */
final class DefaultProfile {
 static Map<String,Object> missing(Set<String> existing){Map<String,Object> values=new LinkedHashMap<>();values.put("homeLayout","shelf");values.put("controlsMode","bubble");values.put("bubbleX",0.9711752d);values.put("bubbleY",0.881076d);values.put("glassTransparency",18);values.put("glassDimming",50);values.put("cacheMb",128);for(String key:existing)values.remove(key);return values;}
 /** The explicit public profile applies only to a genuinely new installation. */
 static Map<String,Object> initialMissing(Set<String> existing,boolean fresh){if(!fresh)return missing(existing);Map<String,Object> values=new LinkedHashMap<>(missing(Collections.emptySet()));values.put("glassTransparency",65);values.put("clearBankCacheOnExit",true);values.put("theme","amber");values.put("themeFamily","amber");values.put("themeMode","system");values.put("glassStyle","matte");values.put("appGlass",18);values.put("faviconStyle","pastel");values.put("homePattern","geometry");values.put("homePatternStrength",10);values.put("sheetFraction",0.31048638d);values.put("settingsMode","advanced");values.put("homeDensity","balanced");values.put("folderContents","grid");values.put("homeHeader","accent");for(String key:existing)values.remove(key);return values;}
 static Map<String,Boolean> freshSubscriptions(){Map<String,Boolean> out=new LinkedHashMap<>();for(String id:new String[]{"ruadlist","fanboyannoyance","easylist","easyprivacy","adguardru","uboprivacy","bitblock","oldcookie"})out.put(id,"ruadlist".equals(id)||"fanboyannoyance".equals(id));return out;}
 static int groupRank(String id){int rank=Arrays.asList("market","work","loyalty","bank","other","social","road").indexOf(id);return rank<0?Integer.MAX_VALUE:rank;}
 static int siteRank(String group,String title){List<String> order;switch(group){case "market":order=Arrays.asList("Ozon","Wildberries","Яндекс Маркет");break;case "bank":order=Arrays.asList("Альфа-Банк","Т-Банк","МКБ","Озон Банк");break;case "loyalty":order=Arrays.asList("Магнит","Дикси","Пятёрочка","X5 Клуб · Пятёрочка и другие","Бристоль");break;default:return Integer.MAX_VALUE;}int rank=order.indexOf(title);return rank<0?Integer.MAX_VALUE:rank;}
 static boolean defaultOzonLocation(String url,boolean hasDecision){return !hasDecision&&"https://www.ozon.ru/".equals(url);}
 static boolean addOzonBank(boolean fresh){return fresh;}
}
