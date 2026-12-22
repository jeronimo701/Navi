const fs=require('node:fs');const vm=require('node:vm');const assert=require('node:assert/strict');let n=0;
function test(name,doc,check){const src=fs.readFileSync(`app/src/main/assets/scripts/${name}.user.js`,'utf8');vm.runInNewContext(src,{document:doc},{timeout:200});check();n++;}
let applied={};test('ozon',{querySelector:q=>({style:{setProperty:(k,v)=>applied[k]=v}})},()=>assert.equal(applied['white-space'],'normal'));
test('ozon',{querySelector:q=>null},()=>assert.ok(true));
for(const [name,needle] of [['wb','.product-card__name'],['market','snippet-title']]){let css='';test(name,{createElement:()=>({}),head:{appendChild:s=>css=s.textContent}},()=>assert.ok(css.includes(needle)));}
console.log(`PASS ${n} DOM-only fixture tests; no network or external code execution`);
let appended=0;let body={appendChild:b=>{appended++;assert.equal(b.id,'ws-telegram-side-toggle');assert.equal(b.type,'button')}};let side={style:{display:'block'}};
test('telegram',{querySelector:q=>q.startsWith('input')?null:q==='#column-left'?side:q==='#column-center'?{}:null,getElementById:()=>null,createElement:()=>({style:{},setAttribute:()=>{}}),body},()=>assert.equal(appended,1));
test('telegram',{querySelector:q=>({})},()=>assert.equal(appended,1));
let css='';vm.runInNewContext(fs.readFileSync('app/src/main/assets/scripts/vk.user.js','utf8'),{location:{pathname:'/feed'},document:{querySelector:()=>null,getElementById:()=>null,createElement:()=>({}),head:{appendChild:s=>css=s.textContent}}},{timeout:200});assert.ok(css.includes('ads_ad_box'));assert.ok(!css.includes('politic'));console.log('PASS 3 extra social fixture checks');
