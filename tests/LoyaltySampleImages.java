package ru.jeronimo701.webshelf;
import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import com.google.zxing.Result;
import com.google.zxing.common.BitMatrix;
import java.util.Arrays;
public class LoyaltySampleImages{
 public static void main(String[] args)throws Exception{
  for(String f:LoyaltyBarcode.FORMATS){if("NONE".equals(f))continue;String sample=LoyaltyBarcode.sample(f);boolean two=LoyaltyBarcode.twoD(f);int w=two?360:720,h=two?360:180;BitMatrix m=LoyaltyBarcode.modules(f,sample);BarcodeLayout l=BarcodeLayout.fit(m.getWidth(),m.getHeight(),two,w,h);if(l==null)throw new AssertionError(f);
   int[] a=new int[w*h];Arrays.fill(a,0xffffffff);
   for(int y=0;y<(two?m.getHeight():1);y++)for(int x=0;x<m.getWidth();x++)if(m.get(x,y)){int x0=l.x+x*l.scale,y0=l.y+(two?y*l.scale:0),bh=two?l.scale:l.barHeight;for(int r=y0;r<y0+bh;r++)Arrays.fill(a,r*w+x0,r*w+x0+l.scale,0xff000000);}
   BufferedImage b=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);b.setRGB(0,0,w,h,a,0,w);
   File out=new File(args[0],f+".png");ImageIO.write(b,"PNG",out);
   BufferedImage re=ImageIO.read(out);Result r=LoyaltyBarcode.rgb(w,h,re.getRGB(0,0,w,h,null,0,w));if(r==null||!sample.equals(r.getText()))throw new AssertionError(f+" decode PNG");System.out.println(f+" PNG roundtrip "+out.length()+" bytes");
  }
 }
}
