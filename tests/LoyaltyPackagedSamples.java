package ru.jeronimo701.webshelf;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import com.google.zxing.Result;
public class LoyaltyPackagedSamples {
 public static void main(String[] args)throws Exception{int n=0;for(String f:LoyaltyBarcode.FORMATS){if("NONE".equals(f))continue;BufferedImage image=ImageIO.read(new File("app/src/main/assets/loyalty_examples/"+f+".png"));if(image==null)throw new AssertionError(f);int w=image.getWidth(),h=image.getHeight();int[] data=image.getRGB(0,0,w,h,null,0,w);boolean white=false,black=false;for(int p:data){white|=p==0xffffffff;black|=p==0xff000000;}if(!white||!black)throw new AssertionError("blank "+f);Result r=LoyaltyBarcode.rgb(w,h,data);if(r==null||!r.getText().equals(LoyaltyBarcode.sample(f))||!r.getBarcodeFormat().name().equals(f))throw new AssertionError("actual asset "+f);System.out.println("PASS packaged "+f+" "+w+"×"+h);n++;}if(n!=7)throw new AssertionError(n);System.out.println("PASS "+n+" authentic nonblank bundled format PNG decode");}
}
