const assert=require('assert'),vm=require('vm'),fs=require('fs');
let n=0;function check(v){assert(v);n++;}
let now=0,timers=new Map(),seq=0,instances=[],events=new Map(),items=[],protectedForm=false;
const origin='https://example.test',url=origin+'/';
const ctx={Symbol,JSON,Map,Date:{now:()=>now},top:{},location:{origin,href:url}, innerWidth:1000,innerHeight:1000,
  setTimeout:(f,ms)=>{timers.set(++seq,{f,at:now+ms});return seq;},clearTimeout:id=>timers.delete(id),
  MutationObserver:class {constructor(fn){this.fn=fn;this.active=true;instances.push(this);}observe(root,opts){this.opts=opts;}disconnect(){this.active=false;}},
  document:{querySelector:()=>protectedForm?{}:null,querySelectorAll:s=>items,documentElement:{},body:{}}};
ctx.self=ctx.top;ctx.window=ctx;ctx.addEventListener=(e,f)=>events.set(e,f);ctx.removeEventListener=(e,f)=>{if(events.get(e)===f)events.delete(e);};
function tick(ms){let end=now+ms;while(true){let due=[...timers].filter(([,t])=>t.at<=end).sort((a,b)=>a[1].at-b[1].at)[0];if(!due)break;now=due[1].at;timers.delete(due[0]);due[1].f();}now=end;}
function mutate(){for(const i of instances)if(i.active)i.fn([]);}
function element(display='',interactive=false){let v=display,p='';return {isConnected:true,interactive,attributes:{},matches:()=>false,closest:()=>null,querySelector(){return this.interactive?{}:null;},getAttribute(k){return this.attributes[k]||'';},parentElement:null,getBoundingClientRect:()=>({width:100,height:100}),style:{getPropertyValue:()=>v,getPropertyPriority:()=>p,setProperty:(k,x,y)=>{v=x;p=y;},removeProperty:()=>{v='';p='';}}};}
vm.createContext(ctx);vm.runInContext(fs.readFileSync('app/src/main/assets/brave-cosmetic.js','utf8'),ctx);
const apply=(rules=['.ad'])=>ctx.applyBraveCosmetic(rules,origin,ctx.location.href);
let a=element('block'),b=element(),c=element('',true);items=[a,c];apply();check(a.style.getPropertyValue('display')==='none');check(c.style.getPropertyValue('display')==='');check(instances.length===1);check(!instances[0].opts.attributeFilter.includes('style'));
items.push(b);mutate();mutate();check(timers.size===2);tick(149);check(b.style.getPropertyValue('display')==='');tick(1);check(b.style.getPropertyValue('display')==='none');
apply();check(instances.length===1);check(timers.size===1);
a.interactive=true;mutate();tick(150);check(a.style.getPropertyValue('display')==='block');
protectedForm=true;mutate();tick(150);check(b.style.getPropertyValue('display')==='');check(!instances[0].active);check(timers.size===0);check(events.size===0);apply();check(instances.length===1);
protectedForm=false;a.interactive=false;apply();check(instances.length===2);apply([]);check(!instances[1].active);check(timers.size===0);check(a.style.getPropertyValue('display')==='block');
apply();ctx.location.href=origin+'/account';events.get('popstate')();check(instances.every(i=>!i.active));check(timers.size===0);check(b.style.getPropertyValue('display')==='');
ctx.location.href=url;apply();tick(120000);check(instances.every(i=>!i.active));check(timers.size===0);events.get('pagehide')();check(a.style.getPropertyValue('display')==='block');check(events.size===0);
apply();for(let i=0;i<100;i++){mutate();tick(150);}check(instances.every(i=>!i.active));check(timers.size===0);events.get('pagehide')();
console.log('PASS '+n+' initial/delayed, debounce, guard, cleanup, reinjection and bounds checks');
