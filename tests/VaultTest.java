package ru.jeronimo701.webshelf;
import javax.crypto.*;import javax.crypto.spec.*;import java.util.Arrays;
public class VaultTest{
 static int n=0;static void ok(boolean b){if(!b)throw new AssertionError();n++;}
 static void fail(Runnable r){try{r.run();throw new AssertionError();}catch(RuntimeException e){n++;}}
 public static void main(String[] args)throws Exception{
 String s="https://www.ozon.ru/", l="https://www.ozon.ru/login";
 ok(VaultPolicy.allowed(s,l,false));ok(!VaultPolicy.allowed(s,l,true));ok(!VaultPolicy.allowed(s,"https://www.ozon.ru.evil.net/login",false));ok(!VaultPolicy.allowed(s,"https://evil.net@www.ozon.ru/login",false));ok(!VaultPolicy.allowed(s,"http://www.ozon.ru/login",false));ok(!VaultPolicy.allowed(s,"https://www.ozon.ru:444/login",false));ok(!VaultPolicy.allowed("https://web.alfabank.ru","https://web.alfabank.ru/login",false));ok(!VaultPolicy.allowed("https://online.mkb.ru","https://online.mkb.ru/login",false));ok(!VaultPolicy.allowed("https://www.tbank.ru","https://www.tbank.ru/login",false));ok(!VaultPolicy.allowed("https://otherbank.example","https://otherbank.example/login",false));ok(!VaultPolicy.canFill(s,l,l,false,false,true));ok(!VaultPolicy.canFill(s,l,l,false,true,false));ok(VaultPolicy.canFill(s,l,l,false,true,true));ok(!VaultPolicy.canFill(s,l,"https://evil.net",false,true,true));
 fail(()->VaultPolicy.validate("123456","otp",true));fail(()->VaultPolicy.validate("abc","",false));fail(()->VaultPolicy.record("../bad",VaultPolicy.origin(s)));
 String record=VaultPolicy.record("fixture",VaultPolicy.origin(s));ok(!record.equals(VaultPolicy.record("fixture2",VaultPolicy.origin(s))));
 byte[] p=VaultCrypto.encode("fake-user","fake-secret",false);VaultCrypto.Credential v=VaultCrypto.decode(p);ok(v.login.equals("fake-user")&&v.password.equals("fake-secret")&&!v.sms);
 KeyGenerator g=KeyGenerator.getInstance("AES");g.init(256);SecretKey k=g.generateKey();String alias="fixture";byte[] aad=VaultCrypto.aad(record,alias,true);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,k);c.updateAAD(aad);byte[] enc=c.doFinal(p);ok(Arrays.equals(p,VaultCrypto.decrypt(k,aad,c.getIV(),enc)));
 try{VaultCrypto.decrypt(k,VaultCrypto.aad(record,alias,false),c.getIV(),enc);throw new AssertionError();}catch(AEADBadTagException e){n++;}
 try{VaultCrypto.decrypt(k,VaultCrypto.aad(record,"changed",true),c.getIV(),enc);throw new AssertionError();}catch(AEADBadTagException e){n++;}
 enc[0]^=1;try{VaultCrypto.decrypt(k,aad,c.getIV(),enc);throw new AssertionError();}catch(AEADBadTagException e){n++;}
 ok(VaultCrypto.decode(VaultCrypto.encode("+79000000000","",true)).sms);
 System.out.println("Vault policy/cryptographic metadata checks: "+n+" passed");
 }
}
