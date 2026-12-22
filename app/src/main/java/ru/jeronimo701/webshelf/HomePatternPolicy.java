package ru.jeronimo701.webshelf;
import java.util.*;
final class HomePatternPolicy {
 static final String[] IDS={"none","cats","space","games","tech","travel","food","nature","music","geometry","daily"};
 static final String[] TITLES={"Без рисунка","Кошечки","Космос","Игры","Техника","Путешествия","Кофе и еда","Природа","Музыка","Геометрия","Покупки"};
 static String valid(String v){for(String x:IDS)if(x.equals(v))return x;return "none";}
 static int strength(int wanted,boolean eink){return Math.max(0,Math.min(eink?4:20,wanted));}
 static int ink(int bg,int text,int muted,int accent,int strength){return safeTint(bg,text,muted,accent,text,strength);}
 static int safeTint(int bg,int text,int muted,int accent,int target,int strength){for(int a=strength;a>0;a--){int c=ThemeColors.mix(bg,target,a/100f);if(ThemeColors.contrast(c,text)>=4.5&&ThemeColors.contrast(c,muted)>=4.5&&ThemeColors.contrast(c,accent)>=4.5)return c;}return bg;}
 /** Periodic field means same motif colour at every repeated edge; E-Ink remains strictly neutral. */
 static int motifInk(int bg,int text,int muted,int accent,int strength,boolean eink,float[] item){
  if(eink)return ink(bg,text,muted,accent,strength);
  boolean light=ThemeColors.luminance(bg)>.4;int base=ThemeColors.mix(text,accent,.28f);
  int warm=ThemeColors.mix(base,light?0xff955b46:0xffebc1a5,.68f),cool=ThemeColors.mix(base,light?0xff406c8d:0xffa4c8ef,.68f),green=ThemeColors.mix(base,light?0xff547d66:0xffa9d4b6,.68f);
  float blend=(float)(.5+.5*Math.cos(2*Math.PI*(item[0]/TILE+item[1]/TILE)));
  int local=ThemeColors.mix(warm,cool,blend),individual=(int)item[4]==0?warm:(int)item[4]==1?cool:green;
  return safeTint(bg,text,muted,accent,ThemeColors.mix(local,individual,.62f),strength);
 }
 static final int TILE=456, TARGET=92, MAX_ATTEMPTS=40000;
 static double radius(float size){return 1.50*size;}
 static double wrapDistance(float x,float y,float u,float v){double dx=Math.abs(x-u),dy=Math.abs(y-v);dx=Math.min(dx,TILE-dx);dy=Math.min(dy,TILE-dy);return Math.hypot(dx,dy);}
 static double clearance(float[] a,float[] b){return radius(a[2])+radius(b[2])+Math.max(a[5],b[5]);}
 /** Seeded continuous rejection sampling on a torus. No lattice/cells; per-mark size and clearance vary. */
 static float[][] placement(String mode){
  String id=valid(mode);if(id.equals("none"))return new float[0][0];Random rng=new Random(91307L+id.hashCode());
  ArrayList<float[]> marks=new ArrayList<>();
  for(int attempt=0;attempt<MAX_ATTEMPTS&&marks.size()<TARGET;attempt++){
   float[] item={rng.nextFloat()*TILE,rng.nextFloat()*TILE,5.5f+rng.nextFloat()*5.5f,-180+rng.nextFloat()*360,rng.nextInt(3),5+rng.nextFloat()*6};
   boolean free=true;for(float[] old:marks)if(wrapDistance(item[0],item[1],old[0],old[1])<clearance(item,old)){free=false;break;}
   if(free)marks.add(item);
  }
  return marks.toArray(new float[0][]);
 }
 /** Copies on opposite borders produce a seamless repeating tile, including corner marks. */
 static int[] wrapOffsets(float x,float radius){if(x-radius<0)return new int[]{0,TILE};if(x+radius>TILE)return new int[]{0,-TILE};return new int[]{0};}
}
