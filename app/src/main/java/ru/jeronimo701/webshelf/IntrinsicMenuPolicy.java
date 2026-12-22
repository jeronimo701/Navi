package ru.jeronimo701.webshelf;
final class IntrinsicMenuPolicy{
 static int height(int measured,int visible){return Math.max(1,Math.min(Math.max(1,measured),Math.max(1,visible)));}
 static boolean actionPairs(int widthDp){return widthDp>=180;}
}
