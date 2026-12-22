package ru.jeronimo701.webshelf;
import java.util.*;
/** Exact routes or explicit user-tap live transition sentinel (never a saved URL). */
final class QuickChain {
 static final int WAIT=-1,DONE=-2,FAIL=-3;
 static final String LIVE="@live";
 final String[] from,to;int pos;boolean sent,failed,ack;
 QuickChain(String[] f,String[] t){from=f.clone();to=t.clone();if(f.length<1||f.length>8||f.length!=t.length||LIVE.equals(f[0]))failed=true;if(!failed)for(int i=0;i<f.length;i++)if(f[i]==null||t[i]==null||i>0&&!f[i].equals(t[i-1]))failed=true;}
 static boolean eq(String a,String b){return a.equals(b)||!a.contains("?")&&!a.contains("#")&&!b.contains("?")&&!b.contains("#")&&!a.isEmpty()&&!b.isEmpty()&&a.replaceAll("/$","").equals(b.replaceAll("/$",""));}
 static boolean matches(String expected,String actual){return actual!=null&&!actual.isEmpty()&&(LIVE.equals(expected)||eq(expected,actual));}
 boolean manualLive(){return pos<from.length&&(LIVE.equals(from[pos])||LIVE.equals(to[pos]));}
 boolean accepts(String route){return !failed&&(pos==from.length?matches(to[pos-1],route):matches(from[pos],route)||sent&&matches(to[pos],route));}
 int next(String route){if(failed)return FAIL;if(pos==from.length)return matches(to[pos-1],route)?DONE:FAIL;if(manualLive()&&sent){if(ack&&matches(to[pos],route)){pos++;sent=false;ack=false;return next(route);}return accepts(route)||route.isEmpty()?WAIT:FAIL;}if(sent&&!eq(from[pos],to[pos])&&matches(to[pos],route)){pos++;sent=false;ack=false;return next(route);}if(!matches(from[pos],route)){failed=true;return FAIL;}if(sent)return WAIT;sent=true;ack=false;return pos;}
 boolean retryUnacknowledged(String route){if(!manualLive()||!sent||ack||!matches(from[pos],route))return false;sent=false;return true;}
 int acknowledge(int step,boolean ok,String route){if(failed||step!=pos||!sent)return WAIT;if(!ok){failed=true;return FAIL;}if(manualLive()){ack=true;return WAIT;}if(eq(from[pos],to[pos])){if(!eq(route,to[pos])){failed=true;return FAIL;}pos++;sent=false;ack=false;return next(route);}return next(route);}
}
