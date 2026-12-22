package ru.jeronimo701.webshelf;
import java.io.*;import java.nio.*;import java.nio.charset.*;import java.util.*;
/** Fixed HTTPS subscriptions. List contents are only filter data, never scripts. */
final class FilterCatalog {
 static final int BASIC_LIMIT=4_000_000, COMBINED_LIMIT=8_000_000;
 // RU+EasyList and Fanboy first so the recommended pair fits before optional overlapping lists.
 static final String[][] LISTS={
  {"ruadlist","RU AdList + EasyList · рекомендуется","https://easylist-downloads.adblockplus.org/ruadlist+easylist.txt"},
  {"fanboyannoyance","Fanboy Annoyance · рекомендуется","https://secure.fanboy.co.nz/fanboy-annoyance.txt"},
  {"easylist","EasyList","https://easylist.to/easylist/easylist.txt"},
  {"easyprivacy","EasyPrivacy","https://easylist.to/easylist/easyprivacy.txt"},
  {"adguardru","AdGuard Russian","https://filters.adtidy.org/extension/chromium/filters/1.txt"},
  {"uboprivacy","uBlock Origin Privacy","https://ublockorigin.github.io/uAssets/filters/privacy.txt"},
  {"bitblock","RU AdList BitBlock + Fanboy General","https://easylist-downloads.adblockplus.org/bitblock.txt"},
  {"oldcookie","Block-EU-Cookie-Shit-List · архивный","https://raw.githubusercontent.com/r4vi/block-the-eu-cookie-shit-list/master/filterlist.txt"}};
 static boolean recommended(String id){return "ruadlist".equals(id)||"fanboyannoyance".equals(id);}
 static int limit(String id){return BASIC_LIMIT;}
 static final String ACTIVE="active",OFF="off",MISSING="missing",LIMIT="limit",INCLUDED="included";
 static Map<String,String> plan(Map<String,Boolean> enabled,Map<String,Long> sizes,long base){Map<String,String> out=new LinkedHashMap<>();long used=Math.max(0,base);for(String[] row:LISTS){String id=row[0];long size=sizes.getOrDefault(id,0L);if(!Boolean.TRUE.equals(enabled.get(id))){out.put(id,OFF);continue;}if("easylist".equals(id)&&ACTIVE.equals(out.get("ruadlist"))){out.put(id,INCLUDED);continue;}if(size<=0){out.put(id,MISSING);continue;}if(size>limit(id)||used>COMBINED_LIMIT-size-1){out.put(id,LIMIT);continue;}out.put(id,ACTIVE);used+=size+1;}return out;}
 static boolean isTextContentType(String raw){if(raw==null)return false;String mime=raw.split(";",2)[0].trim().toLowerCase(Locale.ROOT);return "text/plain".equals(mime)||"application/octet-stream".equals(mime)||"text/x-adblock".equals(mime);}
 static String read(InputStream raw,int max)throws IOException{try(InputStream in=raw;ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(n==0)continue;if(out.size()>max-n)throw new IOException("limit");out.write(b,0,n);}try{return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(out.toByteArray())).toString();}catch(CharacterCodingException e){throw new IOException("utf8",e);}}}
 static boolean validText(String id,String text){if(text==null||text.indexOf('\0')>=0)return false;String trimmed=text.trim();if(trimmed.startsWith("\ufeff"))trimmed=trimmed.substring(1).trim();if(trimmed.isEmpty()||trimmed.startsWith("<"))return false;boolean knownAbp=Arrays.asList("ruadlist","fanboyannoyance","bitblock","oldcookie").contains(id);if(knownAbp&&!trimmed.startsWith("[Adblock Plus"))return false;try(BufferedReader r=new BufferedReader(new StringReader(trimmed))){String line;int n=0;while(n++<1000&&(line=r.readLine())!=null){String t=line.trim();if(t.isEmpty()||t.startsWith("!")||t.startsWith("["))continue;if(t.startsWith("<"))return false;if(t.startsWith("||")||t.startsWith("@@")||t.startsWith("/")||t.contains("##")||t.contains("#@#")||t.matches("[A-Za-z0-9._*-]+(?:\\^)?"))return true;}return false;}catch(IOException e){return false;}}
}
