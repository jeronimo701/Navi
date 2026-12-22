package ru.jeronimo701.webshelf;
import android.content.Context;
import java.text.DateFormat;
import java.util.Date;
final class BackupDates {
 static void mark(Context c,String key){c.getSharedPreferences("backup_dates",0).edit().putLong(key,System.currentTimeMillis()).apply();}
 static String last(Context c,String key){long t=c.getSharedPreferences("backup_dates",0).getLong(key,0);return t<=0?"ещё нет":DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT).format(new Date(t));}
}
