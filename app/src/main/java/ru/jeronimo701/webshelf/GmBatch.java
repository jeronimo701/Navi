package ru.jeronimo701.webshelf;
import java.util.*;
/** Validates a complete batch before the caller writes an isolated storage snapshot. */
final class GmBatch {
 static final int MAX_BATCH=32,MAX_KEYS=128,MAX_VALUE=16384,MAX_TOTAL=131072;
 static Map<String,String> apply(Map<String,String> prior,Map<String,String> sets,Collection<String> deletes){
  if(sets.size()+deletes.size()>MAX_BATCH)throw new IllegalArgumentException("batch");
  LinkedHashMap<String,String> next=new LinkedHashMap<>(prior);
  for(Map.Entry<String,String> e:sets.entrySet()){if(!Policies.gmValueKey(e.getKey())||e.getValue()==null||e.getValue().length()>MAX_VALUE)throw new IllegalArgumentException("value");next.put(e.getKey(),e.getValue());}
  for(String k:deletes){if(!Policies.gmValueKey(k))throw new IllegalArgumentException("key");next.remove(k);}
  if(next.size()>MAX_KEYS)throw new IllegalArgumentException("keys");long chars=2;for(Map.Entry<String,String> e:next.entrySet()){chars+=3+e.getKey().length()+e.getValue().length()+1;if(chars>MAX_TOTAL)throw new IllegalArgumentException("quota");}return next;
 }
}
