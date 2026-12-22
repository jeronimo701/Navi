package ru.jeronimo701.webshelf;
import android.graphics.*;
import android.graphics.drawable.Drawable;
/** One bottom stroke with short curved ends, not a closed border. */
final class CategoryHighlight extends Drawable {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final Path underline=new Path();private final int fill,line;private final float density;private int alpha=255;
 CategoryHighlight(int fill,int line,float density){this.fill=fill;this.line=line;this.density=density;}
 private int faded(int c){return(c&0xffffff)|((c>>>24)*alpha/255<<24);}
 @Override public void draw(Canvas canvas){Rect b=getBounds();float left=b.left+density*.5f,right=b.right-density*.5f,bottom=b.bottom-density*.5f;if(right<=left||bottom<=b.top)return;
 if((fill>>>24)!=0){float glow=Math.min(density*CategorySpacingPolicy.GLOW_DP,bottom-b.top);if(glow>0){p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);p.setShader(new LinearGradient(left,bottom-glow,left,bottom,fill&0xffffff,faded(fill),Shader.TileMode.CLAMP));canvas.drawRoundRect(left,bottom-glow,right,bottom,density*4,density*4,p);p.setShader(null);}}
 float rise=Math.min(density*5,Math.min((right-left)/4,(bottom-b.top)/3));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,density));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setColor(faded(line));underline.reset();underline.moveTo(left,bottom-rise);underline.quadTo(left,bottom,left+rise,bottom);underline.lineTo(right-rise,bottom);underline.quadTo(right,bottom,right,bottom-rise);canvas.drawPath(underline,p);}
 @Override public void setAlpha(int a){alpha=Math.max(0,Math.min(255,a));invalidateSelf();}
 @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
