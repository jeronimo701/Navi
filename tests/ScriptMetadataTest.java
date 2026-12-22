package ru.jeronimo701.webshelf;
public class ScriptMetadataTest{
 static int n=0;static void c(boolean b){if(!b)throw new AssertionError("case "+n);n++;}
 static Policies.ScriptMeta m(String meta){return new Policies.ScriptMeta("// ==UserScript==\n// @name Test\n"+meta+"\n// ==/UserScript==\n");}
 public static void main(String[] args){String site="https://example.com/";Policies.ScriptMeta a=m("// @include https://example.com/products/*\n// @exclude https://example.com/products/private/*\n// @noframes\n// @grant GM_info\n// @version 2.3\n// @namespace example");
 c(a.error.isEmpty());c(a.noframes);c(a.version.equals("2.3"));c(a.namespace.equals("example"));c(a.grants.contains("info"));c(!a.privileged());c(a.matches(site+"products/1",site));c(!a.matches(site+"products/private/1",site));c(!a.matches(site+"other",site));c(!a.matches("https://evil.com/products/1",site));c(a.siteAllowed(site));
 for(String x:new String[]{"// @include *://example.com/*","// @include https://*.example.com/*","// @include /https:.*/","// @include https://example.com:8443/*","// @include https://a@example.com/*","// @include http://example.com/*","// @match https://example.com/*\n// @sandbox DOM","// @match https://example.com/*\n// @sandbox","// @match https://example.com/*\n// @require https://example.com/x.js","// @match https://example.com/*\n// @resource logo https://example.com/x.png"})c(!m(x).error.isEmpty());
 c(m("// @match https://example.com/*\n// @grant none\n// @noframes").noframes);c(m("// @match https://example.com/*\n// @grant GM.info\n// @run-at document-start").error.isEmpty());
 System.out.println("PASS "+n+" script metadata scope checks");
 }
}
