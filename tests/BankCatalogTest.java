package ru.jeronimo701.webshelf;
import java.util.*;
public class BankCatalogTest{
 static int n=0;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){c(BankPolicy.CATALOG.size()==24);Set<String> origins=new HashSet<>();
 for(BankPolicy.Entry e:BankPolicy.CATALOG){c(origins.add(e.origin));c(Policies.officialBank(e.url()));c(Policies.bankOrigin(e.url()));c(BankPolicy.entrance(e.origin+"/private?token=test").equals(e.url()));c(BankPolicy.allowed(e.origin,e.url()));c(!BankPolicy.allowed(e.origin,e.origin+".evil.example/"));c(!BankPolicy.allowed(e.origin,e.origin.replace("https:","http:")+"/"));c(!BankPolicy.allowed(e.origin,e.origin+":8443/"));c(!BankPolicy.allowed(e.origin,"https://other.example/"));c(e.source.startsWith("https://"));}
 c(BankPolicy.entrance("https://i.tochka.com/").equals("https://i.tochka.com/bank/"));c(BankPolicy.entrance("https://halvacard.ru/").equals("https://halvacard.ru/lk2"));c(BankPolicy.entrance("https://ib.rencredit.ru/").equals("https://ib.rencredit.ru/#/login"));c(BankPolicy.entrance("https://www.avangard.ru/").equals("https://www.avangard.ru/rus/private/internetserv/"));c(!Policies.bankOrigin("https://www.ozon.ru/"));c(!Policies.bankOrigin("https://ozon.ru/"));c(Policies.bankOrigin("https://finance.ozon.ru/"));c(!Policies.officialBank("https://auth.finance.ozon.ru/"));c(!Policies.officialBank("https://sub.online.sberbank.ru/"));c(!Policies.officialBank("https://online.novikom.ru/"));System.out.println("PASS "+n+" bank registry/origin/canonical paths and marketplace isolation");
 }}
