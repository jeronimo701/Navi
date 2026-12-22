package ru.jeronimo701.webshelf;
/** No card number or machine-readable code is ever used to create a tile. */
final class LoyaltyShelfPolicy{
 static int height(String density,float fontScale){float f=Float.isFinite(fontScale)?Math.max(1,Math.min(2.5f,fontScale)):1;return Math.max(CategorySpacingPolicy.minimumCell(HomeLayout.quickIconArea(HomeLayout.icon(density))),Math.round(HomeLayout.quickIconArea(HomeLayout.icon(density))+15+16*f));}
 static String initials(String name){if(name==null)return "◇";String t=name.trim();if(t.isEmpty())return "◇";StringBuilder b=new StringBuilder();for(String p:t.split("\\s+")){if(p.isEmpty())continue;int cp=p.codePointAt(0);if(!Character.isLetter(cp))continue;b.appendCodePoint(Character.toUpperCase(cp));if(b.codePointCount(0,b.length())>=2)break;}return b.length()==0?"◇":b.toString();}
}
