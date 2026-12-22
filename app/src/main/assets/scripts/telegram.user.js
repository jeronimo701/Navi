// ==UserScript==
// @name Telegram Web K: компактная боковая панель
// @namespace https://jeronimo701.github.io/webshelf/
// @version 1.0.0
// @description Локальное переключение размера панели, без чтения сообщений или передачи данных.
// @match https://web.telegram.org/k/*
// @run-at document-idle
// @grant none
// ==/UserScript==
(()=>{if(document.querySelector('input[type=password],input[type=tel],input[autocomplete=one-time-code],#auth-pages,.auth-pages'))return;const side=document.querySelector('#column-left'), chat=document.querySelector('#column-center');if(!side||!chat||document.getElementById('ws-telegram-side-toggle'))return;const b=document.createElement('button');b.id='ws-telegram-side-toggle';b.type='button';b.textContent='☰';b.title='Переключить боковую панель';b.setAttribute('aria-label',b.title);b.style.cssText='position:fixed;bottom:16px;left:8px;z-index:10000;border:0;border-radius:12px;padding:10px 13px;background:#6453a0;color:white;opacity:.8';let collapsed=false;const old=side.style.display;b.onclick=()=>{collapsed=!collapsed;side.style.display=collapsed?'none':old;b.setAttribute('aria-expanded',String(!collapsed));};document.body.appendChild(b)})();
