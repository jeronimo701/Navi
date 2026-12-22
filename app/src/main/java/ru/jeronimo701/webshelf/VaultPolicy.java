package ru.jeronimo701.webshelf;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
final class VaultPolicy {
 static final Set<String> ORIGINS=Collections.unmodifiableSet(new HashSet<>(Arrays.asList("https://www.ozon.ru","https://www.wildberries.ru","https://market.yandex.ru","https://web.telegram.org","https://m.vk.com","https://my.magnit.ru","https://dixy.ru")));
 static String origin(String raw){try{URI u=new URI(raw);String h=u.getHost();if(!"https".equalsIgnoreCase(u.getScheme())||h==null||u.getRawUserInfo()!=null||!(u.getPort()==-1||u.getPort()==443))return "";return "https://"+h.toLowerCase(Locale.ROOT);}catch(Exception e){return "";}}
 static boolean allowed(String site,String login,boolean external){String o=origin(site);return !external&&ORIGINS.contains(o)&&o.equals(origin(login));}
 static boolean canFill(String site,String login,String page,boolean external,boolean cleanLogin,boolean committed){return cleanLogin&&committed&&allowed(site,login,external)&&origin(site).equals(origin(page));}
 static String record(String id,String origin){if(id==null||!id.matches("[A-Za-z0-9_-]{1,80}")||!ORIGINS.contains(origin))throw new IllegalArgumentException();try{byte[] b=MessageDigest.getInstance("SHA-256").digest((id+"\n"+origin).getBytes(StandardCharsets.UTF_8));StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(Locale.ROOT,"%02x",x&255));return s.toString();}catch(Exception e){throw new IllegalStateException();}}
 static void validate(String login,String password,boolean sms){if(login==null||login.isEmpty()||login.length()>256||login.indexOf('\0')>=0||password==null||password.length()>1024||password.indexOf('\0')>=0||sms&&!password.isEmpty()||!sms&&password.isEmpty()||sms&&!login.matches("[+0-9 ()-]{5,40}"))throw new IllegalArgumentException();}
}
