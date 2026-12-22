package ru.jeronimo701.webshelf;
import java.io.*;import java.nio.channels.FileChannel;import java.nio.file.*;import java.nio.charset.StandardCharsets;import java.util.*;
/** Private generation selection. No fallback to legacy if a committed pointer is malformed. */
final class VaultGeneration {
 final File root;
 VaultGeneration(File r){root=r;}
 File current()throws IOException{File pointer=new File(root,"ACTIVE");if(!pointer.exists())return root;
  if(!pointer.isFile()||pointer.length()>64)throw new IOException("pointer");
  String name=new String(Files.readAllBytes(pointer.toPath()),StandardCharsets.US_ASCII);
  if(!name.matches("gen-[a-f0-9]{32}"))throw new IOException("pointer");
  File active=new File(root,name);if(!active.isDirectory())throw new IOException("generation");return active;}
 File stage()throws IOException{if(!root.isDirectory()&&!root.mkdirs())throw new IOException("root");File d=new File(root,"gen-"+UUID.randomUUID().toString().replace("-",""));if(!d.mkdir())throw new IOException("stage");return d;}
 boolean commit(File stage)throws IOException{if(!root.equals(stage.getParentFile())||!stage.getName().matches("gen-[a-f0-9]{32}")||!stage.isDirectory())throw new IOException("stage");
  // Require directory fsync support before switching, even if this means restore is unavailable.
  syncDirectory(stage);syncDirectory(root);
  File temp=File.createTempFile("pointer-", ".tmp",root);
  try{try(FileOutputStream out=new FileOutputStream(temp)){out.write(stage.getName().getBytes(StandardCharsets.US_ASCII));out.getFD().sync();}
   Files.move(temp.toPath(),new File(root,"ACTIVE").toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   try{syncDirectory(root);return true;}catch(IOException e){return false;} // Retain old ciphertext and keys if durability is uncertain.
  }finally{if(temp.exists())temp.delete();}
 }
 private static void syncDirectory(File d)throws IOException{try(FileChannel channel=FileChannel.open(d.toPath(),StandardOpenOption.READ)){channel.force(true);}}
 static void erase(File d){File[] files=d.listFiles();if(files!=null)for(File f:files)if(f.isFile())f.delete();d.delete();}
}
