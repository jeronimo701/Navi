package ru.jeronimo701.webshelf;
public class IdentityTest{
public static void main(String[] args){int n=0;for(int v=-100;v<=100;v++){if(Policies.launcherIcon(v)!=(v>=1&&v<=10?v:9))throw new AssertionError("icon migration");n++;}
String[][] titles={{"","Нави"},{"  Моя полка  ","Моя полка"},{"123456789012345678901234567890123","Нави"},{"x\u202eabc","Нави"},{"a\nxx","Нави"},{"Нави","Нави"},{"Путешествия 2026","Путешествия 2026"}};for(String[] p:titles){if(!Policies.appTitle(p[0]).equals(p[1]))throw new AssertionError("title");n++;}System.out.println("PASS "+n+" identity migration/title checks");}}
