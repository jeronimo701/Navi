// Domain-specific simple cosmetic selectors. Never executes selector text as code.
function applyBraveCosmetic(selectors,origin,url){
 'use strict';
 const key=Symbol.for('navi.brave.cosmetic.v2');
 if(top!==self||location.origin!==origin||location.href!==url)return;
 const guard='input[type=password],input[autocomplete=one-time-code],input[autocomplete=username],input[type=tel]';
 const bad=/(login|auth|password|otp|payment|checkout|card-number|bank|qr[-_ ]?code|qrcode|barcode|pickup|token|credential|смс|парол|оплат|банк)/i;
 const forbidden='html,body,form,input,textarea,select,iframe,canvas,svg,img,button,a,[role=button],[contenteditable=true]';
 const rules=selectors.slice(0,200).filter(rule=>typeof rule==='string'&&rule.length>=2&&rule.length<=200&&!rule.includes(':has(')&&!rule.includes('::')&&!/[{};\\\\]/.test(rule)&&! /^(\*|html|body)$/i.test(rule.trim()));
 const signature=JSON.stringify([origin,url,rules]);
 const old=window[key];
 if(old&&old.signature===signature){old.check();return;}
 if(old)old.stop();
 if(document.querySelector(guard)||!rules.length)return;
 const saved=new Map();let observer=null,timer=null,expiry=null,passes=0,stopped=false,observing=true;
 const start=Date.now(),MAX_AGE=120000,MAX_PASSES=80;
 function restore(el,previous){
  if(el.style.getPropertyValue('display')==='none'&&el.style.getPropertyPriority('display')==='important'){
   if(previous[0])el.style.setProperty('display',previous[0],previous[1]);else el.style.removeProperty('display');
  }
  saved.delete(el);
 }
 function disconnect(){observing=false;if(observer)observer.disconnect();observer=null;if(timer!==null)clearTimeout(timer);timer=null;if(expiry!==null)clearTimeout(expiry);expiry=null;}
 function stop(){if(stopped)return;stopped=true;disconnect();for(const [el,previous] of saved)restore(el,previous);window.removeEventListener('pagehide',stop);window.removeEventListener('popstate',check);window.removeEventListener('hashchange',check);if(window[key]===state)delete window[key];}
 function valid(){return top===self&&location.origin===origin&&location.href===url&&!document.querySelector(guard);}
 function safe(el,alreadyHidden){
  if(!el.isConnected||el.matches(forbidden)||el.closest('form,[contenteditable=true]')||el.querySelector(forbidden))return false;
  let a=el;for(let i=0;a&&a!==document.body&&i<12;i++,a=a.parentElement){for(const k of ['id','class','name','aria-label','role','type','data-testid'])if(bad.test(a.getAttribute(k)||''))return false;}
  if(!alreadyHidden){const r=el.getBoundingClientRect();if(r.width*r.height>innerWidth*innerHeight*.65)return false;}
  return true;
 }
 function check(){if(stopped)return;if(!valid()){stop();return;}for(const [el,previous] of saved)if(!safe(el,true))restore(el,previous);}
 function scan(){
  timer=null;check();if(stopped||!observing)return;
  if(Date.now()-start>=MAX_AGE||passes++>=MAX_PASSES){disconnect();return;}
  for(const rule of rules){
   let matches;try{matches=document.querySelectorAll(rule);}catch(_){continue;}if(matches.length>40)continue;
   for(const el of matches){if(saved.size>=200)return;if(saved.has(el)||!safe(el,false))continue;
    saved.set(el,[el.style.getPropertyValue('display'),el.style.getPropertyPriority('display')]);el.style.setProperty('display','none','important');
   }
  }
 }
 function schedule(){if(stopped||!observing)return;if(timer===null)timer=setTimeout(scan,150);}
 const state={signature,stop,check};window[key]=state;
 window.addEventListener('pagehide',stop);window.addEventListener('popstate',check);window.addEventListener('hashchange',check);
 // Ignore our own style writes: only DOM insertion and structural/semantic attributes.
 if(typeof MutationObserver==='function'){observer=new MutationObserver(schedule);observer.observe(document.documentElement,{childList:true,subtree:true,attributes:true,attributeFilter:['id','class','name','aria-label','role','type','autocomplete','data-testid','contenteditable']});expiry=setTimeout(()=>{check();disconnect();},MAX_AGE);}
 scan();
}
