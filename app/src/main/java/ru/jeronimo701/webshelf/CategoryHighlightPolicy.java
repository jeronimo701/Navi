package ru.jeronimo701.webshelf;
final class CategoryHighlightPolicy {
 static int mark(String id,ThemeColors theme,boolean eink){if(eink)return theme.ink;int m=HomeLayout.categoryInk(id,theme.light),fill=ThemeColors.alpha(m,20);return ThemeColors.contrast(m,ThemeColors.over(fill,theme.bg))>=3&&ThemeColors.contrast(m,ThemeColors.over(fill,theme.panel))>=3?m:theme.ink;}
 static int fill(String id,ThemeColors theme,boolean eink){return eink?0:ThemeColors.alpha(mark(id,theme,false),20);}
 static int line(String id,ThemeColors theme,boolean eink){int m=mark(id,theme,eink);return eink?m:ThemeColors.alpha(m,190);}
}
