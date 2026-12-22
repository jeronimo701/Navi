package ru.jeronimo701.webshelf;
public class FaviconStyleTest {
 static int n;static void c(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 public static void main(String[] args){c(FaviconStyle.effective("auto",false).equals("original"));c(FaviconStyle.effective("original",true).equals("mono"));c(FaviconStyle.effective("pastel",false).equals("pastel"));
 for(int r=0;r<=255;r+=17)for(int g=0;g<=255;g+=17)for(int b=0;b<=255;b+=17){int raw=0xff000000|r<<16|g<<8|b;int mono=FaviconStyle.transform(raw,"mono"),pastel=FaviconStyle.transform(raw,"pastel");c(FaviconStyle.transform(raw,"original")==raw);c((mono>>16&255)==(mono>>8&255)&&(mono>>8&255)==(mono&255));c(ThemeColors.contrast(ThemeColors.readableText(pastel),pastel)>=4.5);c(ThemeColors.contrast(ThemeColors.readableText(mono),mono)>=4.5);}
 c((FaviconStyle.transform(0x44112233,"pastel")>>>24)==0x44);System.out.println("PASS "+n+" favicon matrix, monochrome, alpha, fallback contrast tests");}
}
