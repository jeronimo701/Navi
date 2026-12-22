package ru.jeronimo701.webshelf;
import java.io.*;import java.util.concurrent.atomic.*;
public class DownloadPolicyTest {
 public static void main(String[] args)throws Exception{int n=0;String site="https://fs.poscenter.org/",target=site+"files/manual.pdf";
 for(String good:new String[]{target,"https://storage.yandexcloud.net/fs.poscenter.org/archive.zip?X-Amz-Signature=abcdefghijklmnopqrstuvwxyz0123456789","https://example.com/download/report"}){assert DownloadPolicy.target(good):good;n++;}
 for(String bad:new String[]{"http://example.com/file","blob:https://example.com/abc","data:text/plain,x","https://u:p@example.com/file","https://example.com:444/file","https://online.mkb.ru/file","https://example.com/login/file","https://example.com/file?otp=123","https://example.com/file?code=123","https://example.com/file?other=1&code=123","https://www.ozon.ru/my/barcode/123","https://example.com/checkout/file","https://example.com/file#hidden"}){assert !DownloadPolicy.target(bad):bad;n++;}
 assert DownloadPolicy.page(site,site+"catalog",false,false,false);n++;
 assert DownloadPolicy.page(site+"#/catalog",site+"#/catalog",false,false,false);n++;
 assert !DownloadPolicy.page(site,site+"#/login",false,false,false);n++;
 assert !DownloadPolicy.page(site,site+"catalog",true,false,false);n++;
 assert !DownloadPolicy.page(site,site+"catalog",false,false,true);n++;
 assert !DownloadPolicy.page(site,"https://example.com/list",false,false,false);n++;
 assert DownloadPolicy.sessionAllowed(site,site+"catalog",target);n++;
 assert !DownloadPolicy.sessionAllowed(site,site,"https://storage.yandexcloud.net/archive.zip");n++;
 assert DownloadPolicy.redirect(target,target,"/files/document.pdf").equals(site+"files/document.pdf");n++;
 for(String bad:new String[]{"https://example.com/file","//example.com/file","http://fs.poscenter.org/file","/login","/files?otp=123","/payment"}){assert DownloadPolicy.redirect(target,target,bad).isEmpty():bad;n++;}
 assert DownloadPolicy.filename("../../evil\\file.txt").indexOf('/')<0;n++;
 assert DownloadPolicy.filename("../../evil\\file.txt").indexOf('\\')<0;n++;
 assert DownloadPolicy.filename("CON.txt").equals("_CON.txt");n++;
 assert DownloadPolicy.filename("...").equals("download.bin");n++;
 assert DownloadPolicy.filename("Отчёт.pdf").equals("Отчёт.pdf");n++;
 assert !DownloadPolicy.filename("evil\u202Etxt.exe").contains("\u202E");n++;
 assert DownloadPolicy.filename("a".repeat(200)+".pdf").length()==120;n++;
 assert DownloadPolicy.filename("a".repeat(200)+".pdf").endsWith(".pdf");n++;
 assert DownloadPolicy.mime("application/PDF; charset=UTF-8").equals("application/pdf");n++;
 assert DownloadPolicy.mime("bad\r\nheader").equals("application/octet-stream");n++;
 assert DownloadPolicy.header("cookie\r\nX: bad",100).isEmpty();n++;
 assert DownloadPolicy.header("a=b",100).equals("a=b");n++;
 byte[] data=new byte[128*1024+1];java.util.Arrays.fill(data,(byte)7);
 ByteArrayOutputStream out=new ByteArrayOutputStream();AtomicLong progress=new AtomicLong();long copied=DownloadTransfer.copy(new ByteArrayInputStream(data),out,data.length,data.length,()->false,progress::set);assert copied==data.length&&progress.get()==copied&&java.util.Arrays.equals(data,out.toByteArray());n++;
 for(long expected:new long[]{data.length-1,data.length+1}){try{DownloadTransfer.copy(new ByteArrayInputStream(data),new ByteArrayOutputStream(),data.length+1,expected,()->false,x->{});assert false;}catch(IOException good){n++;}}
 try{DownloadTransfer.copy(new ByteArrayInputStream(data),new ByteArrayOutputStream(),100,-1,()->false,x->{});assert false;}catch(IOException good){n++;}
 AtomicBoolean cancel=new AtomicBoolean();try{DownloadTransfer.copy(new ByteArrayInputStream(data),new ByteArrayOutputStream(),data.length,-1,cancel::get,x->cancel.set(true));assert false;}catch(InterruptedIOException good){n++;}
 System.out.println("PASS "+n+" file scope/name/redirect/byte-limit/cancellation checks");
 }
}
