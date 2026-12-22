package ru.jeronimo701.webshelf;
import java.net.URI;
import java.util.Locale;
import java.text.Normalizer;
/** Explicit browser downloads only; no auth, banking, dynamic codes or ambient cross-origin cookies. */
final class DownloadPolicy {
 static final long MAX_BYTES=512L*1024*1024, RESERVE_BYTES=64L*1024*1024;
 private static boolean ordinaryUrl(String url,boolean file){try{
  if(url==null||url.length()>8192||!Policies.validUrl(url)||Policies.bankOrigin(url)||Policies.authLike(url))return false;
  URI u=URI.create(url);if(file&&u.getRawFragment()!=null)return false;
  String path=String.valueOf(u.getPath())+"#"+String.valueOf(u.getFragment());path=path.toLowerCase(Locale.ROOT);String q=String.valueOf(u.getQuery()).toLowerCase(Locale.ROOT);
  return !path.matches(".*(?:/checkout|/payment|/pay-card|/bank|/cart|/confirm|/submit|/delete|/remove|/logout|/buy|/otp|/barcode|/qrcode|/qr-code|/pickup-code|/credential|/login|/signin|/auth|/password|/captcha).*")&&!q.matches(".*(?:^|[&;])(?:otp|password|passwd|code|pin|payment|cardnumber|captcha)=[^&;]*.*");
 }catch(Exception e){return false;}}
 static boolean target(String url){return ordinaryUrl(url,true);}
 static boolean page(String site,String page,boolean login,boolean bank,boolean clean){return !login&&!bank&&!clean&&Policies.validUrl(site)&&!Policies.bankOrigin(site)&&ordinaryUrl(page,false)&&!Policies.privateGmArea(page)&&Policies.origin(site).equals(Policies.origin(page));}
 static boolean sessionAllowed(String site,String page,String url){return page(site,page,false,false,false)&&target(url)&&Policies.origin(site).equals(Policies.origin(url));}
 static String redirect(String initial,String previous,String location){try{if(location==null||location.length()>8192)return "";URI next=URI.create(previous).resolve(location);String n=next.toString();return target(n)&&Policies.origin(initial).equals(Policies.origin(n))?n:"";}catch(Exception e){return "";}}
 static String filename(String raw){String n=raw==null?"":Normalizer.normalize(raw,Normalizer.Form.NFKC);n=n.replaceAll("[\\p{Cntrl}\\p{Cf}\\\\/:*?\042<>|]","_").replaceAll("^[.\\s]+|[.\\s]+$","").trim();if(n.isEmpty())return "download.bin";String stem=n.split("\\.",2)[0];if(stem.matches("(?i)CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]"))n="_"+n;if(n.codePointCount(0,n.length())>120){int dot=n.lastIndexOf('.');String suffix=dot>0&&n.length()-dot<=15?n.substring(dot):"";n=n.substring(0,n.offsetByCodePoints(0,120-suffix.codePointCount(0,suffix.length())))+suffix;}return n;}
 static String mime(String raw){if(raw==null)return "application/octet-stream";String m=raw.split(";",2)[0].trim().toLowerCase(Locale.ROOT);return m.matches("[a-z0-9][a-z0-9.+_-]{0,80}/[a-z0-9][a-z0-9.+_-]{0,80}")?m:"application/octet-stream";}
 static String header(String raw,int max){if(raw==null||raw.length()>max||raw.indexOf('\r')>=0||raw.indexOf('\n')>=0||raw.indexOf('\0')>=0)return "";return raw;}
}
