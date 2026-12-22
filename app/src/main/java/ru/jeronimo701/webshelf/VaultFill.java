package ru.jeronimo701.webshelf;
import org.json.JSONObject;
import android.webkit.WebView;
final class VaultFill {
 // This has no DOM reader, bridge, network request, or submit. Only call in fresh script-free login WebView.
 static void fill(WebView web,String site,String loginUrl,String expectedPage,boolean external,boolean clean,boolean committed,VaultCrypto.Credential secret,android.webkit.ValueCallback<String> done){
  if(web==null||!expectedPage.equals(web.getUrl())||!VaultPolicy.canFill(site,loginUrl,expectedPage,external,clean,committed)){done.onReceiveValue("\"unavailable\"");return;}
  String origin=JSONObject.quote(VaultPolicy.origin(site)),url=JSONObject.quote(expectedPage),user=JSONObject.quote(secret.login),password=JSONObject.quote(secret.password);
  String js="(()=>{if(top!==self||location.origin!=="+origin+"||location.href!=="+url+"||document.readyState==='loading')return 'unavailable';"+
  "const visible=e=>e instanceof HTMLInputElement&&!e.disabled&&!e.readOnly&&!e.hidden&&e.getClientRects().length>0&&getComputedStyle(e).visibility==='visible'&&getComputedStyle(e).display!=='none';"+
  "const same=e=>{try{return e.form&&new URL(e.form.action,location.href).origin===location.origin&&!e.form.querySelector('button[formaction],input[formaction]');}catch(_){return false;}};"+
  "const one=s=>{let a=[...document.querySelectorAll(s)].filter(e=>visible(e)&&same(e));return a.length===1?a[0]:null;};"+
  "const u=one("+JSONObject.quote(secret.sms?"input[type=tel][autocomplete=tel],input[type=tel][autocomplete=username]":"input[autocomplete=username]:not([type=password]):not([type=hidden])")+
  "),p="+(secret.sms?"null":"one('input[type=password][autocomplete=current-password]')")+";"+
  "if(!u||u.value||"+(!secret.sms?"!p||p.value||p.form!==u.form":"false")+")return 'unavailable';"+
  "const set=(e,v)=>{Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(e,v);};set(u,"+user+");"+
  (!secret.sms?"set(p,"+password+");":"")+"return 'filled';})()";
  // Deliberately no change/input events; website scripts can auto-submit on input. Sites requiring events use manual keyboard/autofill.
  web.evaluateJavascript(js,done);
 }
}
