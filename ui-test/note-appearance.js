(function(){
'use strict';
if(document.getElementById('note-theme-main'))return;
var ns='http://www.w3.org/2000/svg';
var glyphs={
 moon:'M20.9 13.35A9 9 0 0 1 10.65 3.1 9 9 0 1 0 20.9 13.35Z',
 sun:'M12 2v2m0 16v2M2 12h2m16 0h2M4.9 4.9l1.4 1.4m11.4 11.4 1.4 1.4M19.1 4.9l-1.4 1.4M6.3 17.7l-1.4 1.4M16 12a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z',
 lock:'M5 11h14v10H5zM8 11V7a4 4 0 1 1 8 0v4m-4 4v2',
 qr:'M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h3v3h-3zm7 0v7h-4m-3 0h1',
 download:'M12 3v12m-5-5 5 5 5-5M4 17v4h16v-4',
 upload:'M12 16V4m-5 5 5-5 5 5M4 17v4h16v-4',
 pen:'M12 20h9M4 15l11-11 4 4L8 19l-5 1 1-5zM13 6l4 4',
 code:'m8 6-6 6 6 6m8-12 6 6-6 6m-3-15-2 18',
 draw:'M3 19c3-5 4-3 7-1s6-7 11-4M4 12l9-9 3 3-9 9-4 1z',
 search:'M10 3a7 7 0 1 0 0 14 7 7 0 0 0 0-14zm5 12 6 6',
 edit:'M4 15l11-11 4 4L8 19H4z',
 trash:'M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M10 10v7m4-7v7'
};
function icon(name){var s=document.createElementNS(ns,'svg');s.setAttribute('viewBox','0 0 24 24');s.setAttribute('class','note-ui-icon');s.setAttribute('aria-hidden','true');var p=document.createElementNS(ns,'path');p.setAttribute('d',glyphs[name]);s.appendChild(p);return s}
function decorate(id,name){var b=document.getElementById(id);if(!b||b.querySelector('.note-ui-icon'))return;var label=b.textContent.replace(/[🔒📝✎⌘▦↓↑]/gu,'').replace(/\uFE0F/g,'').trim();if(!label)return;b.replaceChildren(icon(name),document.createTextNode(label));}
[['showQR','qr'],['lockNow','lock'],['backup','download'],['restoreButton','upload'],['textMode','pen'],['codeMode','code'],['drawMode','draw']].forEach(function(a){decorate(a[0],a[1])});
var dark=false;try{dark=localStorage.getItem('bechir_note_visual_theme_v2')==='dark'}catch(e){}
var toggles=[];
function apply(){document.documentElement.classList.toggle('note-dark',dark);toggles.forEach(function(b){b.replaceChildren(icon(dark?'sun':'moon'));b.setAttribute('aria-label',dark?'الوضع النهاري':'الوضع الليلي');b.setAttribute('title',dark?'الوضع النهاري':'الوضع الليلي');b.setAttribute('aria-pressed',String(dark))})}
function make(id,parent){if(!parent)return;var b=document.createElement('button');b.id=id;b.type='button';b.className='note-theme-toggle';b.addEventListener('click',function(){dark=!dark;try{localStorage.setItem('bechir_note_visual_theme_v2',dark?'dark':'light')}catch(e){}apply()});parent.appendChild(b);toggles.push(b)}
make('note-theme-main',document.querySelector('.top>div:last-child'));make('note-theme-lock',document.querySelector('.lockbox'));apply();
})();