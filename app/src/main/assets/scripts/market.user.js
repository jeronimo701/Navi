// ==UserScript==
// @name Яндекс Маркет: читаемые названия
// @match https://market.yandex.ru/*
// @run-at document-idle
// @grant none
// ==/UserScript==
(()=>{const s=document.createElement('style');s.textContent='[data-auto="snippet-title"],h1{white-space:normal!important;-webkit-line-clamp:unset!important;overflow:visible!important;text-overflow:unset!important}';document.head.appendChild(s);})();
