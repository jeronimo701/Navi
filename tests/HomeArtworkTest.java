package ru.jeronimo701.webshelf;
import java.util.*;import java.io.*;import java.awt.image.BufferedImage;import javax.imageio.ImageIO;
public class HomeArtworkTest{
 static int n;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 static String image(int w,int h)throws Exception{BufferedImage img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);img.setRGB(0,0,0xff6380a9);ByteArrayOutputStream out=new ByteArrayOutputStream();ImageIO.write(img,"png",out);return Base64.getEncoder().encodeToString(out.toByteArray());}
 public static void main(String[] args)throws Exception{
  for(int w:new int[]{1,48,96,97,768,769})for(int h:new int[]{1,96,97,768,769}){String png=image(w,h);c((HomeArtwork.png(png,true)!=null)==(w<=96&&h<=96));c((HomeArtwork.png(png,false)!=null)==(w<=768&&h<=768));}
  String png=image(96,96);byte[] b=Base64.getDecoder().decode(png);b[32]^=1;c(HomeArtwork.png(Base64.getEncoder().encodeToString(b),true)==null);c(HomeArtwork.png(Base64.getEncoder().encodeToString(Arrays.copyOf(b,33)),true)==null);
  for(String v:new String[]{"","bad","iVBORw0KGgo","data:image/png;base64,"+png,Base64.getEncoder().encodeToString(new byte[HomeArtwork.TILE_BYTES+1])})c(HomeArtwork.png(v,true)==null);
  for(String mode:new String[]{"quick","card","image","site","unknown",""})for(boolean external:new boolean[]{false,true})for(boolean target:new boolean[]{false,true})c(HomeArtwork.effective(mode,external,target).equals(external||!target?"site":HomeArtwork.mode(mode)));
  c(HomeArtwork.id("abc-123").equals("abc-123"));c(HomeArtwork.id("../../path").isEmpty());c(HomeArtwork.id("http://example").isEmpty());c(HomeArtwork.badge("qr").equals("qr"));c(HomeArtwork.badge("barcode").equals("barcode"));c(HomeArtwork.badge("a").isEmpty());c(HomeArtwork.id(null).isEmpty());
  System.out.println("PASS "+n+" static artwork PNG dimensions/CRC, bounds, primary action and icon policy checks");
 }
}
