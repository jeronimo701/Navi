package ru.jeronimo701.webshelf;
import java.io.*;import java.net.*;import java.util.*;import java.nio.charset.StandardCharsets;
public class GmHttpTest {
 static int n=0;static void check(boolean b){n++;if(!b)throw new AssertionError();}
 static boolean reject(String s){try{GmHttp.parse(new ByteArrayInputStream(s.getBytes(StandardCharsets.US_ASCII)),"GET",null);return false;}catch(IOException e){return true;}}
 public static void main(String[] args)throws Exception{Set<String> hosts=new HashSet<>(Arrays.asList("example.com"));
 check(GmHttp.permitted("GET","https://example.com/public?q=test",hosts)!=null);check(GmHttp.permitted("HEAD","https://example.com/",hosts)!=null);
 for(String url:new String[]{"http://example.com/","https://example.com.evil.com/","https://a@example.com/","https://example.com:8443/","https://example.com/#test","https://example.com/?token=hello","https://127.0.0.1/","https://example.com/%0d%0a","https://example.com/?password=a"})check(GmHttp.permitted("GET",url,hosts)==null);
 check(GmHttp.permitted("POST","https://example.com/",hosts)==null);
 for(String addr:new String[]{"127.0.0.1","10.1.1.1","172.16.0.1","192.168.1.1","169.254.1.1","100.64.0.1","224.0.0.1","192.0.2.1","198.51.100.1","203.0.113.1","::1","fc00::1","fe80::1","2001:db8::1","2002::1"})check(!GmHttp.publicAddress(InetAddress.getByName(addr)));
 check(GmHttp.publicAddress(InetAddress.getByName("8.8.8.8")));check(!GmHttp.publicHost("127.0.0.1"));check(!GmHttp.publicHost("server.local"));check(!GmHttp.publicHost("*.example.com"));
 GmHttp.Response a=GmHttp.parse(new ByteArrayInputStream("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: 3\r\nSet-Cookie: secret=x\r\n\r\nabc".getBytes(StandardCharsets.US_ASCII)),"GET",null);check(a.status==200&&a.text.equals("abc")&&a.contentType.equals("text/plain"));
 GmHttp.Response b=GmHttp.parse(new ByteArrayInputStream("HTTP/1.1 200 OK\r\nTransfer-Encoding: chunked\r\n\r\n3\r\nabc\r\n0\r\n\r\n".getBytes(StandardCharsets.US_ASCII)),"GET",null);check(b.text.equals("abc"));
 check(reject("HTTP/1.1 302 Found\r\nLocation: https://evil.com\r\n\r\n"));check(reject("HTTP/1.1 200 OK\r\nContent-Length: 9999999\r\n\r\n"));check(reject("HTTP/1.1 200 OK\r\nContent-Encoding: gzip\r\n\r\n"));check(reject("HTTP/1.1 200 OK\r\nContent-Length: 3\r\n\r\na"));
 String meta="// ==UserScript==\n// @name test\n// @match https://example.com/*\n// @grant GM_xmlhttpRequest\n// @connect example.com\n// ==/UserScript==";
 Policies.ScriptMeta m=new Policies.ScriptMeta(meta);check(m.error.isEmpty()&&m.connects.contains("example.com")&&m.grants.contains("xmlHttpRequest"));check(!new Policies.ScriptMeta(meta.replace("@connect example.com","@connect *")).error.isEmpty());check(!Policies.gmNetworkPage("https://fs.poscenter.org/","https://fs.poscenter.org/public"));check(!Policies.gmNetworkPage("https://www.ozon.ru/","https://www.ozon.ru/account"));check(Policies.officialBank("https://web.alfabank.ru/")&&!Policies.officialBank("https://web.alfabank.ru.evil.com/"));
 System.out.println("PASS "+n+" scoped GM network checks");}
}
