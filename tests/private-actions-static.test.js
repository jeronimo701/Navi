const fs=require('fs'),assert=require('node:assert/strict'),b='app/src/main/java/ru/jeronimo701/webshelf/';
const s=fs.readFileSync(b+'MainActivity.java','utf8'),p=fs.readFileSync(b+'PrivateActions.java','utf8'),u=fs.readFileSync(b+'UnifiedConfig.java','utf8'),j=fs.readFileSync('app/src/main/assets/cosmetic-picker.js','utf8');
for(const t of ['PrivateActions.seal(data)','PrivateActions.unlock(data)','PrivateActions.portable(data)','retryPicker(openerDiagnostic(p))','pickerWaiting=false;pickerSelecting=true','showChainBar();toast','privateVisual','Policies.bookmarkRoute','removeChainBar();chainDraftSteps=null'])assert(s.includes(t),t);
for(const t of ['AndroidKeyStore','AES/GCM/NoPadding','c.updateAAD','Base64.NO_WRAP','actions.put(j,new JSONObject()','if(item!=null&&(item.optBoolean("privateVisual")||item.has("sealed")))'])assert(p.includes(t),t);
assert(u.includes('PrivateActions.strip(s)'));assert(j.includes('if(/^(protected|blocked)/.test(manualFailure(hit)))'));assert(j.includes('ev.isTrusted!==true'));
console.log('PASS 18 private encryption/export and picker retry integration checks');
