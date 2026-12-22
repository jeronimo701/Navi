package ru.jeronimo701.webshelf;
final class ClipboardOwnership {
 static boolean shouldClear(String owner,String current,long now,long deadline){return owner!=null&&!owner.isEmpty()&&owner.equals(current)&&now>=deadline;}
}
