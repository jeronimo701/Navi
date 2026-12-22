package ru.jeronimo701.webshelf;
import org.json.*;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.security.KeyStore;
import java.nio.charset.StandardCharsets;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
/** Device-only authenticated quick action records. Portable backups omit these entirely. */
final class PrivateActions {
 static final String ALIAS="navi.private.actions.v1";
 static javax.crypto.SecretKey key(boolean create)throws Exception{KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);java.security.Key k=ks.getKey(ALIAS,null);if(k!=null)return (javax.crypto.SecretKey)k;if(!create)throw new java.io.IOException();KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build());return g.generateKey();}
 static String aad(JSONObject site,String id){return site.optString("id")+"\n"+Policies.origin(site.optString("url"))+"\n"+id;}
 static JSONObject seal(JSONObject data)throws Exception{JSONObject copy=new JSONObject(data.toString());JSONArray sites=copy.getJSONArray("sites");for(int i=0;i<sites.length();i++){JSONObject site=sites.getJSONObject(i);JSONArray actions=site.optJSONArray("quickActions");if(actions==null)continue;for(int j=0;j<actions.length();j++){JSONObject a=actions.getJSONObject(j);if(!a.optBoolean("privateVisual"))continue;String id=a.getString("id");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key(true));c.updateAAD(aad(site,id).getBytes(StandardCharsets.UTF_8));byte[] encrypted=c.doFinal(a.toString().getBytes(StandardCharsets.UTF_8));actions.put(j,new JSONObject().put("id",id).put("privateVisual",true).put("iv",Base64.encodeToString(c.getIV(),Base64.NO_WRAP)).put("sealed",Base64.encodeToString(encrypted,Base64.NO_WRAP)));}}return copy;}
 static void unlock(JSONObject data)throws Exception{JSONArray sites=data.getJSONArray("sites");for(int i=0;i<sites.length();i++){JSONObject site=sites.getJSONObject(i);JSONArray actions=site.optJSONArray("quickActions");if(actions==null)continue;for(int j=actions.length()-1;j>=0;j--){JSONObject a=actions.optJSONObject(j);if(a==null||!a.optBoolean("privateVisual"))continue;try{String id=a.getString("id");if(a.optString("sealed").length()>100000)throw new java.io.IOException();Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(false),new GCMParameterSpec(128,Base64.decode(a.getString("iv"),Base64.NO_WRAP)));c.updateAAD(aad(site,id).getBytes(StandardCharsets.UTF_8));JSONObject plain=new JSONObject(new String(c.doFinal(Base64.decode(a.getString("sealed"),Base64.NO_WRAP)),StandardCharsets.UTF_8));if(!id.equals(plain.optString("id"))||!plain.optBoolean("privateVisual"))throw new java.io.IOException();actions.put(j,plain);}catch(Exception e){actions.remove(j);}}}}
 static JSONObject portable(JSONObject data)throws Exception{JSONObject copy=new JSONObject(data.toString());JSONArray sites=copy.getJSONArray("sites");for(int i=0;i<sites.length();i++)strip(sites.getJSONObject(i));return copy;}
 static void strip(JSONObject site){JSONArray a=site.optJSONArray("quickActions");if(a==null)return;for(int j=a.length()-1;j>=0;j--){JSONObject item=a.optJSONObject(j);if(item!=null&&(item.optBoolean("privateVisual")||item.has("sealed"))){if(item.optString("id").equals(site.optString("quickPinnedId")))try{site.put("quickPinnedId","");}catch(Exception ignored){}a.remove(j);}}}
}
