/* Dynamic Island v5.0.0 — Liquid Glass Studio Workbench (v5.0.0 UI Tour, VN Live & OTP, 100% Effects Matrix, Theme/Color/Font Lab & Telemetry) */
(function () {
  const DI = (window.DI = window.DI || {});

  const esc = s => String(s == null ? '' : s)
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

  let studioBound = false;
  let contextBound = false;

  function renderContextBar() {
    const bar = document.getElementById('phone-context-bar');
    if (!bar) return;
    const st = DI.state;
    const s = DI.i18n.t(st.prefs.appLanguage);
    const pal = DI.themes.resolveAppPalette(st.prefs.appColorPack, st.prefs.appThemeMode, st.customColorOverrides);
    const r = st.runtime;

    const btns = [
      ['wallpaper', 'phone', s.ctxHome, st.phoneScreenMode === 'wallpaper' && !r.isLocked],
      ['cleanWall', 'visibility', s.ctxCleanWall, st.phoneScreenMode === 'cleanWall' && !r.isLocked],
      ['app', 'widgets', s.ctxApp, st.phoneScreenMode === 'app' && !r.isLocked],
      ['lock', 'lock', s.ctxLock, r.isLocked],
      ['bank', 'bank', s.ctxBank, st.phoneScreenMode === 'bank' && !r.isLocked],
      ['game', 'gamepad', s.ctxGame, st.phoneScreenMode === 'game' && !r.isLocked],
      ['qs', 'tune', s.ctxQs, st.qsShadeOpen],
      ['shot', 'screenshot', s.ctxShot, false]
    ];

    bar.innerHTML = btns.map(([key, ic, lbl, active]) => `
      <button type="button" class="ctx-pill ${active ? 'on' : ''}" data-ctx="${key}">
        ${DI.icons.icon(ic, 13.5, active ? pal.onPrimary : pal.textSecondary)}
        <span>${esc(lbl)}</span>
      </button>
    `).join('');

    if (!contextBound) {
      contextBound = true;
      bar.addEventListener('click', (e) => {
        const b = e.target.closest('[data-ctx]');
        if (!b) return;
        const k = b.dataset.ctx;
        if (k === 'shot') { st.triggerScreenshotTest(); return; }
        if (k === 'qs') { st.qsShadeOpen = !st.qsShadeOpen; st.emit('all'); return; }
        st.qsShadeOpen = false;
        if (k === 'lock') {
          st.runtime.isLocked = !st.runtime.isLocked;
          st.runtime.isLandscape = false;
          st.emit('all');
          return;
        }
        st.runtime.isLocked = false;
        if (k === 'wallpaper') {
          st.phoneScreenMode = 'wallpaper'; st.runtime.isLandscape = false; st.runtime.foregroundPackage = null;
        } else if (k === 'cleanWall') {
          st.phoneScreenMode = 'cleanWall'; st.runtime.isLandscape = false; st.runtime.foregroundPackage = null;
        } else if (k === 'app') {
          if (st.viewport === 'top') st.viewport = 'full';
          st.openCompanionApp(st.appTab);
          return;
        } else if (k === 'bank') {
          if (st.viewport === 'top') st.viewport = 'full';
          st.phoneScreenMode = 'bank'; st.runtime.isLandscape = false; st.runtime.foregroundPackage = 'com.vietinbank.ipay';
        } else if (k === 'game') {
          if (st.viewport === 'top') st.viewport = 'full';
          st.phoneScreenMode = 'game'; st.runtime.isLandscape = true; st.runtime.foregroundPackage = 'com.tencent.ig';
        }
        st.emit('all');
      });
    }
  }

  function renderTelemetryBar() {
    const bar = document.getElementById('phone-telemetry-bar');
    if (!bar) return;
    const st = DI.state;
    const d = st.computeDisplay();
    const prof = st.runtime.isLocked ? st.prefs.calibration.lock : st.prefs.calibration.home;
    const hostTxt = st.prefs.overlayHostMode === 0 ? 'BANKING_SAFE' : 'FULL_ACCESSIBILITY';
    const prioTxt = d.primary ? `P${d.primary.priority}` : 'P4_IDLE';

    bar.innerHTML = `
      <span class="tel-chip"><i class="tel-dot"></i><strong>${esc(d.displayMode)}</strong></span>
      <span class="tel-chip tnum">${esc(prioTxt)}</span>
      <span class="tel-chip">${esc(hostTxt)}</span>
      <span class="tel-chip tnum">${st.runtime.isLocked ? 'Lock' : 'Home'} • ${Math.round(prof.expandedWidthDp)}dp</span>
      <span class="tel-gesture">${esc(st.lastGestureLabel)}</span>
    `;
  }

  function renderStudio() {
    const tabsEl = document.getElementById('studio-tabs');
    const bodyEl = document.getElementById('studio-body');
    if (!tabsEl || !bodyEl) return;

    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const s = DI.i18n.t(p.appLanguage);
    const pal = DI.themes.resolveAppPalette(p.appColorPack, p.appThemeMode, st.customColorOverrides);
    const ovlPal = DI.themes.resolveOverlayPalette(p.appColorPack, st.customColorOverrides);
    const prevScroll = bodyEl.scrollTop;

    tabsEl.innerHTML = [
      ['showcase', 'sparkle', s.stTabShowcase],
      ['theme', 'palette', s.stTabTheme],
      ['gestures', 'touch', s.stTabGestures]
    ].map(([id, ic, lbl]) => `
      <button type="button" class="studio-tab-btn ${st.studioTab === id ? 'on' : ''}" data-sttab="${id}">
        ${DI.icons.icon(ic, 15, st.studioTab === id ? pal.z1 : pal.textSecondary)}
        <span>${esc(lbl)}</span>
      </button>
    `).join('') + `<span class="coverage-pill">${esc(s.stCoverageBadge)}</span>`;

    if (st.studioTab === 'showcase') {
      bodyEl.innerHTML = renderShowcaseTab(s, pal, r, p);
    } else if (st.studioTab === 'theme') {
      bodyEl.innerHTML = renderThemeLabTab(s, pal, ovlPal, p);
    } else {
      bodyEl.innerHTML = renderGesturesTab(s, pal, st);
    }

    bodyEl.scrollTop = prevScroll;
    if (!studioBound) bindStudioEvents();
  }

  function fxBtn(act, ic, title, sub, col, active, val) {
    return `<button type="button" class="fx-btn ${active ? 'on' : ''}" style="--fx-c:${col};" data-stact="${act}" ${val !== undefined ? `data-val="${val}"` : ''}>
      <span class="fx-ico" style="background:${DI.themes.hexAlpha(col, 0.16)};">${DI.icons.icon(ic, 16, col)}</span>
      <span class="fx-txt"><strong>${esc(title)}</strong><small>${esc(sub)}</small></span>
    </button>`;
  }

  function renderShowcaseTab(s, pal, r, p) {
    const d = DI.state.computeDisplay();
    const isMedia = !!r.activeItems.media;
    const isSplit = d.displayMode === 'SPLIT_DUAL';

    return `
      <!-- 0. v5.0.0 Liquid Glass UI Redesign Guided Tour -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGroupV500)}</div>
        <div class="fx-grid">
          ${fxBtn('v5-tab', 'home', 'Tab 1: Mission Control', 'Cutout hero • 3-tile telemetry', pal.z1, DI.state.phoneScreenMode === 'app' && DI.state.appTab === 0, '0')}
          ${fxBtn('v5-tab', 'widgets', 'Tab 2: 9-Zone Modules', 'Zone rims • OTP • VN Live', pal.z5, DI.state.phoneScreenMode === 'app' && DI.state.appTab === 1, '1')}
          ${fxBtn('v5-tab', 'tune', 'Tab 3: Cutout & 6×2', 'Hardware schematic • 6 cards', pal.z7, DI.state.phoneScreenMode === 'app' && DI.state.appTab === 2 && DI.state.styleSubTab !== 2, '2')}
          ${fxBtn('v5-motion', 'animation', 'Tab 3: Spring Curves', 'Live SVG physics graphs', pal.z7, DI.state.phoneScreenMode === 'app' && DI.state.appTab === 2 && DI.state.styleSubTab === 2)}
          ${fxBtn('v5-zonemap', 'palette', 'Tab 4: 9-Zone Map', '9-dot packs • Banking Ready', pal.z6, DI.state.phoneScreenMode === 'app' && DI.state.appTab === 3 && DI.state.showZoneMap)}
          ${fxBtn('v5-theme-toggle', pal.isDark ? 'light' : 'dark', pal.isDark ? 'Preview Light Glass' : 'Back to Dark Glass', 'WCAG AA contrast check', pal.z1, !pal.isDark)}
        </div>
      </div>

      <!-- 0b. VN Live Activities & Smart OTP 1-Tap Copy -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGroupVnOtp)}</div>
        <div class="fx-grid">
          ${fxBtn('vn-live', 'car', 'GrabCar • 51G-123.45', 'Live plate + ETA 4p', '#00B14F', r.activeItems.vn_live?.kind === 'grab', 'grab')}
          ${fxBtn('vn-live', 'car', 'Xanh SM • 51K-889.20', 'VinFast VF e34 • ETA 3p', '#00BFA5', r.activeItems.vn_live?.kind === 'xanhsm', 'xanhsm')}
          ${fxBtn('vn-live', 'delivery', 'ShopeeFood Delivery', 'Progress bar • ETA 7p', '#EE4D2D', r.activeItems.vn_live?.kind === 'shopeefood', 'shopeefood')}
          ${fxBtn('vn-split', 'layers', 'Split: Grab + Vinyl', 'VN Live + Spotify bubble', pal.z7, isSplit && !!r.activeItems.vn_live)}
          ${fxBtn('smart-otp', 'otp', 'Smart OTP Pill (1-Tap)', 'VietinBank • Copy 6 digits', pal.z6, !!r.transientItem?.otpCode && !r.isExpanded, '0')}
          ${fxBtn('smart-otp', 'copy', 'Smart OTP Expanded', 'Sensitive clipboard copy', pal.z6, !!r.transientItem?.otpCode && r.isExpanded, '1')}
        </div>
      </div>

      <!-- 1. Idle Pill & Privacy -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGroupIdle)}</div>
        <div class="fx-grid">
          ${fxBtn('idle-blank', 'visibility', 'Idle Pill (AMOLED)', 'Minimal cutout pill', pal.z7, d.displayMode === 'ALWAYS_ON_PILL' && !p.showNetworkSpeedOnIdlePill)}
          ${fxBtn('idle-mode', 'wifi', s.idleModeNet + ' + Battery', 'Idle Info Mode 1', pal.z1, p.showNetworkSpeedOnIdlePill && p.idlePillInfoMode === 0, 0)}
          ${fxBtn('idle-mode', 'sunny', s.idleModeWeather + ' + Battery', 'Idle Info Mode 2', pal.z8, p.showNetworkSpeedOnIdlePill && p.idlePillInfoMode === 1, 1)}
          ${fxBtn('idle-mode', 'clock', s.idleModeClock + ' + Battery', 'Idle Info Mode 3', pal.z4, p.showNetworkSpeedOnIdlePill && p.idlePillInfoMode === 2, 2)}
          ${fxBtn('toggle-cam', 'camera', 'Camera Glow Dot', 'Green privacy halo', pal.z6, r.isCameraInUse)}
          ${fxBtn('toggle-mic', 'mic', 'Mic Glow Dot', 'Amber privacy halo', pal.z8, r.isMicInUse)}
          ${fxBtn('toggle-ghost', 'visibilityOff', 'Ghost Mode', p.ghostModeEnabled ? 'FLAG_SECURE ON' : 'FLAG_SECURE OFF', pal.z7, p.ghostModeEnabled)}
          ${fxBtn('test-shot', 'screenshot', 'Test Screenshot', 'Verify Ghost Mode', pal.z1, false)}
        </div>
      </div>

      <!-- 2. Music Studio & Multitasking Split -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGroupMedia)}</div>
        <div class="fx-grid">
          ${fxBtn('media-session', 'music', 'Spotify (Album Glow)', 'Dynamic cover colors', '#8FD3FE', isMedia && r.selectedSessionIdx === 0 && !r.isExpanded, 0)}
          ${fxBtn('media-session', 'music', 'YT Music (Sunset)', 'Warm synthwave glow', '#FFD08E', isMedia && r.selectedSessionIdx === 1, 1)}
          ${fxBtn('media-session', 'music', 'Local Audio (Grayscale)', 'No-art grayscale fallback', pal.z6, isMedia && r.selectedSessionIdx === 2, 2)}
          ${fxBtn('media-lyrics', 'lyrics', 'Live Synced Lyrics', '1L/2L • 3-line wrap • ±0.5s', pal.z2, r.isLyricsEnabled)}
          ${fxBtn('media-queue', 'queue', 'Interactive Play Queue', 'Jump tracks in Island', pal.z4, r.isQueueOpen)}
          ${fxBtn('media-sleep', 'bedtime', 'Sleep Timer (5s Fade)', 'Off • End • 15/30/45m', pal.z7, r.isSleepTimerMenuOpen || r.sleepTimerMode !== 'OFF')}
          ${fxBtn('split-pomo', 'layers', 'Split: Pomodoro + Vinyl', 'Spinning album bubble', pal.z7, isSplit && r.activeItems.timer?.isPomodoro)}
          ${fxBtn('split-timer', 'layers', 'Split: Timer + Vinyl', 'Metaball dual bridge', pal.z4, isSplit && !r.activeItems.timer?.isPomodoro)}
          ${fxBtn('flip-bubble', 'swap', 'Flip Bubble Side', p.calibration.home.splitBubbleOnLeft ? 'Currently Left' : 'Currently Right', pal.z7, p.calibration.home.splitBubbleOnLeft)}
          ${fxBtn('media-close', 'close', 'Close Media Player', 'Stop & dismiss cleanly', pal.z9, false)}
        </div>
      </div>

      <!-- 3. P0 Priority: Calls & Ringing Alarm -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGroupP0)}</div>
        <div class="fx-grid">
          ${fxBtn('call-in', 'call', 'Incoming Call (P0)', 'Answer & Decline pill', pal.z6, r.transientItem?.type === 'call')}
          ${fxBtn('call-meet', 'call', 'Google Meet (Expanded)', 'Return • Mute • End', pal.z6, !!r.activeItems.call)}
          ${fxBtn('alarm-ring', 'alarm', 'Ringing Alarm (P0)', 'Radar • Snooze • Swipe', pal.z8, !!r.activeItems.alarm)}
          ${fxBtn('alarm-compact', 'alarm', 'Alarm Compact Pill', 'Swinging bell preview', pal.z8, !!r.activeItems.alarm && !r.isExpanded)}
        </div>
      </div>

      <!-- 4. Smart Notifications & Masking -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGroupNotif)}</div>
        <div class="fx-grid">
          ${fxBtn('notif-compact', 'chat', 'Message Alert Pill', 'Transient popup', pal.z5, r.transientItem?.type === 'notification' && !r.isExpanded)}
          ${fxBtn('notif-reply', 'reply', 'Expanded + Quick Reply', 'Floating PiP • Swipe dismiss', pal.z5, r.transientItem?.type === 'notification' && r.isExpanded && !r.transientItem.forceMaskAlways)}
          ${fxBtn('notif-lock', 'lock', 'Lockscreen Masked', 'Hides sender & body', pal.z3, r.isLocked && r.transientItem?.type === 'notification')}
          ${fxBtn('notif-applock', 'shield', 'App-Lock Masked', 'VietinBank OTP protected', pal.z9, !!r.transientItem?.forceMaskAlways)}
        </div>
      </div>

      <!-- 5. P2 Live Activities -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGroupLive)}</div>
        <div class="fx-grid">
          ${fxBtn('pomo-focus', 'pomo', 'Pomodoro Focus (25/5)', 'Focus Mute + Stats', pal.z4, r.activeItems.timer?.kind === 'POMODORO_FOCUS')}
          ${fxBtn('pomo-break', 'cafe', 'Pomodoro Break (5m)', 'Green rest accent', pal.z6, r.activeItems.timer?.kind === 'POMODORO_BREAK')}
          ${fxBtn('timer-5m', 'hourglass', 'Countdown Timer 5m', 'Pause • +1m • Stop', pal.z4, r.activeItems.timer?.kind === 'COUNTDOWN')}
          ${fxBtn('stopwatch', 'timer', 'Stopwatch', 'Tabular elapsed tnum', pal.z4, r.activeItems.timer?.kind === 'STOPWATCH')}
          ${fxBtn('recorder', 'mic', 'Voice Recorder', 'Live mic elapsed', pal.z8, r.activeItems.timer?.kind === 'RECORDER')}
          ${fxBtn('maps-nav', 'nav', 'Google Maps Nav', 'Click to cycle turns', pal.z6, !!r.activeItems.nav)}
          ${fxBtn('dl-prog', 'download', 'Download Progress', 'Bobbing icon + ring %', pal.z2, r.activeItems.download && !r.activeItems.download.isUploading)}
          ${fxBtn('ul-prog', 'upload', 'Upload Progress', 'Drive 4K upload ring', pal.z6, r.activeItems.download && r.activeItems.download.isUploading)}
        </div>
      </div>

      <!-- 6. P1 System Alerts -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGroupSys)}</div>
        <div class="fx-grid">
          ${fxBtn('sys-unlock', 'lockOpen', 'Unlock Morph', 'Lock → Check spring', pal.z1, r.transientItem?.type === 'unlock')}
          ${fxBtn('sys-vooc', 'bolt', 'OPPO SuperVOOC 80W', 'Handshake watt ring', pal.z6, r.transientItem?.type === 'charging' && !r.transientItem.isLimitAlert)}
          ${fxBtn('sys-charge-lim', 'batteryCharging', 'Charge Limit (' + (p.chargeLimitAlertPct || 85) + '%)', 'Battery health alert', pal.z6, !!r.transientItem?.isLimitAlert)}
          ${fxBtn('sys-bt', 'headphones', 'Bluetooth Earbuds', 'Enco Air4 Pro 92%', pal.z2, r.transientItem?.type === 'bluetooth')}
          ${fxBtn('wallet-ready', 'contactless', 'Wallet NFC Ready', 'Pulsing radar waves', pal.z1, r.transientItem?.type === 'wallet' && r.transientItem.isProcessing)}
          ${fxBtn('wallet-transit', 'contactless', 'Bus T10 Transit 0đ', 'Radar → Green tick', pal.z6, r.transientItem?.type === 'wallet' && r.transientItem.isTransitTap && !r.transientItem.isProcessing)}
          ${fxBtn('wallet-receipt', 'creditCard', 'Wallet Receipt $6.45', 'Starbucks Visa tap', pal.z6, r.transientItem?.type === 'wallet' && !r.transientItem.isTransitTap)}
          ${fxBtn('ringer-norm', 'notifActive', 'Ringer: Normal', 'Ring On pill', pal.z1, r.transientItem?.mode === 'NORMAL')}
          ${fxBtn('ringer-vib', 'vibration', 'Ringer: Vibrate', 'Amber vibrate pill', pal.z3, r.transientItem?.mode === 'VIBRATE')}
          ${fxBtn('ringer-sil', 'notifOff', 'Ringer: Silent', 'Muted red pill', pal.z9, r.transientItem?.mode === 'SILENT')}
        </div>
      </div>

      <!-- 7. Quick Panel 3 Pages & ALL 9 Dialogs -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGroupQuick)}</div>
        <div class="fx-grid">
          ${fxBtn('qp-0', 'tune', 'Quick Panel: Controls', '4 Tiles • Torch • Study Pin', pal.z1, r.isQuickActionsOpen && r.quickActionsPage === 0)}
          ${fxBtn('qp-0-torch', 'torchOn', '4-Level Torch Stepper', 'Off • 1 • 2 • 3 • 4', pal.z3, r.isQuickActionsOpen && r.isTorchOn)}
          ${fxBtn('qp-1', 'apps', 'Quick Panel: Apps', '8 Favorite Apps Dock', pal.z1, r.isQuickActionsOpen && r.quickActionsPage === 1)}
          ${fxBtn('qp-2-day', 'calendar', 'Calendar: Today + ≤2h', 'ISO Week + Countdown', pal.z4, r.isQuickActionsOpen && r.quickActionsPage === 2 && !r.calendarWeekMode)}
          ${fxBtn('qp-2-week', 'calendar', 'Calendar: Week / Next', 'This Week ↔ Next Week', pal.z4, r.isQuickActionsOpen && r.quickActionsPage === 2 && r.calendarWeekMode)}
          ${fxBtn('dlg-open', 'add', 'Dialog 1: + Exam Creator', '3-item AMOLED card', pal.z4, DI.state.activeDialog === 'calendarAdd', 'calendarAdd')}
          ${fxBtn('dlg-open', 'alarm', 'Dialog 2: Alarm Manager', 'Repeat • Ringtone • Test', pal.z8, DI.state.activeDialog === 'alarmManager', 'alarmManager')}
          ${fxBtn('dlg-open', 'sparkle', 'Dialog 3: Onboarding', '3-step first-launch wizard', pal.z1, DI.state.activeDialog === 'onboarding', 'onboarding')}
          ${fxBtn('dlg-open', 'widgets', 'Dialog 4: 4/9 Quick Tiles', 'Banking-Safe auto-fallback', pal.z4, DI.state.activeDialog === 'quickControls', 'quickControls')}
          ${fxBtn('dlg-open', 'apps', 'Dialog 5: Quick Apps (8)', 'Searchable app picker', pal.z1, DI.state.activeDialog === 'quickApps', 'quickApps')}
          ${fxBtn('dlg-open', 'notifActive', 'Dialog 6: Allowlist Apps', 'Smart notification filter', pal.z5, DI.state.activeDialog === 'allowedNotifs', 'allowedNotifs')}
          ${fxBtn('dlg-open', 'pip', 'Dialog 7: Floating Apps', 'ColorOS windowingMode=100', pal.z5, DI.state.activeDialog === 'floatingApps', 'floatingApps')}
          ${fxBtn('dlg-open', 'block', 'Dialog 8: Per-App Rules', 'Hide • Mute • Lock mask', pal.z9, DI.state.activeDialog === 'appRules', 'appRules')}
          ${fxBtn('dlg-open', 'location', 'Dialog 9: Weather City', 'Passive GPS + 6 cities', pal.z8, DI.state.activeDialog === 'weatherCity', 'weatherCity')}
        </div>
      </div>
    `;
  }

  function renderThemeLabTab(s, pal, ovlPal, p) {
    const st = DI.state;
    const packNames = {
      CATPPUCCIN: [s.colorPackCatppuccin, s.colorPackCatppuccinSub],
      PASTEL_OCEAN: [s.colorPackPastelOcean, s.colorPackPastelOceanSub],
      ROSE_PINE: [s.colorPackRosePine, s.colorPackRosePineSub],
      NORD_ARCTIC: [s.colorPackNord, s.colorPackNordSub],
      MATCHA_SAGE: [s.colorPackMatcha, s.colorPackMatchaSub],
      GRAPHITE_PRO: [s.colorPackGraphite, s.colorPackGraphiteSub]
    };

    return `
      <!-- 1. Official 6 Color Packs -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stColorPacksTitle)}</div>
        <div class="st-pack-grid">
          ${DI.themes.PACK_ORDER.map(key => {
            const dPal = DI.themes.resolveAppPalette(key, 0, null);
            const lPal = DI.themes.resolveAppPalette(key, 1, null);
            const sel = p.appColorPack === key && !st.customColorOverrides;
            return `<button type="button" class="st-pack-card ${sel ? 'on' : ''}" data-stact="pick-pack" data-val="${key}">
              <div class="c-row between"><strong>${esc(packNames[key][0])}</strong><span class="st-pack-badge">${sel ? 'Active' : '9 Zones'}</span></div>
              <div class="st-pack-sub">${esc(packNames[key][1])}</div>
              <div class="st-pack-bar">
                ${[dPal.z1, dPal.z2, dPal.z3, dPal.z4, dPal.z5, dPal.z6, dPal.z7, dPal.z8, dPal.z9].map(c => `<i style="background:${c};"></i>`).join('')}
              </div>
              <div class="st-pack-bar light">
                ${[lPal.z1, lPal.z2, lPal.z3, lPal.z4, lPal.z5, lPal.z6, lPal.z7, lPal.z8, lPal.z9].map(c => `<i style="background:${c};"></i>`).join('')}
              </div>
            </button>`;
          }).join('')}
        </div>
      </div>

      <!-- 2. Live 9-Zone Semantic Map -->
      <div class="st-group">
        <div class="c-row between">
          <div class="st-group-title" style="margin:0;">${esc(s.stZoneMapTitle)}</div>
          <span class="c-desc">App (${pal.isDark ? 'Dark' : 'Light'}) / Island AMOLED</span>
        </div>
        <div class="zone-grid">
          ${DI.themes.ZONE_META.map(zm => `
            <label class="zone-card" title="Click color square to customize ${zm.code} in Preview Lab">
              <div class="zone-top">
                <input type="color" class="zone-color-input" value="${ovlPal[zm.key]}" data-zcolor="${zm.key}" />
                <div><strong>${zm.code} ${zm.name}</strong><code class="tnum">${ovlPal[zm.key].toUpperCase()}</code></div>
              </div>
              <div class="zone-role">${esc(zm.role)}</div>
            </label>
          `).join('')}
        </div>
      </div>

      <!-- 3. Custom Color Lab Presets (Sandbox) -->
      <div class="st-group">
        <div class="c-row between">
          <div class="st-group-title" style="margin:0;">${esc(s.stColorLabTitle)}</div>
          ${st.customColorOverrides ? `<button type="button" class="c-text-btn strong" data-stact="reset-custom-colors">${esc(s.stColorLabReset)}</button>` : ''}
        </div>
        <div class="lab-preset-row">
          ${DI.themes.LAB_COLOR_PRESETS.map(lp => `
            <button type="button" class="lab-preset-chip" data-stact="lab-preset" data-val="${lp.key}">
              <span class="lab-dots">${[lp.overrides.z1, lp.overrides.z4, lp.overrides.z6, lp.overrides.z8].map(c => `<i style="background:${c};"></i>`).join('')}</span>
              <span>${esc(lp.name)}</span>
            </button>
          `).join('')}
        </div>
      </div>

      <!-- 4. Typography Showcase (3 Official Bundled + 4 Lab Extra Fonts) -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stFontsTitle)}</div>
        <div class="font-grid">
          ${DI.themes.FONTS.map(f => {
            const sel = p.appFontPreset === f.key;
            return `<button type="button" class="font-card ${sel ? 'on' : ''}" data-stact="pick-font" data-val="${f.key}" style="font-family:${f.stack};">
              <div class="c-row between">
                <strong>${esc(f.label)}</strong>
                <span class="font-tag ${f.official ? 'off' : 'lab'}">${esc(f.badge)}</span>
              </div>
              <div class="font-sample">Tiếng Việt • ÄÖÜß • <span class="tnum">08:36 80W 92%</span></div>
            </button>`;
          }).join('')}
        </div>
      </div>

      <!-- 5. Live Typography & Diacritics Specimen -->
      <div class="st-group">
        <div class="st-group-title">${esc(s.stFontSpecimenTitle)}</div>
        <div class="specimen-card">
          <div class="specimen-big tnum">08:36 • 24:59 • 80W • 92% • T50 / KW50</div>
          <div class="specimen-line"><strong>VI:</strong> Thi cuối kỳ Giải tích 2 — Phòng B4-302 • Tiếng Việt dấu tầng rõ nét (ấ ệ ỗ ữ ệ)</div>
          <div class="specimen-line"><strong>DE:</strong> Prüfungsplan • Übungen für Straßenbahn &amp; Öffnungszeiten (Ä Ö Ü ß)</div>
          <div class="specimen-line"><strong>EN:</strong> Banking-Safe Dual-Mode • Fluid Silk 120Hz Dynamic Island Overlay</div>
        </div>
      </div>
    `;
  }

  function renderGesturesTab(s, pal, st) {
    const p = st.prefs;
    const d = st.computeDisplay();
    const prof = st.runtime.isLocked ? p.calibration.lock : p.calibration.home;

    return `
      <div class="st-group">
        <div class="st-group-title">${esc(s.stGestureLabTitle)}</div>
        <div class="fx-grid">
          ${fxBtn('gest-tap', 'touch', 'Short Tap', p.iosGestureMode ? 'iOS: Open App' : 'Default: Expand / Quick', pal.z1, false)}
          ${fxBtn('gest-long', 'touch', 'Long Press (or Right-Click)', p.iosGestureMode ? 'iOS: Expand Panel' : 'Default: Open Settings', pal.z7, false)}
          ${fxBtn('gest-down', 'expandMore', 'Swipe Down', 'Expand Pill / Open Quick', pal.z4, false)}
          ${fxBtn('gest-up', 'expandLess', 'Swipe Up', 'Collapse Panel cleanly', pal.z4, false)}
          ${fxBtn('gest-left', 'chevLeft', 'Swipe Left', 'Carousel Next / Dismiss / Bubble', pal.z6, false)}
          ${fxBtn('gest-right', 'chevRight', 'Swipe Right', 'Carousel Prev / Dismiss / Swap', pal.z6, false)}
          ${fxBtn('gest-ios', 'tune', 'iOS Gesture Mode', p.iosGestureMode ? 'Currently ON' : 'Currently OFF', pal.z7, p.iosGestureMode)}
          ${fxBtn('gest-bubble', 'layers', 'Tap Split Bubble', 'Promote secondary & expand', pal.z7, false)}
        </div>
      </div>

      <div class="st-group">
        <div class="st-group-title">Spring Physics Quick Compare (120Hz)</div>
        <div class="c-row gap8">
          ${[
            ['Fluid Silk', '0.96 • 460', 0.96, 460, p.calibration.springDamping >= 0.94 && p.calibration.springStiffness <= 520],
            ['Snappy', '0.98 • 660', 0.98, 660, p.calibration.springDamping >= 0.95 && p.calibration.springStiffness > 560],
            ['Gentle Elastic', '0.86 • 440', 0.86, 440, p.calibration.springDamping < 0.92]
          ].map(([name, vals, dm, kf, on]) => `
            <button type="button" class="c-spring-card flex1 ${on ? 'on' : ''}" style="--sp-c:${pal.z7};" data-stact="spring-preset" data-val="${dm},${kf}">
              ${DI.companion.springCurveSvg(dm, kf, on ? pal.z7 : pal.textSecondary)}
              <strong>${name}</strong><span class="tnum">${vals}</span>
            </button>
          `).join('')}
        </div>
      </div>

      <div class="st-group">
        <div class="st-group-title">${esc(s.stTelemetryTitle)}</div>
        <div class="telemetry-table tnum">
          <div><span>Display Mode</span><strong>${esc(d.displayMode)}</strong></div>
          <div><span>Coordinator Reason</span><strong>${esc(d.reason)}</strong></div>
          <div><span>Primary Item</span><strong>${esc(d.primary ? `${d.primary.type} (P${d.primary.priority})` : 'None (Idle)')}</strong></div>
          <div><span>Secondary Bubble</span><strong>${esc(d.secondary ? `${d.secondary.type} (${prof.splitBubbleOnLeft ? 'Left' : 'Right'})` : 'None')}</strong></div>
          <div><span>Overlay Host</span><strong>${p.overlayHostMode === 0 ? 'TYPE_APPLICATION_OVERLAY (0 Acc)' : 'AccessibilityService (Full)'}</strong></div>
          <div><span>Active Profile</span><strong>${st.runtime.isLocked ? 'Lock Screen' : 'Home Screen'} (${Math.round(prof.idleWidthDp)}→${Math.round(prof.expandedWidthDp)} dp)</strong></div>
          <div><span>Active Color Pack</span><strong>${esc(p.appColorPack)}${st.customColorOverrides ? ' + Custom Lab' : ''}</strong></div>
          <div><span>Active Typography</span><strong>${esc(DI.themes.getFontSpec(p.appFontPreset).label)} (tnum)</strong></div>
          <div><span>Active Language</span><strong>${esc(p.appLanguage)}</strong></div>
          <div><span>Ghost Mode (FLAG_SECURE)</span><strong>${p.ghostModeEnabled ? 'ENABLED' : 'OFF'}</strong></div>
        </div>
      </div>
    `;
  }

  function bindStudioEvents() {
    studioBound = true;
    const col = document.querySelector('.studio-col');
    if (!col) return;

    col.addEventListener('click', (e) => {
      const tabBtn = e.target.closest('[data-sttab]');
      if (tabBtn) {
        DI.state.studioTab = tabBtn.dataset.sttab;
        renderStudio();
        return;
      }
      const btn = e.target.closest('[data-stact]');
      if (!btn) return;
      const st = DI.state;
      const p = st.prefs;
      const r = st.runtime;
      const act = btn.dataset.stact;
      const val = btn.dataset.val;

      // Make sure master is enabled & clear lingering P0 demo alarm so every Studio button previews instantly in 1 click
      if (!['toggle-ghost', 'test-shot', 'pick-pack', 'pick-font', 'lab-preset', 'reset-custom-colors', 'v5-tab', 'v5-motion', 'v5-zonemap', 'v5-theme-toggle'].includes(act)) {
        p.masterEnabled = true;
        r.isBankingPaused = false;
        r.isLandscape = false;
        if (!['alarm-ring', 'alarm-compact', 'gest-tap', 'gest-long', 'gest-down', 'gest-up', 'gest-left', 'gest-right'].includes(act)) {
          delete r.activeItems.alarm;
        }
        if (!['notif-lock'].includes(act)) r.isLocked = false;
      }

      switch (act) {
        case 'v5-tab':
          if (st.viewport === 'top') st.viewport = 'full';
          if (val === '2') st.styleSubTab = 0;
          st.collapse(false);
          st.openCompanionApp(parseInt(val, 10));
          break;
        case 'v5-motion':
          if (st.viewport === 'top') st.viewport = 'full';
          st.styleSubTab = 2;
          st.collapse(false);
          st.openCompanionApp(2);
          break;
        case 'v5-zonemap':
          if (st.viewport === 'top') st.viewport = 'full';
          st.showZoneMap = true;
          st.collapse(false);
          st.openCompanionApp(3);
          break;
        case 'v5-theme-toggle':
          p.appThemeMode = p.appThemeMode === 1 ? 0 : 1;
          st.emit('all');
          break;
        case 'vn-live':
          st.triggerVnLiveActivity(val, true);
          break;
        case 'vn-split':
          st.runtime.minimizedSingleToBubbleId = null;
          st.runtime.transientItem = null;
          st.runtime.isQuickActionsOpen = false;
          st.runtime.isExpanded = false;
          st.prefs.splitIslandEnabled = true;
          st.ensureMedia(0, false);
          st.triggerVnLiveActivity('grab', false);
          break;
        case 'smart-otp':
          st.triggerSmartOtp(val === '1');
          break;
        case 'idle-blank':
          r.activeItems = {}; r.transientItem = null; r.isExpanded = false; r.isQuickActionsOpen = false;
          p.alwaysOnPill = true; p.showNetworkSpeedOnIdlePill = false; st.emit('all'); break;
        case 'idle-mode':
          r.activeItems = {}; r.transientItem = null; r.isExpanded = false; r.isQuickActionsOpen = false;
          p.alwaysOnPill = true; p.showNetworkSpeedOnIdlePill = true; p.idlePillInfoMode = parseInt(val, 10); st.emit('all'); break;
        case 'toggle-cam': r.isCameraInUse = !r.isCameraInUse; p.privacyIndicatorsEnabled = true; st.emit('all'); break;
        case 'toggle-mic': r.isMicInUse = !r.isMicInUse; p.privacyIndicatorsEnabled = true; st.emit('all'); break;
        case 'toggle-ghost': p.ghostModeEnabled = !p.ghostModeEnabled; st.showToast(p.ghostModeEnabled ? 'Ghost Mode ON (FLAG_SECURE)' : 'Ghost Mode OFF'); st.emit('all'); break;
        case 'test-shot': st.triggerScreenshotTest(); break;
        case 'media-session': st.ensureMedia(parseInt(val, 10), parseInt(val, 10) !== 0); break;
        case 'media-lyrics':
          st.ensureMedia(r.selectedSessionIdx === 2 ? 0 : r.selectedSessionIdx, true);
          r.isLyricsEnabled = true; r.isQueueOpen = false; r.isSleepTimerMenuOpen = false; st.emit('all'); break;
        case 'media-queue':
          st.ensureMedia(r.selectedSessionIdx, true);
          r.isQueueOpen = true; r.isLyricsEnabled = false; r.isSleepTimerMenuOpen = false; st.emit('all'); break;
        case 'media-sleep':
          st.ensureMedia(r.selectedSessionIdx, true);
          r.isSleepTimerMenuOpen = true; r.isLyricsEnabled = false; r.isQueueOpen = false; st.emit('all'); break;
        case 'split-pomo': st.triggerSplitIsland(true); break;
        case 'split-timer': st.triggerSplitIsland(false); break;
        case 'flip-bubble':
          p.calibration.home.splitBubbleOnLeft = !p.calibration.home.splitBubbleOnLeft;
          p.calibration.lock.splitBubbleOnLeft = p.calibration.home.splitBubbleOnLeft;
          st.triggerSplitIsland(false); break;
        case 'media-close': st.closeActiveMediaPlayer(); break;
        case 'call-in': st.triggerCall(true, true); break;
        case 'call-meet': st.triggerCall(false, true); break;
        case 'alarm-ring': st.triggerAlarmRinging(); break;
        case 'alarm-compact': st.triggerAlarmRinging(); r.isExpanded = false; st.emit('all'); break;
        case 'notif-compact': st.triggerNotification('normal', false); break;
        case 'notif-reply': st.triggerNotification('normal', true); r.isReplyInputOpen = true; st.emit('all'); break;
        case 'notif-lock': st.triggerNotification('lockscreen', true); break;
        case 'notif-applock': st.triggerNotification('applock', true); break;
        case 'pomo-focus': st.startPomodoro(p.pomodoroFocusMin, p.pomodoroBreakMin, 'focus'); r.isExpanded = true; st.emit('all'); break;
        case 'pomo-break': st.startPomodoro(p.pomodoroFocusMin, p.pomodoroBreakMin, 'break'); r.isExpanded = true; st.emit('all'); break;
        case 'timer-5m': st.startTimer('COUNTDOWN', 5); r.isExpanded = true; st.emit('all'); break;
        case 'stopwatch': st.startTimer('STOPWATCH'); r.isExpanded = true; st.emit('all'); break;
        case 'recorder': st.startTimer('RECORDER'); r.isExpanded = true; st.emit('all'); break;
        case 'maps-nav': st.toggleNavigation(true); r.isExpanded = true; st.emit('all'); break;
        case 'dl-prog': st.toggleDownload(false); r.isExpanded = true; st.emit('all'); break;
        case 'ul-prog': st.toggleDownload(true); r.isExpanded = true; st.emit('all'); break;
        case 'sys-unlock': st.triggerUnlock(); break;
        case 'sys-vooc': st.triggerSuperVooc(78); break;
        case 'sys-charge-lim': st.triggerChargeLimitAlert(); break;
        case 'sys-bt': st.triggerBluetooth(false); break;
        case 'wallet-ready': st.triggerWallet('ready'); break;
        case 'wallet-transit': st.triggerWallet('transit'); break;
        case 'wallet-receipt': st.triggerWallet('receipt'); break;
        case 'ringer-norm': st.triggerRinger('NORMAL'); break;
        case 'ringer-vib': st.triggerRinger('VIBRATE'); break;
        case 'ringer-sil': st.triggerRinger('SILENT'); break;
        case 'qp-0': st.openQuickActions(0); break;
        case 'qp-0-torch': r.isTorchOn = true; st.openQuickActions(0); break;
        case 'qp-1': st.openQuickActions(1); break;
        case 'qp-2-day': r.calendarWeekMode = false; st.openQuickActions(2); break;
        case 'qp-2-week': r.calendarWeekMode = true; r.calendarWeekOffset = r.calendarWeekOffset === 0 ? 1 : 0; st.openQuickActions(2); break;
        case 'dlg-open':
          if (st.viewport === 'top') st.viewport = 'full';
          st.collapse(false);
          DI.companion.openPreparedDialog(val);
          break;
        case 'pick-pack': p.appColorPack = val; st.customColorOverrides = null; st.emit('all'); break;
        case 'pick-font': p.appFontPreset = val; st.emit('all'); break;
        case 'lab-preset': {
          const pr = DI.themes.LAB_COLOR_PRESETS.find(x => x.key === val);
          if (pr) { st.customColorOverrides = { ...pr.overrides }; st.showToast(`Applied Lab Palette: ${pr.name}`); st.emit('all'); }
          break;
        }
        case 'reset-custom-colors': st.customColorOverrides = null; st.showToast('Restored official Color Pack tokens'); st.emit('all'); break;
        case 'gest-tap': st.onShortTap(); break;
        case 'gest-long': st.onLongPress(); break;
        case 'gest-down': st.onSwipeDown(); break;
        case 'gest-up': st.onSwipeUp(); break;
        case 'gest-left': st.onHorizontalSwipe(-90); break;
        case 'gest-right': st.onHorizontalSwipe(90); break;
        case 'gest-ios': p.iosGestureMode = !p.iosGestureMode; st.emit('all'); break;
        case 'gest-bubble': st.onSecondaryBubbleTap(); break;
        case 'spring-preset': {
          const [dm, kf] = val.split(',').map(Number);
          p.calibration.springDamping = dm; p.calibration.springStiffness = kf;
          st.showToast(`Physics: Damping ${dm} • Stiffness ${kf}`);
          st.emit('all');
          break;
        }
      }
    });

    // Live Custom 9-Zone Color Pickers!
    col.addEventListener('input', (e) => {
      const inp = e.target.closest('[data-zcolor]');
      if (!inp) return;
      const st = DI.state;
      const key = inp.dataset.zcolor;
      if (!st.customColorOverrides) st.customColorOverrides = {};
      st.customColorOverrides[key] = inp.value;
      const codeEl = inp.closest('.zone-top')?.querySelector('code');
      if (codeEl) codeEl.textContent = inp.value.toUpperCase();
      // Apply vars & overlay live without resetting color picker popup!
      const appPal = DI.themes.resolveAppPalette(st.prefs.appColorPack, st.prefs.appThemeMode, st.customColorOverrides);
      const ovlPal = DI.themes.resolveOverlayPalette(st.prefs.appColorPack, st.customColorOverrides);
      DI.themes.applyThemeCssVars(appPal, ovlPal, st.prefs.appFontPreset);
      DI.overlay.render();
      DI.companion.render();
    });
  }

  DI.studio = {
    render() {
      renderContextBar();
      renderTelemetryBar();
      renderStudio();
    },
    renderTelemetryBar
  };
})();
