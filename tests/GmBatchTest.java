package ru.jeronimo701.webshelf;
import java.util.*;
public class GmBatchTest {
 static int n=0;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 static Map<String,String> m(String... values){Map<String,String> map=new LinkedHashMap<>();for(int i=0;i<values.length;i+=2)map.put(values[i],values[i+1]);return map;}
 static void deny(Map<String,String> base,Map<String,String> set,Collection<String> delete){Map<String,String> before=new LinkedHashMap<>(base);try{GmBatch.apply(base,set,delete);throw new AssertionError("not denied");}catch(IllegalArgumentException ex){c(base.equals(before));}}
 public static void main(String[] args){Map<String,String> base=m("theme","\"dark\"","old","3");
 Map<String,String> updated=GmBatch.apply(base,m("theme","\"light\"","foo","null"),Arrays.asList("old"));c(updated.equals(m("theme","\"light\"","foo","null")));c(base.equals(m("theme","\"dark\"","old","3")));c(GmBatch.apply(base,Collections.emptyMap(),Collections.singleton("missing")).equals(base));c(GmBatch.apply(base,Collections.emptyMap(),Arrays.asList("theme","old")).isEmpty());
 deny(base,m("ok","1","secret_token","2"),Collections.emptyList());deny(base,m("ok","1"),Arrays.asList("theme","__proto__"));deny(base,m("k","x".repeat(16385)),Collections.emptyList());Map<String,String> many=new LinkedHashMap<>();for(int i=0;i<33;i++)many.put("k"+i,"0");deny(base,many,Collections.emptyList());
 Map<String,String> full=new LinkedHashMap<>();for(int i=0;i<128;i++)full.put("k"+i,"0");deny(full,m("new","1"),Collections.emptyList());c(GmBatch.apply(full,m("new","1"),Collections.singleton("k0")).size()==128);
 Map<String,String> huge=new LinkedHashMap<>();for(int i=0;i<8;i++)huge.put("k"+i,"x".repeat(16384));deny(base,huge,Collections.emptyList());deny(base,m("constructor","true"),Collections.emptyList());deny(base,m("k",null),Collections.emptyList());
 for(String g:new String[]{"GM_getValues","GM.setValues","GM_deleteValues","GM.getValues","GM_setValues","GM.deleteValues"})c(Policies.canonicalGrant(g)!=null);
 Policies.ScriptMeta meta=new Policies.ScriptMeta("// ==UserScript==\n// @name Test\n// @match https://example.com/*\n// @grant GM_getValues\n// @grant GM.setValues\n// @grant GM_deleteValues\n// ==/UserScript==");c(meta.error.isEmpty()&&meta.privileged());c(Policies.gmAllowed(meta,"https://example.com/","https://example.com/a","https://example.com",true,false,false));c(!Policies.gmAllowed(meta,"https://example.com/","https://example.com/a","https://evil.com",true,false,false));c(!Policies.gmAllowed(meta,"https://example.com/","https://example.com/login","https://example.com",true,false,false));c(!Policies.gmAllowed(meta,"https://example.com/","https://example.com/a","https://example.com",false,false,false));System.out.println("PASS "+n+" batch validation, quotas, native atomic copy and grant scope");
 }
}
