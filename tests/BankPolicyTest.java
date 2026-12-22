package ru.jeronimo701.webshelf;
public class BankPolicyTest{
 static int n=0;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){
  for(String bank:new String[]{"https://web.alfabank.ru","https://www.tbank.ru","https://online.mkb.ru"}){c(BankPolicy.origin(bank+"/").equals(bank));c(BankPolicy.entrance(bank+"/login?token=synthetic").equals(bank.equals("https://www.tbank.ru")?bank+"/login/":bank+"/"));c(BankPolicy.allowed(bank,bank+"/login"));c(BankPolicy.allowed(bank,bank+"/account?x=1#fragment"));c(!BankPolicy.allowed(bank,bank+".evil.example/"));c(!BankPolicy.allowed(bank,bank.replace("https:","http:")+"/"));c(!BankPolicy.allowed(bank,bank+":8443/"));c(!BankPolicy.allowed(bank,bank.replace("https://","https://username@")+"/"));}
  for(String bad:new String[]{"https://alfabank.ru/","https://id.alfabank.ru/","https://mkb.ru/","https://www.tbank.ru./","https://www.tbank.ru.evil/","https://www.tbank.ru@evil/","https://evil@www.tbank.ru/","https://www.tbank.ru%2e/","javascript:alert(1)","file:///tmp/x","intent://www.tbank.ru","data:text/html,test","about:blank","https://127.0.0.1/","https://www.tbank.ru:444/",""})c(BankPolicy.origin(bad).isEmpty());
  c(!BankPolicy.allowed("https://web.alfabank.ru","https://www.tbank.ru/"));c(!BankPolicy.allowed("https://online.mkb.ru","https://id.mkb.ru/"));c(BankPolicy.mode("",false).equals("internal"));c(BankPolicy.mode("",true).equals("external"));c(BankPolicy.mode("internal",true).equals("internal"));c(BankPolicy.mode("customtab",false).equals("customtab"));c(BankPolicy.mode("external",false).equals("external"));c(BankPolicy.mode("bad",false).equals("internal"));c(!BankPolicy.isolatedAvailable(26));c(!BankPolicy.isolatedAvailable(27));c(BankPolicy.isolatedAvailable(28));c(BankPolicy.isolatedAvailable(35));c(BankPolicy.origin(null).isEmpty());
  System.out.println("PASS "+n+" bank exact origin/mode/fallback checks");
 }
}
