const fs=require('fs'),assert=require('assert');
const base='app/src/main/java/ru/jeronimo701/webshelf/';
const a=fs.readFileSync(base+'UnifiedBackupActivity.java','utf8'), c=fs.readFileSync(base+'UnifiedConfig.java','utf8'), m=fs.readFileSync(base+'MainActivity.java','utf8'), man=fs.readFileSync('app/src/main/AndroidManifest.xml','utf8');
let n=0;function has(s,x){assert(s.includes(x),x);n++}
has(m,'UNIFIED_BACKUP=15');has(m,'startActivityForResult(palette(new Intent(this,UnifiedBackupActivity.class)),UNIFIED_BACKUP)');
has(m,'if(request==UNIFIED_BACKUP){if(result==RESULT_OK){read();');
has(man,'android:name="ru.jeronimo701.webshelf.UnifiedBackupActivity" android:exported="false"');
has(a,'choice("Вход · "+s.optString("title")+" · "+VaultPolicy.origin(s.optString("url")),false)');
has(a,'VaultUnlock.prompt(this');has(a,'VaultUnlock.legacy(this');has(a,'auth(1)');has(a,'auth(2)');
has(a,'parse(in,password,null)');has(a,'review();');has(a,'Отмена — ничего не менять');
has(a,'if(!allowed.containsAll(keys)');has(a,'new LocalVault(this).restore(entries,allowed,this::authorized)');
has(a,'VaultArchive.write(bytes,password,entries)');has(a,'VaultArchive.read(new ByteArrayInputStream(b),p)');
has(a,'if(c.config!=null&&c.vault!=null)');has(c,'external.add("bank")');
has(c,'if(restore)s.put("enabled",false)');has(c,'if(restore)s.put("extraQuickMode",false)');
has(c,'!url(login)||!Policies.validLoginUrl(login,s.getString("url"))');
has(a,'if(stage!=null&&!cardsCommitted&&!stage.equals(currentDir()))');
has(a,'Arrays.fill(p,');has(a,'file.delete();');has(a,'if(b.length!=1||b[0]<1||b[0]>7)');
assert(!a.includes('getCookie')&&!a.includes('getDatabase')&&!a.includes('GM storage'));n++;
console.log('Unified backup integration: '+n+' static checks PASS');
