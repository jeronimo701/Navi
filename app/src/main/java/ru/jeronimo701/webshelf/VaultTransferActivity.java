package ru.jeronimo701.webshelf;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.Bundle;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.text.InputType;import android.view.*;import android.view.inputmethod.EditorInfo;import android.widget.*;
import java.io.*;import java.util.*;import java.util.concurrent.*;
/** Standalone explicitly selected credential transfer; no site navigation, no network, no raw secret files. */
public final class VaultTransferActivity extends Activity {
 static final int CREATE=810,OPEN=811,AUTH_EXPORT=812,AUTH_REVIEW=813,AUTH_RESTORE=814,MAX_ARCHIVE=530000;
 private static final class Site {final String id,origin,title;Site(String i,String o,String t){id=i;origin=o;title=t;}String key(){return VaultPolicy.record(id,origin);}}
 private CheckBox weakAck;private final LinkedHashMap<String,Site> sites=new LinkedHashMap<>();private final LinkedHashMap<String,CheckBox> choices=new LinkedHashMap<>();
 private LocalVault vault;private LinearLayout root;private EditText pass,repeat;private TextView status;private int bg,panel,accent,ink;private Typeface font;private boolean light,export;private volatile boolean foreground,cancelled,busy;private int pending;private Uri uri;private List<VaultArchive.Entry> reviewed;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 /** Caller supplies current vetted existing site snapshot; arrays contain no credentials. External groups must be excluded upstream. */
 public static void open(Activity a,ArrayList<String> ids,ArrayList<String> urls,ArrayList<String> loginUrls,ArrayList<String> titles,boolean light,boolean export){
  Intent i=new Intent(a,VaultTransferActivity.class);i.putStringArrayListExtra("ids",ids);i.putStringArrayListExtra("urls",urls);i.putStringArrayListExtra("logins",loginUrls);i.putStringArrayListExtra("titles",titles);i.putExtra("light",light);i.putExtra("export",export);a.startActivity(i);
 }
 @Override public void onCreate(Bundle saved){super.onCreate(saved);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);if(saved!=null){finish();return;}
  Intent i=getIntent();ArrayList<String> ids=i.getStringArrayListExtra("ids"),urls=i.getStringArrayListExtra("urls"),logins=i.getStringArrayListExtra("logins"),titles=i.getStringArrayListExtra("titles");if(ids==null||urls==null||logins==null||titles==null||ids.size()!=urls.size()||urls.size()!=logins.size()||ids.size()!=titles.size()||ids.size()>128){finish();return;}
  for(int k=0;k<ids.size();k++)if(VaultPolicy.allowed(urls.get(k),logins.get(k),false))try{Site s=new Site(ids.get(k),VaultPolicy.origin(urls.get(k)),titles.get(k));sites.put(s.key(),s);}catch(Exception ignored){}
  vault=new LocalVault(this);File[] temp=getNoBackupFilesDir().listFiles();if(temp!=null)for(File f:temp)if(f.isFile()&&f.getName().matches("vault-encrypted-[0-9]+\\.tmp")&&System.currentTimeMillis()-f.lastModified()>3600000L)f.delete();light=i.getBooleanExtra("light",false);export=i.getBooleanExtra("export",true);ThemeColors palette=ThemeColors.get(light?"light":"dark",light);bg=palette.bg;panel=palette.panel;ink=palette.ink;accent=palette.tint;
  bg=i.getIntExtra("bg",bg);ink=i.getIntExtra("ink",ink);panel=i.getIntExtra("panel",panel);accent=i.getIntExtra("tint",accent);getWindow().setStatusBarColor(bg);getWindow().getDecorView().setSystemUiVisibility(light?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);getWindow().setNavigationBarColor(bg);try{font=Typeface.createFromAsset(getAssets(),"fonts/Ubuntu-Regular.ttf");}catch(Exception e){font=Typeface.DEFAULT;}
  ScrollView scr=new ScrollView(this);scr.setBackgroundColor(bg);scr.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(22),dp(20),dp(22),dp(20));root.setSaveFromParentEnabled(false);scr.addView(root);setContentView(scr);initial();
 }
 private void initial(){root.removeAllViews();choices.clear();root.addView(label(export?"Перенос данных для входа":"Восстановить данные для входа",24));
  root.addView(label("Отдельная зашифрованная копия. Только выбранные данные небанковских сайтов. Без SMS-кодов, сессий и банков. Храните файл и пароль отдельно.",16));
  if(!secure()){root.addView(label("Сначала настройте защищённую блокировку экрана Android.",17));root.addView(button("Назад",v->finish()));return;}
  if(export){for(Map.Entry<String,Site> e:sites.entrySet())if(vault.has(e.getValue().id,e.getValue().origin))addChoice(e.getKey(),safeTitle(e.getValue())+"\n"+e.getValue().origin,false);
   if(choices.isEmpty()){root.addView(label("Нет сохранённых данных для переноса.",16));root.addView(button("Назад",v->finish()));return;}
   root.addView(label("Выберите сайты, для которых хотите создать копию.",16));}
  else root.addView(label("Сначала перенесите или восстановите обычные настройки сайтов. Восстановятся только записи с совпадающими точными идентификаторами и адресами.",16));
  pass=field("Пароль архива (от 4, лучше 12+)");root.addView(pass,params());if(export){repeat=field("Повторите пароль архива");root.addView(repeat,params());weakAck=ArchivePasswordUi.warning(this,pass,repeat,font,ink,getIntent().getIntExtra("muted",ink),accent);root.addView(weakAck,params());}
  status=label("",16);root.addView(status);root.addView(button(export?"Создать защищённую копию":"Выбрать защищённую копию",v->chooseFile()),params());root.addView(button("Назад",v->finish()),params());
 }
 private String safeTitle(Site s){String t=s.title==null?"Сайт":s.title.replaceAll("[\\p{Cntrl}\\p{Cf}]","");return t.length()>80?t.substring(0,80):t;}
 private void addChoice(String key,String text,boolean checked){CheckBox box=new CheckBox(this);box.setSaveEnabled(false);box.setTypeface(font);ThemeViews.check(box,ink,getIntent().getIntExtra("muted",light?0xff645d77:0xffc1bbd1),getIntent().getIntExtra("accent",ink));box.setTextSize(16);box.setText(text);box.setChecked(checked);choices.put(key,box);root.addView(box,params());}
 private ArrayList<String> selected(){ArrayList<String> a=new ArrayList<>();for(Map.Entry<String,CheckBox> e:choices.entrySet())if(e.getValue().isChecked())a.add(e.getKey());return a;}
 private boolean secure(){KeyguardManager km=getSystemService(KeyguardManager.class);return km!=null&&km.isDeviceSecure()&&!km.isDeviceLocked();}
 private void chooseFile(){if(busy||pending!=0)return;char[] p=password();boolean match=true;if(export){char[] r=new char[repeat.length()];repeat.getText().getChars(0,r.length,r,0);match=Arrays.equals(p,r);Arrays.fill(r,'\0');}boolean valid=ArchivePassword.valid(p)&&(!export||ArchivePassword.allowed(p,weakAck!=null&&weakAck.isChecked()))&&match;Arrays.fill(p,'\0');if(!valid){status.setText("Проверьте пароль от 4 символов, повтор и подтверждение короткого пароля.");return;}if(export&&selected().isEmpty()){status.setText("Выберите хотя бы один сайт.");return;}
  Intent i=new Intent(export?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/octet-stream");if(export)i.putExtra(Intent.EXTRA_TITLE,"WebShelf-vault.wsv");pending=export?CREATE:OPEN;try{startActivityForResult(i,pending);}catch(Exception e){pending=0;status.setText("Не удалось открыть выбор файла.");}
 }
 private android.os.CancellationSignal unlock;
 private void auth(int request){if(!secure()){cancel();return;}pending=request;try{if(android.os.Build.VERSION.SDK_INT>=30){unlock=VaultUnlock.prompt(this,"Защищенный перенос","Подтвердите код блокировки устройства",true,new VaultUnlock.Callback(){public void accepted(){if(pending!=request)return;unlock=null;pending=0;next=request;drainAuth();}public void denied(){if(pending==request){pending=0;unlock=null;cancel();}}});}else{Intent i=VaultUnlock.legacy(this,"Защищенный перенос","Подтвердите код блокировки устройства");if(i==null)throw new SecurityException();startActivityForResult(i,request);}}catch(Exception e){pending=0;cancel();}}
 private int next;
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(pending!=request)return;pending=0;if(result!=RESULT_OK){cancel();return;}
  if(request==CREATE||request==OPEN){if(data==null||data.getData()==null){cancel();return;}uri=data.getData();next=request==CREATE?-AUTH_EXPORT:-AUTH_REVIEW;}
  else if(request==AUTH_EXPORT||request==AUTH_REVIEW||request==AUTH_RESTORE)next=request;
 }
 @Override protected void onResume(){super.onResume();foreground=true;}
 @Override protected void onPostResume(){super.onPostResume();drainAuth();}
 @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)drainAuth();}
 private void drainAuth(){if(!foreground||!hasWindowFocus()||cancelled)return;int action=next;next=0;if(action<0){auth(-action);return;}if(action==AUTH_EXPORT)startExport();if(action==AUTH_REVIEW)startReview();if(action==AUTH_RESTORE)startRestore();}
 private char[] password(){if(pass==null)return new char[0];char[] p=new char[pass.length()];pass.getText().getChars(0,p.length,p,0);return p;}
 private void clearPassword(){if(pass!=null)pass.setText("");if(repeat!=null)repeat.setText("");}
 private boolean allowed(){return foreground&&!cancelled&&secure();}
 private void startExport(){final char[] p=password();if(!ArchivePassword.allowed(p,weakAck!=null&&weakAck.isChecked())){Arrays.fill(p,'\0');clearPassword();status.setText("Подтвердите пароль заново.");return;}clearPassword();final List<String> selected=selected();final Uri out=uri;run("Создаём защищённую копию…",()->{
  File temp=null;List<VaultArchive.Entry> entries=new ArrayList<>();try{if(!allowed()||selected.isEmpty())throw new SecurityException();for(String key:selected){if(!allowed())throw new SecurityException();Site site=sites.get(key);if(site==null)throw new SecurityException();entries.add(new VaultArchive.Entry(site.id,site.origin,vault.lockRequired(site.id,site.origin),vault.load(site.id,site.origin)));}
   temp=File.createTempFile("vault-encrypted-", ".tmp",getNoBackupFilesDir());try(OutputStream os=new FileOutputStream(temp)){VaultArchive.write(os,p,entries);}
   if(temp.length()>MAX_ARCHIVE)throw new IOException();try(InputStream in=new FileInputStream(temp)){if(VaultArchive.read(in,p).size()!=entries.size())throw new IOException();}
   if(!allowed())throw new SecurityException();try(InputStream in=new FileInputStream(temp);OutputStream os=getContentResolver().openOutputStream(out,"wt")){if(os==null)throw new IOException();byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(!allowed())throw new SecurityException();os.write(buf,0,n);}os.flush();}BackupDates.mark(this,"vault_export");return entries.size()+" сохранённых записей. Архив зашифрован.";
  }finally{entries.clear();Arrays.fill(p,'\0');if(temp!=null)temp.delete();}
 });}
 private void startReview(){final char[] p=password();clearPassword();final Uri inUri=uri;
  run("Проверяем защищённую копию…",()->{try(InputStream actual=getContentResolver().openInputStream(inUri)){if(!allowed()||actual==null)throw new IOException();try(InputStream in=new FilterInputStream(actual){int count;private void add(int n)throws IOException{if(n>0&&(count+=n)>MAX_ARCHIVE)throw new IOException();}public int read()throws IOException{int x=super.read();if(x>=0)add(1);return x;}public int read(byte[] a,int o,int l)throws IOException{int n=super.read(a,o,l);add(n);return n;}}){List<VaultArchive.Entry> entries=VaultArchive.read(in,p);if(!allowed())throw new SecurityException();runOnUiThread(()->{if(allowed())showReview(entries);});return null;}}finally{Arrays.fill(p,'\0');}});
 }
 private void showReview(List<VaultArchive.Entry> entries){reviewed=entries;root.removeAllViews();choices.clear();root.addView(label("Проверка копии завершена",24));root.addView(label("Выберите данные для восстановления. Существующие данные выбранного сайта будут заменены. Остальные останутся без изменений.",16));
  int missing=0;for(VaultArchive.Entry e:entries){Site s=sites.get(e.key());if(s==null){missing++;continue;}addChoice(e.key(),safeTitle(s)+"\n"+s.origin+(vault.has(s.id,s.origin)?" · заменить":" · добавить"),false);}
  if(missing>0)root.addView(label("Не совпали с текущими сайтами: "+missing+". Эти записи не будут восстановлены.",16));
  status=label("",16);root.addView(status);root.addView(button("Восстановить выбранные с блокировкой",v->{if(busy)return;if(selected().isEmpty()){status.setText("Выберите записи.");return;}auth(AUTH_RESTORE);}),params());root.addView(button("Отмена",v->finish()),params());
 }
 private void startRestore(){List<String> selected=selected();List<VaultArchive.Entry> entries=new ArrayList<>();if(reviewed!=null)for(VaultArchive.Entry e:reviewed)if(selected.contains(e.key()))entries.add(e);reviewed=null;
  run("Восстанавливаем выбранные записи…",()->{try{if(!allowed()||entries.isEmpty())throw new SecurityException();vault.restore(entries,sites.keySet(),this::allowed);BackupDates.mark(this,"vault_restore");return "Восстановлено: "+entries.size()+". Требуется блокировка устройства.";}finally{entries.clear();}});
 }
 private interface Job{String run()throws Exception;}
 private void run(String message,Job job){if(busy)return;busy=true;status.setText(message);worker.execute(()->{String result=null;boolean failure=false;try{result=job.run();}catch(Exception e){failure=true;}String text=result;boolean failed=failure;runOnUiThread(()->{busy=false;if(!allowed())return;if(failed){reviewed=null;status.setText("Не удалось завершить. Проверьте пароль, целостность, настройки и блокировку. Незавершённый файл экспорта не используйте.");}else if(text!=null){reviewed=null;root.removeAllViews();root.addView(label(text,20));root.addView(button("Готово",v->finish()),params());}});});}
 private void cancel(){cancelled=true;clearPassword();reviewed=null;finish();}
 @Override protected void onPause(){foreground=false;if(pending==0&&next==0){cancelled=true;clearPassword();reviewed=null;finish();}super.onPause();}
 @Override protected void onDestroy(){cancelled=true;pending=0;if(unlock!=null)unlock.cancel();clearPassword();reviewed=null;worker.shutdown();super.onDestroy();}
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private LinearLayout.LayoutParams params(){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(8),0,dp(8));return p;}
 private GradientDrawable shape(int c){return ThemeViews.polished(c,ink,getIntent().getIntExtra("muted",light?0xff645d77:0xffc1bbd1),getIntent().getIntExtra("accent",ink),light,getIntent().getIntExtra("appGlass",18),getResources().getDisplayMetrics().density,14,false,getIntent().getBooleanExtra("eink",false),getIntent().getBooleanExtra("liquidGlass",false));}
 private TextView label(String s,int sz){TextView t=new TextView(this);t.setText(s);t.setTextColor(ink);t.setTextSize(sz);t.setTypeface(font);t.setPadding(dp(4),dp(10),dp(4),dp(10));return t;}
 private TextView button(String s,View.OnClickListener l){TextView t=label(s,17);t.setGravity(Gravity.CENTER);t.setPadding(dp(14),dp(14),dp(14),dp(14));t.setBackground(shape(accent));t.setElevation(getIntent().getBooleanExtra("eink",false)?0:dp(2));t.setClickable(true);t.setFocusable(true);t.setOnClickListener(l);return t;}
 private EditText field(String hint){EditText e=new EditText(this);e.setSaveEnabled(false);e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);e.setSingleLine(true);e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);e.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);ThemeViews.edit(e,ink,getIntent().getIntExtra("muted",light?0xff645d77:0xffc1bbd1),light,accent,getIntent().getIntExtra("accent",ink));e.setTextSize(17);e.setTypeface(font);e.setHint(hint);e.setBackground(shape(panel));e.setPadding(dp(12),dp(12),dp(12),dp(12));return e;}
}
