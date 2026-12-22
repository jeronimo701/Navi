const fs=require('fs'),assert=require('assert');let n=0;
const a=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/MainActivity.java','utf8'),p=fs.readFileSync('app/src/main/java/ru/jeronimo701/webshelf/Policies.java','utf8'),j=fs.readFileSync('app/src/main/assets/cosmetic-picker.js','utf8');
function h(s,x){assert(s.includes(x),x);n++}
h(a,'sendOpeningCommand(object("op","quickChainStep"');h(a,'sendOpeningCommand(object("op",opener?"quickOpenThenShow"');
h(a,'if(type.equals("quickIconReview")){showIconPrompt(p);return;}');h(a,'cmd!=pendingIconCommand');h(a,'generation!=navGeneration');h(a,'put(cmd,"approved",true)');h(a,'reply.optBoolean("upper")?Gravity.TOP:Gravity.BOTTOM');h(a,'clearChainReplay(){clearIconPrompt()');h(a,'clearQuickDisplay(){clearIconPrompt()');h(p,'kind.matches("icon-[0-9a-f]{8}")');
h(j,'m.approved!==true');h(j,'quickOutline(e,false)');h(j,'openerKind(a[0],true)===m.kind');h(j,"e.getAttribute('form')");h(j,"href&&href!==m.next");
h(a,'neutralMenuSurface()');h(a,'neutralMenuText(list)');h(a,'bubbleMode?solidRounded(neutralMenuGroup(),16):rounded(TINT,16)');h(a,'16,neutralMenuInk()');
h(a,'void quickDetail(JSONObject site,JSONObject r,boolean live)');h(a,'quickListY=quickListScroll.getScrollY()');h(a,'quickList(quickListSite,quickListLive)');h(a,'card.addView(glyph,0');h(a,'quickDetailOpen=false;quickMode=false;');
for(const [fg,bg] of [[0x171717,0xe5e5e5],[0x171717,0xd7d7d7],[0xf5f5f5,0x303030],[0xf5f5f5,0x242424]]){
 const lum=c=>{let v=[16,8,0].map(k=>((c>>k)&255)/255).map(x=>x<=.04045?x/12.92:Math.pow((x+.055)/1.055,2.4));return .2126*v[0]+.7152*v[1]+.0722*v[2]};let r=(Math.max(lum(fg),lum(bg))+.05)/(Math.min(lum(fg),lum(bg))+.05);assert(r>4.5);n++;
}
console.log('PASS '+n+' icon action/menu/compact cards static and contrast checks');
