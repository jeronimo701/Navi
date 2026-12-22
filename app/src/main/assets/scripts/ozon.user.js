// ==UserScript==
// @name Ozon: полное название
// @match https://www.ozon.ru/*
// @run-at document-idle
// @grant none
// ==/UserScript==
(()=>{const h=document.querySelector('h1');if(!h)return;h.style.setProperty('white-space','normal','important');h.style.setProperty('overflow','visible','important');h.style.setProperty('-webkit-line-clamp','unset','important');})();
