package ru.jeronimo701.webshelf;
/** Presentation decisions only; permission/security guards remain in their existing operations. */
final class SettingsPresentation {
 static boolean advanced(String mode){return "advanced".equals(mode);}
 static String mode(boolean advanced){return advanced?"advanced":"simple";}
 static String title(boolean advanced){return advanced?"Расширенные":"Простые";}
 static boolean ordinary(boolean site,boolean external){return site&&!external;}
 static boolean actions(boolean site,boolean external,boolean login,boolean pageAllowed){return ordinary(site,external)&&!login&&pageAllowed;}
 static boolean authoring(boolean site,boolean external,boolean login){return ordinary(site,external)&&!login;}
}
