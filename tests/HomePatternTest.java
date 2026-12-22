package ru.jeronimo701.webshelf;
import java.util.*;
public class HomePatternTest{
 static int n;static void c(boolean b){if(!b)throw new AssertionError(n);n++;}
 public static void main(String[] args){
 c(HomePatternPolicy.IDS.length==11);c(new HashSet<>(Arrays.asList(HomePatternPolicy.IDS)).size()==11);c(HomePatternPolicy.placement("none").length==0);c(HomePatternPolicy.strength(20,true)==4);c(HomePatternPolicy.strength(-1,false)==0);String prev="";boolean anyEdge=false;
 for(String name:HomePatternPolicy.IDS){if(name.equals("none"))continue;float[][] a=HomePatternPolicy.placement(name);c(a.length==HomePatternPolicy.TARGET);c(a.length*1.0/(HomePatternPolicy.TILE*HomePatternPolicy.TILE)>=25.0/(240*240));c(Arrays.deepEquals(a,HomePatternPolicy.placement(name)));c(!Arrays.deepToString(a).equals(prev));prev=Arrays.deepToString(a);
 Set<Integer> xs=new HashSet<>(),ys=new HashSet<>(),sizes=new HashSet<>(),angles=new HashSet<>(),gaps=new HashSet<>();int[] quadrants=new int[4],motifs=new int[3];double[] near=new double[a.length];
 for(int k=0;k<a.length;k++){float[] v=a[k];c(v[0]>=0&&v[1]>=0&&v[0]<HomePatternPolicy.TILE&&v[1]<HomePatternPolicy.TILE);c(v[2]>=5.5f&&v[2]<=11);c(Math.abs(v[3])<=180);c(v[4]>=0&&v[4]<3);motifs[(int)v[4]]++;xs.add(Math.round(v[0]));ys.add(Math.round(v[1]));sizes.add(Math.round(v[2]*10));angles.add(Math.round(v[3]/10));gaps.add(Math.round(v[5]*10));quadrants[(v[0]>=228?1:0)+(v[1]>=228?2:0)]++;
 float radius=(float)HomePatternPolicy.radius(v[2]);if(HomePatternPolicy.wrapOffsets(v[0],radius).length>1||HomePatternPolicy.wrapOffsets(v[1],radius).length>1)anyEdge=true;
 near[k]=Double.MAX_VALUE;for(int j=0;j<a.length;j++)if(k!=j){double d=HomePatternPolicy.wrapDistance(v[0],v[1],a[j][0],a[j][1]);c(d+1e-5>=HomePatternPolicy.clearance(v,a[j]));near[k]=Math.min(near[k],d);}
 }
 c(xs.size()>a.length*.7);c(ys.size()>a.length*.7);c(sizes.size()>=30);c(angles.size()>=25);c(gaps.size()>=30);for(int q:quadrants)c(q>=12);for(int q:motifs)c(q>=10);double min=Arrays.stream(near).min().orElse(0),max=Arrays.stream(near).max().orElse(0);c(max-min>10);c(max<90); }
 c(anyEdge);c(Arrays.equals(HomePatternPolicy.wrapOffsets(4,12),new int[]{0,456}));c(Arrays.equals(HomePatternPolicy.wrapOffsets(450,12),new int[]{0,-456}));c(Arrays.equals(HomePatternPolicy.wrapOffsets(220,12),new int[]{0}));c(Math.abs(HomePatternPolicy.wrapDistance(1,20,455,20)-2)<1e-6);
 for(String name:new String[]{"light","dark","gray_light","gray_dark","eink_light","eink_dark","amber","mint","sand","amoled","lavender"}){ThemeColors t=ThemeColors.get(name,true);for(int k=0;k<=20;k++){int color=HomePatternPolicy.ink(t.bg,t.ink,t.muted,t.accent,HomePatternPolicy.strength(k,ThemeColors.eInk(name)));c(ThemeColors.contrast(color,t.ink)>=4.5);c(ThemeColors.contrast(color,t.muted)>=4.5);c(ThemeColors.contrast(color,t.accent)>=4.5);}}
 for(String mode:new String[]{"light","dark","mint","sand","amber","lavender","gray_light","gray_dark","eink_light","eink_dark"}){ThemeColors t=ThemeColors.get(mode,true);boolean ei=ThemeColors.eInk(mode);Set<Integer> colors=new HashSet<>();for(float[] v:HomePatternPolicy.placement("cats")){int color=HomePatternPolicy.motifInk(t.bg,t.ink,t.muted,t.accent,HomePatternPolicy.strength(10,ei),ei,v);colors.add(color);c(ThemeColors.contrast(color,t.ink)>=4.5&&ThemeColors.contrast(color,t.muted)>=4.5&&ThemeColors.contrast(color,t.accent)>=4.5);float[] wrapped=v.clone();wrapped[0]+=HomePatternPolicy.TILE;c(color==HomePatternPolicy.motifInk(t.bg,t.ink,t.muted,t.accent,HomePatternPolicy.strength(10,ei),ei,wrapped));}c(ei?colors.size()==1:colors.size()>=3);}
 System.out.println("PASS "+n+" continuous scatter, varied size/angle/gap, torus separation, wrapped edges, density, determinism and palette contrast cases");
 }
}
