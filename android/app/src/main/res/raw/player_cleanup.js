(function () {
  'use strict';
  if (window.__ptpAndroidInstalled) { return; }
  window.__ptpAndroidInstalled = true;

  var STYLE_ID = 'ptp-android-style';
  var ptpAccentColor = '#9147FF';
  try {
    if (document.documentElement) { document.documentElement.classList.add('ptp-pane-hidden'); }
  } catch (err) { }
  function parsePtpHexColor(value) {
    var raw = String(value || '').replace(/^\s+|\s+$/g, '');
    var m = /^#?([0-9a-f]{6})$/i.exec(raw);
    if (m) {
      var n = parseInt(m[1], 16);
      return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
    }
    m = /^#?([0-9a-f]{3})$/i.exec(raw);
    if (m) {
      var s = m[1];
      return [parseInt(s.charAt(0) + s.charAt(0), 16),
        parseInt(s.charAt(1) + s.charAt(1), 16),
        parseInt(s.charAt(2) + s.charAt(2), 16)];
    }
    return null;
  }
  function mixPtpChannel(a, b, amount) {
    return Math.round(a + (b - a) * amount);
  }
  function applyPtpAccentVars(color) {
    try {
      var root = document.documentElement;
      if (!root) { return; }
      var rgb = parsePtpHexColor(color) || [145, 71, 255];
      var r = rgb[0], g = rgb[1], b = rgb[2];
      var light = [mixPtpChannel(r, 255, 0.62),
        mixPtpChannel(g, 255, 0.62), mixPtpChannel(b, 255, 0.62)];
      var mid = [mixPtpChannel(r, 255, 0.30),
        mixPtpChannel(g, 255, 0.30), mixPtpChannel(b, 255, 0.30)];
      var dark = [mixPtpChannel(r, 0, 0.18),
        mixPtpChannel(g, 0, 0.18), mixPtpChannel(b, 0, 0.18)];
      var darker = [mixPtpChannel(r, 0, 0.28),
        mixPtpChannel(g, 0, 0.28), mixPtpChannel(b, 0, 0.28)];
      var css = function (c) { return 'rgb(' + c[0] + ',' + c[1] + ',' + c[2] + ')'; };
      root.style.setProperty('--ptp-accent', css(rgb));
      root.style.setProperty('--ptp-accent-light', css(light));
      root.style.setProperty('--ptp-accent-mid', css(mid));
      root.style.setProperty('--ptp-accent-dark', css(dark));
      root.style.setProperty('--ptp-accent-darker', css(darker));
      root.style.setProperty('--ptp-accent-glow', 'rgba(' + r + ',' + g + ',' + b + ',0.85)');
      root.style.setProperty('--ptp-accent-glow-soft', 'rgba(' + r + ',' + g + ',' + b + ',0.35)');
    } catch (err) { }
  }
  window.__ptpSetSwipeActive = function (enabled) {
    try {
      var root = document.documentElement;
      if (root) {
        root.classList.toggle('ptp-swipe-active', !!enabled);
        if (enabled) {
          userTapRevealedControls = false;
          root.classList.add('ptp-pane-hidden');
        }
      }
    } catch (err) { }
  };

  window.__ptpSetAccentColor = function (color) {
    if (color) {
      ptpAccentColor = String(color);
      applyPtpAccentVars(ptpAccentColor);
    }
  };

  function setImportant(el, name, value) {
    try { el.style.setProperty(name, value, 'important'); } catch (err) { }
  }

  function hideAll(selector) {
    try {
      var els = document.querySelectorAll(selector);
      for (var i = 0; i < els.length; i++) {
        setImportant(els[i], 'display', 'none');
        setImportant(els[i], 'pointer-events', 'none');
      }
    } catch (err) { }
  }

  function installStyle() {
    if (document.getElementById(STYLE_ID)) { return; }
    try {
      var vp = document.querySelector('meta[name="viewport"]');
      if (!vp) {
        vp = document.createElement('meta');
        vp.setAttribute('name', 'viewport');
        (document.head || document.documentElement).appendChild(vp);
      }
      vp.setAttribute('content', 'width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no');
    } catch (err) { }
    var style = document.createElement('style');
    style.id = STYLE_ID;
    style.textContent =
      'html,body{margin:0!important;padding:0!important;width:100%!important;height:100%!important;overflow:hidden!important;background:#000!important;}' +
      '*{-webkit-user-select:none!important;user-select:none!important;-webkit-touch-callout:none!important;}' +
      '::-webkit-scrollbar{width:0!important;height:0!important;display:none!important;}' +
      'video{background:#000!important;object-fit:contain!important;object-position:center center!important;}' +
      '@media (orientation: landscape){video{object-position:left center!important;}}' +
      'html.ptp-maximized video{width:100%!important;height:100%!important;min-width:100%!important;min-height:100%!important;object-fit:cover!important;object-position:center center!important;position:relative!important;z-index:2!important;background:transparent!important;}' +
      'html.ptp-maximized .video-player,html.ptp-maximized .video-player__container,html.ptp-maximized .video-player__video-container,html.ptp-maximized [data-a-target="video-player"]{width:100%!important;height:100%!important;max-width:none!important;max-height:none!important;position:relative!important;z-index:2!important;background:transparent!important;}' +
      'html.ptp-fit video{width:100%!important;height:100%!important;min-width:100%!important;min-height:100%!important;object-fit:contain!important;object-position:center center!important;position:relative!important;z-index:2!important;background:transparent!important;}' +
      'html.ptp-fit .video-player,html.ptp-fit .video-player__container,html.ptp-fit .video-player__video-container,html.ptp-fit [data-a-target="video-player"]{width:100%!important;height:100%!important;max-width:none!important;max-height:none!important;position:relative!important;z-index:2!important;background:transparent!important;}' +
      'html.ptp-fit .video-player__overlay,html.ptp-fit [class*="video-player__overlay"]{position:fixed!important;left:var(--ptp-fit-left,0px)!important;top:var(--ptp-fit-top,0px)!important;width:var(--ptp-fit-width,100vw)!important;height:var(--ptp-fit-height,100vh)!important;max-width:none!important;max-height:none!important;right:auto!important;bottom:auto!important;z-index:3!important;}' +
      'html.ptp-fit .player-controls,html.ptp-fit [data-a-target="player-controls"]{position:fixed!important;left:var(--ptp-fit-left,0px)!important;top:auto!important;right:auto!important;bottom:calc(100vh - var(--ptp-fit-top,0px) - var(--ptp-fit-height,100vh))!important;width:var(--ptp-fit-width,100vw)!important;max-width:none!important;padding-right:0!important;z-index:2147483000!important;}' +
      '#ptp-blur-bg{position:fixed!important;left:0!important;top:0!important;width:100vw!important;height:100vh!important;display:none!important;z-index:1!important;pointer-events:none!important;background:#000!important;}' +
      'html.ptp-blur-css #ptp-blur-bg{filter:blur(28px) saturate(1.6) brightness(0.55)!important;transform:scale(1.12)!important;transform-origin:center center!important;}' +
      'html.ptp-fit #ptp-blur-bg{display:block!important;}' +
      'html.ptp-video-blur-off #ptp-blur-bg{display:none!important;}' +
      'html.ptp-video-blur-off,html.ptp-video-blur-off body,html.ptp-video-blur-off .video-player,html.ptp-video-blur-off .video-player__container,html.ptp-video-blur-off .video-player__video-container,html.ptp-video-blur-off [data-a-target="video-player"],html.ptp-video-blur-off.ptp-fit video{background:#000!important;}' +
      '#ptp-loading-overlay{position:fixed!important;left:0!important;top:0!important;right:0!important;bottom:0!important;inset:0!important;background:#0E0E10!important;display:flex!important;align-items:center!important;justify-content:center!important;padding-right:var(--ptp-panel-width,0px)!important;box-sizing:border-box!important;z-index:2147483646!important;pointer-events:none!important;}' +
      '#ptp-loading-spinner{width:54px!important;height:54px!important;border-radius:50%!important;background:conic-gradient(from 0deg,var(--ptp-accent-light,#B026FF) 0deg,var(--ptp-accent-mid,#8A2BE2) 60deg,var(--ptp-accent,#9147FF) 130deg,var(--ptp-accent-dark,#6A1FC7) 215deg,var(--ptp-accent-mid,#8A2BE2) 300deg,var(--ptp-accent-light,#B026FF) 360deg)!important;-webkit-mask:radial-gradient(farthest-side,transparent calc(100% - 7px),#000 calc(100% - 6px))!important;mask:radial-gradient(farthest-side,transparent calc(100% - 7px),#000 calc(100% - 6px))!important;animation:ptp-loading-spin 1s linear infinite,ptp-loading-glow 1.7s ease-in-out infinite alternate!important;}' +
      '@keyframes ptp-loading-spin{from{transform:rotate(0deg);}to{transform:rotate(360deg);}}' +
      '@keyframes ptp-loading-glow{from{filter:drop-shadow(0 0 2px var(--ptp-accent-glow-soft,rgba(160,38,255,0.35))) brightness(0.95);}to{filter:drop-shadow(0 0 11px var(--ptp-accent-glow,rgba(160,38,255,0.85))) brightness(1.22);}}' +
      'html.ptp-loading [data-a-target="player-overlay-play-button"],html.ptp-loading button[data-a-target*="play" i]:not([data-a-target="player-play-pause-button"]){display:none!important;pointer-events:none!important;}' +
      '.video-player__overlay .top-bar{display:none!important;}' +
      '.video-player__overlay .stream-info-card{display:none!important;}' +
      '[data-a-target="player-info-title"],[data-a-target="player-info-game-name"],[data-a-target="player-stream-info-social-panel"],[data-a-target="follow-button"],[data-a-target="gift-button"],[data-a-target="subscribe-button"]{display:none!important;}' +
      '.extensions-video-overlay-size-container,.extension-view__iframe,iframe[src*="ext-twitch.tv"],.video-player__extensions,[class*="extension-view"],[class*="extensions-"]{display:none!important;visibility:hidden!important;pointer-events:none!important;}' +
      '.disclosure-tool,[data-a-target="paid-promotion"],.consent-banner,[data-a-target="consent-banner"]{display:none!important;}' +
      '[data-a-target*="prime" i],[data-a-target*="crown" i],[aria-label*="Prime Gaming" i],[role="tooltip"]{display:none!important;}' +
      '.player-controls,[data-a-target="player-controls"]{background:transparent!important;background-image:none!important;box-shadow:none!important;padding-right:var(--ptp-panel-width,0px)!important;box-sizing:border-box!important;transition-duration:70ms!important;}' +
      '[data-a-target="player-controls"] button,.player-controls button{background:rgba(0,0,0,0.55)!important;border-radius:8px!important;}' +
      'html.ptp-speech-active .player-controls,html.ptp-speech-active [data-a-target="player-controls"],html.ptp-speech-active [class*="player-controls"],html.ptp-speech-active .video-player__overlay,html.ptp-speech-active [class*="video-player__overlay"],html.ptp-speech-active [class*="player-overlay"],html.ptp-speech-active [data-a-target="player-overlay-play-button"]{display:none!important;visibility:hidden!important;opacity:0!important;pointer-events:none!important;}' +
      '[data-a-target*="quality-toast" i],[data-a-target*="quality-overlay" i],[data-a-target*="quality-indicator" i],[class*="quality-toast" i],[class*="quality-overlay" i],[class*="quality-indicator" i]{display:none!important;pointer-events:none!important;}' +
      '[role="menu"] hr,[role="menu"] [role="separator"],[role="menu"] [class*="divider" i],[role="menu"] [class*="separator" i],[data-a-target*="player-settings-menu"] hr,[data-a-target*="player-settings-menu"] [role="separator"],[data-a-target*="player-settings-menu"] [class*="divider" i],[data-a-target*="player-settings-menu"] [class*="separator" i]{display:none!important;pointer-events:none!important;}' +
      '[role="menu"] [role="switch"],[role="menu"] [role="checkbox"],[role="menu"] input[type="checkbox"],[role="menu"] [class*="toggle" i],[role="menu"] [class*="switch" i],[data-a-target*="player-settings-menu"] [role="switch"],[data-a-target*="player-settings-menu"] [role="checkbox"],[data-a-target*="player-settings-menu"] input[type="checkbox"],[data-a-target*="player-settings-menu"] [class*="toggle" i],[data-a-target*="player-settings-menu"] [class*="switch" i]{display:none!important;pointer-events:none!important;}' +
      '[data-a-target="ax-overlay"],.video-player__overlay > div:has([data-a-target="ax-overlay"]){display:none!important;pointer-events:none!important;}' +
      '[data-a-target="player-controls"] [data-a-target="player-fullscreen-button"],' +
      '[data-a-target="player-controls"] [data-a-target="player-clip-button"],' +
      '[data-a-target="player-controls"] [data-a-target="player-theatre-mode-button"],' +
      '[data-a-target="player-controls"] [data-a-target="player-mini-player-button"],' +
      '[data-a-target="player-controls"] button[aria-label="Watch on Twitch"],' +
      '[data-a-target="player-controls"] button[aria-label*="Clip" i],' +
      '[data-a-target="player-controls"] button[aria-label*="Fullscreen" i],' +
      '[data-a-target="player-controls"] button[aria-label*="Theatre" i],' +
      '[data-a-target="player-controls"] button[aria-label*="Theater" i],' +
      '[data-a-target="player-controls"] button[aria-label*="Picture-in-Picture" i],' +
      '[data-a-target="player-controls"] button[aria-label*="Mini Player" i]{display:none!important;pointer-events:none!important;}' +
      '#ptp-android-following-button,#ptp-android-chat-button,#ptp-android-fullscreen-button,#ptp-android-stretch-button,#ptp-android-rotate-button{position:fixed!important;left:-100px!important;top:-100px!important;width:44px!important;height:44px!important;padding:0!important;margin:0!important;border:0!important;border-radius:8px!important;background:rgba(0,0,0,0.55)!important;color:#ffffff!important;display:flex!important;align-items:center!important;justify-content:center!important;cursor:pointer!important;z-index:2147483647!important;opacity:0!important;pointer-events:none!important;transition:opacity 70ms ease,background-color 60ms ease!important;box-sizing:border-box!important;outline:none!important;box-shadow:none!important;}' +
      '#ptp-android-following-button.ptp-visible,#ptp-android-chat-button.ptp-visible,#ptp-android-fullscreen-button.ptp-visible,#ptp-android-stretch-button.ptp-visible,#ptp-android-rotate-button.ptp-visible{opacity:1!important;pointer-events:auto!important;}' +
      '#ptp-android-following-button:active,#ptp-android-chat-button:active,#ptp-android-fullscreen-button:active,#ptp-android-stretch-button:active,#ptp-android-rotate-button:active{background-color:rgba(255,255,255,0.20)!important;}' +
      'html.ptp-swipe-active .player-controls,html.ptp-swipe-active [data-a-target="player-controls"],html.ptp-swipe-active .video-player__overlay,html.ptp-swipe-active [class*="video-player__overlay"],html.ptp-swipe-active [class*="player-overlay"],html.ptp-swipe-active #ptp-android-following-button,html.ptp-swipe-active #ptp-android-chat-button,html.ptp-swipe-active #ptp-android-fullscreen-button,html.ptp-swipe-active #ptp-android-stretch-button,html.ptp-swipe-active #ptp-android-rotate-button{opacity:0!important;visibility:hidden!important;pointer-events:none!important;}' +
      'html.ptp-pane-hidden .player-controls,html.ptp-pane-hidden [data-a-target="player-controls"],html.ptp-pane-hidden [class*="player-controls"],html.ptp-pane-hidden [data-a-target="player-settings-button"],html.ptp-pane-hidden [data-a-target="player-play-pause-button"],html.ptp-pane-hidden [data-a-target="player-mute-unmute-button"],html.ptp-pane-hidden [data-a-target*="volume" i],html.ptp-pane-hidden button[aria-label*="Play" i],html.ptp-pane-hidden button[aria-label*="Pause" i],html.ptp-pane-hidden button[aria-label*="Mute" i],html.ptp-pane-hidden button[aria-label*="Unmute" i],html.ptp-pane-hidden button[aria-label*="Volume" i],html.ptp-pane-hidden #ptp-video-uptime,html.ptp-pane-hidden #ptp-video-title,html.ptp-pane-hidden #ptp-android-following-button,html.ptp-pane-hidden #ptp-android-chat-button,html.ptp-pane-hidden #ptp-android-fullscreen-button,html.ptp-pane-hidden #ptp-android-stretch-button,html.ptp-pane-hidden #ptp-android-rotate-button{opacity:0!important;visibility:hidden!important;pointer-events:none!important;}' +
      '#ptp-android-following-button svg,#ptp-android-chat-button svg,#ptp-android-fullscreen-button svg,#ptp-android-stretch-button svg,#ptp-android-rotate-button svg{width:28px!important;height:28px!important;display:block!important;pointer-events:none!important;}' +
      '#ptp-fps-counter{position:fixed!important;left:10px!important;top:10px!important;z-index:2147483645!important;display:none;align-items:center!important;justify-content:center!important;padding:3px 7px!important;border-radius:6px!important;background:rgba(0,0,0,0.6)!important;color:#fff!important;font:700 12px/1.2 monospace!important;letter-spacing:0.4px!important;pointer-events:none!important;user-select:none!important;text-shadow:0 1px 2px #000!important;}' +
      '[data-a-target="player-settings-button"],[data-a-target="player-controls"] [data-a-target="player-play-pause-button"],[data-a-target="player-controls"] [data-a-target="player-mute-unmute-button"],[data-a-target="player-controls"] button[aria-label*="Play" i],[data-a-target="player-controls"] button[aria-label*="Pause" i],[data-a-target="player-controls"] button[aria-label*="Mute" i],[data-a-target="player-controls"] button[aria-label*="Unmute" i],[data-a-target="player-controls"] button[aria-label*="Volume" i],.player-controls [data-a-target="player-play-pause-button"],.player-controls [data-a-target="player-mute-unmute-button"]{width:44px!important;height:44px!important;min-width:44px!important;min-height:44px!important;padding:0!important;margin:0!important;display:inline-flex!important;align-items:center!important;justify-content:center!important;background:rgba(0,0,0,0.55)!important;border-radius:8px!important;box-sizing:border-box!important;}' +
      '[data-a-target="player-play-pause-button"],[data-a-target="player-mute-unmute-button"],[data-a-target="player-controls"] button[aria-label*="Play" i],[data-a-target="player-controls"] button[aria-label*="Pause" i],[data-a-target="player-controls"] button[aria-label*="Mute" i],[data-a-target="player-controls"] button[aria-label*="Unmute" i],[data-a-target="player-controls"] button[aria-label*="Volume" i],.player-controls [data-a-target="player-play-pause-button"],.player-controls [data-a-target="player-mute-unmute-button"],.player-controls button[aria-label*="Play" i],.player-controls button[aria-label*="Pause" i],.player-controls button[aria-label*="Mute" i],.player-controls button[aria-label*="Unmute" i],.player-controls button[aria-label*="Volume" i]{margin-left:3px!important;margin-right:3px!important;}' +
      '[data-a-target="player-settings-button"] svg,[data-a-target="player-settings-button"] img,[data-a-target="player-settings-button"] [class*="icon" i],[data-a-target="player-controls"] [data-a-target="player-play-pause-button"] svg,[data-a-target="player-controls"] [data-a-target="player-play-pause-button"] img,[data-a-target="player-controls"] [data-a-target="player-play-pause-button"] [class*="icon" i],[data-a-target="player-controls"] [data-a-target="player-mute-unmute-button"] svg,[data-a-target="player-controls"] [data-a-target="player-mute-unmute-button"] img,[data-a-target="player-controls"] [data-a-target="player-mute-unmute-button"] [class*="icon" i],[data-a-target="player-controls"] button[aria-label*="Play" i] svg,[data-a-target="player-controls"] button[aria-label*="Play" i] img,[data-a-target="player-controls"] button[aria-label*="Pause" i] svg,[data-a-target="player-controls"] button[aria-label*="Pause" i] img,[data-a-target="player-controls"] button[aria-label*="Mute" i] svg,[data-a-target="player-controls"] button[aria-label*="Mute" i] img,[data-a-target="player-controls"] button[aria-label*="Unmute" i] svg,[data-a-target="player-controls"] button[aria-label*="Unmute" i] img,[data-a-target="player-controls"] button[aria-label*="Volume" i] svg,[data-a-target="player-controls"] button[aria-label*="Volume" i] img{width:28px!important;height:28px!important;max-width:28px!important;max-height:28px!important;}' +
      '[role="menu"],[data-a-target="player-settings-menu"]{background:#0E0E10!important;background-color:#0E0E10!important;background-image:none!important;border:0!important;border-color:transparent!important;box-shadow:none!important;outline:none!important;border-radius:12px!important;overflow:hidden!important;}' +
      'div:has(> [role="menu"]),div:has(> [data-a-target="player-settings-menu"]){background:#0E0E10!important;border:0!important;box-shadow:none!important;border-radius:12px!important;}' +
      '[role="menu"] > div,[role="menu"] > ul,[data-a-target="player-settings-menu"] > div,[data-a-target="player-settings-menu"] > ul{background-color:#0E0E10!important;border:0!important;box-shadow:none!important;outline:none!important;}' +
      '[role="menu"]::before,[role="menu"]::after,[data-a-target="player-settings-menu"]::before,[data-a-target="player-settings-menu"]::after{display:none!important;border:0!important;box-shadow:none!important;outline:none!important;}' +
      '[role="menu"] *,[data-a-target="player-settings-menu"] *{box-shadow:none!important;outline:none!important;background-image:none!important;}' +
      '#ptp-video-uptime,#ptp-video-title{position:fixed!important;top:10px!important;display:inline-flex!important;align-items:center!important;justify-content:center!important;height:36px!important;padding:0 10px!important;border-radius:7px!important;background:rgba(0,0,0,0.55)!important;color:#FFFFFF!important;font:700 14.4px/1 sans-serif!important;letter-spacing:0.2px!important;white-space:nowrap!important;pointer-events:none!important;user-select:none!important;text-shadow:0 1px 2px #000!important;box-sizing:border-box!important;z-index:2147483645!important;opacity:0!important;transition:opacity 70ms ease!important;}' +
      '#ptp-video-uptime{right:calc(10px + var(--ptp-panel-width, 0px))!important;left:auto!important;}' +
      '#ptp-video-title{left:10px!important;right:auto!important;display:-webkit-box!important;-webkit-box-orient:vertical!important;-webkit-line-clamp:3!important;white-space:normal!important;text-align:left!important;line-height:1.16!important;height:auto!important;min-height:36px!important;max-height:calc(3 * 1.16em + 16px)!important;max-width:calc(100vw - var(--ptp-panel-width, 0px) - 190px)!important;padding:8px 10px!important;overflow:hidden!important;text-overflow:clip!important;word-break:break-word!important;color:#FFFFFF!important;}' +
      'html.ptp-fit #ptp-video-uptime{right:calc(100vw - var(--ptp-fit-left,0px) - var(--ptp-fit-width,100vw) + 10px)!important;}' +
      'html.ptp-fit #ptp-video-title{left:calc(var(--ptp-fit-left,0px) + 10px)!important;max-width:calc(var(--ptp-fit-width,100vw) - 190px)!important;}' +
      'html.ptp-fit #ptp-video-uptime,html.ptp-fit #ptp-video-title{top:calc(var(--ptp-fit-top,0px) + 10px)!important;}' +
      'html.ptp-maximized #ptp-video-uptime{right:10px!important;}' +
      'html.ptp-maximized #ptp-video-title{left:10px!important;max-width:calc(100vw - 190px)!important;}' +
      'html.ptp-maximized #ptp-video-uptime,html.ptp-maximized #ptp-video-title{top:10px!important;}' +
      '#ptp-video-uptime.ptp-visible,#ptp-video-title.ptp-visible{opacity:1!important;}';
    (document.head || document.documentElement).appendChild(style);
    applyPtpAccentVars(ptpAccentColor);
  }

  var FOLLOWING_ID = 'ptp-android-following-button';
  var CHAT_ID = 'ptp-android-chat-button';
  var FULLSCREEN_ID = 'ptp-android-fullscreen-button';
  var STRETCH_ID = 'ptp-android-stretch-button';
  var ROTATE_ID = 'ptp-android-rotate-button';
  var LOADING_ID = 'ptp-loading-overlay';
  var BLUR_ID = 'ptp-blur-bg';
  var FPS_COUNTER_ID = 'ptp-fps-counter';
  var VIDEO_UPTIME_ID = 'ptp-video-uptime';
  var VIDEO_TITLE_ID = 'ptp-video-title';
  var videoUptimeText = '';
  var videoTitleText = '';
  var speechPlayGuard = false;
  var speechGuardTimer = 0;
  var speechGuardVideo = null;
  var speechGuardPauseHandler = null;
  var speechGuardDocHandler = null;
  var BUTTON_SIZE = 44;
  var BUTTON_STEP = 50;
  var userTapRevealedControls = false;
  var paneTapTracking = false;
  var paneTapStartX = 0;
  var paneTapStartY = 0;
  var paneTapStartTime = 0;
  var lastPaneTapTime = 0;

  function isPaneTapIgnoredTarget(target) {
    try {
      return !!(target && target.closest && target.closest(
        '[role="menu"], [data-a-target*="player-settings-menu"], [role="dialog"], ' +
        '#ptp-android-following-button, #ptp-android-chat-button, #ptp-android-fullscreen-button, ' +
        '#ptp-android-stretch-button, #ptp-android-rotate-button'));
    } catch (err) { return false; }
  }

  function revealPaneForTap() {
    userTapRevealedControls = true;
    lastPaneTapTime = Date.now();
    try {
      if (document.documentElement) {
        document.documentElement.classList.remove('ptp-pane-hidden');
      }
    } catch (err) { }
  }

  window.__ptpResetButtonsVisibility = function () {
    userTapRevealedControls = false;
    paneTapTracking = false;
    try {
      if (document.documentElement) {
        document.documentElement.classList.add('ptp-pane-hidden');
      }
    } catch (err) { }
    try { updateButtons(); } catch (err) { }
  };
  function speechGuardForcePlay() {
    try {
      if (!speechPlayGuard) { return; }
      var vv = document.querySelector('video');
      if (vv && vv.paused) {
        var p = vv.play();
        if (p && p.catch) { p.catch(function () { }); }
      }
    } catch (err) { }
  }
  function speechGuardResume() {
    try {
      if (!speechPlayGuard) { return; }
      var v = document.querySelector('video');
      if (!v) { return; }
      if (speechGuardVideo !== v) {
        if (speechGuardVideo && speechGuardPauseHandler) {
          try { speechGuardVideo.removeEventListener('pause', speechGuardPauseHandler); } catch (err) { }
        }
        speechGuardVideo = v;
        speechGuardPauseHandler = function () {
          if (!speechPlayGuard) { return; }
          speechGuardForcePlay();
        };
        try { v.addEventListener('pause', speechGuardPauseHandler); } catch (err) { }
      }
      if (v.paused) {
        var p = v.play();
        if (p && p.catch) { p.catch(function () { }); }
      }
    } catch (err) { }
  }

  var speechDuckActive = false;
  var speechDuckSaved = [];
  window.__ptpSetSpeechDuck = function (enabled) {
    try {
      if (enabled) {
        if (speechDuckActive) { return; }
        speechDuckSaved = [];
        var videos = document.querySelectorAll('video');
        for (var i = 0; i < videos.length; i++) {
          var v = videos[i];
          if (!v) { continue; }
          var previous = (typeof v.volume === 'number') ? v.volume : 1;
          speechDuckSaved.push([v, previous]);
          try { v.volume = Math.max(0, Math.min(1, previous * 0.4)); } catch (err) { }
        }
        speechDuckActive = true;
      } else {
        if (!speechDuckActive) { return; }
        for (var j = 0; j < speechDuckSaved.length; j++) {
          var item = speechDuckSaved[j];
          if (item && item[0]) {
            try { item[0].volume = item[1]; } catch (err) { }
          }
        }
        speechDuckSaved = [];
        speechDuckActive = false;
      }
    } catch (err) { }
  };

  window.__ptpSetSpeechPlayGuard = function (enabled) {
    speechPlayGuard = !!enabled;
    if (speechPlayGuard) {
      try {
        if (!speechGuardDocHandler) {
          speechGuardDocHandler = function () { speechGuardForcePlay(); };
          document.addEventListener('pause', speechGuardDocHandler, true);
        }
      } catch (err) { }
      try { document.documentElement.classList.add('ptp-speech-active'); } catch (err) { }
      speechGuardResume();
      if (!speechGuardTimer) {
        speechGuardTimer = setInterval(speechGuardResume, 15);
      }
    } else {
      if (speechGuardTimer) {
        clearInterval(speechGuardTimer);
        speechGuardTimer = 0;
      }
      if (speechGuardVideo && speechGuardPauseHandler) {
        try { speechGuardVideo.removeEventListener('pause', speechGuardPauseHandler); } catch (err) { }
      }
      if (speechGuardDocHandler) {
        try { document.removeEventListener('pause', speechGuardDocHandler, true); } catch (err) { }
        speechGuardDocHandler = null;
      }
      speechGuardVideo = null;
      speechGuardPauseHandler = null;
    }
  };

  var bgPlayGuard = false;
  var bgGuardTimer = 0;
  var bgGuardDocHandler = null;
  var bgGuardVisHandler = null;
  var bgGuardVideo = null;
  var bgGuardVideoPauseHandler = null;
  var bgOrigPause = null;

  function bgInstallPausePatch() {
    try {
      if (bgOrigPause) { return; }
      if (!window.HTMLMediaElement || !HTMLMediaElement.prototype) { return; }
      bgOrigPause = HTMLMediaElement.prototype.pause;
      HTMLMediaElement.prototype.pause = function () {
        try {
          if (bgPlayGuard && this && this.tagName === 'VIDEO') { return; }
        } catch (err) { }
        return bgOrigPause.apply(this, arguments);
      };
    } catch (err) { bgOrigPause = null; }
  }

  function bgRemovePausePatch() {
    try {
      if (bgOrigPause && window.HTMLMediaElement && HTMLMediaElement.prototype) {
        HTMLMediaElement.prototype.pause = bgOrigPause;
      }
    } catch (err) { }
    bgOrigPause = null;
  }

  function bgGuardForcePlay() {
    try {
      if (!bgPlayGuard) { return; }
      var v = document.querySelector('video');
      if (v && v.paused) {
        var p = v.play();
        if (p && p.catch) { p.catch(function () { }); }
      }
    } catch (err) { }
  }

  function bgGuardSchedule() {
    try {
      if (!bgPlayGuard) { return; }
      setTimeout(bgGuardForcePlay, 60);
      setTimeout(bgGuardForcePlay, 300);
      setTimeout(bgGuardForcePlay, 900);
    } catch (err) { }
  }

  function bgGuardTick() {
    try {
      if (!bgPlayGuard) { return; }
      var v = document.querySelector('video');
      if (!v) { return; }
      if (bgGuardVideo !== v) {
        if (bgGuardVideo && bgGuardVideoPauseHandler) {
          try { bgGuardVideo.removeEventListener('pause', bgGuardVideoPauseHandler); } catch (err) { }
        }
        bgGuardVideo = v;
        bgGuardVideoPauseHandler = function () {
          if (!bgPlayGuard) { return; }
          bgGuardForcePlay();
        };
        try { v.addEventListener('pause', bgGuardVideoPauseHandler); } catch (err) { }
      }
      if (v.paused) {
        var p = v.play();
        if (p && p.catch) { p.catch(function () { }); }
      }
    } catch (err) { }
  }

  window.__ptpSetBackgroundPlayGuard = function (enabled) {
    bgPlayGuard = !!enabled;
    if (bgPlayGuard) {
      bgInstallPausePatch();
      try {
        if (!bgGuardDocHandler) {
          bgGuardDocHandler = function () { if (!bgPlayGuard) { return; } bgGuardSchedule(); };
          document.addEventListener('pause', bgGuardDocHandler, true);
        }
        if (!bgGuardVisHandler) {
          bgGuardVisHandler = function () { if (!bgPlayGuard) { return; } bgGuardSchedule(); };
          document.addEventListener('visibilitychange', bgGuardVisHandler);
          document.addEventListener('webkitvisibilitychange', bgGuardVisHandler);
          window.addEventListener('blur', bgGuardVisHandler);
          window.addEventListener('pagehide', bgGuardVisHandler);
        }
      } catch (err) { }
      bgGuardTick();
      bgGuardSchedule();
      if (!bgGuardTimer) {
        bgGuardTimer = setInterval(bgGuardTick, 200);
      }
    } else {
      if (bgGuardTimer) {
        clearInterval(bgGuardTimer);
        bgGuardTimer = 0;
      }
      if (bgGuardVideo && bgGuardVideoPauseHandler) {
        try { bgGuardVideo.removeEventListener('pause', bgGuardVideoPauseHandler); } catch (err) { }
      }
      if (bgGuardDocHandler) {
        try { document.removeEventListener('pause', bgGuardDocHandler, true); } catch (err) { }
        bgGuardDocHandler = null;
      }
      if (bgGuardVisHandler) {
        try {
          document.removeEventListener('visibilitychange', bgGuardVisHandler);
          document.removeEventListener('webkitvisibilitychange', bgGuardVisHandler);
          window.removeEventListener('blur', bgGuardVisHandler);
          window.removeEventListener('pagehide', bgGuardVisHandler);
        } catch (err) { }
        bgGuardVisHandler = null;
      }
      bgGuardVideo = null;
      bgGuardVideoPauseHandler = null;
      bgRemovePausePatch();
    }
  };

  window.__ptpSetVideoUptime = function (text) {
    videoUptimeText = text ? String(text) : '';
    try {
      var el = document.getElementById(VIDEO_UPTIME_ID);
      if (el) { renderVideoUptimeText(el, videoUptimeText); }
    } catch (err) { }
  };

  function renderVideoUptimeText(el, text) {
    if (!el) { return; }
    try {
      el.textContent = '';
      var t = text ? String(text) : '';
      if (t.indexOf('LIVE') === 0) {
        var liveSpan = document.createElement('span');
        liveSpan.textContent = 'LIVE';
        liveSpan.style.setProperty('color', ptpAccentColor, 'important');
        el.appendChild(liveSpan);
        var rest = t.substring(4).replace(/^\s+/, '');
        if (rest) {
          var restSpan = document.createElement('span');
          restSpan.textContent = rest;
          restSpan.style.setProperty('color', '#FFFFFF', 'important');
          restSpan.style.setProperty('margin-left', '5px', 'important');
          el.appendChild(restSpan);
        }
      } else {
        el.textContent = t;
      }
      el.setAttribute('data-ptp-text', t);
    } catch (err) {
      try { el.textContent = text ? String(text) : ''; } catch (e) { }
    }
  }

  window.__ptpSetVideoTitle = function (text) {
    videoTitleText = text ? String(text).trim() : '';
    try {
      var el = document.getElementById(VIDEO_TITLE_ID);
      if (el) {
        if (!videoTitleText) {
          if (el.parentNode) { el.parentNode.removeChild(el); }
        } else {
          if (el.textContent !== videoTitleText) { el.textContent = videoTitleText; }
          el.setAttribute('data-ptp-text', videoTitleText);
        }
      }
    } catch (err) { }
  };

  function updateVideoTitle(controlsVisible, land) {
    try {
      var el = document.getElementById(VIDEO_TITLE_ID);
      if (!land || !videoTitleText) {
        if (el && el.parentNode) { el.parentNode.removeChild(el); }
        return;
      }
      var host = document.body || document.documentElement;
      if (!host) { return; }
      if (!el) {
        el = document.createElement('div');
        el.id = VIDEO_TITLE_ID;
        el.setAttribute('aria-hidden', 'true');
        el.textContent = videoTitleText;
        el.setAttribute('data-ptp-text', videoTitleText);
      }
      if (el.parentNode !== host) {
        host.appendChild(el);
      }
      if (el.getAttribute('data-ptp-text') !== videoTitleText) {
        el.textContent = videoTitleText;
        el.setAttribute('data-ptp-text', videoTitleText);
      }
      if (el.classList.contains('ptp-visible') !== !!controlsVisible) {
        if (controlsVisible) { el.classList.add('ptp-visible'); } else { el.classList.remove('ptp-visible'); }
      }
    } catch (err) { }
  }

  function updateVideoBarUptime(gear, controlsVisible, land) {
    try {
      var el = document.getElementById(VIDEO_UPTIME_ID);
      if (!land) {
        if (el && el.parentNode) { el.parentNode.removeChild(el); }
        return;
      }
      var host = document.body || document.documentElement;
      if (!host) { return; }
      if (!el) {
        el = document.createElement('div');
        el.id = VIDEO_UPTIME_ID;
        el.setAttribute('aria-hidden', 'true');
        renderVideoUptimeText(el, videoUptimeText);
      }
      if (el.parentNode !== host) {
        host.appendChild(el);
      }
      if (el.getAttribute('data-ptp-text') !== videoUptimeText) {
        renderVideoUptimeText(el, videoUptimeText);
      }
      if (el.classList.contains('ptp-visible') !== !!controlsVisible) {
        if (controlsVisible) { el.classList.add('ptp-visible'); } else { el.classList.remove('ptp-visible'); }
      }
    } catch (err) { }
  }

  var showFpsCounter = false;
  var blurBackgroundEnabled = true;
  var blurCanvasFilterSupported = false;
  var streamBlurRadiusDp = 20;
  var streamBlurFps = 60;
  var streamBlurZoomPercent = 200;
  var blurFastTimer = 0;

  function clampNum(value, min, max, fallback) {
    var n = parseInt(value, 10);
    if (isNaN(n)) { n = fallback; }
    return Math.max(min, Math.min(max, n));
  }

  function streamBlurIntervalMs() {
    return Math.max(16, Math.round(1000 / clampNum(streamBlurFps, 2, 60, 60)));
  }

  window.__ptpSetStreamBlurSettings = function (radiusDp, fps, zoomPercent) {
    try {
      streamBlurRadiusDp = clampNum(radiusDp, 0, 36, 20);
      streamBlurFps = clampNum(fps, 2, 60, 60);
      streamBlurZoomPercent = clampNum(zoomPercent, 100, 200, 200);
      if (blurFastTimer) {
        clearInterval(blurFastTimer);
        blurFastTimer = 0;
      }
      lastBlurDraw = 0;
    } catch (err) { }
  };
  try {
    var blurTestCanvas = document.createElement('canvas');
    var blurTestCtx = blurTestCanvas.getContext('2d');
    blurCanvasFilterSupported = !!blurTestCtx && typeof blurTestCtx.filter === 'string';
  } catch (err) { }
  try {
    // FPS counter has been removed from the app settings and cogwheel menu.
    showFpsCounter = false;
    if (window.localStorage) { window.localStorage.setItem('ptp_show_fps_counter', '0'); }
    if (window.PtpAndroid && typeof window.PtpAndroid.getBlurBackgroundEnabled === 'function') {
      blurBackgroundEnabled = !!window.PtpAndroid.getBlurBackgroundEnabled();
      if (window.localStorage) { window.localStorage.setItem('ptp_video_blur_enabled', blurBackgroundEnabled ? '1' : '0'); }
    } else {
      var savedBlurEnabled = window.localStorage ? window.localStorage.getItem('ptp_video_blur_enabled') : null;
      if (savedBlurEnabled === '0') { blurBackgroundEnabled = false; }
      else if (savedBlurEnabled === '1') { blurBackgroundEnabled = true; }
    }
  } catch (err) { }

  function installFollowingButton() {
    var root = document.documentElement;
    if (!root) { return null; }
    var btn = document.getElementById(FOLLOWING_ID);
    if (btn) { return btn; }
    btn = document.createElement('button');
    btn.id = FOLLOWING_ID;
    btn.type = 'button';
    btn.setAttribute('aria-label', 'Following');
    btn.innerHTML = '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="9" cy="8" r="3.2" fill="none" stroke="currentColor" stroke-width="2"/><path d="M3.5 19c0-3 2.5-5 5.5-5s5.5 2 5.5 5" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><circle cx="17" cy="9.2" r="2.4" fill="none" stroke="currentColor" stroke-width="1.8"/><path d="M16 14.3c2.6-.2 4.5 1.5 4.5 4.2" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>';
    function stop(e) { e.stopPropagation(); }
    btn.addEventListener('pointerdown', stop, true);
    btn.addEventListener('mousedown', stop, true);
    btn.addEventListener('touchstart', stop, true);
    btn.addEventListener('dblclick', stop, true);
    btn.addEventListener('click', function (e) {
      e.preventDefault();
      e.stopPropagation();
      e.stopImmediatePropagation();
      try {
        if (window.PtpAndroid && window.PtpAndroid.openFollowing) {
          window.PtpAndroid.openFollowing();
        }
      } catch (err) { }
    }, true);
    root.appendChild(btn);
    return btn;
  }

  function installChatButton() {
    var root = document.documentElement;
    if (!root) { return null; }
    var btn = document.getElementById(CHAT_ID);
    if (btn) { return btn; }
    btn = document.createElement('button');
    btn.id = CHAT_ID;
    btn.type = 'button';
    btn.setAttribute('aria-label', 'Chat');
    btn.innerHTML = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 5h16v11H9.5L5 19.5V16H4V5z" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"/><circle cx="8.5" cy="10.5" r="1.2" fill="currentColor"/><circle cx="12" cy="10.5" r="1.2" fill="currentColor"/><circle cx="15.5" cy="10.5" r="1.2" fill="currentColor"/></svg>';
    function stop(e) { e.stopPropagation(); }
    btn.addEventListener('pointerdown', stop, true);
    btn.addEventListener('mousedown', stop, true);
    btn.addEventListener('touchstart', stop, true);
    btn.addEventListener('dblclick', stop, true);
    btn.addEventListener('click', function (e) {
      e.preventDefault();
      e.stopPropagation();
      e.stopImmediatePropagation();
      try {
        if (window.PtpAndroid && window.PtpAndroid.openChat) {
          window.PtpAndroid.openChat();
        }
      } catch (err) { }
    }, true);
    root.appendChild(btn);
    return btn;
  }

  function installFullscreenButton() {
    var root = document.documentElement;
    if (!root) { return null; }
    var btn = document.getElementById(FULLSCREEN_ID);
    if (btn) { return btn; }
    btn = document.createElement('button');
    btn.id = FULLSCREEN_ID;
    btn.type = 'button';
    btn.setAttribute('aria-label', 'Fullscreen video with blurred bars');
    btn.innerHTML = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 9V4h5M15 4h5v5M20 15v5h-5M9 20H4v-5" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    function stop(e) { e.stopPropagation(); }
    btn.addEventListener('pointerdown', stop, true);
    btn.addEventListener('mousedown', stop, true);
    btn.addEventListener('touchstart', stop, true);
    btn.addEventListener('dblclick', stop, true);
    btn.addEventListener('click', function (e) {
      e.preventDefault();
      e.stopPropagation();
      e.stopImmediatePropagation();
      try {
        // Fit mode: fullscreen video in its natural aspect ratio with blurred bars filling the rest.
        if (window.PtpAndroid && window.PtpAndroid.fitVideo) {
          window.PtpAndroid.fitVideo();
        }
      } catch (err) { }
    }, true);
    root.appendChild(btn);
    return btn;
  }

  function installStretchButton() {
    var root = document.documentElement;
    if (!root) { return null; }
    var btn = document.getElementById(STRETCH_ID);
    if (btn) { return btn; }
    btn = document.createElement('button');
    btn.id = STRETCH_ID;
    btn.type = 'button';
    btn.setAttribute('aria-label', 'Stretch video (zoomed view)');
    btn.innerHTML = '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="6" width="18" height="12" rx="1.6" fill="none" stroke="currentColor" stroke-width="1.8"/><path d="M8.5 12h7M10.5 9.8L8.3 12l2.2 2.2M13.5 9.8l2.2 2.2-2.2 2.2" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    function stop(e) { e.stopPropagation(); }
    btn.addEventListener('pointerdown', stop, true);
    btn.addEventListener('mousedown', stop, true);
    btn.addEventListener('touchstart', stop, true);
    btn.addEventListener('dblclick', stop, true);
    btn.addEventListener('click', function (e) {
      e.preventDefault();
      e.stopPropagation();
      e.stopImmediatePropagation();
      try {
        // Maximized/cover mode: zoomed-in video filling the whole screen.
        if (window.PtpAndroid && window.PtpAndroid.toggleMaximize) {
          window.PtpAndroid.toggleMaximize();
        }
      } catch (err) { }
    }, true);
    root.appendChild(btn);
    return btn;
  }

  function installRotateButton() {
    var root = document.documentElement;
    if (!root) { return null; }
    var btn = document.getElementById(ROTATE_ID);
    if (btn) { return btn; }
    btn = document.createElement('button');
    btn.id = ROTATE_ID;
    btn.type = 'button';
    btn.setAttribute('aria-label', 'Rotate screen');
    btn.innerHTML = '<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="8.5" y="7" width="7" height="11" rx="1.3" fill="none" stroke="currentColor" stroke-width="1.8"/><path d="M6.2 9.5a6.4 6.4 0 0 1 11.2-1.4M17.8 14.5a6.4 6.4 0 0 1-11.2 1.4" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><path d="M17.9 5.6v2.7h-2.7M6.1 18.4v-2.7h2.7" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    function stop(e) { e.stopPropagation(); }
    btn.addEventListener('pointerdown', stop, true);
    btn.addEventListener('mousedown', stop, true);
    btn.addEventListener('touchstart', stop, true);
    btn.addEventListener('dblclick', stop, true);
    btn.addEventListener('click', function (e) {
      e.preventDefault();
      e.stopPropagation();
      e.stopImmediatePropagation();
      try {
        if (window.PtpAndroid && window.PtpAndroid.rotateScreen) {
          window.PtpAndroid.rotateScreen();
        }
      } catch (err) { }
    }, true);
    root.appendChild(btn);
    return btn;
  }

  function applyBlurBackgroundState() {
    try {
      var root = document.documentElement;
      if (!root) { return; }
      root.classList.toggle('ptp-video-blur-off', !blurBackgroundEnabled);
      root.classList.toggle('ptp-blur-css', !blurCanvasFilterSupported);
    } catch (err) { }
  }

  var fpsLastSampleTime = 0;
  var fpsLastSampleFrames = -1;

  function ensureFpsCounter() {
    var root = document.documentElement;
    if (!root) { return null; }
    var el = document.getElementById(FPS_COUNTER_ID);
    if (!el) {
      el = document.createElement('div');
      el.id = FPS_COUNTER_ID;
      el.setAttribute('aria-hidden', 'true');
      el.textContent = 'FPS --';
      root.appendChild(el);
    }
    return el;
  }

  function applyFpsCounterVisibility() {
    var el = ensureFpsCounter();
    if (!el) { return; }
    var display = showFpsCounter ? 'flex' : 'none';
    if (el.style.display !== display) {
      el.style.setProperty('display', display, 'important');
    }
  }

  function sampleFpsCounter() {
    if (!showFpsCounter) { return; }
    try {
      var v = document.querySelector('video');
      if (!v || !v.getVideoPlaybackQuality) { return; }
      var q = v.getVideoPlaybackQuality();
      if (!q) { return; }
      var total = typeof q.totalVideoFrames === 'number' ? q.totalVideoFrames : 0;
      var now = Date.now();
      if (fpsLastSampleTime > 0 && fpsLastSampleFrames >= 0 && total >= fpsLastSampleFrames) {
        var fps = Math.round((total - fpsLastSampleFrames) * 1000 / Math.max(1, now - fpsLastSampleTime));
        var el = ensureFpsCounter();
        if (el) {
          if (el.style.display !== 'flex') {
            el.style.setProperty('display', 'flex', 'important');
          }
          var txt = 'FPS ' + fps;
          if (el.textContent !== txt) { el.textContent = txt; }
        }
      }
      fpsLastSampleTime = now;
      fpsLastSampleFrames = total;
    } catch (err) { }
  }

  function startFpsCounterSampler() {
    if (window.__ptpFpsCounterSampler) { return; }
    window.__ptpFpsCounterSampler = setInterval(sampleFpsCounter, 1000);
  }

  function setShowFpsCounterState(enabled) {
    showFpsCounter = !!enabled;
    try {
      if (window.localStorage) {
        window.localStorage.setItem('ptp_show_fps_counter', showFpsCounter ? '1' : '0');
      }
    } catch (err) { }
    try {
      if (window.PtpAndroid && typeof window.PtpAndroid.setShowFpsCounter === 'function') {
        window.PtpAndroid.setShowFpsCounter(showFpsCounter);
      }
    } catch (err) { }
    fpsLastSampleTime = 0;
    fpsLastSampleFrames = -1;
    applyFpsCounterVisibility();
    updateCogwheelFpsRows();
  }

  function setBlurBackgroundState(enabled) {
    blurBackgroundEnabled = !!enabled;
    try {
      if (window.localStorage) {
        window.localStorage.setItem('ptp_video_blur_enabled', blurBackgroundEnabled ? '1' : '0');
      }
    } catch (err) { }
    try {
      if (window.PtpAndroid && typeof window.PtpAndroid.setBlurBackgroundEnabled === 'function') {
        window.PtpAndroid.setBlurBackgroundEnabled(blurBackgroundEnabled);
      }
    } catch (err) { }
    applyBlurBackgroundState();
    updateBlurBackground();
    updateCogwheelFpsRows();
  }

  window.__ptpSetShowFpsCounter = setShowFpsCounterState;
  window.__ptpSetBlurBackground = setBlurBackgroundState;

  function updateCogwheelFpsRows() {
    try {
      var items = document.querySelectorAll('[data-ptp-cogwheel-item]');
      for (var i = 0; i < items.length; i++) {
        var item = items[i];
        var lbl = item.querySelector ? item.querySelector('.ptp-cog-label') : null;
        if (!lbl) { continue; }
        var next = '';
        if (item.getAttribute('data-ptp-cogwheel-item') === 'counter') {
          next = 'FPS counter: ' + (showFpsCounter ? 'On' : 'Off');
        } else if (item.getAttribute('data-ptp-cogwheel-item') === 'blur') {
          next = 'Blurred background: ' + (blurBackgroundEnabled ? 'On' : 'Off');
        }
        if (next && lbl.textContent !== next) { lbl.textContent = next; }
      }
    } catch (err) { }
  }

  function findCogwheelMenu() {
    try {
      var nodes = document.querySelectorAll('[role="menu"], [data-a-target="player-settings-menu"], [data-a-target*="player-settings-menu"]');
      var fallback = null;
      for (var i = 0; i < nodes.length; i++) {
        var el = nodes[i];
        if (!el || !el.getBoundingClientRect) { continue; }
        var r = el.getBoundingClientRect();
        if (r.width < 20 || r.height < 20) { continue; }
        var txt = el.textContent || '';
        if (/quality|speed|audio track|video details|playback/i.test(txt)) { return el; }
        if (!fallback) { fallback = el; }
      }
      return fallback;
    } catch (err) {
      return null;
    }
  }

  var lastCogwheelCheck = 0;

  function injectCogwheelOptions() {
    try {
      var checkNow = Date.now();
      if (checkNow - lastCogwheelCheck < 250) { return; }
      lastCogwheelCheck = checkNow;
      var menu = findCogwheelMenu();
      if (!menu) { return; }
      if (menu.querySelector('[data-ptp-cogwheel-item]')) {
        updateCogwheelFpsRows();
        return;
      }
      var makeRow = function(key, label, onClick) {
        var b = document.createElement('button');
        b.type = 'button';
        b.setAttribute('data-ptp-cogwheel-item', key);
        b.style.cssText = 'display:flex;align-items:center;justify-content:space-between;gap:12px;width:100%;min-height:34px;padding:6px 10px;margin:0;border:0;border-radius:4px;background:transparent;color:#fff;font-family:sans-serif;font-size:13px;font-weight:600;text-align:left;cursor:pointer;box-sizing:border-box;';
        var span = document.createElement('span');
        span.className = 'ptp-cog-label';
        span.textContent = label;
        b.appendChild(span);
        var stop = function(e) { e.stopPropagation(); };
        b.addEventListener('pointerdown', stop, true);
        b.addEventListener('mousedown', stop, true);
        b.addEventListener('touchstart', stop, true);
        b.addEventListener('click', function(e) {
          e.preventDefault();
          e.stopPropagation();
          e.stopImmediatePropagation();
          try { onClick(); } catch (err) { }
        }, true);
        return b;
      };
      var blurRow = makeRow('blur', 'Blurred background: ' + (blurBackgroundEnabled ? 'On' : 'Off'), function() {
        setBlurBackgroundState(!blurBackgroundEnabled);
      });
      menu.appendChild(blurRow);
    } catch (err) { }
  }

  var lastAutoRotateCheck = 0;
  var autoRotateEnabledCache = true;

  function isAutoRotateEnabledCached() {
    try {
      if (window.PtpAndroid && typeof window.PtpAndroid.isAutoRotateEnabled === 'function') {
        autoRotateEnabledCache = !!window.PtpAndroid.isAutoRotateEnabled();
      } else {
        autoRotateEnabledCache = true;
      }
    } catch (err) {
      autoRotateEnabledCache = true;
    }
    return autoRotateEnabledCache;
  }

  var lastLandscapeCheck = 0;
  var landscapeCache = true;

  function isLandscapeCached() {
    try {
      if (window.PtpAndroid && typeof window.PtpAndroid.isLandscape === 'function') {
        landscapeCache = !!window.PtpAndroid.isLandscape();
      } else {
        landscapeCache = true;
      }
    } catch (err) {
      landscapeCache = true;
    }
    return landscapeCache;
  }

  function updateButtonPosition(btn, visible, left, top) {
    if (!btn) { return; }
    if (visible) {
      if (btn.__ptpLeft !== left) {
        btn.style.setProperty('left', left + 'px', 'important');
        btn.__ptpLeft = left;
      }
      if (btn.__ptpTop !== top) {
        btn.style.setProperty('top', top + 'px', 'important');
        btn.__ptpTop = top;
      }
      if (btn.__ptpVis !== true) {
        btn.classList.add('ptp-visible');
        btn.__ptpVis = true;
      }
    } else if (btn.__ptpVis !== false) {
      btn.classList.remove('ptp-visible');
      btn.__ptpVis = false;
    }
  }

  var lastGearRectKey = '';
  var cachedGear = null;
  var cachedGearChain = null;
  var cachedGearCheck = 0;

  function getGearElement() {
    var now = Date.now();
    if (!cachedGear || !cachedGear.isConnected || now - cachedGearCheck > 2000) {
      cachedGearCheck = now;
      var next = document.querySelector('[data-a-target="player-settings-button"]');
      if (next !== cachedGear) {
        cachedGear = next;
        cachedGearChain = null;
      }
    }
    return cachedGear;
  }

  function getGearChain(gear) {
    if (!cachedGearChain || cachedGearChain[0] !== gear) {
      var chain = [];
      var el = gear;
      var depth = 0;
      while (el && el.nodeType === 1 && el !== document.documentElement && depth < 12) {
        chain.push(el);
        el = el.parentElement;
        depth++;
      }
      cachedGearChain = chain;
    }
    return cachedGearChain;
  }

  function updateButtons() {
    try {
      var followingBtn = document.getElementById(FOLLOWING_ID);
      var chatBtn = document.getElementById(CHAT_ID);
      var fullscreenBtn = document.getElementById(FULLSCREEN_ID);
      var stretchBtn = document.getElementById(STRETCH_ID);
      var rotateBtn = document.getElementById(ROTATE_ID);
      if (!followingBtn && !chatBtn && !fullscreenBtn && !stretchBtn && !rotateBtn) { return; }
      var gear = getGearElement();
      var visible = false;
      var gearLeft = 0;
      var top = -100;
      var gearCss = null;
      if (gear && gear.getBoundingClientRect) {
        var r = gear.getBoundingClientRect();
        if (r.width >= 8 && r.height >= 8 && r.bottom > 0 && r.top < window.innerHeight && r.right > 0 && r.left < window.innerWidth) {
          visible = true;
          var chain = getGearChain(gear);
          for (var ci = 0; ci < chain.length; ci++) {
            var s = window.getComputedStyle(chain[ci]);
            if (s.display === 'none' || s.visibility === 'hidden' || parseFloat(s.opacity) < 0.05) { visible = false; break; }
          }
          if (visible) {
            gearLeft = r.left;
            top = Math.round(r.top + (r.height - BUTTON_SIZE) / 2);
            gearCss = [Math.round(r.left), Math.round(r.top), Math.round(r.width), Math.round(r.height)];
          }
        }
      }
      var nowMs = Date.now();
      if (!visible) {
        if (nowMs - lastPaneTapTime > 600) {
          userTapRevealedControls = false;
          try {
            var rootEl = document.documentElement;
            if (rootEl && !rootEl.classList.contains('ptp-pane-hidden')) {
              rootEl.classList.add('ptp-pane-hidden');
            }
          } catch (err) { }
        }
      }
      var paneVisible = visible && userTapRevealedControls;
      var wideMode = isLandscapeCached();
      var rotateVisible = paneVisible && !isAutoRotateEnabledCached();
      var modeVisible = paneVisible && wideMode;
      var slot = 1;
      var place = function(btn, show) {
        if (!btn) { return; }
        if (show) {
          updateButtonPosition(btn, true, Math.round(gearLeft - BUTTON_STEP * slot), top);
          slot++;
        } else {
          updateButtonPosition(btn, false, 0, 0);
        }
      };
      place(followingBtn, paneVisible);
      place(chatBtn, paneVisible);
      place(fullscreenBtn, modeVisible);
      place(stretchBtn, modeVisible);
      place(rotateBtn, rotateVisible);
      updateVideoBarUptime(gear, paneVisible, wideMode);
      updateVideoTitle(paneVisible, wideMode);
      try {
        var rectKey = gearCss ? gearCss.join(',') : '';
        if (rectKey !== lastGearRectKey) {
          lastGearRectKey = rectKey;
          if (gearCss && window.PtpAndroid && typeof window.PtpAndroid.setGearRect === 'function') {
            window.PtpAndroid.setGearRect(gearCss[0], gearCss[1], gearCss[2], gearCss[3]);
          }
        }
      } catch (err) { }
    } catch (err) { }
  }

  var streamStarted = false;

  function ensureLoadingOverlay() {
    var root = document.documentElement;
    if (!root) { return null; }
    var overlay = document.getElementById(LOADING_ID);
    if (!overlay) {
      overlay = document.createElement('div');
      overlay.id = LOADING_ID;
      overlay.setAttribute('aria-hidden', 'true');
      var spinner = document.createElement('div');
      spinner.id = 'ptp-loading-spinner';
      overlay.appendChild(spinner);
      root.appendChild(overlay);
    }
    return overlay;
  }

  var loadingOverlayDismissed = false;

  function updateLoadingOverlay() {
    try {
      var root = document.documentElement;
      if (!root) { return; }
      if (streamStarted) {
        if (loadingOverlayDismissed) { return; }
        var overlay = ensureLoadingOverlay();
        if (root.classList.contains('ptp-loading')) { root.classList.remove('ptp-loading'); }
        if (overlay) {
          overlay.setAttribute('data-ptp-state', 'hidden');
          setImportant(overlay, 'display', 'none');
        }
        loadingOverlayDismissed = true;
        return;
      }
      var overlay = ensureLoadingOverlay();
      if (!root.classList.contains('ptp-loading')) { root.classList.add('ptp-loading'); }
      if (overlay && overlay.getAttribute('data-ptp-state') !== 'shown') {
        overlay.setAttribute('data-ptp-state', 'shown');
        setImportant(overlay, 'display', 'flex');
      }
      try {
        var videos = document.querySelectorAll('video');
        for (var i = 0; i < videos.length; i++) {
          var v = videos[i];
          if (!v.paused && v.readyState >= 2 && v.currentTime > 0.1) {
            streamStarted = true;
            window.__ptpStreamStarted = true;
            break;
          }
        }
      } catch (err) { }
    } catch (err) { }
  }

  function isTwitchLoginHref(el) {
    try {
      var raw = el.getAttribute && el.getAttribute('href');
      if (!raw) { return false; }
      var a = document.createElement('a');
      a.href = raw;
      var host = (a.hostname || '').toLowerCase();
      var hostOk = host === 'twitch.tv' || /\.twitch\.tv$/.test(host);
      if (!hostOk) { return false; }
      var path = a.pathname || '';
      return /\/(login|signup)(\/|$)/i.test(path);
    } catch (err) {
      return false;
    }
  }

  function handleLoginClick(e) {
    try {
      var node = e.target;
      if (!node || node.nodeType !== 1) {
        node = node && (node.parentElement || node.parentNode);
      }
      if (!node || !node.closest) { return; }
      var el = node.closest('a, button, [role="button"]');
      if (!el) { return; }
      if (el.id && el.id.indexOf('ptp-android-') === 0) { return; }
      if (el.closest && el.closest('#ptp-android-following-button,#ptp-android-chat-button,#ptp-android-fullscreen-button,#ptp-android-stretch-button,#ptp-android-rotate-button')) { return; }
      var text = ((el.innerText || el.textContent || '') + '').replace(/^\s+|\s+$/g, '');
      var aria = ((el.getAttribute && el.getAttribute('aria-label')) || '').replace(/^\s+|\s+$/g, '');
      var loginLabel = /^(log\s?in|sign\s?up)$/i;
      var matched = loginLabel.test(text) || loginLabel.test(aria) || isTwitchLoginHref(el);
      if (!matched) { return; }
      e.preventDefault();
      e.stopPropagation();
      e.stopImmediatePropagation();
      try {
        if (window.PtpAndroid && window.PtpAndroid.startLogin) {
          window.PtpAndroid.startLogin();
        }
      } catch (err) { }
    } catch (err) { }
  }

  var lastBlurDraw = 0;

  function isBlurModeActive(root) {
    // Blurred bars only belong to fullscreen/fit mode; stretched/cover mode fills the screen.
    return !!(root && root.classList.contains('ptp-fit'));
  }

  function ensureBlurCanvas() {
    var root = document.documentElement;
    if (!root) { return null; }
    var canvas = document.getElementById(BLUR_ID);
    if (!canvas) {
      canvas = document.createElement('canvas');
      canvas.id = BLUR_ID;
      canvas.setAttribute('aria-hidden', 'true');
      root.insertBefore(canvas, root.firstChild);
    }
    return canvas;
  }

  function drawBlurNow() {
    try {
      var root = document.documentElement;
      if (!blurBackgroundEnabled || !isBlurModeActive(root)) { return; }
      var v = document.querySelector('video');
      if (!v || !v.videoWidth || !v.videoHeight) { return; }
      var canvas = ensureBlurCanvas();
      if (!canvas) { return; }
      // Lightweight path: pre-blur on a tiny canvas (instead of a full-screen CSS blur
      // filter), then let the compositor simply upscale that small texture. Settings can be
      // replaced from the TestUFO performance screen via __ptpSetStreamBlurSettings.
      var cw = 128;
      var ch = Math.max(1, Math.round(cw * window.innerHeight / Math.max(1, window.innerWidth)));
      if (canvas.width !== cw || canvas.height !== ch) {
        canvas.width = cw;
        canvas.height = ch;
      }
      var ctx = canvas.getContext('2d');
      if (!ctx) { return; }
      var vw = v.videoWidth;
      var vh = v.videoHeight;
      var target = cw / ch;
      var source = vw / vh;
      var sx = 0;
      var sy = 0;
      var sw = vw;
      var sh = vh;
      if (source > target) {
        sw = vh * target;
        sx = (vw - sw) / 2;
      } else {
        sh = vw / target;
        sy = (vh - sh) / 2;
      }
      var zoom = Math.max(1, Math.min(2, streamBlurZoomPercent / 100));
      if (zoom > 1.001) {
        var zw = sw / zoom;
        var zh = sh / zoom;
        sx += (sw - zw) / 2;
        sy += (sh - zh) / 2;
        sw = zw;
        sh = zh;
      }
      try {
        ctx.clearRect(0, 0, cw, ch);
        if (blurCanvasFilterSupported) {
          var pad = 12;
          var blurPx = Math.max(0, streamBlurRadiusDp * 0.25);
          ctx.save();
          ctx.filter = blurPx >= 0.1
            ? 'blur(' + blurPx.toFixed(2) + 'px) saturate(1.6) brightness(0.55)'
            : 'saturate(1.6) brightness(0.55)';
          ctx.drawImage(v, sx, sy, sw, sh, -pad, -pad, cw + pad * 2, ch + pad * 2);
          ctx.restore();
        } else {
          ctx.drawImage(v, sx, sy, sw, sh, 0, 0, cw, ch);
        }
      } catch (err) { }
    } catch (err) { }
  }

  function drawBlurThrottled() {
    try {
      var root = document.documentElement;
      if (!blurBackgroundEnabled || !isBlurModeActive(root)) { return; }
      var now = Date.now();
      if (now - lastBlurDraw < streamBlurIntervalMs()) { return; }
      lastBlurDraw = now;
      drawBlurNow();
    } catch (err) { }
  }

  function updateBlurBackground() {
    var root = document.documentElement;
    // Lightweight path, only in fullscreen/fit mode while the blurred background is enabled.
    var active = blurBackgroundEnabled && isBlurModeActive(root);
    if (!active) {
      if (blurFastTimer) {
        clearInterval(blurFastTimer);
        blurFastTimer = 0;
      }
      return;
    }
    var fps = clampNum(streamBlurFps, 2, 60, 60);
    if (fps > 12) {
      if (!blurFastTimer) {
        blurFastTimer = setInterval(drawBlurThrottled, streamBlurIntervalMs());
      }
    } else if (blurFastTimer) {
      clearInterval(blurFastTimer);
      blurFastTimer = 0;
    }
    drawBlurThrottled();
  }

  var lastFitRectUpdate = 0;

  function updateFitVideoRect(force) {
    try {
      var root = document.documentElement;
      if (!root || !root.classList.contains('ptp-fit')) { return; }
      var now = Date.now();
      if (!force && now - lastFitRectUpdate < 80) { return; }
      var v = document.querySelector('video');
      if (!v || !v.videoWidth || !v.videoHeight) { return; }
      var W = window.innerWidth;
      var H = window.innerHeight;
      if (W <= 0 || H <= 0) { return; }
      lastFitRectUpdate = now;
      var scale = Math.min(W / v.videoWidth, H / v.videoHeight);
      var cw = v.videoWidth * scale;
      var ch = v.videoHeight * scale;
      var L = Math.round((W - cw) / 2);
      var T = Math.round((H - ch) / 2);
      root.style.setProperty('--ptp-fit-left', L + 'px');
      root.style.setProperty('--ptp-fit-top', T + 'px');
      root.style.setProperty('--ptp-fit-width', Math.round(cw) + 'px');
      root.style.setProperty('--ptp-fit-height', Math.round(ch) + 'px');
    } catch (err) { }
  }

  var QUALITY_TOAST_RE = /^(?:(?:auto|source|original)\s*)?\(?\s*\d{3,4}p\d{0,2}(?:\s*\d+\s*fps)?(?:\s*\([^)]*\))?\s*\)?$/i;
  var lastQualityToastCheck = 0;
  var qualityToastHideQueued = false;
  var qualityObserver = null;
  var qualityObserverRoot = null;

  function scheduleQualityToastHide() {
    if (qualityToastHideQueued) { return; }
    qualityToastHideQueued = true;
    setTimeout(function () {
      qualityToastHideQueued = false;
      hideQualityToast(true);
    }, 20);
  }

  function hideQualityToast(force) {
    try {
      var now = Date.now();
      if (!force && now - lastQualityToastCheck < 900) { return; }
      lastQualityToastCheck = now;
      var nodes = document.querySelectorAll(
        '.video-player__overlay span, .video-player__overlay div, .video-player__overlay p, ' +
        '[data-a-target*="quality" i], [class*="toast" i], [class*="balloon" i], ' +
        '[class*="quality" i], [class*="notification" i], [data-a-target*="notification" i], ' +
        '[data-a-target*="toast" i], [data-a-target*="balloon" i], [role="status"], [role="alert"]');
      for (var i = 0; i < nodes.length; i++) {
        var el = nodes[i];
        if (!el || el === document.documentElement) { continue; }
        if (el.id && el.id.indexOf('ptp-') === 0) { continue; }
        try {
          if (el.closest && el.closest('[role="menu"], [data-a-target*="player-settings-menu"], [role="dialog"], button, [role="button"], a, input')) { continue; }
        } catch (e) { }
        if (el.querySelector && el.querySelector('video, button, [role="button"], a, input')) { continue; }
        var txt = (el.textContent || '').replace(/\s+/g, ' ').trim();
        if (!QUALITY_TOAST_RE.test(txt)) { continue; }
        var target = el;
        try {
          var box = el.closest && el.closest('[class*="toast" i], [class*="balloon" i], ' +
            '[data-a-target*="toast" i], [data-a-target*="balloon" i], ' +
            '[data-a-target*="quality" i], [class*="quality" i], [class*="notification" i]');
          if (box && box !== document.body && box !== document.documentElement) { target = box; }
        } catch (e) { }
        setImportant(target, 'display', 'none');
        setImportant(target, 'pointer-events', 'none');
      }
    } catch (err) { }
  }

  function mutationLooksLikeQuality(mutations) {
    try {
      for (var i = 0; i < mutations.length; i++) {
        var rec = mutations[i];
        if (rec.type === 'characterData') {
          var val = (rec.target && rec.target.nodeValue || '').replace(/\s+/g, ' ').trim();
          if (val && QUALITY_TOAST_RE.test(val)) { return true; }
          continue;
        }
        var added = rec.addedNodes;
        if (!added) { continue; }
        for (var j = 0; j < added.length; j++) {
          var node = added[j];
          if (!node) { continue; }
          if (node.nodeType === 3) {
            var t = (node.nodeValue || '').replace(/\s+/g, ' ').trim();
            if (t && QUALITY_TOAST_RE.test(t)) { return true; }
            continue;
          }
          if (node.nodeType !== 1) { continue; }
          var cls = typeof node.className === 'string' ? node.className : '';
          var meta = cls + ' ' + (node.id || '') + ' ' +
            ((node.getAttribute && node.getAttribute('data-a-target')) || '');
          if (/toast|balloon|quality|notification/i.test(meta)) { return true; }
          var text = (node.textContent || '').replace(/\s+/g, ' ').trim();
          if (text && text.length < 80 && QUALITY_TOAST_RE.test(text)) { return true; }
        }
      }
    } catch (err) { }
    return false;
  }

  function ensureQualityObserver() {
    try {
      var root = document.querySelector('.video-player, [data-a-target="video-player"], .video-player__overlay');
      if (!root) { return; }
      if (qualityObserver && qualityObserverRoot === root && root.isConnected) { return; }
      if (qualityObserver) {
        try { qualityObserver.disconnect(); } catch (e) { }
        qualityObserver = null;
      }
      if (typeof MutationObserver !== 'function') { return; }
      qualityObserverRoot = root;
      qualityObserver = new MutationObserver(function (mutations) {
        if (mutationLooksLikeQuality(mutations)) {
          scheduleQualityToastHide();
        }
      });
      qualityObserver.observe(root, { childList: true, subtree: true, characterData: true });
    } catch (err) { }
  }

  var MENU_HIDE_PATTERN = /captions?|closed captions?|subtitles?|\bcc\b|report.*(?:issue|problem)|report playback|pop[- ]?up(?: player)?|pop[- ]?out(?: player)?|popout|always show|keyboard shortcuts?|shortcuts?|\bclose\b/i;
  var lastSettingsMenuCheck = 0;

  function hideSettingsMenuOptions() {
    try {
      var menuNow = Date.now();
      if (menuNow - lastSettingsMenuCheck < 400) { return; }
      lastSettingsMenuCheck = menuNow;
      if (!document.querySelector('[role="menu"], [data-a-target*="player-settings-menu"]')) { return; }
      var items = document.querySelectorAll(
        '[role="menu"] [role="menuitem"], [role="menu"] button, [role="menu"] a, [role="menu"] li, ' +
        '[role="menu"] [tabindex], [role="menu"] [data-a-target*="menu-item"], ' +
        '[data-a-target*="player-settings-menu"] button, [data-a-target*="player-settings-menu"] [role="menuitem"], ' +
        '[data-a-target*="player-settings-menu"] [role="button"], ' +
        '[data-a-target*="player-settings-menu-item"]');
      for (var m = 0; m < items.length; m++) {
        var item = items[m];
        if (!item || !item.getAttribute) { continue; }
        var label = ((item.innerText || item.textContent || '') + ' ' +
          (item.getAttribute('aria-label') || '') + ' ' +
          (item.getAttribute('data-a-target') || '')).replace(/\s+/g, ' ').trim();
        if (!label || !MENU_HIDE_PATTERN.test(label)) { continue; }
        var row = item;
        try {
          row = item.closest('[role="menuitem"], [data-a-target*="player-settings-menu-item"]') || item;
        } catch (e) { }
        if (row && row !== document.documentElement) {
          try {
            if (row.querySelectorAll && row.querySelectorAll('[role="menuitem"]').length > 1) { continue; }
          } catch (e) { }
          setImportant(row, 'display', 'none');
          setImportant(row, 'pointer-events', 'none');
        }
      }
      var lines = document.querySelectorAll(
        '[role="menu"] hr, [role="menu"] [role="separator"], ' +
        '[role="menu"] [class*="divider" i], [role="menu"] [class*="separator" i], ' +
        '[data-a-target*="player-settings-menu"] hr, [data-a-target*="player-settings-menu"] [role="separator"], ' +
        '[data-a-target*="player-settings-menu"] [class*="divider" i], [data-a-target*="player-settings-menu"] [class*="separator" i]');
      for (var d = 0; d < lines.length; d++) {
        var line = lines[d];
        if (!line || line === document.documentElement) { continue; }
        setImportant(line, 'display', 'none');
        setImportant(line, 'pointer-events', 'none');
      }
      // Remove switch/toggle controls (including purple-accented ones) inside the settings menu.
      var controls = document.querySelectorAll(
        '[role="menu"] button, [role="menu"] [role="switch"], [role="menu"] [role="checkbox"], ' +
        '[role="menu"] [class*="toggle" i], [role="menu"] [class*="switch" i], ' +
        '[data-a-target*="player-settings-menu"] button, [data-a-target*="player-settings-menu"] [role="switch"], ' +
        '[data-a-target*="player-settings-menu"] [role="checkbox"], ' +
        '[data-a-target*="player-settings-menu"] [class*="toggle" i], ' +
        '[data-a-target*="player-settings-menu"] [class*="switch" i]');
      for (var c = 0; c < controls.length; c++) {
        var ctrl = controls[c];
        if (!ctrl || ctrl === document.documentElement) { continue; }
        var role = (ctrl.getAttribute('role') || '').toLowerCase();
        var cls = (typeof ctrl.className === 'string' ? ctrl.className : '');
        var isSwitch = role === 'switch' || role === 'checkbox' || /toggle|switch/i.test(cls);
        var purple = false;
        try {
          var bg = window.getComputedStyle(ctrl).backgroundColor || '';
          var cm = /rgba?\((\d+),\s*(\d+),\s*(\d+)/.exec(bg);
          if (cm) {
            var cr = parseInt(cm[1], 10), cg = parseInt(cm[2], 10), cb = parseInt(cm[3], 10);
            purple = (cr >= 80 && cr <= 200 && cg >= 20 && cg <= 140 && cb >= 160 && cb > cr + 25 && cb > cg + 55);
          }
        } catch (e) { }
        if (!isSwitch && !purple) { continue; }
        var target = ctrl;
        try {
          var row = ctrl.closest('[role="menuitem"], [data-a-target*="player-settings-menu-item"]');
          if (row && row !== document.documentElement && (!row.querySelectorAll || row.querySelectorAll('[role="menuitem"]').length <= 1)) {
            target = row;
          }
        } catch (e) { }
        setImportant(target, 'display', 'none');
        setImportant(target, 'pointer-events', 'none');
      }
    } catch (err) { }
  }

  var LOGGED_OUT_PATTERN = /you(?:[\u2018\u2019' ])?re logged out|you are logged out/i;
  var lastLoggedOutCheck = 0;

  function hideLoggedOutNotice() {
    try {
      var checkNow = Date.now();
      if (checkNow - lastLoggedOutCheck < 900) { return; }
      lastLoggedOutCheck = checkNow;
      var roots = document.querySelectorAll(
        '[role="menu"], [data-a-target*="player-settings-menu"], ' +
        '[data-a-target*="quality" i], [class*="quality" i], ' +
        '[data-a-target*="balloon" i], [class*="balloon" i], ' +
        '[data-a-target*="toast" i], [class*="toast" i], ' +
        '[data-a-target*="notice" i], [class*="notice" i], ' +
        '[role="alert"], [role="status"], [role="dialog"]');
      for (var r = 0; r < roots.length; r++) {
        var root = roots[r];
        if (!root) { continue; }
        if (!LOGGED_OUT_PATTERN.test(root.innerText || root.textContent || '')) { continue; }
        if (root.querySelector && root.querySelector('video')) { continue; }
        var walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, null, false);
        var nodes = [];
        var node;
        while ((node = walker.nextNode())) {
          if (node.nodeValue && LOGGED_OUT_PATTERN.test(node.nodeValue)) { nodes.push(node); }
        }
        for (var n = 0; n < nodes.length; n++) {
          var parent = nodes[n].parentElement;
          if (!parent || parent === root) { continue; }
          var target = parent;
          var p = parent;
          for (var depth = 0; depth < 6; depth++) {
            if (p.tagName && /^(DIV|LI|P|SECTION|ARTICLE|ASIDE|HEADER|FOOTER)$/.test(p.tagName)) { target = p; }
            var next = p.parentElement;
            if (!next || next === root || next === document.body || next === document.documentElement) { break; }
            var nextText = (next.innerText || next.textContent || '').replace(/\s+/g, ' ').trim();
            if (nextText.length > 220) { break; }
            if (next.querySelector && next.querySelector('video, [data-a-target="player-controls"], button[data-a-target="player-settings-button"], [role="menu"]')) { break; }
            p = next;
          }
          if (target && target !== root && target !== document.body && target !== document.documentElement) {
            setImportant(target, 'display', 'none');
            setImportant(target, 'pointer-events', 'none');
            target.setAttribute('data-ptp-loggedout-hidden', '1');
          }
        }
      }
    } catch (err) { }
  }

  var lastDisableExtensionsCheck = 0;

  function disableExtensions() {
    try {
      var disableNow = Date.now();
      hideSettingsMenuOptions();
      hideLoggedOutNotice();
      if (disableNow - lastDisableExtensionsCheck < 2500) { return; }
      lastDisableExtensionsCheck = disableNow;
      hideAll('iframe[src*="ext-twitch.tv"], .extension-view__iframe, iframe[src*="ads.twitch.tv"], iframe[src*="imasdk.googleapis.com"], iframe[src*="amazon-adsystem"], .extensions-video-overlay-size-container, .video-player__extensions, .disclosure-tool, .consent-banner, [data-a-target="consent-banner"], [data-a-target="paid-promotion"]');

      var frames = document.querySelectorAll('iframe[src*="ext-twitch.tv"], .extension-view__iframe');
      for (var i = 0; i < frames.length; i++) {
        var frame = frames[i];
        if (frame && frame.parentNode) { frame.parentNode.removeChild(frame); }
      }

      var buttons = document.querySelectorAll('button, [role="button"]');
      for (var j = 0; j < buttons.length; j++) {
        var b = buttons[j];
        var label = ((b.getAttribute && (b.getAttribute('aria-label') || b.getAttribute('title'))) || '') + ' ' + (b.innerText || '');
        if (/includes paid promotion|prime gaming|prime benefits|claim prime/i.test(label)) {
          setImportant(b, 'display', 'none');
          setImportant(b, 'pointer-events', 'none');
        }
      }

      var ax = document.querySelectorAll('[data-a-target="ax-overlay"]');
      for (var a = 0; a < ax.length; a++) {
        var wrap = ax[a].parentElement;
        if (wrap) {
          setImportant(wrap, 'display', 'none');
          setImportant(wrap, 'pointer-events', 'none');
        }
      }

      var controlRoots = document.querySelectorAll('[data-a-target="player-controls"], .player-controls');
      for (var c = 0; c < controlRoots.length; c++) {
        var ctrls = controlRoots[c].querySelectorAll('button, a, [role="button"]');
        for (var k = 0; k < ctrls.length; k++) {
          var el = ctrls[k];
          var dat = (el.getAttribute('data-a-target') || '').toLowerCase();
          var aria = ((el.getAttribute('aria-label') || el.getAttribute('title') || '') + ' ' + (el.innerText || '')).trim();
          var keep = dat === 'player-play-pause-button' || dat === 'player-mute-unmute-button' || dat === 'player-settings-button';
          if (!keep && (/clip|watch on twitch|fullscreen|theatre|theater|picture.in.picture|mini player|watch later|share/i.test(aria)
              || /clip|fullscreen|theatre|theater|mini-player|watch-on-twitch/i.test(dat))) {
            setImportant(el, 'display', 'none');
            setImportant(el, 'pointer-events', 'none');
          }
        }
      }
    } catch (err) { }
  }

  function tryAutoPlay() {
    if (window.__ptpPlayStarted) { return; }
    try {
      var v = document.querySelector('video');
      if (!v) { return; }
      try { if (v.muted) { v.muted = false; } } catch (e) { }
      if (!v.paused || v.currentTime > 0.2) {
        window.__ptpPlayStarted = true;
        return;
      }
      var p = v.play();
      if (p && p.catch) { p.catch(function () { }); }
    } catch (err) { }
  }

  function loop() {
    try {
      if (!document.getElementById(STYLE_ID)) { installStyle(); }
      if (!document.getElementById(FOLLOWING_ID)) { installFollowingButton(); }
      if (!document.getElementById(CHAT_ID)) { installChatButton(); }
      if (!document.getElementById(FULLSCREEN_ID)) { installFullscreenButton(); }
      if (!document.getElementById(STRETCH_ID)) { installStretchButton(); }
      if (!document.getElementById(ROTATE_ID)) { installRotateButton(); }
      updateButtons();
      updateLoadingOverlay();
      updateBlurBackground();
      updateFitVideoRect(false);
      hideQualityToast();
      ensureQualityObserver();
      disableExtensions();
      injectCogwheelOptions();
      applyFpsCounterVisibility();
      if (speechPlayGuard) { speechGuardResume(); }
      if (bgPlayGuard) { bgGuardTick(); }
      if (!window.__ptpPlayStarted) { tryAutoPlay(); }
    } catch (err) { }
  }

  try {
    setInterval(function () {
      try {
        updateButtons();
        hideSettingsMenuOptions();
        hideLoggedOutNotice();
        injectCogwheelOptions();
        updateLoadingOverlay();
        updateBlurBackground();
        updateFitVideoRect(false);
        hideQualityToast();
      } catch (err) { }
    }, 80);
  } catch (err) { }

  try {
    document.addEventListener('pointerdown', function (e) {
      if (e.isPrimary === false || e.button > 0) { paneTapTracking = false; return; }
      if (isPaneTapIgnoredTarget(e.target)) { paneTapTracking = false; return; }
      paneTapTracking = true;
      paneTapStartX = e.clientX;
      paneTapStartY = e.clientY;
      paneTapStartTime = Date.now();
    }, true);
    document.addEventListener('pointermove', function (e) {
      if (paneTapTracking && (Math.abs(e.clientX - paneTapStartX) > 16
          || Math.abs(e.clientY - paneTapStartY) > 16)) {
        paneTapTracking = false;
      }
    }, true);
    document.addEventListener('pointerup', function (e) {
      if (!paneTapTracking) { return; }
      paneTapTracking = false;
      if (isPaneTapIgnoredTarget(e.target)) { return; }
      if (Date.now() - paneTapStartTime > 500) { return; }
      revealPaneForTap();
    }, true);
    document.addEventListener('pointercancel', function () { paneTapTracking = false; }, true);
    document.addEventListener('click', function (e) {
      if (!isPaneTapIgnoredTarget(e.target)) { revealPaneForTap(); }
    }, true);
  } catch (err) { }
  try { document.addEventListener('click', handleLoginClick, true); } catch (err) { }
  try { document.addEventListener('contextmenu', function (e) { e.preventDefault(); }, true); } catch (err) { }
  // Never allow the WebView page/video to zoom itself; native two-finger gestures still switch modes.
  try { document.addEventListener('gesturestart', function (e) { e.preventDefault(); }, { passive: false }); } catch (err) { }
  try {
    document.addEventListener('touchmove', function (e) {
      if (e.touches && e.touches.length > 1) { e.preventDefault(); }
    }, { passive: false });
  } catch (err) { }

  var tries = 0;
  var warm = setInterval(function () {
    loop();
    tries++;
    if (tries > 20 || window.__ptpPlayStarted) { clearInterval(warm); }
  }, 600);
  setTimeout(ensureQualityObserver, 150);

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', loop);
  } else {
    loop();
  }
  setInterval(loop, 1500);

  try {
    if (!window.__ptpFpsCounterStarted) {
      window.__ptpFpsCounterStarted = true;
      applyBlurBackgroundState();
      applyFpsCounterVisibility();
      startFpsCounterSampler();
    }
  } catch (err) { }
})();
