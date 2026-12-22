package ru.jeronimo701.webshelf;
public class LoginRememberTest{
 public static void main(String[] args){String site="https://www.ozon.ru/";int n=0;
 for(String path:new String[]{"/","/login","/auth/login","/account/sign-in","/v2/login","/lk","/Login","/web/login.html"}){assert Policies.rememberedLoginUrl(site,"https://www.ozon.ru"+path,false).equals("https://www.ozon.ru"+path):path;n++;}
 for(String path:new String[]{"/login?next=1","/login#x","/login?token=abcd","/login/123456789","/login/abc123456789","/login/deadbeefdeadbeef","/auth/session","/otp","/auth/challenge","/reset-password","/checkout","/payment","/a/../login","//login","/login/%61","/login/verylongwayabcdefghijklmnopqrstuvwxyz1234567890"}){assert Policies.rememberedLoginUrl(site,"https://www.ozon.ru"+path,false).isEmpty():path;n++;}
 for(String bad:new String[]{"http://www.ozon.ru/login","https://ozon.ru/login","https://www.ozon.ru.evil.test/login","https://u@www.ozon.ru/login","https://www.ozon.ru:444/login"}){assert Policies.rememberedLoginUrl(site,bad,false).isEmpty();n++;}
 assert Policies.rememberedLoginUrl(site,"https://www.ozon.ru/login",true).isEmpty();n++;assert Policies.rememberedLoginUrl("https://online.mkb.ru","https://online.mkb.ru/login",false).isEmpty();n++;
 String ordinary="https://example.com/";assert Policies.rememberedLoginUrl(ordinary,ordinary+"login",false).equals(ordinary+"login");n++;assert !VaultPolicy.allowed(ordinary,ordinary+"login",false);n++;assert VaultPolicy.allowed(site,site+"login",false);n++;assert !VaultPolicy.canFill(site,site+"login","https://example.com/login",false,true,true);n++;assert !VaultPolicy.canFill(site,site+"login",site+"login",false,false,true);n++;assert Policies.loginStartUrl(site,site+"login").equals(site+"login");n++;assert Policies.loginStartUrl(site,site+"login?token=x").equals(site);n++;
 assert ClipboardOwnership.shouldClear("a","a",60000,60000);n++;assert !ClipboardOwnership.shouldClear("a","b",60000,60000);n++;assert !ClipboardOwnership.shouldClear("a","a",59999,60000);n++;assert !ClipboardOwnership.shouldClear("","",60000,60000);n++;assert !ClipboardOwnership.shouldClear("a",null,60000,60000);n++;
 System.out.println("PASS "+n+" remembered login path, boundaries, vault eligibility and clipboard ownership checks");
 }
}
