package ru.jeronimo701.webshelf;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.Arrays;
final class VaultCrypto {
 /** AndroidKeyStore generators require explicit initialization with their alias and authorization policy. */
 static SecretKey generateInitializedKey(KeyGenerator g,java.security.spec.AlgorithmParameterSpec spec)throws Exception{g.init(spec);return g.generateKey();}
 static byte[] aad(String record,String alias,boolean lock){return ("WebShelf vault v1\n"+record+"\n"+alias+"\n"+lock).getBytes(StandardCharsets.UTF_8);}
 static byte[] encode(String login,String password,boolean sms)throws IOException{VaultPolicy.validate(login,password,sms);ByteArrayOutputStream out=new ByteArrayOutputStream();DataOutputStream d=new DataOutputStream(out);d.writeBoolean(sms);d.writeUTF(login);d.writeUTF(password);d.flush();return out.toByteArray();}
 static final class Credential {final String login,password;final boolean sms;Credential(String l,String p,boolean s){login=l;password=p;sms=s;}}
 static Credential decode(byte[] data)throws IOException{DataInputStream d=new DataInputStream(new ByteArrayInputStream(data));boolean s=d.readBoolean();String l=d.readUTF(),p=d.readUTF();if(d.read()!=-1)throw new IOException();VaultPolicy.validate(l,p,s);return new Credential(l,p,s);}
 static byte[] decrypt(javax.crypto.SecretKey key,byte[] aad,byte[] iv,byte[] encrypted)throws Exception{if(iv.length!=12||encrypted.length<16||encrypted.length>8192)throw new IOException();Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,iv));c.updateAAD(aad);return c.doFinal(encrypted);}
}
