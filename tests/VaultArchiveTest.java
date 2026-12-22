package ru.jeronimo701.webshelf;
import java.io.*;import java.util.*;
public class VaultArchiveTest{
 static int n;static void ok(boolean b){if(!b)throw new AssertionError();n++;}
 interface Action{void run()throws Exception;}
 static void reject(Action a){try{a.run();throw new AssertionError();}catch(Exception e){n++;}}
 public static void main(String[] args)throws Exception{
  char[] p="test archive passphrase".toCharArray();
  VaultArchive.Entry a=new VaultArchive.Entry("fixture","https://www.ozon.ru",true,new VaultCrypto.Credential("fake-user","fake-password",false));
  VaultArchive.Entry b=new VaultArchive.Entry("fixture2","https://my.magnit.ru",false,new VaultCrypto.Credential("+79990000000","",true));
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  VaultArchive.write(out,p,Arrays.asList(a,b));byte[] enc=out.toByteArray();String packed=new String(enc,java.nio.charset.StandardCharsets.ISO_8859_1);
  ok(!packed.contains("fake-password")&&!packed.contains("fake-user")&&!packed.contains("fixture")&&!packed.contains("https://www.ozon.ru")&&!packed.contains("+79990000000"));
  List<VaultArchive.Entry> back=VaultArchive.read(new ByteArrayInputStream(enc),p);
  ok(back.size()==2&&back.get(0).credential.password.equals("fake-password")&&back.get(0).lock&&back.get(1).credential.sms&&back.get(1).credential.password.isEmpty());
  reject(()->VaultArchive.read(new ByteArrayInputStream(enc),"bad archive passphrase".toCharArray()));
  for(int i:new int[]{0,11,12,28,36,43,enc.length-1}){byte[] mod=enc.clone();mod[i]^=1;reject(()->VaultArchive.read(new ByteArrayInputStream(mod),p));}
  reject(()->VaultArchive.read(new ByteArrayInputStream(Arrays.copyOf(enc,enc.length-1)),p));
  reject(()->VaultArchive.read(new ByteArrayInputStream(Arrays.copyOf(enc,enc.length+1)),p));
  reject(()->VaultArchive.write(new ByteArrayOutputStream(),p,Arrays.asList(a,a)));
  reject(()->VaultArchive.write(new ByteArrayOutputStream(),"short".toCharArray(),Arrays.asList(a)));
  for(String h:Arrays.asList("https://web.alfabank.ru","https://online.mkb.ru","https://www.tbank.ru","https://www.ozon.ru.evil.com","http://www.ozon.ru","https://www.ozon.ru:443"))reject(()->new VaultArchive.Entry("x",h,true,a.credential));
  reject(()->new VaultArchive.Entry("x","https://www.ozon.ru",true,new VaultCrypto.Credential("+79990000000","1234",true)));
  out.reset();VaultArchive.write(out,p,Arrays.asList(a,b));ok(!Arrays.equals(enc,out.toByteArray()));Arrays.fill(p,'\0');System.out.println("Vault archive checks: "+n+" passed");
 }
}
