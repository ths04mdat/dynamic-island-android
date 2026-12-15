/* Dynamic Island v5.0.0 — Master App Bootstrapper & Reactive Render Coordinator */
(function () {
  const DI = (window.DI = window.DI || {});

  function renderHeader() {
    const st = DI.state;
    const p = st.prefs;
    const s = DI.i18n.t(p.appLanguage);
    const pal = DI.themes.resolveAppPalette(p.appColorPack, p.appThemeMode, st.customColorOverrides);

    document.documentElement.lang = p.appLanguage === 'vi' ? 'vi' : (p.appLanguage === 'de-DE' ? 'de' : 'en');

    const ed = document.getElementById('hdr-edition');
    const sub = document.getElementById('hdr-subtitle');
    const vpFull = document.getElementById('btn-vp-full');
    const vpTop = document.getElementById('btn-vp-top');
    if (ed) ed.textContent = s.hdrEdition;
    if (sub) sub.textContent = s.hdrSubtitle;
    if (vpFull) { vpFull.textContent = s.vpFull; vpFull.classList.toggle('active', st.viewport === 'full'); }
    if (vpTop) { vpTop.textContent = s.vpTop; vpTop.classList.toggle('active', st.viewport === 'top'); }

    // Viewport frame mode
    const outer = document.getElementById('phone-frame-outer');
    if (outer) outer.setAttribute('data-viewport', st.viewport);

    // Header theme buttons
    const tBtns = [
      ['hdr-theme-dark', 'dark', 0],
      ['hdr-theme-light', 'light', 1],
      ['hdr-theme-sys', 'brightAuto', 2]
    ];
    tBtns.forEach(([id, ic, m]) => {
      const el = document.getElementById(id);
      if (!el) return;
      const on = p.appThemeMode === m;
      el.classList.toggle('active', on);
      el.innerHTML = DI.icons.icon(ic, 14, on ? pal.onPrimary : pal.textSecondary);
    });

    // Header lang buttons
    document.querySelectorAll('#header-lang-switcher .seg-btn').forEach(b => {
      b.classList.toggle('active', b.dataset.lang === p.appLanguage);
    });

    // Sound toggle button
    const snd = document.getElementById('btn-sound-toggle');
    if (snd) {
      snd.classList.toggle('on', DI.audio.enabled);
      snd.innerHTML = `${DI.icons.icon(DI.audio.enabled ? 'volUp' : 'volOff', 14.5, DI.audio.enabled ? pal.z1 : pal.textSecondary)}<span>${DI.audio.enabled ? s.soundOn : s.soundOff}</span>`;
    }
  }

  function renderToast() {
    const el = document.getElementById('phone-toast');
    if (!el) return;
    if (DI.state.toastMsg) {
      el.textContent = DI.state.toastMsg;
      el.classList.remove('hidden');
    } else {
      el.classList.add('hidden');
    }
  }

  function fullRender() {
    const st = DI.state;
    const appPal = DI.themes.resolveAppPalette(st.prefs.appColorPack, st.prefs.appThemeMode, st.customColorOverrides);
    const ovlPal = DI.themes.resolveOverlayPalette(st.prefs.appColorPack, st.customColorOverrides);
    DI.themes.applyThemeCssVars(appPal, ovlPal, st.prefs.appFontPreset);

    renderHeader();
    DI.overlay.render();
    DI.companion.render();
    DI.studio.render();
    renderToast();
  }

  function bindGlobalControls() {
    // Viewport switcher
    document.getElementById('viewport-switcher')?.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-viewport]');
      if (!btn) return;
      DI.state.viewport = btn.dataset.viewport;
      if (DI.state.viewport === 'top') {
        DI.state.activeDialog = null;
        DI.state.qsShadeOpen = false;
      }
      DI.state.emit('all');
    });

    // Header theme switcher
    document.getElementById('header-theme-switcher')?.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-theme-mode]');
      if (!btn) return;
      DI.state.prefs.appThemeMode = parseInt(btn.dataset.themeMode, 10);
      DI.state.emit('all');
    });

    // Header lang switcher
    document.getElementById('header-lang-switcher')?.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-lang]');
      if (!btn) return;
      DI.state.prefs.appLanguage = btn.dataset.lang;
      DI.state.emit('all');
    });

    // Audio cue toggle
    document.getElementById('btn-sound-toggle')?.addEventListener('click', () => {
      DI.audio.enabled = !DI.audio.enabled;
      if (DI.audio.enabled) DI.audio.nfcChime();
      renderHeader();
    });

    // Hardware side buttons on OPPO frame!
    document.getElementById('hw-power')?.addEventListener('click', () => {
      if (DI.state.runtime.isLocked) {
        DI.state.triggerUnlock();
      } else {
        DI.state.collapse(true);
        DI.state.runtime.isLocked = true;
        DI.state.emit('all');
      }
    });
    document.getElementById('hw-vol-up')?.addEventListener('click', () => {
      const r = DI.state.runtime;
      const wasMuted = r.volumeFrac <= 0.01;
      r.volumeFrac = Math.min(1, Number((r.volumeFrac + 0.1).toFixed(2)));
      r.lastNonZeroVol = r.volumeFrac;
      DI.state.showToast(`Media Volume: ${Math.round(r.volumeFrac * 100)}%`);
      if (wasMuted) DI.overlay.render();
      DI.overlay.patchLive();
    });
    document.getElementById('hw-vol-down')?.addEventListener('click', () => {
      const r = DI.state.runtime;
      r.volumeFrac = Math.max(0, Number((r.volumeFrac - 0.1).toFixed(2)));
      if (r.volumeFrac <= 0.01) {
        if (r.isExpanded) {
          DI.state.showToast('Media Volume: 0% (Muted)');
          DI.overlay.render();
          DI.overlay.patchLive();
        } else {
          DI.state.triggerRinger('SILENT');
        }
      } else {
        DI.state.showToast(`Media Volume: ${Math.round(r.volumeFrac * 100)}%`);
        DI.overlay.patchLive();
      }
    });

    // Bottom Android gesture bar toggles Home Wallpaper <-> Companion App
    document.getElementById('android-gesture-bar')?.addEventListener('click', () => {
      const st = DI.state;
      if (st.activeDialog) { st.closeDialog(); return; }
      if (st.qsShadeOpen) { st.qsShadeOpen = false; st.emit('all'); return; }
      if (st.runtime.isLocked) { st.triggerUnlock(); return; }
      if (st.phoneScreenMode !== 'wallpaper' && st.phoneScreenMode !== 'cleanWall') {
        st.phoneScreenMode = 'wallpaper'; st.runtime.isLandscape = false; st.runtime.foregroundPackage = null;
      } else {
        st.openCompanionApp(st.appTab);
        return;
      }
      st.emit('all');
    });

    // Tap empty wallpaper outside Island collapses Expanded Panel (just like real WindowManager FLAG_WATCH_OUTSIDE_TOUCH!)
    document.getElementById('wallpaper-layer')?.addEventListener('click', (e) => {
      if (e.target.closest('[data-env]')) return;
      if (DI.state.runtime.isExpanded) DI.state.collapse(false);
    });

    // Real JSON Backup Import handler
    document.getElementById('json-import-input')?.addEventListener('change', (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => DI.state.importSettingsJson(String(reader.result || ''));
      reader.readAsText(file);
      e.target.value = '';
    });
  }

  function init() {
    DI.state.subscribe((kind) => {
      if (kind === 'toast') { renderToast(); return; }
      if (kind === 'telemetry') { DI.studio.renderTelemetryBar(); return; }
      if (kind === 'live') {
        DI.overlay.patchLive();
        if (DI.state.qsShadeOpen || (DI.state.phoneScreenMode === 'app' && DI.state.appTab === 0 && DI.state.runtime.isBankingPaused)) {
          DI.companion.render();
        }
        return;
      }
      fullRender();
    });

    bindGlobalControls();
    // Seed a lively initial experience: Split Island (Spotify + Idle) or Media Compact on topOppoPhoneScreen.jpg so visitors see Dynamic Island immediately!
    DI.state.ensureMedia(0, false);
    DI.state.startLoop();
    fullRender();
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
