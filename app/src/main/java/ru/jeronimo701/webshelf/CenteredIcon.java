package ru.jeronimo701.webshelf;
import android.graphics.*;
import android.graphics.drawable.*;
/** Small native vector drawn at the exact control bounds center, independent of font baseline. */
final class CenteredIcon extends Drawable{
 private final String shape;private final int size;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final boolean on;
 CenteredIcon(String shape,int color,int size,boolean on){this.shape=shape;this.size=size;this.on=on;p.setColor(color);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
 static boolean known(String s){return "back".equals(s)||"refresh".equals(s)||"home".equals(s)||"menu".equals(s)||"gear".equals(s)||"sun".equals(s);}
 static Drawable layer(Drawable bg,String shape,int color,int size,boolean selected){return new LayerDrawable(new Drawable[]{bg,new CenteredIcon(shape,color,size,selected)});}
 @Override public void draw(Canvas c){Rect b=getBounds();float scale=Math.min(size,Math.min(b.width(),b.height()))/24f;if(scale<=0)return;int saved=c.save();c.translate(b.exactCenterX(),b.exactCenterY());c.scale(scale,scale);p.setStrokeWidth(1.8f);p.setStyle(Paint.Style.STROKE);
 if(shape.equals("sun")){if(on)p.setStyle(Paint.Style.FILL);c.drawCircle(0,0,4.2f,p);p.setStyle(Paint.Style.STROKE);for(int i=0;i<8;i++){double a=Math.PI*i/4;c.drawLine((float)(6.8*Math.cos(a)),(float)(6.8*Math.sin(a)),(float)(10*Math.cos(a)),(float)(10*Math.sin(a)),p);}}
 else if(shape.equals("menu")){for(int i=-1;i<=1;i++)c.drawLine(-8,i*5,8,i*5,p);}
 else if(shape.equals("back")){c.drawLine(-8,0,8,0,p);c.drawLine(-8,0,-1,-6,p);c.drawLine(-8,0,-1,6,p);}
 else if(shape.equals("refresh")){c.drawArc(-8,-8,8,8,40,300,false,p);c.drawLine(7,-7,7,-1,p);c.drawLine(7,-1,1,-1,p);}
 else if(shape.equals("home")){Path hp=new Path();hp.moveTo(-9,-1);hp.lineTo(0,-9);hp.lineTo(9,-1);hp.moveTo(-7,-2);hp.lineTo(-7,8);hp.lineTo(7,8);hp.lineTo(7,-2);c.drawPath(hp,p);}
 else if(shape.equals("gear")){Path gear=new Path();for(int i=0;i<32;i++){double a=Math.PI*2*i/32;float r=(i%4==1||i%4==2)?9f:7f;float x=(float)Math.cos(a)*r,y=(float)Math.sin(a)*r;if(i==0)gear.moveTo(x,y);else gear.lineTo(x,y);}gear.close();c.drawPath(gear,p);c.drawCircle(0,0,2.8f,p);}
 c.restoreToCount(saved);}
 @Override public void setAlpha(int a){p.setAlpha(a);invalidateSelf();}
 @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
