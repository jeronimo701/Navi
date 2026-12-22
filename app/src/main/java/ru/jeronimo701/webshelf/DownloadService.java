package ru.jeronimo701.webshelf;
import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import android.webkit.CookieManager;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;
import java.util.UUID;
/** One user-confirmed HTTPS download, in-memory URL/credentials only. No exported service or auto-opening. */
public final class DownloadService extends Service {
 static final String START="ru.jeronimo701.navi.DOWNLOAD",CANCEL="ru.jeronimo701.navi.DOWNLOAD_CANCEL";
 static final int NOTICE=107,RESULT_NOTICE=108;static final String CHANNEL="navi-downloads";
 static final class Job {
  final String id=UUID.randomUUID().toString(),site,page,url,ua,name,mime;final long size;final Uri folder;final boolean session;final CookieManager manager;
  volatile boolean cancelled;volatile HttpsURLConnection connection;volatile Closeable stream;
  Job(String site,String page,String u,String ua,String n,String mime,long size,Uri folder,boolean session,CookieManager manager){this.site=site;this.page=page;url=u;this.ua=DownloadPolicy.header(ua,1024);name=DownloadPolicy.filename(n);this.mime=DownloadPolicy.mime(mime);this.size=size;this.folder=folder;this.session=session;this.manager=manager;}
  void cancel(){if(cancelled)return;cancelled=true;new Thread(()->{try{Closeable s=stream;if(s!=null)s.close();}catch(Exception ignored){}try{HttpsURLConnection c=connection;if(c!=null)c.disconnect();}catch(Exception ignored){}},"navi-download-cancel").start();}
 }
 static final class Snapshot {
  final String id,name,state,message;final long bytes,total;final boolean busy;
  Snapshot(String id,String name,String state,String message,long bytes,long total,boolean busy){this.id=id;this.name=name;this.state=state;this.message=message;this.bytes=bytes;this.total=total;this.busy=busy;}
 }
 private static volatile Snapshot snapshot=new Snapshot("","","","Нет активной загрузки",0,-1,false);
 private static Job active;private Job running;private long notified;
 static Snapshot status(){return snapshot;}
 static synchronized boolean submit(Job j){if(active!=null||j==null||!DownloadPolicy.page(j.site,j.page,false,false,false)||!DownloadPolicy.target(j.url)||j.session&&!DownloadPolicy.sessionAllowed(j.site,j.page,j.url)||j.size>DownloadPolicy.MAX_BYTES||j.folder==null||!"content".equals(j.folder.getScheme())||!DocumentsContract.isTreeUri(j.folder))return false;active=j;snapshot=new Snapshot(j.id,j.name,"waiting","Подготовка…",0,j.size,true);return true;}
 static synchronized void failStart(Job j){if(active==j){active=null;snapshot=new Snapshot(j.id,j.name,"failed","Не удалось начать загрузку",0,j.size,false);}}
 static synchronized void cancelCurrent(String id){if(active!=null&&active.id.equals(id))active.cancel();}
 private static synchronized Job current(){return active;}
 private static synchronized void finish(Job j,String state,String message,long bytes){if(active==j){snapshot=new Snapshot(j.id,j.name,state,message,bytes,bytes,false);active=null;}}
 @Override public IBinder onBind(Intent i){return null;}
 @Override public int onStartCommand(Intent intent,int flags,int startId){
  if(intent!=null&&CANCEL.equals(intent.getAction())){cancelCurrent(intent.getStringExtra("id"));if(running==null)stopSelf();return START_NOT_STICKY;}
  if(running!=null)return START_NOT_STICKY;
  Job j=current();if(j==null){stopSelf();return START_NOT_STICKY;}running=j;
  try{Notification n=notice(j,true);if(Build.VERSION.SDK_INT>=29)startForeground(NOTICE,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);else startForeground(NOTICE,n);}catch(Exception e){failStart(j);running=null;stopSelf();return START_NOT_STICKY;}
  new Thread(()->transfer(j,startId),"navi-download").start();return START_NOT_STICKY;
 }
 private NotificationManager manager(){return getSystemService(NotificationManager.class);}
 private Notification notice(Job job,boolean progress){NotificationManager nm=manager();if(nm!=null){NotificationChannel c=new NotificationChannel(CHANNEL,"Загрузки Нави",NotificationManager.IMPORTANCE_LOW);c.setDescription("Ход загрузки и отмена");nm.createNotificationChannel(c);}
  Snapshot st=snapshot;Notification.Builder b=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.stat_sys_download).setContentTitle("Нави · загрузка файла").setContentText(progress?st.message:"Загрузка завершена").setVisibility(Notification.VISIBILITY_PRIVATE).setOnlyAlertOnce(true).setOngoing(progress);
  if(progress){int pc=st.total>0?(int)Math.min(100,st.bytes*100/st.total):0;b.setProgress(100,pc,st.total<=0);Intent cancel=new Intent(this,DownloadService.class).setAction(CANCEL).putExtra("id",job.id);PendingIntent p=PendingIntent.getService(this,job.id.hashCode(),cancel,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);b.addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"Отменить",p).build());}
  return b.build();
 }
 private void update(Job j,String state,String message,long count,long total){snapshot=new Snapshot(j.id,j.name,state,message,count,total,true);long now=SystemClock.elapsedRealtime();if(now-notified<500)return;notified=now;try{NotificationManager nm=manager();if(nm!=null)nm.notify(NOTICE,notice(j,true));}catch(Exception ignored){}}
 private static String size(long n){if(n<1024)return n+" Б";if(n<1024*1024)return n/1024+" КБ";return n/(1024*1024)+" МБ";}
 static void cleanupStale(android.content.Context c){if(current()!=null)return;File dir=new File(c.getCacheDir(),"navi-downloads");File[] fs=dir.listFiles();if(fs!=null)for(File f:fs)if(f.isFile()&&f.getName().startsWith("navi-")&&f.getName().endsWith(".part")&&System.currentTimeMillis()-f.lastModified()>3600000L)f.delete();}
 private File staging()throws IOException{File dir=new File(getCacheDir(),"navi-downloads");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException();File[] fs=dir.listFiles();if(fs!=null)for(File f:fs)if(f.isFile()&&f.getName().startsWith("navi-")&&f.getName().endsWith(".part")&&System.currentTimeMillis()-f.lastModified()>3600000L)f.delete();if(dir.getUsableSpace()<DownloadPolicy.RESERVE_BYTES)throw new IOException("space");return File.createTempFile("navi-",".part",dir);}
 private long fetch(Job j,File staged)throws Exception{
  String url=j.url;
  for(int hop=0;hop<=5;hop++){
   if(j.cancelled)throw new InterruptedIOException();
   if(!DownloadPolicy.target(url)||!Policies.origin(j.url).equals(Policies.origin(url)))throw new IOException("redirect");
   String cookie="";if(j.session&&j.manager!=null&&DownloadPolicy.sessionAllowed(j.site,j.page,url))cookie=DownloadPolicy.header(j.manager.getCookie(url),16384);HttpsURLConnection c=(HttpsURLConnection)new URL(url).openConnection();j.connection=c;c.setInstanceFollowRedirects(false);c.setRequestMethod("GET");c.setConnectTimeout(15000);c.setReadTimeout(20000);c.setUseCaches(false);c.setRequestProperty("Accept-Encoding","identity");c.setRequestProperty("Cookie",cookie);if(!j.ua.isEmpty())c.setRequestProperty("User-Agent",j.ua);
   try{int status=c.getResponseCode();if(status>=300&&status<400){String next=DownloadPolicy.redirect(j.url,url,c.getHeaderField("Location"));if(next.isEmpty()||hop==5)throw new IOException("redirect");url=next;continue;}if(status==401||status==403)throw new IOException("auth");if(status!=200)throw new IOException("http");
    long length=c.getContentLengthLong(),max=Math.min(DownloadPolicy.MAX_BYTES,staged.getParentFile().getUsableSpace()-DownloadPolicy.RESERVE_BYTES);if(max<0||length>max)throw new IOException("size");String encoding=c.getContentEncoding();if(encoding!=null&&!encoding.equalsIgnoreCase("identity"))throw new IOException("encoding");
    String type=c.getContentType();if(type!=null&&type.toLowerCase(java.util.Locale.ROOT).startsWith("text/html")&&!j.mime.equals("text/html"))throw new IOException("html");
    update(j,"downloading","Скачиваем…",0,length);
    try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(staged)){j.stream=in;long bytes=DownloadTransfer.copy(in,out,max,length,()->j.cancelled,count->update(j,"downloading","Скачиваем · "+size(count)+(length>=0?" / "+size(length):""),count,length));out.getFD().sync();return bytes;}finally{j.stream=null;}
   }finally{j.connection=null;c.disconnect();}
  }throw new IOException("redirect");
 }
 private void transfer(Job j,int startId){File staged=null;Uri document=null;boolean success=false,created=false;long bytes=0;String message="Не удалось скачать файл";
  try{if(j.cancelled)throw new InterruptedIOException();staged=staging();bytes=fetch(j,staged);if(j.cancelled)throw new InterruptedIOException();
   Uri parent=DocumentsContract.buildDocumentUriUsingTree(j.folder,DocumentsContract.getTreeDocumentId(j.folder));
   document=DocumentsContract.createDocument(getContentResolver(),parent,j.mime,j.name);
   if(document==null||!"content".equals(document.getScheme())||!j.folder.getAuthority().equals(document.getAuthority())||!DocumentsContract.isDocumentUri(this,document)||DocumentsContract.getDocumentId(parent).equals(DocumentsContract.getDocumentId(document)))throw new IOException("folder");created=true;
   update(j,"saving","Сохраняем файл…",0,bytes);final long count=bytes;
   try(InputStream in=new FileInputStream(staged);OutputStream out=getContentResolver().openOutputStream(document,"w")){if(out==null)throw new IOException("folder");j.stream=out;DownloadTransfer.copy(in,out,count,count,()->j.cancelled,n->update(j,"saving","Сохраняем · "+size(n)+" / "+size(count),n,count));}finally{j.stream=null;}
   if(j.cancelled)throw new InterruptedIOException();success=true;DownloadHistory.record(this,j.folder,document);message="Файл сохранён в выбранной папке";
  }catch(Exception e){if(j.cancelled)message="Загрузка отменена";else if("redirect".equals(e.getMessage()))message="Другой домен в перенаправлении. Откройте скачивание в обычном браузере.";else if("auth".equals(e.getMessage())||"html".equals(e.getMessage()))message="Сайт не выдал файл. Проверьте вход или скачайте в браузере.";else if("size".equals(e.getMessage())||"space".equals(e.getMessage()))message="Файл слишком большой (до 512 МБ) или мало свободного места.";else message="Не удалось скачать или сохранить файл. Проверьте сеть и выбранную папку.";}
  finally{j.stream=null;try{if(!success&&created&&!DocumentsContract.deleteDocument(getContentResolver(),document))message+=" Незавершённый файл мог остаться в выбранной папке.";}catch(Exception ignored){if(!success&&created)message+=" Незавершённый файл мог остаться в выбранной папке."; }if(staged!=null)staged.delete();final boolean done=success;final String resultMessage=message;final long resultBytes=bytes;new Handler(Looper.getMainLooper()).post(()->{running=null;finish(j,done?"done":j.cancelled?"cancelled":"failed",resultMessage,done?resultBytes:0);stopForeground(STOP_FOREGROUND_REMOVE);try{NotificationManager nm=manager();if(nm!=null){Notification n=new Notification.Builder(this,CHANNEL).setSmallIcon(done?android.R.drawable.stat_sys_download_done:android.R.drawable.stat_notify_error).setContentTitle("Нави · загрузки").setContentText(done?"Файл сохранён":j.cancelled?"Загрузка отменена":"Загрузка не завершена").setVisibility(Notification.VISIBILITY_PRIVATE).setAutoCancel(true).build();nm.notify(RESULT_NOTICE,n);}}catch(Exception ignored){}stopSelf();});}
 }
 @Override public void onDestroy(){if(running!=null)running.cancel();super.onDestroy();}
}
