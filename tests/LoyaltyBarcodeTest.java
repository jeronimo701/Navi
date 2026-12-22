package ru.jeronimo701.webshelf;
import com.google.zxing.*;import com.google.zxing.common.*;
public class LoyaltyBarcodeTest {
 public static void main(String[] args)throws Exception{
  String[][] fixtures={{"EAN_13","4006381333931"},{"EAN_8","96385074"},{"UPC_A","036000291452"},{"CODE_128","LOYALTY-123456"},{"CODE_39","TEST-123"},{"QR_CODE","LOYALTY-42-Привет"},{"DATA_MATRIX","CARD123456"}};
  for(String[] f:fixtures){assert LoyaltyBarcode.valid(f[0],f[1]):f[0];BitMatrix b=LoyaltyBarcode.encode(f[0],f[1],640,320);int w=b.getWidth(),h=b.getHeight();int[] rgb=new int[w*h];byte[] yuv=new byte[w*h];for(int y=0;y<h;y++)for(int x=0;x<w;x++){boolean dark=b.get(x,y);rgb[y*w+x]=dark?0xff000000:0xffffffff;yuv[y*w+x]=(byte)(dark?0:255);}Result r=LoyaltyBarcode.rgb(w,h,rgb);assert r!=null:f[0]+" RGB";assert f[1].equals(r.getText()):r.getText();Result c=LoyaltyBarcode.yuv(yuv,w,h);assert c!=null:f[0]+" Y";assert f[1].equals(c.getText()):c.getText();System.out.println(f[0]+" RGB + camera luma PASS");}
  assert !LoyaltyBarcode.valid("EAN_13","4006381333932");assert !LoyaltyBarcode.valid("NONE","bad");assert !LoyaltyBarcode.valid("CODE_128","Привет");assert !LoyaltyBarcode.valid("QR_CODE","");System.out.println("Validation PASS");
 }
}
