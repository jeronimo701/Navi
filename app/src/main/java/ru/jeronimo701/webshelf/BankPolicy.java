package ru.jeronimo701.webshelf;
import java.net.URI;import java.util.*;
/** Exact first-party banking entrances only; not a general browsing policy. */
final class BankPolicy {
 static final class Entry{final String title,origin,path,source;Entry(String title,String host,String path,String source){this.title=title;this.origin="https://"+host;this.path=path;this.source=source;}String url(){return origin+path;}}
 static final List<Entry> CATALOG=Collections.unmodifiableList(Arrays.asList(
  new Entry("Альфа-Банк","web.alfabank.ru","/","https://alfabank.ru/cert/"),
  new Entry("Т-Банк","www.tbank.ru","/login/","https://www.tbank.ru/bank/help/interfaces/online-banking/start/enter/"),
  new Entry("МКБ","online.mkb.ru","/","https://mkb.ru/mobile"),
  new Entry("Точка","i.tochka.com","/bank/","https://tochka.com/knowledge/news/kak-zayti-v-lichnyy-kabinet-tochka-banka-esli-brauzer-vydayot-oshibku-vashe-podklyuchenie-ne-zashchishcheno/"),
  new Entry("Райффайзен","online.raiffeisen.ru","/","https://www.raiffeisen.ru/disclaimer/"),
  new Entry("Сбер","online.sberbank.ru","/","https://www.sberbank.ru/retail/ru/person/help/dist_services_faq/1602"),
  new Entry("ВТБ","online.vtb.ru","/","https://www.vtb.ru/personal/online-servisy/vtb-online-web-login/"),
  new Entry("Газпромбанк","ib.online.gpb.ru","/","https://www.gazprombank.ru/personal/page/online-bank/"),
  new Entry("ПСБ","ib2.psbank.ru","/","https://www.psbank.ru/bank/faq"),
  new Entry("Россельхозбанк","online.rshb.ru","/","https://www.rshb.ru/natural/authorization-instructions"),
  new Entry("Совкомбанк","halvacard.ru","/lk2","https://sovcombank.ru/help/articles/person/bankovskie-karty/internet-banking-v-sovkombanke-polzuites-finansami-legko"),
  new Entry("Банк Санкт-Петербург","pwa.bspb.ru","/","https://www.bspb.ru/retail/ibank"),
  new Entry("Уралсиб","online.uralsib.ru","/login","https://www.uralsib.ru/faq/personal/uralsib-onlayn/bezopasnost/osnovnye-pravila-finansovoy-bezopasnosti-pri-rabote-s-onlayn-bankom"),
  new Entry("Ак Барс","online.akbars.ru","/","https://online.akbars.ru/documents/AK%20BARS%20Online%20rules.pdf"),
  new Entry("ОТП Банк","online.otpbank.ru","/","https://www.otpbank.ru/online/security/"),
  new Entry("Ренессанс","ib.rencredit.ru","/#/login","https://rencredit.ru/loans/kreditniy-kalkulyator/"),
  new Entry("Абсолют Банк","online.absolutbank.ru","/","https://absolutbank.ru/personal/online-servisy/absolyut-online/"),
  new Entry("УБРиР","i.ubrr.ru","/","https://www.ubrr.ru/chastnym-klientam/servisy/rabotosposobnost-mobilnogo-prilozheniya-dlya-fizicheskih-lic-vosstanovlena"),
  new Entry("Синара","ib.sinara.ru","/","https://sinara.ru/chastnym-licam/install-app"),
  new Entry("WB Банк","online.wb-bank.ru","/","https://wb-bank.ru/uz/security"),
  new Entry("МТС Банк","personalbank.ru","/","https://www.mtsbank.ru/upload/content/chastnielica/distantservice/internetbanking/MTSBank_internetbank_security.pdf"),
  new Entry("Авангард","www.avangard.ru","/rus/private/internetserv/","https://www.avangard.ru/rus/private/internetserv/"),
  new Entry("Банк ДОМ.РФ","my.domrfbank.ru","/","https://domrfbank.ru/upload/dbo_conditions_fl.pdf"),
  new Entry("Озон Банк","finance.ozon.ru","/","https://www.cbr.ru/finorg/foinfo/?id=2000000261279")));
 static final Set<String> OFFICIAL;
 static final Map<String,String> ALIASES;
 static final Set<String> PROTECTED_SUFFIXES;
 static{Set<String> exact=new LinkedHashSet<>(),suffixes=new HashSet<>(Arrays.asList("gazprombank.ru","sovcombank.ru","mtsbank.ru"));for(Entry e:CATALOG){exact.add(e.origin);String h=e.origin.substring(8);if(h.equals("finance.ozon.ru"))continue;String[] pieces=h.split("\\.");suffixes.add(pieces[pieces.length-2]+"."+pieces[pieces.length-1]);}OFFICIAL=Collections.unmodifiableSet(exact);PROTECTED_SUFFIXES=Collections.unmodifiableSet(suffixes);Map<String,String> alias=new LinkedHashMap<>();alias.put("https://private.auth.alfabank.ru","https://web.alfabank.ru");alias.put("https://tbank.ru","https://www.tbank.ru");alias.put("https://id.tbank.ru","https://www.tbank.ru");alias.put("https://sso.ozon.ru","https://finance.ozon.ru");ALIASES=Collections.unmodifiableMap(alias);}
 static boolean protectedHost(String host){if(host==null)return false;if(host.equals("finance.ozon.ru")||host.equals("sso.ozon.ru"))return true;for(String suffix:PROTECTED_SUFFIXES)if(host.equals(suffix)||host.endsWith("."+suffix))return true;return false;}
 static String httpsOrigin(String url){try{URI u=new URI(url);if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null||u.getRawUserInfo()!=null||(u.getPort()!=-1&&u.getPort()!=443)||url.length()>8192)return "";return "https://"+u.getHost().toLowerCase(Locale.ROOT);}catch(Exception e){return "";}}
 static String origin(String url){String o=httpsOrigin(url);return OFFICIAL.contains(o)?o:ALIASES.getOrDefault(o,"");}
 // The native header is the actual allowed origin, not merely the canonical bank identity.
 static String navigationOrigin(String bank,String url){return allowed(bank,url)?httpsOrigin(url):"";}
 static final int WAIT=0,SHOW=1,REJECT=2;
 static boolean transientBlank(String url){return url==null||url.isEmpty()||"about:blank".equals(url);}
 static boolean sameDocument(String a,String b){try{URI x=new URI(a),y=new URI(b);String xp=x.getRawPath(),yp=y.getRawPath();if(xp==null||xp.isEmpty())xp="/";if(yp==null||yp.isEmpty())yp="/";return httpsOrigin(a).equals(httpsOrigin(b))&&xp.equals(yp)&&Objects.equals(x.getRawQuery(),y.getRawQuery());}catch(Exception e){return false;}}
 static int pageEvent(String bank,String callback,String current){if(transientBlank(current))return WAIT;if(!allowed(bank,current))return REJECT;if(transientBlank(callback)||!allowed(bank,callback)||!sameDocument(callback,current))return WAIT;return SHOW;}
 static String entrance(String url){String o=origin(url);for(Entry entry:CATALOG)if(entry.origin.equals(o))return entry.url();return "";}
 static boolean allowed(String officialOrigin,String url){return OFFICIAL.contains(officialOrigin)&&officialOrigin.equals(origin(url));}
 // Android SslError constants 0..5, no raw URL or certificate subject printed.
 static String sslReason(int code){switch(code){case 0:return "Сертификат ещё не действует. Проверьте дату устройства.";case 1:return "Срок действия сертификата истёк.";case 2:return "Имя сервера не соответствует сертификату.";case 3:return "Цепочка сертификата не доверена Android/WebView.";case 4:return "Некорректная дата сертификата. Проверьте часы устройства.";case 5:return "Сертификат недействителен.";default:return "Причина не уточнена компонентом WebView.";}}
 static String mode(String requested,boolean legacyExternal){return Arrays.asList("internal","customtab","external").contains(requested)?requested:legacyExternal?"external":"internal";}
 static boolean isolatedAvailable(int sdk){return sdk>=28;}
}
