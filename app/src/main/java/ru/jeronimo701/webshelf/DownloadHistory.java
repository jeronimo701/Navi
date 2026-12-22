package ru.jeronimo701.webshelf;
import android.content.*;
import android.net.Uri;
import android.database.Cursor;
import android.provider.DocumentsContract;
import org.json.JSONArray;
import java.util.*;
/** Only successful locally written SAF documents; no URLs, network tokens, or folder enumeration. */
final class DownloadHistory {
 static final int LIMIT=128;
 private static SharedPreferences prefs(Context c){return c.getSharedPreferences("download_documents",0);}
 private static List<String> stored(Context c){ArrayList<String> out=new ArrayList<>();try{JSONArray a=new JSONArray(prefs(c).getString("items","[]"));for(int i=0;i<a.length()&&out.size()<LIMIT;i++){String v=a.optString(i);if(v.length()>0&&v.length()<=4096)out.add(v);}}catch(Exception ignored){}return out;}
 static synchronized void record(Context c,Uri tree,Uri doc){try{if(tree==null||doc==null||!"content".equals(tree.getScheme())||!tree.getAuthority().equals(doc.getAuthority()))return;Uri canonical=DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getDocumentId(doc));String value=canonical.toString();if(value.length()>4096)return;List<String> list=stored(c);list.remove(value);list.add(0,value);if(list.size()>LIMIT)list=list.subList(0,LIMIT);prefs(c).edit().putString("items",new JSONArray(list).toString()).apply();}catch(Exception ignored){}}
 static boolean hasAvailable(Context c){for(String raw:stored(c)){try{Uri uri=Uri.parse(raw);if(!"content".equals(uri.getScheme())||!DocumentsContract.isDocumentUri(c,uri))continue;try(Cursor q=c.getContentResolver().query(uri,new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_MIME_TYPE},null,null,null)){if(q!=null&&q.moveToFirst()&&!q.isNull(0)&&!q.isNull(1)&&!DocumentsContract.Document.MIME_TYPE_DIR.equals(q.getString(1)))return true;}}catch(Exception ignored){}}return false;}
}
