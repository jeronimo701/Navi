package ru.jeronimo701.webshelf;
import java.io.*;
import java.util.function.*;
/** Byte-counted and cancellable streaming, no unbounded buffering. */
final class DownloadTransfer {
 static long copy(InputStream in,OutputStream out,long max,long expected,BooleanSupplier cancelled,LongConsumer progress)throws IOException{
  if(max<0||expected>max||expected< -1)throw new IOException("size");
  byte[] buf=new byte[32768];long count=0;if(cancelled.getAsBoolean())throw new InterruptedIOException("cancel");
  for(int n;(n=in.read(buf))!=-1;){if(cancelled.getAsBoolean())throw new InterruptedIOException("cancel");if(n==0)continue;if(n>max-count||expected>=0&&n>expected-count)throw new IOException("size");out.write(buf,0,n);count+=n;progress.accept(count);}
  if(cancelled.getAsBoolean())throw new InterruptedIOException("cancel");if(expected>=0&&count!=expected)throw new IOException("truncated");out.flush();return count;
 }
}
