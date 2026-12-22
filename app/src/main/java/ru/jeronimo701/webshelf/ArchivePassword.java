package ru.jeronimo701.webshelf;
final class ArchivePassword {
 static boolean valid(char[] p){return p!=null&&p.length<=256&&Character.codePointCount(p,0,p.length)>=4;}
 static boolean weak(char[] p){return valid(p)&&Character.codePointCount(p,0,p.length)<10;}
 static boolean allowed(char[] p,boolean accepted){return valid(p)&&(!weak(p)||accepted);}
}
