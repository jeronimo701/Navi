package ru.jeronimo701.webshelf;
import java.util.*;
/** UI values only; immediate-persist controls are not part of a discardable draft. */
final class SiteEditorDraft{
 static List<Object> snapshot(Object... values){return Collections.unmodifiableList(Arrays.asList(values.clone()));}
 static boolean dirty(List<Object> baseline,List<Object> current){return baseline!=null&&current!=null&&!baseline.equals(current);}
}
