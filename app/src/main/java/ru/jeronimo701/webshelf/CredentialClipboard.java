package ru.jeronimo701.webshelf;
import android.content.*;
import android.os.*;
import java.util.UUID;
/** Explicit sensitive clipboard copy. Never logs/reads other clipboard content, never clears a newer clip. */
final class CredentialClipboard {
 private static final String OWNER="ru.jeronimo701.navi.clip.owner",SENSITIVE="android.content.extra.IS_SENSITIVE";
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private static String owner="";private static long deadline;
 static boolean copy(Context context,String value){return copySensitive(context,value,1024,"Нави · данные входа");}
 static boolean copyAddress(Context context,String value){return copySensitive(context,value,8192,"Нави · адрес страницы");}
 private static boolean copySensitive(Context context,String value,int max,String label){if(value==null||value.isEmpty()||value.length()>max)return false;try{
  android.content.ClipboardManager cm=context.getSystemService(android.content.ClipboardManager.class);if(cm==null)return false;
  String marker=UUID.randomUUID().toString();ClipData clip=ClipData.newPlainText(label,value);PersistableBundle meta=new PersistableBundle();meta.putBoolean(SENSITIVE,true);meta.putString(OWNER,marker);clip.getDescription().setExtras(meta);cm.setPrimaryClip(clip);
  owner=marker;deadline=SystemClock.elapsedRealtime()+60000;Context app=context.getApplicationContext();MAIN.postDelayed(()->{if(marker.equals(owner))clearExpired(app);},60000);return true;
 }catch(Exception e){return false;}}
 static void clearExpired(Context context){String marker=owner;long now=SystemClock.elapsedRealtime();if(marker.isEmpty()||now<deadline)return;try{
  android.content.ClipboardManager cm=context.getSystemService(android.content.ClipboardManager.class);if(cm==null)return;ClipDescription description=cm.getPrimaryClipDescription();if(description==null)return;PersistableBundle meta=description.getExtras();String current=meta==null?"":meta.getString(OWNER,"");
  if(ClipboardOwnership.shouldClear(marker,current,now,deadline)){if(Build.VERSION.SDK_INT>=28)cm.clearPrimaryClip();else cm.setPrimaryClip(ClipData.newPlainText("",""));}
  if(marker.equals(owner))owner="";
 }catch(Exception ignored){/* Android may deny clipboard access in background. Retry on window focus. */}}
}
