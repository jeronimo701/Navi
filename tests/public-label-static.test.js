const assert=require('assert'),fs=require('fs');
const m=fs.readFileSync('app/src/main/AndroidManifest.xml','utf8'),s=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/MainActivity.java','utf8');
assert.equal((m.match(/android:label="Нави"/g)||[]).length,11);
assert(!m.includes('Нави · новая'));
assert(/<application[^>]*android:label="Нави"/.test(m));
const aliases=m.match(/<activity-alias[^>]*>/g);assert.equal(aliases.length,10);
for(let i=1;i<=10;i++){let id=String(i).padStart(2,'0');assert(aliases.some(a=>a.includes('ru.jeronimo701.navi.Launcher'+id+'"')&&a.includes('android:label="Нави"')));}
assert(s.includes('data.optString("appTitle","Нави")'));
assert(s.includes('put(data,"appTitle"'));assert(s.includes('requestPinShortcut'));console.log('PASS default application label, ten alias labels and custom title retained');
