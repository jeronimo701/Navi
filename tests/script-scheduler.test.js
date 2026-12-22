const fs=require('fs'),vm=require('vm'),assert=require('assert'),crypto=require('crypto');let n=0;
function ck(v,msg){assert(v,msg);n++}
const src=fs.readFileSync('app/src/main/assets/script-scheduler.js','utf8');
function fixture({phase='document-idle',loading=true,pos=false,sensitive=false,privateShop=false}={}){
 let count=0,seq=0,list=false,toolbar=false,hidden=false,fields=sensitive?[{getClientRects:()=>[1],getBoundingClientRect:()=>({width:20,height:20})}]:[],tasks=new Map(),events={},devents={};
 const win={location:{origin:'https://fs.poscenter.org',hostname:'fs.poscenter.org',href:'https://fs.poscenter.org/',pathname:'/'},getComputedStyle:()=>({display:hidden?'none':'block',opacity:1,visibility:'visible'}),addEventListener:(k,fn)=>events[k]=fn};win.top=win;
 const doc={readyState:loading?'loading':'complete',querySelectorAll:()=>fields,getElementById:x=>x==='list'&&list?{}:null,querySelector:x=>x==='.toolbar'&&toolbar?{}:null,addEventListener:(k,fn)=>devents[k]=fn};
 const ctx=vm.createContext({setTimeout:(fn,delay)=>{tasks.set(++seq,{fn,delay});return seq;},clearTimeout:id=>tasks.delete(id)});vm.runInContext(src,ctx);
 const allow=()=>ctx.webShelfScriptAllowed(win,doc,'https://fs.poscenter.org',['https://fs.poscenter.org/*'],['https://fs.poscenter.org/private/*'],privateShop);
 const run=()=>ctx.scheduleWebShelfScript(win,doc,'script',phase,allow,pos?()=>!!doc.getElementById('list')&&!!doc.querySelector('.toolbar'):()=>true,()=>count++);
 return {run,tick(){let a=tasks.entries().next().value;if(a){tasks.delete(a[0]);a[1].fn();}},tasks,doc,win,events,devents,get count(){return count},set list(v){list=v},set toolbar(v){toolbar=v},set hidden(v){hidden=v},set fields(v){fields=v},allow};
}
let start=fixture({phase:'document-start'});start.run();ck(start.count===1,'start immediately');start.run();ck(start.count===1,'start once');
let end=fixture({phase:'document-end'});end.run();end.run();ck(end.count===0&&end.tasks.size===1,'end waits once');end.doc.readyState='interactive';end.devents.DOMContentLoaded();ck(end.count===1&&end.tasks.size===0,'end at ready event');end.run();ck(end.count===1,'end duplicate ignored');
let idle=fixture({loading:false});idle.run();ck(idle.count===0,'idle deferred');idle.tick();ck(idle.count===1,'idle started');
let pos=fixture({loading:false,pos:true});pos.run();pos.tick();pos.list=true;pos.tick();ck(pos.count===0,'wait toolbar');pos.toolbar=true;pos.tick();ck(pos.count===0,'idle deferred after both');pos.toolbar=false;pos.tick();ck(pos.count===0,'DOM re-render before execution');pos.toolbar=true;pos.tick();pos.tick();ck(pos.count===1,'late POScenter both nodes');pos.win.location.href+=' #folder';pos.run();ck(pos.count===1,'hash never reruns');
let expired=fixture({loading:false,pos:true});expired.run();for(let i=0;i<110;i++)expired.tick();ck(expired.count===0&&expired.tasks.size===0,'bounded missing DOM');
let gone=fixture({loading:false,pos:true});gone.run();gone.events.pagehide();gone.list=true;gone.toolbar=true;gone.tick();ck(gone.count===0,'pagehide cancels');
let auth=fixture({loading:false,sensitive:true});auth.run();ck(auth.count===0&&auth.tasks.size===0,'visible auth denied');auth.hidden=true;auth.run();auth.tick();ck(auth.count===1,'hidden input not false block');
let mutate=fixture({loading:false});mutate.run();mutate.fields=[{getClientRects:()=>[1],getBoundingClientRect:()=>({width:2,height:20})}];mutate.tick();ck(mutate.count===0,'late visible auth denied');
let route=fixture({loading:false,privateShop:true});route.run();route.win.location.pathname='/my/orders';route.win.location.href='https://fs.poscenter.org/my/orders';route.tick();ck(route.count===0,'private path before execution denied');
let frame=fixture({loading:false});frame.win.top={};frame.run();ck(frame.count===0&&frame.tasks.size===0,'subframes never');
let excluded=fixture({loading:false});excluded.win.location.href='https://fs.poscenter.org/private/a';excluded.run();ck(excluded.tasks.size===0,'exclude glob');
let foreign=fixture({loading:false});foreign.win.location.origin='https://evil.com';foreign.run();ck(foreign.tasks.size===0,'origin mismatch');
ck(!fs.existsSync('app/src/main/assets/scripts/poscenter.user.js'),'external POScenter script not redistributed');
const host=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/MainActivity.java','utf8');for(const x of ['document.getElementById(\'list\')&&!!document.querySelector(\'.toolbar\')','WebViewCompat.addDocumentStartJavaScript(web,guarded','if(!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT))w.evaluateJavascript','Object.freeze({script:Object.freeze(s)','if(!allowed())return;const {','WebViewCompat.INJECTION_EVENT_DOCUMENT_END','codeHash(code)'])ck(host.includes(x),x);
console.log('PASS '+n+' lifecycle, POScenter late DOM, protection and metadata integration checks');
