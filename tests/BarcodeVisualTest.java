package ru.jeronimo701.webshelf;
import com.google.zxing.*;import com.google.zxing.common.BitMatrix;import java.util.Arrays;
public class BarcodeVisualTest{
 static int n=0;static void check(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 static Result simulate(String format,String value,int w,int h)throws Exception{
  BitMatrix m=LoyaltyBarcode.modules(format,value);boolean two=LoyaltyBarcode.twoD(format);BarcodeLayout p=BarcodeLayout.fit(m.getWidth(),m.getHeight(),two,w,h);check(p!=null,"fits "+format+" "+w+"x"+h);
  check(p.x>=0&&p.y>=0&&p.x+p.width<=w&&p.y+p.height<=h,"no clipping "+format);
  check(p.scale>=1&&p.x>=p.scale*(two?4:10),"extra quiet margins");
  int[] rgb=new int[w*h];Arrays.fill(rgb,0xffffffff);
  if(two){for(int y=0;y<m.getHeight();y++)for(int x=0;x<m.getWidth();x++)if(m.get(x,y))for(int sy=0;sy<p.scale;sy++)for(int sx=0;sx<p.scale;sx++)rgb[(p.y+y*p.scale+sy)*w+p.x+x*p.scale+sx]=0xff000000;}
  else for(int x=0;x<m.getWidth();x++)if(m.get(x,0))for(int y=p.y;y<p.y+p.height;y++)for(int sx=0;sx<p.scale;sx++)rgb[y*w+p.x+x*p.scale+sx]=0xff000000;
  return LoyaltyBarcode.rgb(w,h,rgb);
 }
 public static void main(String[] args)throws Exception{
  int one=0,two=0;for(String f:LoyaltyBarcode.FORMATS){if("NONE".equals(f))continue;String value=LoyaltyBarcode.sample(f);check(LoyaltyBarcode.valid(f,value),"valid example "+f);check(LoyaltyBarcode.validation(f,value).isEmpty(),"example validator "+f);check(!LoyaltyBarcode.hint(f).isEmpty(),"human format hint");if(LoyaltyBarcode.twoD(f))two++;else one++;for(int width:new int[]{320,640,1080}){Result r=simulate(f,value,width,LoyaltyBarcode.twoD(f)?320:175);check(r!=null&&value.equals(r.getText()),"real decode "+f+" "+width);}}
  check(one==5&&two==2,"5 1D + 2 2D examples");check(!LoyaltyBarcode.validation("EAN_13","2000000000014").isEmpty(),"invalid checksum rejected");check(!LoyaltyBarcode.validation("EAN_8","123").isEmpty(),"short code rejected");check(!LoyaltyBarcode.validation("UPC_A","200000000012").isEmpty(),"UPC checksum rejected");
  BitMatrix longCode=LoyaltyBarcode.modules("CODE_128","ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXYZ123456789012");check(BarcodeLayout.fit(longCode.getWidth(),1,false,100,100)==null,"no crop if insufficient screen width");check(BarcodeLayout.fit(40,40,true,45,45)==null,"quiet zone insufficient fails");check(LoyaltyBarcode.valid("QR_CODE","Привет мир"),"Unicode QR remains supported");check(!LoyaltyBarcode.valid("UNKNOWN","x"),"unknown type rejected");System.out.println("PASS "+n+" visual code example/rendering checks");
 }
}
