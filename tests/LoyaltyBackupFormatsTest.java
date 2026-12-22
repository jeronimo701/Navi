package ru.jeronimo701.webshelf;
import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;
public class LoyaltyBackupFormatsTest {
 public static void main(String[] args)throws Exception{
  String[] formats={"EAN_13","EAN_8","UPC_A","CODE_128","CODE_39","QR_CODE","DATA_MATRIX"}, values={"4006381333931","96385074","036000291452","LOYALTY-123456","TEST-123","LOYALTY-42-Привет","CARD123456"};
  StringBuilder metadata=new StringBuilder("[");
  for(int i=0;i<formats.length;i++){if(!LoyaltyBarcode.valid(formats[i],values[i]))throw new AssertionError(formats[i]);if(i>0)metadata.append(',');metadata.append("{\"id\":\"00000000-0000-0000-0000-00000000000").append(i).append("\",\"name\":\"Test\",\"format\":\"").append(formats[i]).append("\",\"value\":\"").append(values[i]).append("\"}");}metadata.append(']');
  byte[] expect=metadata.toString().getBytes(StandardCharsets.UTF_8);char[] pass="test forever never real".toCharArray();
  String photo="00000000-0000-0000-0000-000000000000-code.jpg";byte[] original={1,2,3,4,5};
  ByteArrayOutputStream out=new ByteArrayOutputStream();LoyaltyBackup.write(out,pass,Arrays.asList(new LoyaltyBackup.Item("cards.json",()->expect.clone()),new LoyaltyBackup.Item(photo,()->original.clone())));
  Map<String,byte[]> got=new HashMap<>();LoyaltyBackup.read(new ByteArrayInputStream(out.toByteArray()),pass,(n,b)->got.put(n,b.clone()));
  if(!Arrays.equals(expect,got.get("cards.json"))||!Arrays.equals(original,got.get(photo)))throw new AssertionError("restore data changed");
  System.out.println("PASS archive with seven barcode formats + exact original code bytes");
 }
}
