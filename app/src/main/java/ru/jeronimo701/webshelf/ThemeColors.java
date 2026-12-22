package ru.jeronimo701.webshelf;
/** App-owned palettes and WCAG relative luminance / compositing. No UI or network dependencies. */
final class ThemeColors {
 final boolean light;final int bg,panel,ink,muted,accent,tint,error,selection;
 private ThemeColors(boolean light,int bg,int panel,int ink,int muted,int accent,int tint){this.light=light;this.bg=bg;this.panel=panel;this.ink=ink;this.muted=muted;this.accent=accent;this.tint=tint;error=light?0xff9b1d2b:0xffffaaa7;selection=selection(ink,tint,accent);}
 static ThemeColors get(String mode,boolean systemLight){
  if("lavender".equals(mode))return new ThemeColors(true,0xfff0ebf9,0xfffbf8ff,0xff29203a,0xff605572,0xff69489c,0xffe6dcf5);
  if("mint".equals(mode))return new ThemeColors(true,0xffeaf3ed,0xfffafefa,0xff1d3226,0xff506759,0xff326e50,0xffdceee1);
  if("sand".equals(mode))return new ThemeColors(true,0xfff5eee4,0xfffffbf4,0xff382a20,0xff6c5a49,0xff80502e,0xffecdfca);
  if("amoled".equals(mode))return new ThemeColors(false,0xff000000,0xff151515,0xfff5f5f5,0xffc7c7c7,0xffd7cafa,0xff25222a);
  if("light".equals(mode)||"system".equals(mode)&&systemLight)return new ThemeColors(true,0xfff3f0f8,0xfffffcff,0xff272239,0xff645d77,0xff6548aa,0xffeee6fb);
  return new ThemeColors(false,0xff13131f,0xff26253a,0xfff5f2fb,0xffc1bbd1,0xffc1b2ff,0xff372c51);
 }
 static int mix(int a,int b,float f){int out=0xff000000;for(int sh:new int[]{0,8,16})out|=Math.round(((a>>sh&255)*(1-f)+(b>>sh&255)*f))<<sh;return out;}
 static int selection(int ink,int tint,int accent){for(int k=28;k>=0;k--){int c=mix(tint,accent,k/100f);if(contrast(ink,c)>=4.5)return c;}return contrast(ink,0xffffffff)>=4.5?0xfff0f0f0:0xff242424;}
 static boolean readableSurface(int color,int ink,int muted,int accent){for(int back:new int[]{0xff000000,0xffffffff}){int b=over(color,back);if(contrast(ink,b)<4.5||contrast(muted,b)<4.5||contrast(accent,b)<4.5)return false;}return true;}
 /** 0–30% requested transparency; automatically reduce to maintain text contrast even over black/white websites. */
 private static final java.util.LinkedHashMap<String,Integer> GLASS_CACHE=new java.util.LinkedHashMap<String,Integer>(128,.75f,true){@Override protected boolean removeEldestEntry(java.util.Map.Entry<String,Integer> e){return size()>128;}};
 static synchronized int appSurface(int base,int ink,int muted,int accent,int transparency){int t=clampPercent(transparency,30);String key=base+":"+ink+":"+muted+":"+accent+":"+t;Integer cached=GLASS_CACHE.get(key);if(cached!=null)return cached;int v=computeAppSurface(base,ink,muted,accent,t);GLASS_CACHE.put(key,v);return v;}
 static int computeAppSurface(int base,int ink,int muted,int accent,int t){for(int adjust=0;adjust<=30;adjust+=2){int c=mix(opaque(base),luminance(ink)<.3?0xffffffff:0xff000000,adjust/100f);for(int p=t;p>=0;p--){int a=alpha(c,255-Math.round(255*p/100f));if(readableSurface(a,ink,muted,accent))return a;}}return luminance(ink)<.3?0xffffffff:0xff000000;}
 static int appBorder(int accent,boolean light,int transparency){return alpha(accent,Math.min(144,72+clampPercent(transparency,30)*2));}
 static int opaque(int c){return c|0xff000000;}
 static int alpha(int c,int a){return (c&0xffffff)|(a<<24);}
 static int glass(boolean light){return light?0xeaf8f7f5:0xea27272b;}
 // Alpha affects only the surface; the live code is not recolored.
 static int clampPercent(int n,int max){return Math.max(0,Math.min(max,n));}
 static int floatingSurface(boolean light,int transparency,int dim){int t=clampPercent(transparency,90),d=clampPercent(dim,100),g=light?255-(45*d/100):48-(48*d/100),a=255-Math.round(255*t/100f);return a<<24|g<<16|g<<8|g;}
 static int floatingOutline(boolean light){return light?0xffffffff:0xff000000;}
 static int floatingGlyphBacking(boolean light){return light?0xfff8f8f8:0xff202024;}
 static int floatingInk(boolean light){return light?0xff000000:0xffffffff;}
 static int floatingEdge(boolean light){return light?0xff414141:0xffe6e6e6;}
 static int glassEdge(boolean light){return light?0xff827f89:0xff9b9ba6;}
 static double linear(int c){double s=c/255.0;return s<=.04045?s/12.92:Math.pow((s+.055)/1.055,2.4);}
 static double luminance(int c){return .2126*linear(c>>16&255)+.7152*linear(c>>8&255)+.0722*linear(c&255);}
 static double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
 static int over(int front,int back){double a=(front>>>24)/255.0;int c=0xff000000;for(int s:new int[]{0,8,16})c|=Math.round((float)((front>>s&255)*a+(back>>s&255)*(1-a)))<<s;return c;}
 static int readableText(int background){return contrast(0xff000000,background)>=contrast(0xffffffff,background)?0xff000000:0xffffffff;}
 static int iconBacking(int sampled){return contrast(sampled,0xfff8f8f8)>=contrast(sampled,0xff222226)?0xfff8f8f8:0xff222226;}
}
