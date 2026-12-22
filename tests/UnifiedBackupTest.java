package ru.jeronimo701.webshelf;
import java.io.*;import java.util.*;
public class UnifiedBackupTest {
 static int n=0;static void check(boolean b){if(!b)throw new AssertionError();n++;}interface Fail{void run()throws Exception;}
 static void reject(Fail f){try{f.run();throw new AssertionError("accepted");}catch(Exception good){n++;}}
 static byte[] write(char[] p,List<UnifiedBackup.Item> list)throws Exception{ByteArrayOutputStream o=new ByteArrayOutputStream();UnifiedBackup.write(o,p,list);return o.toByteArray();}
 static Map<String,byte[]> read(byte[] b,char[] p)throws Exception{Map<String,byte[]> m=new LinkedHashMap<>();UnifiedBackup.read(new ByteArrayInputStream(b),p,(k,v)->m.put(k,v.clone()));return m;}
 public static void main(String[] args)throws Exception{
 char[] p="example testing archive".toCharArray(),wrong="different archive password".toCharArray();
 ByteArrayOutputStream nested=new ByteArrayOutputStream();VaultArchive.Entry entry=new VaultArchive.Entry("test-site","https://www.ozon.ru",true,new VaultCrypto.Credential("test-account","synthetic secret",false));VaultArchive.write(nested,p,Arrays.asList(entry));byte[] enc=nested.toByteArray();
 List<UnifiedBackup.Item> all=Arrays.asList(new UnifiedBackup.Item("manifest",()->new byte[]{7}),new UnifiedBackup.Item("config.json",()->"config sample".getBytes()),new UnifiedBackup.Item("cards.json",()->"[]".getBytes()),new UnifiedBackup.Item("vault.enc",()->enc.clone()));
 byte[] a=write(p,all),b=write(p,all);check(!Arrays.equals(a,b));Map<String,byte[]> r=read(a,p);check(r.size()==4);check(r.get("manifest")[0]==7);check(new String(r.get("config.json")).equals("config sample"));check(new String(r.get("cards.json")).equals("[]"));check(VaultArchive.read(new ByteArrayInputStream(r.get("vault.enc")),p).get(0).key().equals(entry.key()));check(!new String(a).contains("synthetic secret"));check(!new String(a).contains("config sample"));
 reject(()->read(a,wrong));byte[] tampered=a.clone();tampered[tampered.length-1]^=1;reject(()->read(tampered,p));reject(()->read(Arrays.copyOf(a,a.length-1),p));reject(()->read(Arrays.copyOf(a,a.length+1),p));reject(()->write(p,Arrays.asList(new UnifiedBackup.Item("manifest",()->new byte[]{1}),new UnifiedBackup.Item("../secret",()->new byte[]{0}))));reject(()->write(p,Arrays.asList(new UnifiedBackup.Item("manifest",()->new byte[]{1}),new UnifiedBackup.Item("config.json",()->new byte[]{0}),new UnifiedBackup.Item("config.json",()->new byte[]{0}))));reject(()->write("short".toCharArray(),all));
 ByteArrayOutputStream legacy=new ByteArrayOutputStream();LoyaltyBackup.write(legacy,p,Arrays.asList(new LoyaltyBackup.Item("cards.json",()->"[]".getBytes())));reject(()->read(legacy.toByteArray(),p));LoyaltyBackup.read(new ByteArrayInputStream(legacy.toByteArray()),p,(k,v)->check(k.equals("cards.json")));reject(()->read(enc,p));check(VaultArchive.read(new ByteArrayInputStream(enc),p).size()==1);reject(()->LoyaltyBackup.read(new ByteArrayInputStream(a),p,(k,v)->{}));reject(()->VaultArchive.read(new ByteArrayInputStream(a),p));
 System.out.println("Unified backup: "+n+" checks PASS");
 }
}
