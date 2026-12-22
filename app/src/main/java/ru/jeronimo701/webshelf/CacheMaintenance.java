package ru.jeronimo701.webshelf;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayDeque;
import java.util.function.LongSupplier;

/** Internal bounded-size measurement, not an Android storage quota. Never deletes files. */
final class CacheMaintenance {
    static final class Result {
        final long bytes; final int visited; final boolean complete; final String reason;
        Result(long bytes,int visited,boolean complete,String reason) {
            this.bytes=bytes;this.visited=visited;this.complete=complete;this.reason=reason;
        }
    }
    static final class Limits {
        final int entries,depth; final long nanos;
        Limits(int entries,int depth,long nanos) {
            if(entries<1||depth<0||depth>128||nanos<1)throw new IllegalArgumentException();
            this.entries=entries;this.depth=depth;this.nanos=nanos;
        }
    }
    private static final class Frame implements AutoCloseable {
        final DirectoryStream<Path> stream; final java.util.Iterator<Path> iterator; final int depth;
        Frame(Path path,int depth)throws IOException {
            stream=Files.newDirectoryStream(path);
            try {iterator=stream.iterator();this.depth=depth;}
            catch(RuntimeException e){stream.close();throw e;}
        }
        public void close()throws IOException{stream.close();}
    }
    /** Scan only caller-identified app-private HTTP-cache root. No symlink follow, no recursion,
     * no listFiles() arrays. Counts file lengths as lower bound, includes entries not just files.
     * Budget cooperatively checked between filesystem calls; a blocked syscall may outlast it. */
    static Result measure(Path root,Limits limits,LongSupplier clock) {
        final long start=clock.getAsLong();
        long bytes=0;int visited=0;boolean complete=true;String why="";
        ArrayDeque<Frame> stack=new ArrayDeque<>();
        try {
            if(Files.isSymbolicLink(root))return new Result(0,0,false,"symlink-root");
            // Resolve existing ancestors to reject an explicitly symlinked root component.
            Path absolute=root.toAbsolutePath().normalize();
            for(Path p=absolute;p!=null;p=p.getParent()) {
                if(Files.isSymbolicLink(p))return new Result(0,0,false,"symlink-root-ancestor");
            }
            BasicFileAttributes ra;
            try {ra=Files.readAttributes(root,BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);}
            catch(NoSuchFileException e){return new Result(0,0,true,"");}
            if(!ra.isDirectory())return new Result(0,0,false,"not-directory");
            stack.push(new Frame(root,0));
            while(!stack.isEmpty()) {
                if(clock.getAsLong()-start>=limits.nanos){complete=false;why="time";break;}
                Frame f=stack.peek();
                if(!f.iterator.hasNext()){stack.pop().close();continue;}
                if(visited>=limits.entries){complete=false;why="entries";break;}
                Path p=f.iterator.next();visited++;
                try {
                    BasicFileAttributes a=Files.readAttributes(p,BasicFileAttributes.class,LinkOption.NOFOLLOW_LINKS);
                    if(a.isSymbolicLink())continue;
                    if(a.isRegularFile()){long n=a.size();bytes=n>Long.MAX_VALUE-bytes?Long.MAX_VALUE:bytes+n;}
                    else if(a.isDirectory()){
                        if(f.depth>=limits.depth){complete=false;if(why.isEmpty())why="depth";continue;}
                        // Recheck before opening. App-private root is trusted; no race-proof openat
                        // guarantee if an external writer can swap directories concurrently.
                        if(Files.isSymbolicLink(p)){complete=false;if(why.isEmpty())why="changed";continue;}
                        stack.push(new Frame(p,f.depth+1));
                    }
                }catch(IOException|SecurityException e){complete=false;if(why.isEmpty())why="io";}
            }
        }catch(IOException|DirectoryIteratorException|SecurityException e){complete=false;if(why.isEmpty())why="io";}
        finally {while(!stack.isEmpty())try{stack.pop().close();}catch(IOException ignored){}}
        return new Result(bytes,visited,complete,why);
    }

    /** Single scan in flight; TTL even for failures; clear only observed lower bound above limit.
     * A partial low measurement is unknown, never grounds for clearing. Keep a separate longer
     * post-clear cooldown and low watermark. Time supplied is elapsedRealtime (not wall clock). */
    static final class Gate {
        private final long ttl,cooldown;private final int lowPercent;
        private long checked=Long.MIN_VALUE,clearAt=Long.MIN_VALUE;
        private boolean running,clearPending,above;
        Gate(long ttlMs,long cooldownMs,int lowPercent){
            if(ttlMs<1||cooldownMs<ttlMs||lowPercent<1||lowPercent>=100)throw new IllegalArgumentException();
            ttl=ttlMs;cooldown=cooldownMs;this.lowPercent=lowPercent;
        }
        private boolean elapsed(long now,long then,long interval){return then==Long.MIN_VALUE||now<then||now-then>=interval;}
        synchronized boolean tryBegin(long now){
            if(running||clearPending||!elapsed(now,checked,ttl))return false;
            running=true;return true;
        }
        synchronized boolean finish(long now,Result r,long limit){
            if(!running)return false;running=false;checked=now;
            if(r==null||limit<1)return false;
            long low=(limit/100)*lowPercent+(limit%100)*lowPercent/100;
            if(r.complete&&r.bytes<=low)above=false;
            if(r.bytes>limit)above=true;
            if(r.bytes<=limit||!above||!elapsed(now,clearAt,cooldown))return false;
            clearPending=true;return true;
        }
        /** Invoke for actual clear, failed clear, or abandoned owner. No further scan stuck. */
        synchronized void completeClear(long now){if(clearPending){clearPending=false;clearAt=now;}}
        /** UI settings change can reset TTL, but not a running scan or clear cooldown. */
        synchronized void invalidate(){checked=Long.MIN_VALUE;}
        synchronized boolean aboveHighWatermark(){return above;}
    }
}
