/* Local lifecycle scheduler. No bridge or network. Marks only actual execution; bounded waits. */
function scheduleWebShelfScript(win,doc,key,phase,allowed,ready,invoke){
 'use strict';
 if(!win||!doc||typeof key!=='string'||win.top!==win)return;
 let state=win[key];
 if(state&& (state.started||state.pending))return;
 state={started:false,pending:true};win[key]=state;
 let attempts=0,stopped=false,timer=null;
 const stop=()=>{stopped=true;state.pending=false;if(timer!==null)clearTimeout(timer);};
 const valid=()=>!stopped&&win[key]===state&&allowed();
 const go=()=>{
  if(!valid()){stop();return;}
  if(phase!=='document-start'&&doc.readyState==='loading'||!ready()){
   if(++attempts>=100){stop();return;}timer=setTimeout(go,200);return;
  }
  const execute=()=>{if(!valid()){stop();return;}if(!ready()){if(++attempts>=100){stop();return;}timer=setTimeout(go,200);return;}state.started=true;state.pending=false;stopped=true;invoke();};
  if(phase==='document-idle')timer=setTimeout(execute,120);else execute();
 };
 if(win.addEventListener)win.addEventListener('pagehide',stop,{once:true});
 if(phase!=='document-start'&&doc.readyState==='loading'&&doc.addEventListener)doc.addEventListener('DOMContentLoaded',()=>{if(!valid())return;if(timer!==null)clearTimeout(timer);go();},{once:true});
 go();
}
function webShelfScriptAllowed(win,doc,origin,patterns,excludes,privateShop){
 if(win.top!==win||win.location.origin!==origin)return false;
 const loc=win.location,href=String(loc.href||'');
 if(/^(auth|login|account|accounts|id|passport|sso)\./i.test(loc.hostname||'')||/(login|log-in|signin|sign-in|oauth|authorize|authorization|password|otp|authenticate|passport|sso|\/auth)/i.test(href))return false;
 if(privateShop&&/\/(?:my|account|profile|lk|orders?|pickups?|returns?|club|loyalty)(?:\/|$)/i.test(loc.pathname||''))return false;
 if(/\/(?:checkout|payment|pay-card|password|captcha|credential|cart)(?:\/|$)/i.test(loc.pathname||''))return false;
 if((loc.hostname||'')==='m.vk.com'&&/^\/(?:im|mail|messages|chat)(?:\/|$)/i.test(loc.pathname||''))return false;
 const sensitive='input[type=password],input[type=tel],input[autocomplete=one-time-code],input[autocomplete=current-password],input[autocomplete=new-password],input[autocomplete=username]';
 try{for(const e of doc.querySelectorAll(sensitive)){if(typeof e.getClientRects!=='function')return false;if(!e.getClientRects().length)continue;const r=e.getBoundingClientRect();if(r.width<2||r.height<2)continue;if(win.getComputedStyle){const s=win.getComputedStyle(e);if(s.display==='none'||s.visibility==='hidden'||s.opacity==='0')continue;}return false;}}catch(_){return false;}
 const test=p=>{let i=0,parts=p.split('*');for(let n=0;n<parts.length;n++){let x=href.indexOf(parts[n],i);if(x<0||(n===0&&x!==0)||(n===parts.length-1&&!href.endsWith(parts[n])))return false;i=x+parts[n].length;}return true;};
 return patterns.some(test)&&!excludes.some(test);
}
