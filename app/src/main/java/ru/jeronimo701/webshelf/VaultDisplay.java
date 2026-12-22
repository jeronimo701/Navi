package ru.jeronimo701.webshelf;
final class VaultDisplay {
 static String mask(String login,boolean sms){
  if(login==null||login.isEmpty())return "••••";
  if(sms){String digits=login.replaceAll("[^0-9]","");if(digits.length()>=4)return (login.startsWith("+")?"+":"")+digits.substring(0,1)+"••••••"+digits.substring(digits.length()-2);return "••••";}
  return login.length()>2?login.substring(0,1)+"••••"+login.substring(login.length()-1):"••••";
 }
 static String summary(String login,boolean sms){return (sms?"Телефон: ":"Логин: ")+mask(login,sms)+(sms?" · пароль не хранится":" · пароль задан");}
}
