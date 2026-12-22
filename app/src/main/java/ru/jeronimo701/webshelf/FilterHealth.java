package ru.jeronimo701.webshelf;
/** Local subscription file health, not a claim that a remote server has no newer list. */
final class FilterHealth {
 static final long FRESH_MS=7L*24*60*60*1000;
 static final String BUSY="busy",OFF="off",MISSING="missing",STALE="stale",FRESH="fresh",ERROR="error",LIMIT="limit",INCLUDED="included";
 static String state(String plan,boolean copy,long success,long attempt,String error,boolean busy,long now){
  if(busy)return BUSY;
  if(FilterCatalog.OFF.equals(plan))return OFF;
  if(error!=null&&!error.isEmpty()&&attempt>=success)return ERROR;
  if(FilterCatalog.LIMIT.equals(plan))return LIMIT;
  if(FilterCatalog.INCLUDED.equals(plan))return INCLUDED;
  if(!copy||FilterCatalog.MISSING.equals(plan))return MISSING;
  if(success<=0||success>now+3600000||now-success>FRESH_MS)return STALE;
  return FRESH;
 }
 static String label(String state,boolean hasCopy){switch(state){case BUSY:return "↻ Обновляется…";case OFF:return "○ Не активирован";case ERROR:return hasCopy?"! Ошибка обновления · прежняя копия сохранена":"! Не работает · ошибка загрузки";case LIMIT:return "! Не включён · превышен лимит";case INCLUDED:return "✓ Уже входит в RU AdList + EasyList";case MISSING:return "○ Не загружен";case STALE:return "◷ Устарел · локальная копия";default:return "✓ Актуален · локальная копия";}}
 static String safeError(String message){if(message==null)return "Сеть или TLS";if(message.matches("HTTP [1-5][0-9]{2}"))return message;if("Превышен лимит списка".equals(message)||"Недопустимый тип данных".equals(message)||"Неверный формат фильтра".equals(message)||"Не удалось сохранить файл".equals(message))return message;return "Сеть или TLS";}
 static int color(String state,ThemeColors p,int transparency){int candidate=ERROR.equals(state)?p.error:FRESH.equals(state)||INCLUDED.equals(state)?(p.light?0xff235c3b:0xffa6e8b9):STALE.equals(state)||LIMIT.equals(state)||MISSING.equals(state)||BUSY.equals(state)?(p.light?0xff805000:0xffffd18b):p.muted;int actual=ThemeColors.over(ThemeColors.appSurface(p.panel,p.ink,p.muted,p.accent,transparency),p.bg);return ThemeColors.contrast(candidate,actual)>=4.5?candidate:p.ink;}
}
