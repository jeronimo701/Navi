package ru.jeronimo701.webshelf;
public class LiveChainTest{
 static int n=0;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){String o="https://www.ozon.ru",site=o+"/",live=QuickChain.LIVE,opaque="/my/order?unknown=xyz&token=sample";String selector="body > div:nth-of-type(1) > svg:nth-of-type(1)",manual="manual-aabbccdd";
 c(Policies.bookmarkRoute(site,o+opaque).isEmpty());c(Policies.visualLivePage(site,o+opaque));c(Policies.liveChainRoute(site,o+opaque).equals(live));c(Policies.liveChainRoute(site,o+"/my/order").equals("/my/order"));
 for(String p:new String[]{"/login?token=test","/checkout","/payment","/my/otp","/my/confirm","/session","/private","/my/order?password=test"})c(!Policies.visualLivePage(site,o+p));c(!Policies.visualLivePage(site,"https://evil.example/my/order"));c(!Policies.visualLivePage("https://web.alfabank.ru/","https://web.alfabank.ru/my/order"));
 c(Policies.validVisualChainStep(site,"/",selector,manual,live));c(Policies.validVisualChainStep(site,live,selector,manual,"/my/order"));c(Policies.validVisualChainStep(site,live,selector,manual,live));c(!Policies.validVisualChainStep(site,"/",selector,"nav-link",live));c(!Policies.validVisualChainStep(site,live,selector,"profile","/my/order"));
 QuickChain a=new QuickChain(new String[]{"/"},new String[]{live});c(a.next("/")==0);c(a.next(live)==QuickChain.WAIT);c(a.accepts(live));c(!a.accepts(""));c(a.acknowledge(0,true,"/")==QuickChain.WAIT);c(a.next(live)==QuickChain.DONE);c(a.next("/my/order")==QuickChain.DONE);c(!a.accepts(""));
 QuickChain b=new QuickChain(new String[]{"/",live,live},new String[]{live,live,live});c(b.next("/")==0);c(b.acknowledge(0,true,"/")==QuickChain.WAIT);c(b.next(live)==1);c(b.next(live)==QuickChain.WAIT);c(b.acknowledge(1,true,live)==QuickChain.WAIT);c(b.next(live)==2);c(b.acknowledge(2,true,live)==QuickChain.WAIT);c(b.next(live)==QuickChain.DONE);
 QuickChain rejected=new QuickChain(new String[]{live},new String[]{live});c(rejected.next(live)==QuickChain.FAIL);
 QuickChain bad=new QuickChain(new String[]{"/"},new String[]{live});c(bad.next("/")==0);c(bad.acknowledge(0,false,"/")==QuickChain.FAIL);
 c(Policies.chainFingerprint("1234abcd"));c(!Policies.chainFingerprint("secret"));
 System.out.println("PASS "+n+" private live final/intermediate without address, ACK gating and forbidden page tests");
 }}
