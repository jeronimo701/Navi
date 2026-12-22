package ru.jeronimo701.webshelf;
import java.util.*;
/** Local-only ranking. Indices preserve every entry and never mutate manual order. */
final class HomeRankPolicy{
 static final long HALF_LIFE=14L*24*60*60*1000;static final int TOP=4;
 static final class Stat{final double score;final long last;Stat(double score,long last){this.score=score;this.last=last;}}
 static final class Entry{final boolean pinned;final Stat stat;Entry(boolean pinned,Stat stat){this.pinned=pinned;this.stat=stat;}}
 static String mode(String s){return "manual".equals(s)?"manual":"adaptive";}
 static String groupMode(String s){return "adaptive".equals(s)||"manual".equals(s)?s:"follow";}
 static boolean adaptive(String global,String group){return "adaptive".equals("follow".equals(groupMode(group))?mode(global):groupMode(group));}
 static double decayed(Stat stat,long now){if(stat==null||!Double.isFinite(stat.score)||stat.score<0||stat.last<=0||stat.last>now+3600000)return 0;return Math.min(100,stat.score)*Math.pow(.5,Math.max(0,now-stat.last)/(double)HALF_LIFE);}
 static Stat record(Stat old,long now){return new Stat(Math.min(100,decayed(old,now)+1),now);}
 static int bucket(Stat stat,long now){double d=decayed(stat,now);return d>=1.7?(int)Math.floor(d*4):0;}
 static List<Integer> order(List<Entry> entries,boolean adaptive,long now){ArrayList<Integer> out=new ArrayList<>(),best=new ArrayList<>();if(!adaptive){for(int i=0;i<entries.size();i++)out.add(i);return out;}for(int i=0;i<entries.size();i++){Entry e=entries.get(i);if(e.pinned)out.add(i);else if(bucket(e.stat,now)>0)best.add(i);}best.sort((a,b)->{int difference=Integer.compare(bucket(entries.get(b).stat,now),bucket(entries.get(a).stat,now));return difference==0?Integer.compare(a,b):difference;});int extra=Math.min(Math.max(0,TOP-out.size()),best.size());for(int i=0;i<extra;i++)out.add(best.get(i));Set<Integer> chosen=new HashSet<>(out);for(int i=0;i<entries.size();i++)if(!chosen.contains(i))out.add(i);return out;}
 static Stat parse(String raw){try{String[] v=raw.split(",",-1);if(v.length!=2)return null;double score=Double.parseDouble(v[0]);long last=Long.parseLong(v[1]);return Double.isFinite(score)&&score>=0&&score<=100&&last>0?new Stat(score,last):null;}catch(Exception e){return null;}}
 static String encode(Stat s){return s.score+","+s.last;}
}
