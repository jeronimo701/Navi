package ru.jeronimo701.webshelf;
/** Reserved local-card category. Independent from the ordinary group of web loyalty sites. */
final class CardsGroupPolicy {
 static final String ID="navi.local.cards";
 static boolean isCards(String id,boolean marker){return ID.equals(id)&&marker;}
 static boolean legacyVisible(boolean oldShelf,boolean oldLoyaltyGroup){return oldShelf&&oldLoyaltyGroup;}
}
