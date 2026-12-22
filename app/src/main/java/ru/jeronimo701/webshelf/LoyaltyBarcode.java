package ru.jeronimo701.webshelf;
import com.google.zxing.*;
import com.google.zxing.common.*;
import java.util.*;
public final class LoyaltyBarcode {
 public static final String[] FORMATS={"NONE","EAN_13","EAN_8","UPC_A","CODE_128","CODE_39","QR_CODE","DATA_MATRIX"};
 private LoyaltyBarcode(){}
 public static boolean valid(String format,String text){
  if("NONE".equals(format))return text==null||text.isEmpty();
  if(text==null||text.isEmpty()||text.length()>512||!Arrays.asList(FORMATS).contains(format))return false;
  if("EAN_13".equals(format)&&!LoyaltyCode.eanValid(text))return false;
  if("EAN_8".equals(format)&&!checkDigits(text,8))return false;
  if("UPC_A".equals(format)&&!checkDigits(text,12))return false;
  if(("CODE_128".equals(format)||"CODE_39".equals(format))&&(!text.matches("[ -~]+")||text.length()>64))return false;
  if("DATA_MATRIX".equals(format)&&!text.matches("[ -~]+"))return false;
  try{encode(format,text,600,320);return true;}catch(Exception e){return false;}
 }
 public static boolean twoD(String format){return "QR_CODE".equals(format)||"DATA_MATRIX".equals(format);}
 public static boolean digits(String f){return "EAN_13".equals(f)||"EAN_8".equals(f)||"UPC_A".equals(f);}
 public static String displayName(String f){switch(f){case "EAN_13":return "EAN-13";case "EAN_8":return "EAN-8";case "UPC_A":return "UPC-A";case "CODE_128":return "Code 128";case "CODE_39":return "Code 39";case "QR_CODE":return "QR-код";case "DATA_MATRIX":return "Data Matrix";default:return "Без кода";}}
 public static String hint(String f){switch(f){case "EAN_13":return "13 цифр, включая контрольную";case "EAN_8":return "8 цифр, включая контрольную";case "UPC_A":return "12 цифр, включая контрольную";case "CODE_128":case "CODE_39":return "До 64 знаков ASCII: цифры/латиница";case "QR_CODE":return "Точный текст, включая Unicode, до 512 знаков";case "DATA_MATRIX":return "Точный текст ASCII, до 512 знаков";default:return "Можно добавить оригинальное фото кода";}}
 public static String sample(String f){switch(f){case "EAN_13":return "2000000000015";case "EAN_8":return "20000011";case "UPC_A":return "200000000011";case "CODE_128":return "DEMO-123456";case "CODE_39":return "TEST-123";case "QR_CODE":return "WEB-SHELF-DEMO";case "DATA_MATRIX":return "DEMO1234";default:return "";}}
 public static String validation(String f,String value){if("NONE".equals(f))return value==null||value.isEmpty()?"":"Сначала выберите формат.";
  if(value==null||value.isEmpty())return "Введите точное значение кода.";if(digits(f)&&!valid(f,value))return hint(f)+". Проверьте контрольную цифру.";
  return valid(f,value)?"":"Значение не подходит для выбранного формата. "+hint(f)+".";
 }
 public static BitMatrix modules(String f,String value)throws WriterException{return encode(f,value,1,1);}
 static boolean checkDigits(String text,int n){if(!text.matches("[0-9]{"+n+"}"))return false;int sum=0;for(int i=n-2,j=0;i>=0;i--,j++)sum+=(text.charAt(i)-48)*(j%2==0?3:1);return (10-sum%10)%10==text.charAt(n-1)-48;}
 public static BitMatrix encode(String format,String text,int width,int height)throws WriterException{
  Map<EncodeHintType,Object> h=new EnumMap<>(EncodeHintType.class);h.put(EncodeHintType.MARGIN,10);
  if(format.equals("QR_CODE"))h.put(EncodeHintType.CHARACTER_SET,"UTF-8");
  return new MultiFormatWriter().encode(text,BarcodeFormat.valueOf(format),width,height,h);
 }
 static Result decode(LuminanceSource src){
  Map<DecodeHintType,Object> hints=new EnumMap<>(DecodeHintType.class);hints.put(DecodeHintType.POSSIBLE_FORMATS,Arrays.asList(BarcodeFormat.EAN_13,BarcodeFormat.EAN_8,BarcodeFormat.UPC_A,BarcodeFormat.CODE_128,BarcodeFormat.CODE_39,BarcodeFormat.QR_CODE,BarcodeFormat.DATA_MATRIX));hints.put(DecodeHintType.TRY_HARDER,true);
  for(LuminanceSource s:new LuminanceSource[]{src,src.invert()}){try{return new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(s)),hints);}catch(ReaderException ignored){}}
  return null;
 }
 public static Result rgb(int w,int h,int[] pixels){return decode(new RGBLuminanceSource(w,h,pixels));}
 public static Result yuv(byte[] bytes,int w,int h){Result r=decode(new PlanarYUVLuminanceSource(bytes,w,h,0,0,w,h,false));if(r!=null)return r;byte[] rotated=new byte[w*h];for(int y=0;y<h;y++)for(int x=0;x<w;x++)rotated[x*h+h-1-y]=bytes[y*w+x];return decode(new PlanarYUVLuminanceSource(rotated,h,w,0,0,h,w,false));}
}
