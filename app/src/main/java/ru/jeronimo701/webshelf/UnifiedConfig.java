package ru.jeronimo701.webshelf;
import org.json.*;import java.util.*;import java.io.*;import java.nio.charset.StandardCharsets;import java.net.URI;
/** Portable configuration only; never reads browser storage or GM values. */
final class UnifiedConfig {
 static final Set<String> TOP=new HashSet<>(Arrays.asList("sites","scripts","groups","appIcon","appTitle","appGlass","bubbleX","bubbleY","cacheMb","clearBankCacheOnExit","controlsMode","fetchIcons","filterSubscriptions","filters","folderContents","glassDimming","glassTransparency","homeArrow","homeDensity","homeHeader","homeLayout","presetVersion","reducedMotion","sheetFraction","theme"));
 static final Set<String> SITE=new HashSet<>(Arrays.asList("id","title","url","icon","color","enabled","block","allowScripts","group","loginUrl","bankExternal","bankMode","controlsMode","cosmeticRules","cosmeticEnabled","quickActions","quickEnabled","quickPinnedId","extraQuickMode","isolatedProfile","siteDark","smsLogin","askCamera","askMicrophone","askLocation","drawerMode","drawerModeExplicit"));
 static final Set<String> SCRIPT=new HashSet<>(Arrays.asList("id","title","code","source","enabled"));
 static final Set<String> GROUP=new HashSet<>(Arrays.asList("id","title","enabled","external"));
 static void only(JSONObject j,Set<String> keys){Iterator<String> it=j.keys();while(it.hasNext())if(!keys.contains(it.next()))it.remove();}
 static void id(String s,Set<String> ids)throws IOException{if(!s.matches("[A-Za-z0-9._-]{1,80}")||!ids.add(s))throw new IOException("id");}
 static boolean url(String s){try{URI u=new URI(s);if(!Policies.validUrl(s)||s.length()>2048)return false;String raw=(String.valueOf(u.getPath())+"?"+String.valueOf(u.getQuery())+"#"+String.valueOf(u.getFragment())).toLowerCase(Locale.ROOT);return !raw.matches(".*(?:token|secret|password|passwd|authorization|session|otp|credential|(?:[?&#]|^)code=).*");}catch(Exception e){return false;}}
 static JSONObject validate(byte[] bytes,boolean restore)throws Exception{
  if(bytes.length>UnifiedBackup.MAX_META)throw new IOException("config limit");JSONObject j=new JSONObject(new String(bytes,StandardCharsets.UTF_8));only(j,TOP);
  JSONArray sites=j.getJSONArray("sites"),scripts=j.getJSONArray("scripts"),groups=j.getJSONArray("groups");if(sites.length()>200||scripts.length()>100||groups.length()>200||j.optInt("presetVersion")!=4)throw new IOException("configuration version/size");
  Set<String> groupIds=new HashSet<>(),siteIds=new HashSet<>(),scriptIds=new HashSet<>();
  for(int n=0;n<groups.length();n++){JSONObject g=groups.getJSONObject(n);only(g,GROUP);id(g.getString("id"),groupIds);if(g.getString("title").length()>160)throw new IOException("group");}
  if(!groupIds.contains("bank")||!groupIds.contains("other"))throw new IOException("groups");
  for(int n=0;n<sites.length();n++){JSONObject s=sites.getJSONObject(n);only(s,SITE);PrivateActions.strip(s);id(s.getString("id"),siteIds);if(!url(s.getString("url"))||s.getString("title").length()>200||!groupIds.contains(s.optString("group")))throw new IOException("site");String login=s.optString("loginUrl");if(!login.isEmpty()&&(!url(login)||!Policies.validLoginUrl(login,s.getString("url"))))throw new IOException("login URL");if(!login.isEmpty())s.put("loginUrl",Policies.rememberedLoginUrl(s.getString("url"),login,false));if(restore)s.put("extraQuickMode",false);}
  for(int n=0;n<scripts.length();n++){JSONObject s=scripts.getJSONObject(n);only(s,SCRIPT);id(s.getString("id"),scriptIds);if(s.getString("code").getBytes(StandardCharsets.UTF_8).length>524288||s.getString("title").length()>400)throw new IOException("script");if(restore)s.put("enabled",false);}
  if(j.optString("filters").length()>4000000)throw new IOException("filters");return j;
 }
 static Map<String,JSONObject> eligible(JSONObject config)throws Exception{
  Map<String,JSONObject> result=new LinkedHashMap<>();Set<String> external=new HashSet<>();external.add("bank");JSONArray groups=config.getJSONArray("groups"),sites=config.getJSONArray("sites");for(int i=0;i<groups.length();i++){JSONObject g=groups.getJSONObject(i);if(g.optBoolean("external"))external.add(g.getString("id"));}
  for(int i=0;i<sites.length();i++){JSONObject s=sites.getJSONObject(i);String u=s.getString("url"),l=s.optString("loginUrl");if(l.isEmpty())l=u;if(VaultPolicy.allowed(u,l,external.contains(s.optString("group")))){String origin=VaultPolicy.origin(u);result.put(VaultPolicy.record(s.getString("id"),origin),s);}}
  return result;
 }
}
