package ru.jeronimo701.webshelf;
public class CardsGroupPolicyTest{
 public static void main(String[] a){int n=0;for(boolean shelf:new boolean[]{true,false})for(boolean loyalty:new boolean[]{true,false}){if(CardsGroupPolicy.legacyVisible(shelf,loyalty)!=(shelf&&loyalty))throw new AssertionError();n++;}for(String id:new String[]{CardsGroupPolicy.ID,"loyalty","other","Мои карты","user-group"})for(boolean marker:new boolean[]{true,false}){if(CardsGroupPolicy.isCards(id,marker)!=(id.equals(CardsGroupPolicy.ID)&&marker))throw new AssertionError();n++;}System.out.println("PASS "+n+" legacy visibility, reserved marker and non-collision cases");}
}
