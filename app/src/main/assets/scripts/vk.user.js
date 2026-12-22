// ==UserScript==
// @name VK: компактная лента
// @namespace https://jeronimo701.github.io/webshelf/
// @version 1.0.0
// @description Скрывает помеченные рекламные блоки в ленте, без чтения сообщений и содержания постов.
// @match https://m.vk.com/feed*
// @run-at document-idle
// @grant none
// ==/UserScript==
(()=>{if(location.pathname!='/feed'||document.querySelector('input[type=password],input[autocomplete=one-time-code],input[type=tel]'))return;const id='ws-vk-feed-css';if(document.getElementById(id))return;const s=document.createElement('style');s.id=id;s.textContent='.ads_ad_box,.feed_row_ad,[data-testid="ad-card"]{display:none!important}';document.head.appendChild(s)})();
