// ==UserScript==
// @name Ozon: закрыть предложение приложения
// @namespace https://jeronimo701.github.io/webshelf/
// @version 1.0.1
// @description Закрывает только точное предложение Ozon «В приложении удобнее» с проверенными двумя кнопками приложения и RuStore и явной кнопкой закрытия.
// @match https://www.ozon.ru/*
// @run-at document-idle
// @grant none
// ==/UserScript==
(()=>{
 'use strict';
 const norm=t=>(t||'').replace(/\s+/g,' ').trim().toLowerCase();
 const header='в приложении удобнее', app='открыть в приложении', store='открыть в rustore';
 const isClose=x=>['закрыть','закрыть окно','close','close dialog','закрыть предложение'].includes(norm(x.getAttribute('aria-label')))||['закрыть','close'].includes(norm(x.getAttribute('title')))||['×','✕','✖','x','х'].includes(norm(x.textContent));
 let timer=0,scans=0,windowStart=Date.now(),observer=null;const handled=new WeakMap();
 const visible=e=>{if(e.disabled||e.getAttribute&&e.getAttribute('aria-hidden')==='true')return false;if(e.getBoundingClientRect){const r=e.getBoundingClientRect();if(r.width<2||r.height<2)return false;}if(typeof getComputedStyle==='function'){const s=getComputedStyle(e);if(s.display==='none'||s.visibility==='hidden'||s.opacity==='0')return false;}return true;};
 function safePage(){return !document.hidden&&!(typeof location!=='undefined'&&/(login|signin|sign-in|oauth|auth|payment|checkout|password|otp|captcha)/i.test(location.href))&&!document.querySelector('input[type=password],input[autocomplete=one-time-code],input[autocomplete=current-password],input[autocomplete=username]');}
 function scan(){const now=Date.now();if(now-windowStart>=60000){windowStart=now;scans=0;}if(!safePage()||++scans>30)return;const roots=document.querySelectorAll('h1,h2,h3,h4,[role=heading],span,p,div');let examined=0;for(const h of roots){if(++examined>5000)break;if(h.childElementCount>1||!visible(h)||norm(h.textContent)!==header)continue;let container=h.parentElement;for(let depth=0;container&&depth<6&&container!==document.body;depth++,container=container.parentElement){if(!visible(container))continue;const actions=[...container.querySelectorAll('button,a,[role=button]')];if(actions.length>18)break;if(!actions.some(x=>norm(x.textContent)===app)||!actions.some(x=>norm(x.textContent)===store))continue;const close=actions.filter(x=>x.tagName==='BUTTON'||x.getAttribute('role')==='button').filter(isClose);if(close.length!==1||!visible(close[0]))break;const last=handled.get(close[0]);if(last!==undefined&&now-last<2500)return;handled.set(close[0],now);close[0].click();return;}}}
 function enqueue(){if(!timer&&safePage()){const wait=scans>=30?Math.max(800,60000-(Date.now()-windowStart)):800;timer=setTimeout(()=>{timer=0;scan();},wait);}}
 function stop(){if(observer)observer.disconnect();if(timer)clearTimeout(timer);timer=0;}
 scan();if(typeof MutationObserver!=='undefined'&&document.body){observer=new MutationObserver(enqueue);observer.observe(document.body,{childList:true,subtree:true,characterData:true,attributes:true,attributeFilter:['class','style','hidden','aria-hidden','aria-label','title','role','disabled']});if(typeof window!=='undefined'){window.addEventListener('pageshow',enqueue);window.addEventListener('popstate',enqueue);window.addEventListener('hashchange',enqueue);window.addEventListener('pagehide',e=>{if(!e.persisted)stop();});}if(document.addEventListener)document.addEventListener('visibilitychange',enqueue);}
})();
