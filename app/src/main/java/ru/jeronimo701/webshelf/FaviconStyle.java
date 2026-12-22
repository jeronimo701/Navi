package ru.jeronimo701.webshelf;
/** UI-only favicon colour transformation. Alpha is always preserved, originals are read-only. */
final class FaviconStyle {
 static String setting(String s){return "original".equals(s)||"pastel".equals(s)||"mono".equals(s)?s:"auto";}
 static String effective(String s,boolean eink){String m=setting(s);return eink?"mono":"auto".equals(m)?"original":m;}
 static float[] matrix(String m){
  float sat="pastel".equals(m)?.58f:"mono".equals(m)?0f:1f;
  float contrast="pastel".equals(m)?.88f:"mono".equals(m)?1.4f:1f;
  float bias="pastel".equals(m)?24f:(1f-contrast)*127.5f;
  float r=.2126f*(1-sat)*contrast,g=.7152f*(1-sat)*contrast,b=.0722f*(1-sat)*contrast,k=sat*contrast;
  return new float[]{r+k,g,b,0,bias,r,g+k,b,0,bias,r,g,b+k,0,bias,0,0,0,1,0};
 }
 static int transform(int c,String mode){float[] m=matrix(mode);return (c&0xff000000)|channel(c,m,0)<<16|channel(c,m,5)<<8|channel(c,m,10);}
 static int channel(int c,float[] m,int i){return Math.min(255,Math.max(0,Math.round(m[i]*(c>>16&255)+m[i+1]*(c>>8&255)+m[i+2]*(c&255)+m[i+4])));}
}
