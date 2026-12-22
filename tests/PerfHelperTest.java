package ru.jeronimo701.webshelf;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public final class PerfHelperTest {
 static int n=0;
 static void check(boolean v,String desc){if(!v)throw new AssertionError(desc);n++;}
 public static void main(String[] args)throws Exception{
    Path root=Files.createTempDirectory("navi-perf-"),outside=Files.createTempDirectory("navi-outside-");
    try{
       Files.write(root.resolve("one"),new byte[120]);
       Files.createDirectory(root.resolve("sub"));
       Files.write(root.resolve("sub/two"),new byte[40]);
       Files.write(outside.resolve("private"),new byte[997]);
       Files.createSymbolicLink(root.resolve("foreign"),outside);
       Files.createSymbolicLink(root.resolve("loop"),root);
       CacheMaintenance.Limits roomy=new CacheMaintenance.Limits(100,5,1000);
       CacheMaintenance.Result all=CacheMaintenance.measure(root,roomy,()->0);
       check(all.complete,"complete under limits");check(all.bytes==160,"not follows symlink");
       CacheMaintenance.Result link=CacheMaintenance.measure(root.resolve("foreign"),roomy,()->0);
       check(!link.complete&&link.bytes==0,"reject symlink root");
       CacheMaintenance.Result capped=CacheMaintenance.measure(root,new CacheMaintenance.Limits(1,5,1000),()->0);
       check(!capped.complete&&capped.visited==1&&capped.reason.equals("entries"),"entry budget");
       CacheMaintenance.Result depth=CacheMaintenance.measure(root,new CacheMaintenance.Limits(100,0,1000),()->0);
       check(!depth.complete&&depth.bytes==120&&depth.reason.equals("depth"),"depth budget");
       AtomicLong now=new AtomicLong();
       CacheMaintenance.Result time=CacheMaintenance.measure(root,new CacheMaintenance.Limits(100,5,3),now::getAndIncrement);
       check(!time.complete&&time.reason.equals("time")&&time.visited<=2,"time budget");
       check(CacheMaintenance.measure(root.resolve("missing"),roomy,()->0).complete,"missing cache is empty");
       check(CacheMaintenance.measure(root.resolve("one"),roomy,()->0).reason.equals("not-directory"),"not directory");
       CacheMaintenance.Gate g=new CacheMaintenance.Gate(100,500,75);
       check(g.tryBegin(0),"first");check(!g.tryBegin(0),"dedup");check(g.finish(0,all,100),"over");
       check(!g.tryBegin(100),"clear pending");g.completeClear(0);
       check(!g.tryBegin(99),"TTL");check(g.tryBegin(100),"after TTL");check(!g.finish(100,all,100),"cooldown");
       check(g.aboveHighWatermark(),"latched high");check(g.tryBegin(200),"scan");
       check(!g.finish(200,new CacheMaintenance.Result(80,1,true,""),100)&&g.aboveHighWatermark(),"hysteresis middle");
       check(g.tryBegin(300),"scan after TTL");
       check(!g.finish(300,new CacheMaintenance.Result(60,1,false,"time"),100)&&g.aboveHighWatermark(),"partial below not proof");
       check(g.tryBegin(400),"scan after partial");
       check(!g.finish(400,new CacheMaintenance.Result(60,1,true,""),100)&&!g.aboveHighWatermark(),"complete below rearm");
       check(g.tryBegin(500),"scan after cooldown");check(g.finish(500,new CacheMaintenance.Result(101,2,false,"time"),100),"partial lower bound proves exceeding");
       g.completeClear(500);g.invalidate();check(g.tryBegin(501),"settings invalidate TTL");check(!g.finish(501,all,100),"settings cannot bypass cooldown");
       FaviconState.WeightedLru<String,byte[]> cache=new FaviconState.WeightedLru<>(10,a->a.length);
       cache.put("x",new byte[4]);cache.put("y",new byte[4]);cache.get("x");cache.put("z",new byte[4]);
       check(cache.get("y")==null&&cache.get("x")!=null&&cache.bytes()==8,"weighted access LRU");
       cache.put("x",new byte[8]);check(cache.bytes()==8&&cache.count()==1,"replacement accounting");
       cache.put("large",new byte[11]);check(cache.get("large")==null&&cache.bytes()==8,"oversized rejected");
       cache.clear();check(cache.count()==0&&cache.bytes()==0,"trim clear");
       FaviconState.Targets<String,Object> targets=new FaviconState.Targets<>();Object home=new Object();
       targets.attach("site",home);
       for(int i=0;i<50;i++){Object drawer=new Object();targets.attach("site",drawer);targets.attach("site",drawer);check(targets.count()==2,"drawer dedup");targets.detach("site",drawer);check(targets.count()==1&&targets.targets("site").get(0)==home,"drawer leaves no leak");}
       targets.clear();check(targets.count()==0,"shell clear");
       FaviconState.Pending<String> pending=new FaviconState.Pending<>(2);
       check(pending.start("a")&&!pending.start("a"),"same origin dedup");check(pending.start("b")&&!pending.start("c"),"limit");pending.end("a");check(pending.start("c"),"release");
       System.out.println("PASS "+n+" checks");
    }finally{
       // Delete only the two temp fixture trees; symlinks are not followed.
       for(Path p:Arrays.asList(root,outside))try(java.util.stream.Stream<Path> stream=Files.walk(p)){
          for(Path path:(Iterable<Path>)stream.sorted(Comparator.reverseOrder())::iterator)Files.deleteIfExists(path);
       }
    }
 }
}
