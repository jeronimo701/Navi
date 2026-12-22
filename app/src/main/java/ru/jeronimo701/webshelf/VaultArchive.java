package ru.jeronimo701.webshelf;
import java.io.*;import java.nio.charset.StandardCharsets;import java.security.SecureRandom;import java.util.*;
import javax.crypto.Cipher;
/** Internal portable encrypted record codec. Not an export UI, not a file or backup reader API. */
final class VaultArchive {
 private static final byte[] MAGIC="WSVAULT1".getBytes(StandardCharsets.US_ASCII);
 private static final int MAX=64,MAX_FRAME=8192,MAX_TOTAL=MAX*(MAX_FRAME+8)+64;
 static final class Entry {
  final String id,origin;final boolean lock;final VaultCrypto.Credential credential;
  Entry(String i,String o,boolean l,VaultCrypto.Credential c){if(!VaultPolicy.ORIGINS.contains(o)||!o.equals(VaultPolicy.origin(o)))throw new IllegalArgumentException();VaultPolicy.record(i,o);VaultPolicy.validate(c.login,c.password,c.sms);id=i;origin=o;lock=l;credential=c;}
  String key(){return VaultPolicy.record(id,origin);}
 }
 private static byte[] header(byte[] salt,byte[] nonce,int count)throws IOException{
  ByteArrayOutputStream b=new ByteArrayOutputStream();DataOutputStream d=new DataOutputStream(b);
  d.write(MAGIC);d.writeInt(LoyaltyBackup.ITERATIONS);d.write(salt);d.write(nonce);d.writeInt(count);d.flush();return b.toByteArray();
 }
 private static void checkPassword(char[] p){if(p==null||p.length<12||p.length>256)throw new IllegalArgumentException("archive passphrase");}
 private static final class PlainBuffer extends ByteArrayOutputStream {void wipe(){Arrays.fill(buf,(byte)0);reset();}}
 static void write(OutputStream raw,char[] password,List<Entry> entries)throws Exception{
  checkPassword(password);if(entries==null||entries.isEmpty()||entries.size()>MAX)throw new IOException("count");
  Set<String> seen=new HashSet<>();for(Entry e:entries)if(e==null||!seen.add(e.key()))throw new IOException("duplicate");
  SecureRandom rng=new SecureRandom();byte[] salt=new byte[16],nonce=new byte[8];rng.nextBytes(salt);rng.nextBytes(nonce);
  byte[] h=header(salt,nonce,entries.size()),key=LoyaltyBackup.derive(password,salt);
  DataOutputStream out=new DataOutputStream(raw);try{out.write(h);
   for(int i=0;i<entries.size();i++){
    Entry e=entries.get(i);PlainBuffer buf=new PlainBuffer();byte[] c=null,p=null;
    try{c=VaultCrypto.encode(e.credential.login,e.credential.password,e.credential.sms);
     DataOutputStream d=new DataOutputStream(buf);d.writeUTF(e.id);d.writeUTF(e.origin);d.writeBoolean(e.lock);d.writeShort(c.length);d.write(c);d.flush();p=buf.toByteArray();
     if(p.length+16>MAX_FRAME)throw new IOException("record limit");
     byte[] enc=LoyaltyBackup.crypt(Cipher.ENCRYPT_MODE,key,nonce,h,i,p.length+16,p);
     out.writeInt(i);out.writeInt(enc.length);out.write(enc);
    }finally{buf.wipe();if(c!=null)Arrays.fill(c,(byte)0);if(p!=null)Arrays.fill(p,(byte)0);}
   }out.flush();
  }finally{Arrays.fill(key,(byte)0);}
 }
 /** Reads all records and authenticates EOF before return. Caller must remain private and require user/device authorization before import. */
 static List<Entry> read(InputStream raw,char[] password)throws Exception{
  checkPassword(password);DataInputStream in=new DataInputStream(new BufferedInputStream(raw));byte[] m=new byte[MAGIC.length];
  in.readFully(m);if(!Arrays.equals(m,MAGIC)||in.readInt()!=LoyaltyBackup.ITERATIONS)throw new IOException("unsupported");
  byte[] salt=new byte[16],nonce=new byte[8];in.readFully(salt);in.readFully(nonce);int count=in.readInt();if(count<1||count>MAX)throw new IOException("count");
  byte[] h=header(salt,nonce,count),key=LoyaltyBackup.derive(password,salt);
  ArrayList<Entry> result=new ArrayList<>();Set<String> seen=new HashSet<>();int total=h.length;
  try{for(int i=0;i<count;i++){
    if(in.readInt()!=i)throw new IOException("index");int n=in.readInt();if(n<16||n>MAX_FRAME||(total+=n+8)>MAX_TOTAL)throw new IOException("frame");
    byte[] enc=new byte[n];in.readFully(enc);byte[] p=LoyaltyBackup.crypt(Cipher.DECRYPT_MODE,key,nonce,h,i,n,enc),c=null;
    try{DataInputStream d=new DataInputStream(new ByteArrayInputStream(p));String id=d.readUTF(),origin=d.readUTF();boolean lock=d.readBoolean();int size=d.readUnsignedShort();if(size<1||size!=d.available())throw new IOException("record");
     c=new byte[size];d.readFully(c);Entry e=new Entry(id,origin,lock,VaultCrypto.decode(c));if(!seen.add(e.key()))throw new IOException("duplicate");result.add(e);
    }finally{Arrays.fill(p,(byte)0);if(c!=null)Arrays.fill(c,(byte)0);}
   }if(in.read()!=-1)throw new IOException("trailing");return Collections.unmodifiableList(result);
  }catch(Exception e){result.clear();throw e;}finally{Arrays.fill(key,(byte)0);}
 }
}
