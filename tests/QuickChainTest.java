package ru.jeronimo701.webshelf;
public class QuickChainTest{
 static int n=0;static void check(boolean b,String why){if(!b)throw new AssertionError(why);n++;}
 public static void main(String[] args){String[] from={"/","/my/main","/my/orders"},to={"/my/main","/my/orders","/my/orders"};QuickChain c=new QuickChain(from,to);
 check(c.next("/")==0,"profile");check(c.next("/")==QuickChain.WAIT,"no repeated click");check(c.acknowledge(0,true,"/")==QuickChain.WAIT,"wait route");check(c.accepts("/my/main"),"approved next");check(c.next("/my/main")==1,"orders");check(c.acknowledge(0,true,"/my/main")==QuickChain.WAIT,"stale ack");check(c.acknowledge(1,true,"/my/orders/")==2,"goods/next route");check(c.acknowledge(2,true,"/my/orders")==QuickChain.DONE,"code modal success");check(c.next("/my/orders")==QuickChain.DONE,"final route");
 QuickChain wrong=new QuickChain(from,to);check(wrong.next("/")==0,"step start");check(!wrong.accepts("/my/payment"),"block pay");check(wrong.next("/my/payment")==QuickChain.FAIL,"fail wrong address");
 QuickChain denied=new QuickChain(from,to);check(denied.next("/")==0,"step start");check(denied.acknowledge(0,false,"/")==QuickChain.FAIL,"wrong element");check(new QuickChain(new String[9],new String[9]).failed,"8 max");check(new QuickChain(new String[]{"/","/my/orders"},new String[]{"/my/main","/my/orders"}).failed,"discontinuous");
 String sel="body > div:nth-of-type(1) > button:nth-of-type(1)",site="https://www.ozon.ru/";
 for(int i=0;i<3;i++)check(Policies.validOzonChainStep(site,from[i],sel,new String[]{"profile","orders","pickup-return"}[i],to[i]),"accepted known step");
 check(!Policies.validOzonChainStep(site,"/",sel,"confirm-order","/my/main"),"submit no");check(!Policies.validOzonChainStep(site,"/",sel,"profile","/my/order/123456789"),"opaque order id no");check(!Policies.validOzonChainStep(site,"/",sel,"profile","/my/order?token=x"),"secret no");check(!Policies.validOzonChainStep("https://evil.com/","/",sel,"profile","/my/main"),"wrong origin");
 System.out.println("PASS "+n+" three-step chain policy/state checks");}
}
