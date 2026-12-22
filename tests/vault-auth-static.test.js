const assert=require('node:assert/strict'),fs=require('node:fs');
const e=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/VaultEditorActivity.java','utf8'),k=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/LocalVault.java','utf8'),p=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/VaultUnlock.java','utf8');
const checks=[
 ()=>assert.match(k,/AUTH_DEVICE_CREDENTIAL\|KeyProperties.AUTH_BIOMETRIC_STRONG/),
 ()=>assert.match(k,/getUserAuthenticationType\(\)&KeyProperties.AUTH_BIOMETRIC_STRONG/),
 ()=>assert.match(p,/if\(!credentialOnly\)allowed\|=BiometricManager.Authenticators.BIOMETRIC_STRONG/),
 ()=>assert.match(e,/if\(result==RESULT_OK\)authAccepted\(\);else authDenied\(\)/),
 ()=>assert.match(e,/onPostResume\(\).*completeAccepted\(\)/),
 ()=>assert.match(e,/if\(!resumed\|\|!accepted\|\|!hasWindowFocus\(\)\)return/),
 ()=>assert.match(e,/authDeadline/),
 ()=>assert.match(e,/FLAG_SECURE/),
 ()=>assert.match(e,/postDelayed\(hideValue,20000\)/),
 ()=>assert.match(e,/if\(!waiting&&!accepted\)clear\(\)/),
 ()=>assert.doesNotMatch(e.slice(e.indexOf('private void save()'),e.indexOf('private void showSaved')),/finish\(/),
 ()=>assert.doesNotMatch(e,/Log\.|setPrimaryClip|putExtra\("password"/)
];checks.forEach(f=>f());console.log('PASS '+checks.length+' vault auth static safety checks');
const main=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/MainActivity.java','utf8'),transfer=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/VaultTransferActivity.java','utf8'),unified=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/UnifiedBackupActivity.java','utf8');
assert.match(e,/boolean existingLock=false/);assert.match(e,/lock.setChecked\(existingLock\)/);assert.match(e,/if\(old\|\|lock.isChecked\(\)\)/);assert.match(e,/else showSaved\(op\)/);assert.match(e,/if\(protectionOnly\(\)\)\{VaultCrypto.Credential old=vault.load/);assert.match(e,/storedCredential=vault.load/);assert.match(k,/Arrays.equals\(check,plain\)/);assert.match(main,/vault.requiresCredentialOnly/);assert.match(main,/if\(vaultPending!=p\)return/);assert.match(main,/!vaultUnlockAccepted\|\|!quickForeground\|\|!hasWindowFocus/);assert.match(transfer,/VaultUnlock.prompt\(this,[^;]*,true,new VaultUnlock.Callback/);assert.match(unified,/VaultUnlock.prompt\(this,[^;]*,true,new VaultUnlock.Callback/);console.log('PASS 12 optional lock, readback, scoped fill, archive PIN checks');
