package ru.jeronimo701.webshelf;
import java.util.*;
/** Curated public defaults only. No imported settings document, account data, URLs or custom scripts. */
final class DefaultProfile {
 static Map<String,Object> missing(Set<String> existing){Map<String,Object> values=new LinkedHashMap<>();values.put("homeLayout","shelf");values.put("controlsMode","bubble");values.put("bubbleX",0.9711752d);values.put("bubbleY",0.881076d);values.put("glassTransparency",18);values.put("glassDimming",50);values.put("cacheMb",128);for(String key:existing)values.remove(key);return values;}
 static boolean defaultOzonLocation(String url,boolean hasDecision){return !hasDecision&&"https://www.ozon.ru/".equals(url);}
 static boolean addOzonBank(boolean fresh){return fresh;}
}
