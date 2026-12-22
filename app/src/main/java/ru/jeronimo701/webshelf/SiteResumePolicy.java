package ru.jeronimo701.webshelf;
import java.net.URI;import java.util.Locale;
/** Persistent resume accepts ordinary same-origin public paths only, unlike an in-memory return. */
final class SiteResumePolicy {
 static final int MAX_SCROLL_DP=30000;
 static String path(String base,String url){
  try{if(!Policies.validUrl(base)||!Policies.validUrl(url)||Policies.bankOrigin(base)||Policies.bankOrigin(url)||!Policies.origin(base).equals(Policies.origin(url))||Policies.privateGmArea(url)||Policies.authLike(url)||!Policies.visualLivePage(base,url))return "";URI u=URI.create(url);
   if(u.getRawQuery()!=null||u.getRawFragment()!=null||u.getRawUserInfo()!=null)return "";String p=u.getRawPath();if(p==null||p.isEmpty())p="/";if(p.length()>1024||!p.matches("/[A-Za-z0-9._~/-]*")||p.contains("//"))return "";for(String seg:p.split("/")){String lower=seg.toLowerCase(Locale.ROOT);if(seg.equals(".")||seg.equals("..")||seg.matches("[A-Za-z0-9]{24,}")||seg.matches("[0-9]{12,}")||lower.matches(".*(?:order|checkout|payment|auth|login|token|session|private|barcode|profile|account|basket|receipt|purchase|confirm|secret|logout|signup|signin|wallet|balance|personal|notification|message|otp|verify|credential|password).*")||lower.matches("(?:my|me|user|users|qr|card|cards|cart|bank|pay|chat|mail|code|codes|settings|cabinet|lk)"))return "";}return p;
  }catch(Exception e){return "";}
 }
 static String target(String base,String savedOrigin,String savedPath){if(savedPath==null||savedPath.isEmpty()||savedOrigin==null||!savedOrigin.equals(Policies.origin(base)))return "";String url=savedOrigin+savedPath;return savedPath.equals(path(base,url))?url:"";}
 static int scroll(int dp){return Math.max(0,Math.min(MAX_SCROLL_DP,dp));}
 static int restored(int want,int content,int viewport){return Math.max(0,Math.min(want,Math.max(0,content-viewport)));}
}
