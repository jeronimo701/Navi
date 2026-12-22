package ru.jeronimo701.webshelf;
import android.content.res.Resources;
import android.graphics.*;
import android.graphics.drawable.*;
import java.util.*;
/** Original small line illustrations, created once per palette/pattern/strength; no web data. */
final class HomeDoodles {
 private static final LinkedHashMap<String,Bitmap> CACHE=new LinkedHashMap<String,Bitmap>(8,.75f,true){protected boolean removeEldestEntry(Map.Entry<String,Bitmap> e){return size()>6;}};
 static Drawable drawable(Resources resources,String mode,int bg,int ink,int muted,int accent,int requested,boolean eink){
  String id=HomePatternPolicy.valid(mode);int strength=HomePatternPolicy.strength(requested,eink),color=HomePatternPolicy.ink(bg,ink,muted,accent,strength);
  if("none".equals(id)||strength==0||color==bg)return new ColorDrawable(bg);
  float density=resources.getDisplayMetrics().density;int px=Math.max(120,Math.min(640,Math.round(HomePatternPolicy.TILE*density)));String key=id+":"+bg+":"+ink+":"+muted+":"+accent+":"+strength+":"+eink+":"+px;
  Bitmap bitmap; synchronized(CACHE){bitmap=CACHE.get(key);if(bitmap==null){bitmap=Bitmap.createBitmap(px,px,Bitmap.Config.ARGB_8888);bitmap.setDensity(Math.round(px*160f/HomePatternPolicy.TILE));Canvas c=new Canvas(bitmap);c.drawColor(bg);float scale=px/(float)HomePatternPolicy.TILE;c.scale(scale,scale);Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);pen.setStyle(Paint.Style.STROKE);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);pen.setColor(color);for(float[] item:HomePatternPolicy.placement(id)){pen.setColor(HomePatternPolicy.motifInk(bg,ink,muted,accent,strength,eink,item));float radius=(float)HomePatternPolicy.radius(item[2]);for(int dx:HomePatternPolicy.wrapOffsets(item[0],radius))for(int dy:HomePatternPolicy.wrapOffsets(item[1],radius)){c.save();c.translate(item[0]+dx,item[1]+dy);c.rotate(item[3]);c.scale(item[2],item[2]);pen.setStrokeWidth(.13f);draw(c,pen,id,(int)item[4]);c.restore();}}CACHE.put(key,bitmap);}}
  BitmapDrawable d=new BitmapDrawable(resources,bitmap);d.setTileModeXY(Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);return d;
 }
 private static void poly(Canvas c,Paint p,float...v){Path a=new Path();a.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)a.lineTo(v[i],v[i+1]);c.drawPath(a,p);}
 private static void circle(Canvas c,Paint p,float x,float y,float r){c.drawCircle(x,y,r,p);}
 private static void box(Canvas c,Paint p,float x,float y,float r,float b){c.drawRoundRect(x,y,r,b,.15f,.15f,p);}
 private static void star(Canvas c,Paint p){poly(c,p,0,-1,.22f,-.25f,1,-.2f,.35f,.25f,.55f,.95f,0,.5f,-.55f,.95f,-.35f,.25f,-1,-.2f,-.22f,-.25f,0,-1);}
 private static void draw(Canvas c,Paint p,String id,int n){
  switch(id){
  case "cats":if(n==0){poly(c,p,-.9f,.25f,-.85f,-.8f,-.4f,-.45f,.4f,-.45f,.85f,-.8f,.9f,.25f,.5f,.75f,-.5f,.75f,-.9f,.25f);circle(c,p,-.3f,0,.07f);circle(c,p,.3f,0,.07f);poly(c,p,-.12f,.28f,0,.38f,.12f,.28f);}else if(n==1){circle(c,p,0,.35f,.47f);for(int i=0;i<4;i++)circle(c,p,-.7f+i*.47f,-.45f,.19f);}else{poly(c,p,-.9f,0,-.3f,-.55f,.5f,-.35f,.9f,0,.5f,.35f,-.3f,.55f,-.9f,0);poly(c,p,.9f,0,1,-.55f,1,.55f,.9f,0);circle(c,p,-.45f,0,.09f);}break;
  case "space":if(n==0){circle(c,p,0,0,.67f);c.drawOval(-1,-.3f,1,.3f,p);}else if(n==1)star(c,p);else{c.drawArc(-.8f,-.85f,.8f,.85f,-60,260,false,p);c.drawArc(-.1f,-.85f,1.15f,.85f,105,150,false,p);}break;
  case "games":if(n==0){box(c,p,-1,-.55f,1,.55f);poly(c,p,-.72f,0,-.22f,0);poly(c,p,-.47f,-.25f,-.47f,.25f);circle(c,p,.5f,-.2f,.12f);circle(c,p,.7f,.13f,.12f);}else if(n==1){box(c,p,-.7f,-.7f,.7f,.7f);circle(c,p,0,0,.12f);circle(c,p,-.4f,-.4f,.1f);circle(c,p,.4f,.4f,.1f);}else{poly(c,p,-.75f,.65f,-.75f,-.45f,-.3f,-.45f,-.3f,.65f,.15f,.65f,.15f,-.85f,.6f,-.85f,.6f,.65f,.9f,.65f);}break;
  case "tech":if(n==0){box(c,p,-.82f,-.65f,.82f,.4f);poly(c,p,-.82f,.4f,-1,.75f,1,.75f,.82f,.4f);}else if(n==1){box(c,p,-.55f,-.55f,.55f,.55f);for(int i=-1;i<=1;i++){poly(c,p,i*.32f,-.55f,i*.32f,-.9f);poly(c,p,i*.32f,.55f,i*.32f,.9f);poly(c,p,-.55f,i*.32f,-.9f,i*.32f);poly(c,p,.55f,i*.32f,.9f,i*.32f);}}else poly(c,p,.18f,-.95f,-.6f,.1f,-.1f,.1f,-.2f,.95f,.6f,-.1f,.1f,-.1f,.18f,-.95f);break;
  case "travel":if(n==0){poly(c,p,-.9f,-.2f,1,-.9f,.35f,.9f,-.08f,.25f,-.9f,-.2f);poly(c,p,-.08f,.25f,1,-.9f);}else if(n==1){circle(c,p,0,-.3f,.54f);poly(c,p,-.45f,.05f,0,.95f,.45f,.05f);circle(c,p,0,-.3f,.17f);}else{circle(c,p,0,0,.9f);poly(c,p,-.5f,.5f,-.22f,-.2f,.55f,-.55f,.22f,.2f,-.5f,.5f);}break;
  case "food":if(n==0){box(c,p,-.8f,-.4f,.45f,.6f);c.drawArc(.28f,-.35f,.96f,.35f,-90,180,false,p);poly(c,p,-.95f,.84f,.72f,.84f);poly(c,p,-.4f,-.65f,-.48f,-.95f);}else if(n==1){c.drawOval(-.9f,-.55f,.9f,.55f,p);poly(c,p,-.4f,-.5f,-.13f,.46f,.13f,-.5f,.4f,.46f);}else{circle(c,p,0,.25f,.65f);poly(c,p,0,-.4f,-.13f,-.9f,.45f,-.77f,.05f,-.43f);}break;
  case "nature":if(n==0){c.drawOval(-.8f,-.8f,.8f,.8f,p);poly(c,p,-.67f,.67f,.67f,-.67f,-.15f,-.17f);}else if(n==1){poly(c,p,0,-.9f,-.9f,.45f,-.25f,.45f,-.25f,.9f,.25f,.9f,.25f,.45f,.9f,.45f,0,-.9f);}else{for(int i=0;i<5;i++){float a=(float)(i*Math.PI*2/5);circle(c,p,(float)Math.cos(a)*.55f,(float)Math.sin(a)*.55f,.29f);}circle(c,p,0,0,.19f);}break;
  case "music":if(n==0){circle(c,p,-.3f,.6f,.32f);poly(c,p,0,.6f,0,-.85f,.7f,-.55f,.65f,-.1f);}else if(n==1){c.drawArc(-.85f,-.85f,.85f,.85f,180,180,false,p);box(c,p,-.94f,-.05f,-.47f,.6f);box(c,p,.47f,-.05f,.94f,.6f);}else{circle(c,p,0,0,.9f);circle(c,p,0,0,.3f);circle(c,p,0,0,.11f);}break;
  case "geometry":if(n==0){poly(c,p,0,-.9f,.92f,.7f,-.92f,.7f,0,-.9f);}else if(n==1){poly(c,p,-.8f,-.45f,0,-.9f,.8f,-.45f,.8f,.45f,0,.9f,-.8f,.45f,-.8f,-.45f);}else{box(c,p,-.85f,-.85f,.85f,.85f);circle(c,p,0,0,.51f);}break;
  case "daily":if(n==0){box(c,p,-.8f,-.3f,.8f,.85f);c.drawArc(-.45f,-.9f,.45f,.19f,180,180,false,p);}else if(n==1){poly(c,p,-.9f,-.3f,0,-.9f,.9f,-.3f,.9f,.75f,-.9f,.75f,-.9f,-.3f);poly(c,p,-.15f,.75f,-.15f,.2f,.15f,.2f,.15f,.75f);}else{poly(c,p,-.9f,-.6f,.25f,-.6f,.9f,0,.2f,.8f,-.9f,-.3f,-.9f,-.6f);circle(c,p,-.5f,-.3f,.13f);}break;
  }
 }
}
