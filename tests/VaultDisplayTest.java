package ru.jeronimo701.webshelf;
public class VaultDisplayTest {
 public static void main(String[] a){
  String phone="+79000000042";VaultPolicy.validate(phone,"",true);
  String mask=VaultDisplay.mask(phone,true);if(mask.contains(phone)||!mask.startsWith("+7")||!mask.endsWith("42"))throw new AssertionError();
  if(VaultDisplay.summary(phone,true).contains(phone)||!VaultDisplay.summary("fixture-user",false).contains("пароль задан"))throw new AssertionError();
  try{VaultPolicy.validate(phone,"1234",true);throw new AssertionError();}catch(IllegalArgumentException expected){}
  System.out.println("PASS 4 synthetic phone/mask checks");
 }
}
