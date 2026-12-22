package ru.jeronimo701.webshelf;
import java.util.*;
public class FloatingTest{
public static void main(String[] args){int n=0;double worst=99,edge=99;
for(boolean light:new boolean[]{true,false})for(int t=0;t<=90;t++)for(int d=0;d<=100;d++)for(int back:new int[]{0xff000000,0xffffffff,0xff808080,0xffff0000,0xff00ff00,0xff0000ff}){
 int fill=ThemeColors.over(ThemeColors.floatingSurface(light,t,d),back);double c=Math.max(ThemeColors.contrast(ThemeColors.floatingInk(light),fill),ThemeColors.contrast(ThemeColors.floatingOutline(light),fill)),e=ThemeColors.contrast(ThemeColors.floatingInk(light),ThemeColors.floatingOutline(light));if(c<4.5||e<4.5)throw new AssertionError(light+" t "+t+" d "+d+" contour contrast "+c+" pair "+e);worst=Math.min(worst,c);edge=Math.min(edge,e);n+=2;
}
for(boolean light:new boolean[]{true,false})for(int d=0;d<=100;d++){int last=256;for(int t=0;t<=90;t++){int alpha=ThemeColors.floatingSurface(light,t,d)>>>24;if(alpha!=255-Math.round(255*t/100f)||alpha>last||last-alpha>3)throw new AssertionError("alpha");last=alpha;n++;}}
for(boolean big:new boolean[]{true,false})if(Policies.quickButtonWidth(true,big)!=54||Policies.quickButtonHeight(true,big)!=54)throw new AssertionError("circle uniform");
for(String site:new String[]{"https://transport.mos.ru/metro/map","https://www.tutu.ru/prigorod/","https://nakarte.me/#m=11/55.72730/37.70542&l=O","https://ticket.rzd.ru/main"})if(!Policies.validUrl(site)||!Policies.defaultGroup(site).equals("road")||!Policies.publicIconOrigin(site))throw new AssertionError(site);
System.out.printf(Locale.ROOT,"PASS %d glass contrast checks, min max(ink,outline) %.3f, pair %.3f; circles and 4 road presets OK%n",n,worst,edge);}
}
