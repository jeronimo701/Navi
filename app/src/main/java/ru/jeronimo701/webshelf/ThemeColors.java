package ru.jeronimo701.webshelf;
/** App-owned palettes and WCAG relative luminance / compositing. No UI or network dependencies. */
final class ThemeColors {
 final boolean light;final int bg,panel,ink,muted,accent,tint,error,selection;
 private ThemeColors(boolean light,int bg,int panel,int ink,int muted,int accent,int tint){this.light=light;this.bg=bg;this.panel=panel;this.ink=ink;this.muted=muted;this.accent=accent;this.tint=tint;error=light?0xff9b1d2b:0xffffaaa7;selection=selection(ink,tint,accent);}
 static ThemeColors get(String mode,boolean systemLight){
  if("lavender_dark".equals(mode))return new ThemeColors(false,0xff201c28,0xff332c40,0xfffaf5ff,0xffd1c5df,0xffe4d0ff,0xff42364f);
  if("mint_dark".equals(mode))return new ThemeColors(false,0xff142820,0xff263b31,0xffeffbf3,0xffc4ddd0,0xffb6f2ca,0xff304e3e);
  if("sand_dark".equals(mode))return new ThemeColors(false,0xff281f18,0xff3d3025,0xfffff7e8,0xffe5d1b9,0xffffd6a7,0xff4c392b);
  if("amber_light".equals(mode))return new ThemeColors(true,0xffeceff2,0xfff9fafb,0xff20242a,0xff505760,0xff745010,0xffe0e5e9);
  if("gray_light".equals(mode))return new ThemeColors(true,0xffe6e6e6,0xfff1f1f1,0xff202020,0xff505050,0xff414141,0xffd4d4d4);
  if("gray_dark".equals(mode))return new ThemeColors(false,0xff383838,0xff454545,0xfffafafa,0xffdddddd,0xffeeeeee,0xff505050);
  if("eink_light".equals(mode))return new ThemeColors(true,0xffffffff,0xffffffff,0xff000000,0xff000000,0xff000000,0xffffffff);
  if("eink_dark".equals(mode))return new ThemeColors(false,0xff000000,0xff000000,0xffffffff,0xffffffff,0xffffffff,0xff000000);
  if("lavender".equals(mode))return new ThemeColors(true,0xfff0ebf9,0xfffbf8ff,0xff29203a,0xff605572,0xff69489c,0xffe6dcf5);
  if("mint".equals(mode))return new ThemeColors(true,0xffeaf3ed,0xfffafefa,0xff1d3226,0xff506759,0xff326e50,0xffdceee1);
  if("sand".equals(mode))return new ThemeColors(true,0xfff5eee4,0xfffffbf4,0xff382a20,0xff6c5a49,0xff80502e,0xffecdfca);
  if("amber".equals(mode))return new ThemeColors(false,0xff111315,0xff25282d,0xfff5f6f7,0xffc4c8ce,0xffffcb66,0xff30343a);
  if("amoled".equals(mode))return new ThemeColors(false,0xff000000,0xff151515,0xfff5f5f5,0xffc7c7c7,0xffdedede,0xff252525);
  if("light".equals(mode)||"system".equals(mode)&&systemLight)return new ThemeColors(true,0xfff3f4f4,0xfffcfcfc,0xff232727,0xff5a6262,0xff3b5b57,0xffe4ebe9);
  return new ThemeColors(false,0xff151515,0xff282828,0xfff3f3f3,0xffc5c5c5,0xffdedede,0xff373737);
 }
 static boolean eInk(String mode){return "eink_light".equals(mode)||"eink_dark".equals(mode);}
 static int semantic(int role,int panel,int ink,int muted,int accent){
  int target=role==1?0xffcc525a:role==2?0xffd9a139:role==3?0xff53a76a:panel;
  for(int strength=18;strength>=0;strength--){int c=mix(panel,target,strength/100f);if(readableSurface(c,ink,muted,accent))return c;}return panel;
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
 static int glass(boolean light){return light?0xeaf8f8f8:0xea272727;}
 // Alpha affects only the surface; the live code is not recolored.
 static int clampPercent(int n,int max){return Math.max(0,Math.min(max,n));}
 static int floatingSurface(boolean light,int transparency,int dim){int t=clampPercent(transparency,90),d=clampPercent(dim,100),g=light?255-(45*d/100):48-(48*d/100),a=255-Math.round(255*t/100f);return a<<24|g<<16|g<<8|g;}
 static int floatingOutline(boolean light){return light?0xffffffff:0xff000000;}
 static int floatingGlyphBacking(boolean light){return light?0xfff8f8f8:0xff202020;}
 static int floatingInk(boolean light){return light?0xff000000:0xffffffff;}
 static int floatingEdge(boolean light){return light?0xff414141:0xffe6e6e6;}
 static int glassEdge(boolean light){return light?0xff828282:0xff9b9b9b;}
 static double linear(int c){double s=c/255.0;return s<=.04045?s/12.92:Math.pow((s+.055)/1.055,2.4);}
 static double luminance(int c){return .2126*linear(c>>16&255)+.7152*linear(c>>8&255)+.0722*linear(c&255);}
 static double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
 static int over(int front,int back){double a=(front>>>24)/255.0;int c=0xff000000;for(int s:new int[]{0,8,16})c|=Math.round((float)((front>>s&255)*a+(back>>s&255)*(1-a)))<<s;return c;}
 static int readableText(int background){return contrast(0xff000000,background)>=contrast(0xffffffff,background)?0xff000000:0xffffffff;}
 static int iconBacking(int sampled){return contrast(sampled,0xfff8f8f8)>=contrast(sampled,0xff222222)?0xfff8f8f8:0xff222222;}
}
