package ru.jeronimo701.webshelf;
final class ThemeFamilyPolicy{
 static final String[][] FAMILIES={{"neutral","Нейтральная"},{"gray","Серая"},{"lavender","Лаванда"},{"mint","Мята"},{"sand","Песочная"},{"amber","Карбон и янтарь"},{"amoled","AMOLED"},{"eink","E-Ink"}};
 static final String[][] MODES={{"light","Светлая"},{"dark","Тёмная"},{"system","Как в системе"}};
 static boolean contains(String[][] values,String s){for(String[] a:values)if(a[0].equals(s))return true;return false;}
 static boolean validFamily(String s){return contains(FAMILIES,s);}
 static boolean validMode(String s){return contains(MODES,s);}
 static String family(String saved,String legacy){if(validFamily(saved))return saved;if(legacy.startsWith("gray_"))return "gray";if(legacy.startsWith("eink_"))return "eink";if(legacy.startsWith("mint"))return "mint";if(legacy.startsWith("lavender"))return "lavender";if(legacy.startsWith("sand"))return "sand";if(legacy.startsWith("amber"))return "amber";if("amoled".equals(legacy))return legacy;return "neutral";}
 static String mode(String saved,String legacy){if(validMode(saved))return saved;if("system".equals(legacy))return "system";if(legacy.endsWith("_light")||"light".equals(legacy)||"mint".equals(legacy)||"lavender".equals(legacy)||"sand".equals(legacy))return "light";return "dark";}
 static String effective(String family,String mode,boolean systemLight){boolean l="light".equals(mode)||"system".equals(mode)&&systemLight;switch(family){case "gray":return l?"gray_light":"gray_dark";case "eink":return l?"eink_light":"eink_dark";case "amoled":return "amoled";case "mint":case "lavender":case "sand":return l?family:family+"_dark";case "amber":return l?"amber_light":"amber";default:return l?"light":"dark";}}
 static String label(String family,String mode){String f=family,m=mode;for(String[] a:FAMILIES)if(a[0].equals(family))f=a[1];for(String[] a:MODES)if(a[0].equals(mode))m=a[1];return family.equals("amoled")?f:f+" · "+m;}
}
