package ru.jeronimo701.webshelf;
import java.util.*;
public class SiteEditorDraftTest{
 static int n;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 public static void main(String[] args){List<Object> base=SiteEditorDraft.snapshot("site","https://example.org/","A",false,true,"adaptive");
 c(!SiteEditorDraft.dirty(base,SiteEditorDraft.snapshot("site","https://example.org/","A",false,true,"adaptive")));
 c(SiteEditorDraft.dirty(base,SiteEditorDraft.snapshot("site2","https://example.org/","A",false,true,"adaptive")));
 c(SiteEditorDraft.dirty(base,SiteEditorDraft.snapshot("site","https://example.org/","A",true,true,"adaptive")));
 c(!SiteEditorDraft.dirty(base,SiteEditorDraft.snapshot("site","https://example.org/","A",false,true,"adaptive")));
 Object[] raw={"a",true};List<Object> snap=SiteEditorDraft.snapshot(raw);raw[0]="b";c(snap.get(0).equals("a"));c(!SiteEditorDraft.dirty(null,snap));c(!SiteEditorDraft.dirty(snap,null));
 try{snap.set(0,"x");throw new AssertionError();}catch(UnsupportedOperationException good){n++;}
 System.out.println("PASS "+n+" dirty-state equality, change/revert, immutable draft snapshot and null checks");}
}
