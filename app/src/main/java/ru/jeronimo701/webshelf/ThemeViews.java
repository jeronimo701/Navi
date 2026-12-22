package ru.jeronimo701.webshelf;
import android.content.res.ColorStateList;import android.graphics.*;import android.graphics.drawable.*;import android.os.Build;import android.widget.*;
/** Explicit states; native editable cursor/selection when the Android API exposes them. */
final class ThemeViews {
 static void edit(EditText e,int ink,int hint,boolean light,int tint,int accent){e.setTextColor(ink);e.setHintTextColor(hint);e.setHighlightColor(ThemeColors.selection(ink,tint,accent));if(Build.VERSION.SDK_INT>=29){try{Drawable d=e.getTextCursorDrawable();if(d!=null){d=d.mutate();d.setTint(ink);e.setTextCursorDrawable(d);}for(int i=0;i<3;i++){Drawable h=i==0?e.getTextSelectHandle():i==1?e.getTextSelectHandleLeft():e.getTextSelectHandleRight();if(h!=null){h=h.mutate();h.setTint(ink);if(i==0)e.setTextSelectHandle(h);else if(i==1)e.setTextSelectHandleLeft(h);else e.setTextSelectHandleRight(h);}}}catch(Exception ignored){}}}
 static GradientDrawable glass(int base,int ink,int muted,int accent,boolean light,int transparency,float density,int radius,boolean top){GradientDrawable d=new GradientDrawable();d.setColor(ThemeColors.appSurface(base,ink,muted,accent,transparency));float r=radius*density;if(top)d.setCornerRadii(new float[]{r,r,r,r,0,0,0,0});else d.setCornerRadius(r);d.setStroke(Math.max(1,Math.round(density)),ThemeColors.appBorder(accent,light,transparency));return d;}
 static GradientDrawable polished(int base,int ink,int muted,int accent,boolean light,int transparency,float density,int radius,boolean top,boolean eink,boolean liquid){
  GradientDrawable d=glass(base,ink,muted,accent,light,eink?0:transparency,density,radius,top);
  if(eink){d.setColor(light?Color.WHITE:Color.BLACK);d.setStroke(Math.max(1,Math.round(density)),ink);return d;}
  int middle=ThemeColors.appSurface(base,ink,muted,accent,transparency);
  int upper=ThemeColors.appSurface(ThemeColors.mix(base,light?0xffffffff:0xffaaaaaa,liquid?.075f:.027f),ink,muted,accent,transparency);
  d.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);d.setColors(new int[]{upper,middle});
  d.setStroke(Math.max(1,Math.round(density)),ThemeColors.alpha(light?0xff777777:0xffeeeeee,liquid?100:45));
  return d;
 }
 static int role(String label){String x=label.trim().toLowerCase(java.util.Locale.ROOT);
  if(x.startsWith("удалить")||x.startsWith("отмена")||x.equals("выйти без сохранения"))return 1;
  if(x.startsWith("сбросить")||x.startsWith("очистить")||x.startsWith("восстановить"))return 2;
  if(x.startsWith("сохранить")||x.equals("готово")||x.equals("ок")||x.startsWith("подтвердить")||x.startsWith("создать копию"))return 3;return 0;
 }
 static void check(CompoundButton v,int ink,int muted,int accent){int[][] states={{-android.R.attr.state_enabled},{android.R.attr.state_checked},{}};v.setTextColor(new ColorStateList(states,new int[]{muted,ink,ink}));v.setButtonTintList(null);v.setButtonDrawable(new CheckMark(v.getResources().getDisplayMetrics().density,muted,accent));}
 static GradientDrawable pill(int color,int w,int h,float density){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setSize(Math.round(w*density),Math.round(h*density));d.setCornerRadius(h*density/2);return d;}
 static void toggle(Switch v,int panel,int muted,int accent){float density=v.getResources().getDisplayMetrics().density;StateListDrawable track=new StateListDrawable();GradientDrawable off=pill(panel,46,26,density);off.setStroke(Math.max(1,Math.round(density)),muted);GradientDrawable disabled=pill(panel,46,26,density);disabled.setStroke(Math.max(1,Math.round(density)),muted);track.addState(new int[]{-android.R.attr.state_enabled},disabled);track.addState(new int[]{android.R.attr.state_checked},pill(accent,46,26,density));track.addState(new int[0],off);StateListDrawable thumb=new StateListDrawable();GradientDrawable checked=pill(panel,22,22,density);checked.setStroke(Math.max(1,Math.round(density)),ThemeColors.readableText(panel));GradientDrawable unchecked=pill(muted,22,22,density);unchecked.setStroke(Math.max(1,Math.round(density)),ThemeColors.readableText(muted));thumb.addState(new int[]{android.R.attr.state_checked},checked);thumb.addState(new int[0],unchecked);v.setThumbTintList(null);v.setTrackTintList(null);v.setThumbDrawable(thumb);v.setTrackDrawable(track);v.setSwitchMinWidth(Math.round(46*density));v.setSplitTrack(false);}
 /** Opaque mark/outline so default Material disabled alpha cannot wash out selection. */
 private static final class CheckMark extends Drawable{
  final int size,muted,accent;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);boolean checked,enabled=true;
  CheckMark(float density,int muted,int accent){size=Math.round(24*density);this.muted=muted;this.accent=accent;}
  @Override public int getIntrinsicWidth(){return size;}@Override public int getIntrinsicHeight(){return size;}
  @Override public boolean isStateful(){return true;}
  @Override protected boolean onStateChange(int[] states){checked=false;enabled=false;for(int s:states){if(s==android.R.attr.state_checked)checked=true;if(s==android.R.attr.state_enabled)enabled=true;}invalidateSelf();return true;}
  @Override public void draw(Canvas c){Rect r=getBounds();float m=Math.max(1,r.width()*.12f),rad=r.width()*.12f;RectF box=new RectF(r.left+m,r.top+m,r.right-m,r.bottom-m);p.setColor(checked&&enabled?accent:muted);p.setAlpha(255);p.setStyle(checked?Paint.Style.FILL:Paint.Style.STROKE);p.setStrokeWidth(Math.max(2,r.width()*.075f));c.drawRoundRect(box,rad,rad,p);if(checked){p.setColor(ThemeColors.readableText(enabled?accent:muted));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2,r.width()*.09f));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);Path path=new Path();path.moveTo(r.left+r.width()*.28f,r.top+r.height()*.51f);path.lineTo(r.left+r.width()*.43f,r.top+r.height()*.67f);path.lineTo(r.left+r.width()*.73f,r.top+r.height()*.34f);c.drawPath(path,p);}}
  @Override public void setAlpha(int a){}@Override public void setColorFilter(ColorFilter f){}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 static void progress(ProgressBar p,int accent,int panel){p.setIndeterminateTintList(ColorStateList.valueOf(accent));p.setProgressTintList(ColorStateList.valueOf(accent));p.setProgressBackgroundTintList(ColorStateList.valueOf(panel));}
}
