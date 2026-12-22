package ru.jeronimo701.webshelf;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.ToLongFunction;

/** Bounded decoded-icon cache and exact target detach, independent of Android toolkit. */
final class FaviconState {
    static final class WeightedLru<K,V>{
        private final long max; private final ToLongFunction<V> weigh;
        private final LinkedHashMap<K,V> entries=new LinkedHashMap<>(16,.75f,true);
        private long size;
        WeightedLru(long max,ToLongFunction<V> weigh){if(max<1)throw new IllegalArgumentException();this.max=max;this.weigh=weigh;}
        synchronized V get(K key){return entries.get(key);}
        synchronized void put(K key,V value){
            Objects.requireNonNull(key);Objects.requireNonNull(value);
            long n=weigh.applyAsLong(value);if(n<1||n>max)return;
            V old=entries.remove(key);if(old!=null)size-=weigh.applyAsLong(old);
            // Evict before adding (prevents addition overflow).
            Iterator<Map.Entry<K,V>> iter=entries.entrySet().iterator();
            while(size>max-n&&iter.hasNext()){size-=weigh.applyAsLong(iter.next().getValue());iter.remove();}
            entries.put(key,value);size+=n;
        }
        synchronized void clear(){entries.clear();size=0;}
        synchronized long bytes(){return size;}
        synchronized int count(){return entries.size();}
    }
    /** Register on UI thread. Call detach(origin,target) from onViewDetachedFromWindow.
     * Snapshot recipients on UI callback only, then check target's current shell/attachment. */
    static final class Targets<K,T>{
        private final Map<K,List<WeakReference<T>>> entries=new HashMap<>();
        synchronized void attach(K key,T target){
            List<WeakReference<T>> list=entries.computeIfAbsent(key,k->new ArrayList<>());
            list.removeIf(ref->ref.get()==null);
            for(WeakReference<T> r:list)if(r.get()==target)return;
            list.add(new WeakReference<>(target));
        }
        synchronized void detach(K key,T target){
            List<WeakReference<T>> list=entries.get(key);if(list==null)return;
            list.removeIf(ref->{T t=ref.get();return t==null||t==target;});
            if(list.isEmpty())entries.remove(key);
        }
        synchronized List<T> targets(K key){
            List<WeakReference<T>> list=entries.get(key);ArrayList<T> out=new ArrayList<>();
            if(list==null)return out;
            list.removeIf(ref->{T t=ref.get();if(t==null)return true;out.add(t);return false;});
            if(list.isEmpty())entries.remove(key);return out;
        }
        synchronized int count(){
            int n=0;Iterator<List<WeakReference<T>>> it=entries.values().iterator();
            while(it.hasNext()){List<WeakReference<T>> l=it.next();l.removeIf(r->r.get()==null);n+=l.size();if(l.isEmpty())it.remove();}
            return n;
        }
        synchronized void clear(){entries.clear();}
    }
    /** Deduplicate queued/running per-origin I/O, including disk and optional trusted fetch.
     * bounded pending work; no network on rejection. Always call end in finally. */
    static final class Pending<K>{
        private final int max;private final Set<K> active=new HashSet<>();
        Pending(int max){if(max<1)throw new IllegalArgumentException();this.max=max;}
        synchronized boolean start(K key){return active.size()<max&&active.add(key);}
        synchronized void end(K key){active.remove(key);}
        synchronized int count(){return active.size();}
    }
}
