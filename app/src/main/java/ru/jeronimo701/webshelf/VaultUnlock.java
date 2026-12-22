package ru.jeronimo701.webshelf;
import android.app.Activity;import android.app.KeyguardManager;import android.content.Intent;import android.hardware.biometrics.BiometricManager;import android.hardware.biometrics.BiometricPrompt;import android.os.Build;import android.os.CancellationSignal;
/** API30+ platform prompt is aligned with the actual key authorization policy. No credential/biometric data returned. */
final class VaultUnlock {
 interface Callback {void accepted();void denied();}
 static CancellationSignal prompt(Activity a,String title,String description,boolean credentialOnly,Callback cb){
  if(Build.VERSION.SDK_INT<30)throw new IllegalStateException();
  KeyguardManager km=a.getSystemService(KeyguardManager.class);if(km==null||!km.isDeviceSecure())throw new SecurityException();
  int allowed=BiometricManager.Authenticators.DEVICE_CREDENTIAL;
  if(!credentialOnly)allowed|=BiometricManager.Authenticators.BIOMETRIC_STRONG;
  BiometricManager bm=a.getSystemService(BiometricManager.class);
  if(bm==null||bm.canAuthenticate(allowed)!=BiometricManager.BIOMETRIC_SUCCESS)throw new SecurityException();
  CancellationSignal cancel=new CancellationSignal();
  new BiometricPrompt.Builder(a).setTitle(title).setDescription(description).setAllowedAuthenticators(allowed).setConfirmationRequired(true).build().authenticate(cancel,a.getMainExecutor(),new BiometricPrompt.AuthenticationCallback(){
   @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r){cb.accepted();}
   @Override public void onAuthenticationError(int e,CharSequence msg){cb.denied();}
   // A non-match leaves Android's own retry/fallback UI available.
  });return cancel;
 }
 static Intent legacy(Activity a,String title,String description){KeyguardManager km=a.getSystemService(KeyguardManager.class);return km==null?null:km.createConfirmDeviceCredentialIntent(title,description);}
}
