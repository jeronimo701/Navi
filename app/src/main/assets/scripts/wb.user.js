// ==UserScript==
// @name Wildberries: читаемые названия карточек
// @match https://www.wildberries.ru/*
// @run-at document-idle
// @grant none
// ==/UserScript==
(()=>{const s=document.createElement('style');s.textContent='.product-card__name,.product-card__brand,.product-page__title{white-space:normal!important;-webkit-line-clamp:unset!important;overflow:visible!important;text-overflow:unset!important}';document.head.appendChild(s);})();
