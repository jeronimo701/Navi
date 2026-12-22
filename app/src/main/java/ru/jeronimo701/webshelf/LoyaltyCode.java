package ru.jeronimo701.webshelf;
public final class LoyaltyCode {
 private LoyaltyCode(){}
 public static final String PROMPT="Создай аккуратную цифровую обложку моей карты лояльности из двух приложенных фотографий: лицевая и оборотная сторона. Сохрани фирменные цвета, название, композицию и пропорции физической карты. Выпрями перспективу, убери блики, шум и фон, сделай текст чётким; не придумывай новые сведения. Не воспроизводи личные данные, номер карты, QR-код или штрихкод: закрой их нейтральным фоном. Верни две отдельные картинки, лицевую и оборотную, одинакового формата. Настоящий машиночитаемый код сохраняется в приложении отдельно, поэтому не генерируй и не перерисовывай его. Перед отправкой фотографий скрываю личные данные и коды.";
 public static boolean validName(String n){return n!=null&&!n.trim().isEmpty()&&n.length()<=60&&!n.matches("(?s).*\\p{Cntrl}.*");}
 public static boolean eanValid(String s){if(s==null||!s.matches("[0-9]{13}"))return false;int sum=0;for(int i=0;i<12;i++)sum+=(s.charAt(i)-48)*(i%2==0?1:3);return (10-sum%10)%10==s.charAt(12)-48;}
 private static final String[] L={"0001101","0011001","0010011","0111101","0100011","0110001","0101111","0111011","0110111","0001011"};
 private static final String[] parity={"LLLLLL","LLGLGG","LLGGLG","LLGGGL","LGLLGG","LGGLLG","LGGGLL","LGLGLG","LGLGGL","LGGLGL"};
 private static String inv(String s){StringBuilder b=new StringBuilder();for(char c:s.toCharArray())b.append(c=='0'?'1':'0');return b.toString();}
 public static String eanBits(String s){if(!eanValid(s))throw new IllegalArgumentException("EAN-13 checksum");StringBuilder b=new StringBuilder("101");String p=parity[s.charAt(0)-48];for(int i=1;i<=6;i++){String v=L[s.charAt(i)-48];b.append(p.charAt(i-1)=='L'?v:new StringBuilder(inv(v)).reverse().toString());}b.append("01010");for(int i=7;i<=12;i++)b.append(inv(L[s.charAt(i)-48]));return b.append("101").toString();}
 public static boolean validCode(String type,String data){if("NONE".equals(type))return data==null||data.isEmpty();if("EAN_13".equals(type))return eanValid(data);return false;}
}
