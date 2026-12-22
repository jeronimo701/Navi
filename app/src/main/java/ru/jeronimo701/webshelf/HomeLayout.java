package ru.jeronimo701.webshelf;
import java.util.*;
/** Independent home presentation, header and density policies; all dimensions in dp. */
final class HomeLayout {
 static String mode(String value){return Arrays.asList("grid","shelf","folder","list").contains(value)?value:"grid";}
 static String density(String value){return Arrays.asList("compact","balanced","large").contains(value)?value:"balanced";}
 static String header(String value){return "accent".equals(value)?"accent":"plain";}
 static String folderContents(String value){return "list".equals(value)?"list":"grid";}
 static int icon(String d){return "compact".equals(d)?42:"large".equals(d)?60:50;}
 static int quickIconArea(int siteIcon){return Math.max(48,siteIcon);}
 static int cellWidth(String d){return "compact".equals(d)?76:"large".equals(d)?106:88;}
 static int cellHeight(String d){return "compact".equals(d)?78:"large".equals(d)?100:90;}
 static int groupWidth(int screen){return Math.max(1,screen-24);}
 static int gridColumns(int available,String d){return Math.max(1,Math.min(8,available/cellWidth(d)));}
 static int folderColumns(int screen,String density){int available=groupWidth(screen),target="large".equals(density)?166:148;return Math.max(1,Math.min(4,(available+8)/(target+8)));}
 static int folderWidth(int screen,String density){int n=folderColumns(screen,density);return Math.max(1,(groupWidth(screen)-8*(n-1))/n);}
 static int miniColumns(int folderWidth,String d){int inner=Math.max(1,folderWidth-16);int min="large".equals(d)?56:48;return Math.max(1,Math.min(3,inner/min));}
 static int miniIcon(String d){return "compact".equals(d)?30:"large".equals(d)?42:36;}
 static int folderCellHeight(String d){return "compact".equals(d)?68:"large".equals(d)?88:78;}
 static int folderPreviewCount(int count){return Math.max(0,Math.min(4,count));}
 static int folderPreviewIcon(int width,String d){return Math.max(20,Math.min(miniIcon(d),(width-38)/2));}
 static int categoryIndex(String id){if("market".equals(id))return 0;if("bank".equals(id))return 1;if("work".equals(id))return 2;if("loyalty".equals(id)||CardsGroupPolicy.ID.equals(id))return 3;if("social".equals(id))return 4;return Math.floorMod(id==null?0:id.hashCode(),5);}
 static int headerColor(String id,boolean light){int[] colors=light?new int[]{0xffdbecea,0xffd5ecdf,0xffdce2f4,0xfff7dde3,0xffdcecf4}:new int[]{0xff334747,0xff30483d,0xff364668,0xff4b333f,0xff33494f};return colors[categoryIndex(id)];}
 static int categoryInk(String id,boolean light){int[] colors=light?new int[]{0xff2a5751,0xff235f42,0xff304c88,0xff8a3049,0xff245b73}:new int[]{0xffbce4df,0xffb6edd1,0xffc7d7ff,0xffffc5d3,0xffbde6f1};return colors[categoryIndex(id)];}
 static int folderSurface(String id,ThemeColors p){return ThemeColors.over(ThemeColors.alpha(headerColor(id,p.light),p.light?0x70:0x38),p.panel);}
}
