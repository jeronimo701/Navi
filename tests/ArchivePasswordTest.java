package ru.jeronimo701.webshelf;
import java.util.*;
import java.io.*;
public class ArchivePasswordTest {
 static void c(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  char[] p="1234".toCharArray();
  c(!ArchivePassword.valid("123".toCharArray()));c(ArchivePassword.valid(p));c(!ArchivePassword.allowed(p,false));c(ArchivePassword.allowed(p,true));c(ArchivePassword.allowed("abcdefghij".toCharArray(),false));c(!ArchivePassword.valid(null));c(!ArchivePassword.valid(new char[257]));c(ArchivePassword.valid("😀😀😀😀".toCharArray()));
  ByteArrayOutputStream o=new ByteArrayOutputStream();
  UnifiedBackup.write(o,p,Collections.singletonList(new UnifiedBackup.Item("manifest",()->new byte[]{1})));
  UnifiedBackup.read(new ByteArrayInputStream(o.toByteArray()),p,(n,b)->c(n.equals("manifest")&&b[0]==1));
  o.reset();LoyaltyBackup.write(o,p,Collections.singletonList(new LoyaltyBackup.Item("cards.json",()->new byte[]{1})));
  LoyaltyBackup.read(new ByteArrayInputStream(o.toByteArray()),p,(n,b)->c(n.equals("cards.json")&&b[0]==1));
  o.reset();VaultArchive.Entry e=new VaultArchive.Entry("fixture","https://www.ozon.ru",true,new VaultCrypto.Credential("test","password",false));
  VaultArchive.write(o,p,Collections.singletonList(e));c(VaultArchive.read(new ByteArrayInputStream(o.toByteArray()),p).size()==1);
  System.out.println("PASS short password policy and all three encrypted archive round trips");
 }
}
