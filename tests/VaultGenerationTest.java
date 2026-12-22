package ru.jeronimo701.webshelf;
import java.io.*;import java.nio.file.*;import java.nio.charset.StandardCharsets;
public class VaultGenerationTest{
 static int n;static void ok(boolean b){if(!b)throw new AssertionError();n++;}
 public static void main(String[] args)throws Exception{
  File root=Files.createTempDirectory("vault-fixture").toFile();VaultGeneration g=new VaultGeneration(root);
  ok(g.current().equals(root));File legacy=new File(root,"legacy");Files.write(legacy.toPath(),new byte[]{1});
  File stage=g.stage();Files.write(new File(stage,"test").toPath(),new byte[]{2});
  ok(g.current().equals(root));VaultGeneration.erase(stage);ok(g.current().equals(root)&&legacy.exists());
  stage=g.stage();File record=new File(stage,"test");Files.write(record.toPath(),new byte[]{3});g.commit(stage);ok(g.current().equals(stage)&&record.isFile());
  File newer=g.stage();Files.write(new File(newer,"test").toPath(),new byte[]{4});ok(g.current().equals(stage));VaultGeneration.erase(newer);ok(g.current().equals(stage)&&record.exists());
  try{g.commit(new File(root,"invalid"));throw new AssertionError();}catch(IOException e){n++;}ok(g.current().equals(stage));
  newer=g.stage();Files.write(new File(newer,"test").toPath(),new byte[]{5});g.commit(newer);ok(g.current().equals(newer)&&record.exists());
  Files.write(new File(root,"ACTIVE").toPath(),"../other".getBytes(StandardCharsets.US_ASCII));try{g.current();throw new AssertionError();}catch(IOException e){n++;}
  VaultGeneration.erase(stage);VaultGeneration.erase(newer);VaultGeneration.erase(root);
  System.out.println("Vault generation fault checks: "+n+" passed");
 }
}
