package ru.jeronimo701.webshelf;
import java.security.*;import java.security.spec.AlgorithmParameterSpec;import javax.crypto.*;import javax.crypto.spec.SecretKeySpec;
public final class VaultKeyInitTest{
 static final class Spec implements AlgorithmParameterSpec {final boolean locked;Spec(boolean locked){this.locked=locked;}}
 static final class StrictSpi extends KeyGeneratorSpi{
  AlgorithmParameterSpec initialized;int calls;
  protected void engineInit(SecureRandom r){throw new AssertionError("missing alias spec");}
  protected void engineInit(int n,SecureRandom r){throw new AssertionError("wrong init");}
  protected void engineInit(AlgorithmParameterSpec s,SecureRandom r)throws InvalidAlgorithmParameterException{if(!(s instanceof Spec))throw new InvalidAlgorithmParameterException();initialized=s;calls++;}
  protected SecretKey engineGenerateKey(){if(initialized==null)throw new IllegalStateException("not initialized");if(calls!=1)throw new AssertionError("init order");return new SecretKeySpec(new byte[32],"AES");}
 }
 static final class StrictGenerator extends KeyGenerator {StrictGenerator(StrictSpi spi){super(spi,null,"AES");}}
 public static void main(String[] a)throws Exception{
  for(boolean locked:new boolean[]{false,true}){StrictSpi spi=new StrictSpi();Spec spec=new Spec(locked);SecretKey key=VaultCrypto.generateInitializedKey(new StrictGenerator(spi),spec);if(spi.initialized!=spec||key.getEncoded().length!=32)throw new AssertionError("policy lost");
   byte[] plain=VaultCrypto.encode("fake-user","fake-secret",false);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key);byte[] aad=VaultCrypto.aad("fixture","fixture-alias",locked);c.updateAAD(aad);byte[] cipher=c.doFinal(plain);VaultCrypto.Credential decoded=VaultCrypto.decode(VaultCrypto.decrypt(key,aad,c.getIV(),cipher));if(!decoded.login.equals("fake-user")||!decoded.password.equals("fake-secret"))throw new AssertionError("roundtrip");}
  for(VaultFailure.Stage s:VaultFailure.Stage.values()){String msg=VaultFailure.message(new RuntimeException("PRIVATE_FIXTURE"),s);if(msg.contains("PRIVATE_FIXTURE")||!msg.contains(s.code))throw new AssertionError("diagnostic leak");}
  if(!VaultFailure.message(new java.security.UnrecoverableKeyException("PRIVATE_FIXTURE"),VaultFailure.Stage.KEY_CREATE).contains("V08"))throw new AssertionError("unavailable key");
  System.out.println("PASS: explicit alias policy initialization (ordinary/protected), synthetic AES-GCM readback, 10 private diagnostic stages and missing key classification");
 }
}
