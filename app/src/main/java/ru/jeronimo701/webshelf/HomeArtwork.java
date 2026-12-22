package ru.jeronimo701.webshelf;
import java.util.*;
/** Explicitly imported static artwork only, bounded for local and encrypted configuration. */
final class HomeArtwork {
 static final int TILE_DIM=96,PICTURE_DIM=768,TILE_BYTES=48*1024,PICTURE_BYTES=768*1024,WORKSPACE_CHARS=2*1024*1024;
 static String mode(String value){return "quick".equals(value)||"card".equals(value)||"image".equals(value)?value:"site";}
 static String id(String value){return value!=null&&value.matches("[A-Za-z0-9-]{1,80}")?value:"";}
 static byte[] png(String value,boolean tile){
  int limit=tile?TILE_BYTES:PICTURE_BYTES,dim=tile?TILE_DIM:PICTURE_DIM;
  if(value==null||value.isEmpty()||value.length()>((limit+2)/3)*4)return null;
  try{byte[] b=Base64.getDecoder().decode(value);if(b.length<33||b.length>limit)return null;
   byte[] signature={(byte)137,80,78,71,13,10,26,10};for(int i=0;i<8;i++)if(b[i]!=signature[i])return null;
   if(int32(b,8)!=13||b[12]!='I'||b[13]!='H'||b[14]!='D'||b[15]!='R')return null;
   int w=int32(b,16),h=int32(b,20);if(w<=0||h<=0||w>dim||h>dim)return null;
   boolean idat=false;int off=8,chunks=0;while(off+12<=b.length&&chunks++<128){int len=int32(b,off);if(len<0||len>b.length-off-12)return null;String type=new String(b,off+4,4,java.nio.charset.StandardCharsets.US_ASCII);if(!type.matches("[A-Za-z]{4}"))return null;java.util.zip.CRC32 crc=new java.util.zip.CRC32();crc.update(b,off+4,len+4);if((int)crc.getValue()!=int32(b,off+8+len))return null;if(off!=8&&"IHDR".equals(type))return null;if("IDAT".equals(type))idat=true;off+=len+12;if("IEND".equals(type))return idat&&len==0&&off==b.length?b:null;}
   return null;
  }catch(IllegalArgumentException e){return null;}
 }
 static int int32(byte[] b,int off){return ((b[off]&255)<<24)|((b[off+1]&255)<<16)|((b[off+2]&255)<<8)|(b[off+3]&255);}
 static String badge(String value){return Arrays.asList("qr","barcode","star","card","bolt","link").contains(value)?value:"";}
 static String effective(String value,boolean external,boolean targetAvailable){return external||!targetAvailable?"site":mode(value);}
}
