package ru.jeronimo701.webshelf;
import android.content.Context;import android.graphics.*;import android.widget.ImageView;import com.google.zxing.common.BitMatrix;
final class BarcodePreview extends ImageView {
 private Bitmap raster;
 BarcodePreview(Context context){super(context);setBackgroundColor(Color.WHITE);setScaleType(ScaleType.FIT_CENTER);setContentDescription("Предпросмотр кода");}
 boolean show(String format,String text){try{
  BitMatrix m=LoyaltyBarcode.modules(format,text);boolean two=LoyaltyBarcode.twoD(format);
  int w=two?Math.max(512,m.getWidth()+8):Math.max(960,m.getWidth()+20),h=two?w:300;
  BarcodeLayout layout=BarcodeLayout.fit(m.getWidth(),m.getHeight(),two,w,h);if(layout==null){clear();return false;}
  int[] pixels=new int[w*h];java.util.Arrays.fill(pixels,0xffffffff);
  for(int y=0;y<(two?m.getHeight():1);y++)for(int x=0;x<m.getWidth();x++)if(m.get(x,y)){
   int x0=layout.x+x*layout.scale,y0=layout.y+(two?y*layout.scale:0),bh=two?layout.scale:layout.barHeight;
   for(int row=y0;row<y0+bh;row++)java.util.Arrays.fill(pixels,row*w+x0,row*w+x0+layout.scale,0xff000000);
  }
  Bitmap next=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);setImageBitmap(next);raster=next;setContentDescription("Штрихкод формата "+LoyaltyBarcode.displayName(format));return true;
 }catch(Exception e){clear();return false;}}
 void clear(){setImageDrawable(null);raster=null;}
}
