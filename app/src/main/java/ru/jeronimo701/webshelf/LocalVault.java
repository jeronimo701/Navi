package ru.jeronimo701.webshelf;
import android.content.Context;import android.app.KeyguardManager;
import android.security.keystore.*;import android.util.AtomicFile;
import java.io.*;import java.security.KeyStore;import java.util.*;
import javax.crypto.*;
final class LocalVault {
 private final Context app;private final File dir;private final VaultGeneration generations;private static final String PREFIX="webshelf-vault-v1-";private static final Object MUTEX=new Object();
 LocalVault(Context c){app=c.getApplicationContext();dir=new File(app.getNoBackupFilesDir(),"credentials-v1");generations=new VaultGeneration(dir);}
 private static AtomicFile file(File location,String record){return new AtomicFile(new File(location,record+".bin"));}
 private File current()throws VaultFailure{try{return generations.current();}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.RECORD,e);}}
 private AtomicFile file(String id,String site)throws VaultFailure{try{return file(current(),VaultPolicy.record(id,VaultPolicy.origin(site)));}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.RECORD,e);}}
 private static boolean present(AtomicFile f){File b=f.getBaseFile();return b.isFile()||new File(b.getPath()+".bak").isFile();}
 boolean has(String id,String site){synchronized(MUTEX){try{return present(file(id,site));}catch(Exception e){return false;}}}
 boolean lockRequired(String id,String site)throws Exception{synchronized(MUTEX){return read(id,site).lock;}}
 // Old API30+ records were created with DEVICE_CREDENTIAL alone; query actual key policy.
 boolean requiresCredentialOnly(String id,String site)throws Exception{synchronized(MUTEX){
  Header h=read(id,site);if(!h.lock||android.os.Build.VERSION.SDK_INT<30)return false;
  try{SecretKey k=(SecretKey)ks().getKey(h.alias,null);if(k==null)throw new java.security.InvalidKeyException();KeyInfo info=(KeyInfo)SecretKeyFactory.getInstance(k.getAlgorithm(),"AndroidKeyStore").getKeySpec(k,KeyInfo.class);return (info.getUserAuthenticationType()&KeyProperties.AUTH_BIOMETRIC_STRONG)==0;}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.KEY_READ,e);}
 }}
 private KeyStore ks()throws Exception{KeyStore k=KeyStore.getInstance("AndroidKeyStore");k.load(null);return k;}
 private static final class Header{String alias;boolean lock;byte[] iv,data;}
 private static Header parse(String r,byte[] b)throws Exception{if(b.length>10000)throw new IOException();DataInputStream in=new DataInputStream(new ByteArrayInputStream(b));if(in.readInt()!=0x57535631)throw new IOException();Header h=new Header();h.lock=in.readBoolean();h.alias=in.readUTF();if(!h.alias.matches(PREFIX+r+"-[a-f0-9]{32}"))throw new IOException();h.iv=new byte[12];in.readFully(h.iv);int n=in.readInt();if(n<16||n>8192)throw new IOException();h.data=new byte[n];in.readFully(h.data);if(in.read()!=-1)throw new IOException();return h;}
 private Header read(String id,String site)throws Exception{try{return parse(VaultPolicy.record(id,VaultPolicy.origin(site)),file(id,site).readFully());}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.RECORD,e);}}
 private boolean secure(){KeyguardManager km=app.getSystemService(KeyguardManager.class);return km!=null&&km.isDeviceSecure()&&!km.isDeviceLocked();}
 private void removeKey(String alias){try{ks().deleteEntry(alias);}catch(Exception ignored){}}
 private String writeRecord(File location,String r,String login,String password,boolean sms,boolean lock)throws Exception{
  try{VaultPolicy.validate(login,password,sms);}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.INPUT,e);}
  if(lock&&!secure())throw VaultFailure.at(VaultFailure.Stage.AUTH,new SecurityException());
  if(!location.isDirectory()&&!location.mkdirs())throw VaultFailure.at(VaultFailure.Stage.STORAGE,new IOException());
  AtomicFile f=file(location,r);
  String alias=PREFIX+r+"-"+UUID.randomUUID().toString().replace("-","");
  byte[] plain;try{plain=VaultCrypto.encode(login,password,sms);}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.INPUT,e);}
  FileOutputStream stream=null;boolean committed=false;VaultFailure.Stage stage=VaultFailure.Stage.KEY_CREATE;
  try{KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");KeyGenParameterSpec.Builder b=new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setRandomizedEncryptionRequired(true).setKeySize(256);
   if(lock){b.setUserAuthenticationRequired(true);if(android.os.Build.VERSION.SDK_INT>=30)b.setUserAuthenticationParameters(60,KeyProperties.AUTH_DEVICE_CREDENTIAL|KeyProperties.AUTH_BIOMETRIC_STRONG);else b.setUserAuthenticationValidityDurationSeconds(60);}
   SecretKey key=VaultCrypto.generateInitializedKey(g,b.build());stage=VaultFailure.Stage.CRYPTO;Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key);c.updateAAD(VaultCrypto.aad(r,alias,lock));byte[] enc=c.doFinal(plain);byte[] iv=c.getIV();if(iv.length!=12)throw new IOException();byte[] check=VaultCrypto.decrypt(key,VaultCrypto.aad(r,alias,lock),iv,enc);try{if(!Arrays.equals(check,plain))throw new IOException("verify");}finally{Arrays.fill(check,(byte)0);}
   // Use committed record verification, not AtomicFile's void finishWrite result alone.
   stage=VaultFailure.Stage.STORAGE;stream=f.startWrite();DataOutputStream out=new DataOutputStream(stream);out.writeInt(0x57535631);out.writeBoolean(lock);out.writeUTF(alias);out.write(iv);out.writeInt(enc.length);out.write(enc);out.flush();stream.getFD().sync();f.finishWrite(stream);stream=null;
   stage=VaultFailure.Stage.VERIFY;Header stored=parse(r,f.readFully());if(!alias.equals(stored.alias)||!Arrays.equals(iv,stored.iv)||stored.lock!=lock||!Arrays.equals(enc,stored.data))throw new IOException();committed=true;return alias;
  }catch(Exception e){throw VaultFailure.at(stage,e);}finally{Arrays.fill(plain,(byte)0);if(stream!=null)f.failWrite(stream);
   if(!committed){ // If uncertain whether record actually committed, retaining a new orphan key is safer than data destruction.
    boolean referenced=true;try{referenced=present(f)&&alias.equals(parse(r,f.readFully()).alias);}catch(Exception ignored){}if(!referenced)removeKey(alias);
   }
  }
 }
 void save(String id,String site,String login,String password,boolean sms,boolean lock)throws Exception{synchronized(MUTEX){
  String r=VaultPolicy.record(id,VaultPolicy.origin(site));File current=current();AtomicFile f=file(current,r);String old=null;try{if(present(f))old=parse(r,f.readFully()).alias;}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.RECORD,e);}
  String alias=writeRecord(current,r,login,password,sms,lock);if(old!=null&&!old.equals(alias))removeKey(old);
 }}
 VaultCrypto.Credential load(String id,String site)throws Exception{synchronized(MUTEX){String r=VaultPolicy.record(id,VaultPolicy.origin(site));Header h=read(id,site);if(h.lock&&!secure())throw VaultFailure.at(VaultFailure.Stage.AUTH,new SecurityException());SecretKey key;try{key=(SecretKey)ks().getKey(h.alias,null);if(key==null)throw new java.security.InvalidKeyException();}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.KEY_READ,e);}byte[] p;try{p=VaultCrypto.decrypt(key,VaultCrypto.aad(r,h.alias,h.lock),h.iv,h.data);}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.READ_CRYPTO,e);}try{return VaultCrypto.decode(p);}catch(Exception e){throw VaultFailure.at(VaultFailure.Stage.RECORD,e);}finally{Arrays.fill(p,(byte)0);}}}
 void delete(String id,String site)throws Exception{synchronized(MUTEX){AtomicFile f=file(id,site);String r=VaultPolicy.record(id,VaultPolicy.origin(site));KeyStore k=ks();Enumeration<String> aliases=k.aliases();List<String> del=new ArrayList<>();while(aliases.hasMoreElements()){String a=aliases.nextElement();if(a.startsWith(PREFIX+r+"-"))del.add(a);}for(String a:del)k.deleteEntry(a);f.delete();}}
 /** Caller must show explicit review, require fresh device-authentication, and validate current config. All selected records commit together. */
 void restore(List<VaultArchive.Entry> entries,Set<String> approved,java.util.function.BooleanSupplier authorization)throws Exception{synchronized(MUTEX){
  if(!authorization.getAsBoolean()||!secure()||entries.isEmpty()||entries.size()>64)throw new SecurityException();
  Set<String> seen=new HashSet<>();for(VaultArchive.Entry e:entries)if(!approved.contains(e.key())||!seen.add(e.key()))throw new SecurityException();
  File old=generations.current(),stage=generations.stage();List<String> created=new ArrayList<>(),replaced=new ArrayList<>();boolean committed=false,durable=false;
  try{
   // Migrate unchanged encrypted records without decrypting or requiring old auth. Copy only recognized private record files.
   Set<String> records=new HashSet<>();File[] files=old.listFiles();if(files!=null)for(File f:files){String n=f.getName();if(n.matches("[a-f0-9]{64}\\.bin(?:\\.bak)?"))records.add(n.substring(0,64));}
   Set<String> finalRecords=new HashSet<>(records);finalRecords.addAll(seen);if(finalRecords.size()>128)throw new IOException("record limit");
   for(String r:records){byte[] bytes=file(old,r).readFully();Header h=parse(r,bytes);if(seen.contains(r)){replaced.add(h.alias);continue;}
    File dest=new File(stage,r+".bin");try(FileOutputStream out=new FileOutputStream(dest)){out.write(bytes);out.getFD().sync();}
    if(!Arrays.equals(bytes,file(stage,r).readFully()))throw new IOException("copy");
   }
   for(VaultArchive.Entry e:entries){if(!authorization.getAsBoolean())throw new SecurityException();String alias=writeRecord(stage,e.key(),e.credential.login,e.credential.password,e.credential.sms,true);created.add(alias);
     Header h=parse(e.key(),file(stage,e.key()).readFully());byte[] p=VaultCrypto.decrypt((SecretKey)ks().getKey(alias,null),VaultCrypto.aad(e.key(),alias,true),h.iv,h.data);
     try{VaultCrypto.Credential actual=VaultCrypto.decode(p);if(!actual.login.equals(e.credential.login)||!actual.password.equals(e.credential.password)||actual.sms!=e.credential.sms)throw new IOException("verify");}finally{Arrays.fill(p,(byte)0);}
   }
   if(!authorization.getAsBoolean())throw new SecurityException();durable=generations.commit(stage);committed=true;
  }finally{
   if(!committed){boolean active=true;try{active=generations.current().equals(stage);}catch(Exception ignored){}if(!active){for(String alias:created)removeKey(alias);VaultGeneration.erase(stage);}}
  }
  // Pointer switch completed. If directory durability was uncertain, preserve old ciphertext and keys.
  if(!durable)return;
  // Unchanged ciphertext now lives in the new generation.
  for(String alias:replaced)removeKey(alias);
  if(old.equals(dir)){File[] files=old.listFiles();if(files!=null)for(File f:files)if(f.isFile()&&f.getName().matches("[a-f0-9]{64}\\.bin(?:\\.bak|\\.new)?"))f.delete();}else VaultGeneration.erase(old);
 }}
}
