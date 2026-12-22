package ru.jeronimo701.webshelf;
public final class BraveNative {
    public static final boolean AVAILABLE;
    static { boolean ok=false; try {System.loadLibrary("webshelf_brave");ok=true;}catch(LinkageError|SecurityException ignored){} AVAILABLE=ok; }
    private BraveNative(){}
    private static native boolean nativeLoad(String rules,byte[] privateCache);
    private static native boolean nativeBlock(String url,String sourceUrl,String type,String method);
    private static native String nativeSelectors(String url);
    private static native byte[] nativeCache();
    static boolean validCache(String rules,byte[] buf){try{byte[] h="WebShelf-adblock-0.13.6-css-v1".getBytes(java.nio.charset.StandardCharsets.UTF_8);if(buf==null||buf.length<h.length+64||buf.length>24*1024*1024)return false;for(int i=0;i<h.length;i++)if(h[i]!=buf[i])return false;java.security.MessageDigest d=java.security.MessageDigest.getInstance("SHA-256");if(!java.security.MessageDigest.isEqual(d.digest(rules.getBytes(java.nio.charset.StandardCharsets.UTF_8)),java.util.Arrays.copyOfRange(buf,h.length,h.length+32)))return false;d.update(buf,h.length+64,buf.length-h.length-64);return java.security.MessageDigest.isEqual(d.digest(),java.util.Arrays.copyOfRange(buf,h.length+32,h.length+64));}catch(Exception e){return false;}}
    public static boolean load(String rules,byte[] privateCache){return AVAILABLE && rules!=null && nativeLoad(rules,privateCache);}
    public static boolean block(String url,String topUrl,String type,String method){return AVAILABLE && url!=null && topUrl!=null && type!=null && method!=null && nativeBlock(url,topUrl,type,method);}
    public static String selectors(String url){if(!AVAILABLE || url==null)return "[]";String r=nativeSelectors(url);return r==null?"[]":r;}
    public static byte[] cache(){return AVAILABLE?nativeCache():null;}
}
