/* Dynamic Island v4.4.4 — Full 4-Tab Companion App, All 9 Dialogs, Lockscreen, Bank App & ColorOS QS Shade */
(function () {
  const DI = (window.DI = window.DI || {});

  const esc = s => String(s == null ? '' : s)
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

  let companionBound = false;
  let dialogBound = false;
  let envBound = false;

  // Ephemeral form drafts for interactive dialogs (preserved across live ticks)
  const drafts = {
    cal: { id: 0, title: '', location: '', dateIso: DI.util.toIsoDate(new Date()), startMin: 450, durMin: 90, repeat: 'NONE', colorZone: 0 },
    alarm: { editing: false, id: 0, label: '', hour: 6, minute: 30, repeatMask: 0, ringtone: 'ColorOS Morning Breeze', vibrate: true },
    qcSlots: [],
    searchQuery: '',
    pomoFocus: 25,
    pomoBreak: 5
  };

  function appPalette() {
    const st = DI.state;
    return DI.themes.resolveAppPalette(st.prefs.appColorPack, st.prefs.appThemeMode, st.customColorOverrides);
  }

  // --- 1. Home Wallpaper Lower Dock + Lockscreen + Banking/Game Sim + ColorOS QS Shade ---
  function renderPhoneEnvironment() {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const s = DI.i18n.t(p.appLanguage);
    const pal = appPalette();

    // Wallpaper mode (fullScreen.jpg vs clean wallpaper.jpg) & Interactive Hotspots over real OPPO icons!
    const wallLayer = document.getElementById('wallpaper-layer');
    if (wallLayer) {
      wallLayer.setAttribute('data-wall', st.phoneScreenMode === 'cleanWall' ? 'clean' : 'full');
    }

    const hotspots = document.getElementById('home-hotspots');
    if (hotspots) {
      const vi = p.appLanguage === 'vi';
      const de = p.appLanguage === 'de-DE';
      const tip = (e, v, d) => vi ? v : (de ? d : e);
      hotspots.innerHTML = [
        ['hs-maps', 'left:26px;top:348px;width:62px;height:72px;', tip('Google Maps Nav', 'Chỉ đường Google Maps', 'Google Maps Navi')],
        ['hs-social', 'left:26px;top:436px;width:62px;height:72px;', tip('Social Message Alert', 'Thử thông báo Mạng XH', 'Social-Nachricht')],
        ['hs-tools', 'left:26px;top:528px;width:62px;height:74px;', tip('Quick Controls Panel', 'Mở Bảng Điều Khiển', 'Schnellsteuerung')],
        ['open-bank', 'left:105px;top:528px;width:68px;height:74px;', tip('Banking-Safe Test', 'Thử App Ngân Hàng', 'Banking-Test')],
        ['open-game', 'left:189px;top:528px;width:66px;height:74px;', tip('Liên Quân (Hide Landscape)', 'Liên Quân (Tự ẩn ngang)', 'Spiel (Querformat)')],
        ['play-spotify', 'left:272px;top:528px;width:64px;height:74px;', tip('Spotify Music Studio', 'Mở Nhạc Spotify', 'Spotify Studio')],
        ['hs-messenger', 'left:26px;top:695px;width:62px;height:60px;', tip('Messenger Quick Reply', 'Tin nhắn + Trả lời nhanh', 'Messenger Antwort')],
        ['hs-tiktok', 'left:108px;top:695px;width:62px;height:60px;', tip('Floating Window Demo', 'Cửa sổ nổi TikTok', 'Schwebendes Fenster')],
        ['hs-chrome', 'left:190px;top:695px;width:62px;height:60px;', tip('Chrome Download Ring', 'Tải file Chrome (%)', 'Chrome Download')],
        ['open-app', 'left:272px;top:695px;width:62px;height:60px;', tip('Open Dynamic Island App', 'Mở App Dynamic Island', 'Island-App öffnen')]
      ].map(([act, sty, lbl]) => `
        <button type="button" class="hs-btn" style="${sty}" data-env="${act}" aria-label="${esc(lbl)}">
          <span class="hs-tip">${esc(lbl)}</span>
        </button>
      `).join('');
    }

    // Companion App visibility
    const appLayer = document.getElementById('companion-app-layer');
    if (appLayer) {
      appLayer.classList.toggle('hidden', st.phoneScreenMode !== 'app' || r.isLocked || st.viewport === 'top');
    }

    // Lockscreen overlay
    const lockLayer = document.getElementById('lockscreen-layer');
    if (lockLayer) {
      lockLayer.classList.toggle('hidden', !r.isLocked);
      if (r.isLocked) {
        const now = new Date();
        const clk = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
        const accNote = (p.overlayHostMode === 0 && !st.perms.accessibility)
          ? (p.appLanguage === 'vi' ? 'Chế độ Banking-Safe: Island ẩn trên Màn khóa (bật Full Mode để hiện)' : 'Banking-Safe Mode: Island hidden on Lockscreen (switch to Full Mode to show)')
          : (p.maskSensitiveOnLockscreen ? s.sensitiveNotifLockedBody : 'Lockscreen Profile Active');
        lockLayer.innerHTML = `
          <div class="lock-clock-box">
            <div class="lock-time tnum">${clk}</div>
            <div class="lock-date">Thu, Dec 10 • Thu Duc 28°C</div>
            <div class="lock-note">${esc(accNote)}</div>
          </div>
          <div class="lock-actions">
            <button type="button" class="lock-mini-btn" data-env="lock-test-notif">${DI.icons.icon('chat', 14, '#FFF')} Test Masked Notif</button>
            <button type="button" class="lock-fp-btn" data-env="unlock-fp" title="Tap Fingerprint to Unlock (triggers Unlock Morph)">
              ${DI.icons.icon('fingerprint', 32, pal.z1)}
            </button>
            <div class="lock-fp-lbl">${p.appLanguage === 'vi' ? 'Chạm vân tay để Mở khóa' : 'Tap Fingerprint to Unlock'}</div>
          </div>
        `;
      }
    }

    // Simulated Banking App or Landscape Game Layer
    const simLayer = document.getElementById('sim-app-layer');
    if (simLayer) {
      const showSim = (st.phoneScreenMode === 'bank' || st.phoneScreenMode === 'game') && !r.isLocked && st.viewport === 'full';
      simLayer.classList.toggle('hidden', !showSim);
      if (showSim && st.phoneScreenMode === 'bank') {
        const safe = !st.perms.accessibility && !st.perms.usbDebuggingEnabled;
        simLayer.innerHTML = `
          <div class="sim-bank-screen">
            <div class="sim-bank-hdr">
              <div class="ov-row gap8">
                ${DI.icons.appBadgeHtml('com.vietinbank.ipay', 34, false)}
                <div><div style="font-weight:800;font-size:15px;">VietinBank iPay</div><div style="font-size:10.5px;opacity:0.75;">Banking Security Environment Check</div></div>
              </div>
              <button type="button" class="sim-close-btn" data-env="go-wallpaper">${DI.icons.icon('close', 16, '#FFF')}</button>
            </div>
            <div class="sim-bank-card ${safe ? 'safe' : 'warn'}">
              ${DI.icons.icon(safe ? 'shield' : 'warn', 26, safe ? '#A6E3A1' : '#F9E2AF')}
              <div>
                <div style="font-weight:800;font-size:13.5px;">${safe ? 'Banking-Safe Verified ✓' : 'Accessibility Detected!'}</div>
                <div style="font-size:11px;opacity:0.85;margin-top:3px;">
                  ${safe
                    ? (r.isBankingPaused
                      ? 'Overlay completely detached via WindowManager.removeView(). 100% clean!'
                      : 'Running TYPE_APPLICATION_OVERLAY with ZERO Accessibility Service. Banking apps launch smoothly!')
                    : 'Full Lockscreen Accessibility Service is ON. Switch to Banking-Safe or tap Disable Accessibility!'}
                </div>
              </div>
            </div>
            <div class="sim-bank-balance">
              <div style="font-size:11px;opacity:0.7;">Available Balance</div>
              <div class="tnum" style="font-size:24px;font-weight:800;margin-top:2px;">128,450,000 ₫</div>
            </div>
            <div class="sim-bank-btns">
              <button type="button" class="sim-act-btn" data-env="toggle-bank-pause">
                ${DI.icons.icon(r.isBankingPaused ? 'playCircle' : 'pauseCircle', 16, '#A6E3A1')}
                <span>${r.isBankingPaused ? s.resumeFromBankingBtn : s.pauseForBankingBtn}</span>
              </button>
              ${!safe ? `<button type="button" class="sim-act-btn warn" data-env="disable-acc-now">${DI.icons.icon('shield', 16, '#F9E2AF')}<span>Disable Accessibility (disableSelf)</span></button>` : ''}
              <button type="button" class="sim-act-btn" data-env="bank-test-otp">${DI.icons.icon('lock', 16, '#89B4FA')}<span>Simulate Masked Bank OTP Notif</span></button>
            </div>
          </div>
        `;
      } else if (showSim && st.phoneScreenMode === 'game') {
        simLayer.innerHTML = `
          <div class="sim-game-screen">
            <div class="sim-game-badge">${DI.icons.icon('gamepad', 22, '#F9E2AF')}<span>Liên Quân Mobile • Landscape Game Mode</span></div>
            <div style="font-size:11.5px;opacity:0.82;text-align:center;max-width:260px;line-height:1.45;">
              ${p.hideInLandscape
                ? 'Auto-Hide in Landscape & Per-App Blacklist active — Dynamic Island is cleanly hidden while gaming (P0 Incoming Calls still pass through!).'
                : 'Auto-Hide in Landscape is OFF — Island remains visible over gameplay.'}
            </div>
            <div class="ov-row gap8">
              <button type="button" class="sim-act-btn" data-env="toggle-hide-land">Hide in Landscape: ${p.hideInLandscape ? 'ON' : 'OFF'}</button>
              <button type="button" class="sim-act-btn" data-env="game-p0-call">Test P0 Incoming Call</button>
            </div>
            <button type="button" class="sim-act-btn" data-env="go-wallpaper">Exit Game</button>
          </div>
        `;
      }
    }

    // ColorOS Quick Settings Pull-Down Shade
    const qsLayer = document.getElementById('qs-shade-layer');
    if (qsLayer) {
      qsLayer.classList.toggle('hidden', !st.qsShadeOpen);
      if (st.qsShadeOpen) {
        const paused = r.isBankingPaused;
        const cd = paused && r.bankingResumeRemainingSec > 0
          ? `${String(Math.floor(r.bankingResumeRemainingSec / 60)).padStart(2, '0')}:${String(r.bankingResumeRemainingSec % 60).padStart(2, '0')}`
          : '';
        qsLayer.innerHTML = `
          <div class="qs-shade-panel">
            <div class="qs-hdr">
              <span>ColorOS 15 Quick Settings</span>
              <button type="button" class="sim-close-btn" data-env="close-qs">${DI.icons.icon('close', 15, '#FFF')}</button>
            </div>
            <div class="qs-grid">
              <button type="button" class="qs-tile wide ${!paused ? 'active' : ''}" data-env="toggle-bank-pause">
                ${DI.icons.icon(paused ? 'playCircle' : 'sparkle', 20, paused ? '#FFF' : pal.onPrimary)}
                <div>
                  <div class="qs-t-title">Dynamic Island</div>
                  <div class="qs-t-sub tnum">${paused ? (cd ? `Paused • Auto ${cd}` : 'Paused (removeView)') : 'Active • Tap to Pause'}</div>
                </div>
              </button>
              <button type="button" class="qs-tile active" data-env="qs-noop">${DI.icons.icon('wifi', 18, pal.onPrimary)}<span>Wi-Fi 6</span></button>
              <button type="button" class="qs-tile active" data-env="qs-bt">${DI.icons.icon('bluetooth', 18, pal.onPrimary)}<span>Enco Air4</span></button>
              <button type="button" class="qs-tile ${r.isTorchOn ? 'active' : ''}" data-env="qs-torch">${DI.icons.icon(r.isTorchOn ? 'torchOn' : 'torchOff', 18, r.isTorchOn ? pal.onPrimary : '#FFF')}<span>Torch</span></button>
              <button type="button" class="qs-tile" data-env="qs-ringer">${DI.icons.icon('notifOff', 18, '#FFF')}<span>Silent</span></button>
            </div>
          </div>
        `;
      }
    }

    // Brightness dimmer
    const dim = document.getElementById('brightness-dimmer');
    if (dim) dim.style.opacity = ((1 - r.brightnessFrac) * 0.58).toFixed(3);

    if (!envBound) bindEnvEvents();
  }

  // --- 2. Full 4-Tab Companion App (`MainScreen.kt`) ---
  function renderCompanionApp() {
    const shell = document.getElementById('companion-app-shell');
    if (!shell) return;
    const st = DI.state;
    const p = st.prefs;
    const s = DI.i18n.t(p.appLanguage);
    const pal = appPalette();

    // Preserve scroll position inside body
    const prevScroll = shell.querySelector('.comp-scroll')?.scrollTop || 0;
    const activeInputId = document.activeElement?.closest('#companion-app-shell')?.id || null;

    const tabTitles = [s.topBarHome, s.topBarFeatures, s.topBarAppearance, s.topBarSystem];
    let bodyHtml = '';
    if (st.appTab === 0) bodyHtml = renderHomeTab(s, pal);
    else if (st.appTab === 1) bodyHtml = renderFeaturesTab(s, pal);
    else if (st.appTab === 2) bodyHtml = renderAppearanceTab(s, pal);
    else bodyHtml = renderSystemTab(s, pal);

    shell.innerHTML = `
      <div class="comp-topbar">
        <div class="minw0 flex1">
          <div class="comp-title">${esc(tabTitles[st.appTab])}</div>
          <div class="comp-sub">OPPO A6 Pro 5G • 120Hz • v4.4.4</div>
        </div>
        <div class="comp-top-actions">
          <div class="comp-seg-mini">
            ${[[0, 'dark'], [1, 'light'], [2, 'brightAuto']].map(([m, ic]) =>
              `<button type="button" class="${p.appThemeMode === m ? 'on' : ''}" data-cact="set-theme" data-val="${m}">${DI.icons.icon(ic, 12, p.appThemeMode === m ? pal.onPrimary : pal.textSecondary)}</button>`
            ).join('')}
          </div>
          <div class="comp-seg-mini">
            ${[['en-US', 'EN'], ['vi', 'VI'], ['de-DE', 'DE']].map(([code, lbl]) =>
              `<button type="button" class="${p.appLanguage === code ? 'on' : ''}" data-cact="set-lang" data-val="${code}">${lbl}</button>`
            ).join('')}
          </div>
        </div>
      </div>

      <div class="comp-scroll">${bodyHtml}</div>

      <nav class="comp-navbar">
        ${[
          [0, 'home', s.tabHome],
          [1, 'widgets', s.tabFeatures],
          [2, 'tune', s.tabAppearance],
          [3, 'phone', s.tabSystem]
        ].map(([idx, ic, lbl]) => `
          <button type="button" class="comp-nav-item ${st.appTab === idx ? 'on' : ''}" data-cact="nav-tab" data-val="${idx}">
            <span class="comp-nav-pill">${DI.icons.icon(ic, 18, st.appTab === idx ? pal.z1 : pal.textSecondary)}</span>
            <span>${esc(lbl)}</span>
          </button>
        `).join('')}
      </nav>
    `;

    const sc = shell.querySelector('.comp-scroll');
    if (sc) sc.scrollTop = prevScroll;
    if (activeInputId) document.getElementById(activeInputId)?.focus();
    if (!companionBound) bindCompanionEvents();
  }

  // --- Companion Tab 0: HomeTab ---
  function renderHomeTab(s, pal) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const isBankPref = p.overlayHostMode === 0;
    const missing = [!st.perms.overlay, !st.perms.notification].filter(Boolean).length;
    const bankWarn = isBankPref && (st.perms.accessibility || st.perms.devModeEnabled || st.perms.usbDebuggingEnabled);
    const badgeTxt = r.isBankingPaused ? s.modeBadgePaused : (isBankPref ? s.modeBadgeBankingSafe : s.modeBadgeFullMode);
    const badgeCol = r.isBankingPaused ? pal.z3 : (isBankPref && !st.perms.accessibility ? pal.z6 : pal.z1);
    const cdStr = r.bankingResumeRemainingSec > 0
      ? `${String(Math.floor(r.bankingResumeRemainingSec / 60)).padStart(2, '0')}:${String(r.bankingResumeRemainingSec % 60).padStart(2, '0')}` : '';

    return `
      <div class="c-card hero">
        <div class="c-row between">
          <div class="flex1 minw0">
            <div class="c-row gap8">
              <span class="c-status-dot ${p.masterEnabled && !r.isBankingPaused ? 'on' : ''}"></span>
              <span class="c-hero-title">${esc(r.isBankingPaused ? s.islandPausedBanking : (p.masterEnabled ? s.islandActive : s.islandDisabled))}</span>
            </div>
            <div class="c-row gap6" style="margin-top:5px;">
              <span class="c-tag" style="background:${DI.themes.hexAlpha(badgeCol, 0.16)};color:${badgeCol};">${esc(badgeTxt)}</span>
              <span class="c-muted tnum">v4.4.4</span>
            </div>
          </div>
          ${switchHtml(p.masterEnabled, 'toggle-master')}
        </div>

        ${p.masterEnabled ? `<button type="button" class="c-bank-bar ${r.isBankingPaused ? 'paused' : ''}" data-cact="bank-pause">
          ${DI.icons.icon(r.isBankingPaused ? 'playCircle' : 'pauseCircle', 17, r.isBankingPaused ? pal.z6 : pal.z1)}
          <span class="tnum">${esc(r.isBankingPaused ? (cdStr ? s.resumeFromBankingCountdown(cdStr) : s.resumeFromBankingBtn) : s.pauseForBankingBtn)}</span>
        </button>` : ''}

        ${missing > 0 ? `<button type="button" class="c-warn-bar" data-cact="nav-tab" data-val="3">${DI.icons.icon('warn', 16, pal.z3)}<span>${esc(s.missingPermsBanner(missing))}</span></button>` : ''}
        ${missing === 0 && bankWarn ? `<button type="button" class="c-warn-bar" data-cact="nav-tab" data-val="3">${DI.icons.icon('shield', 16, pal.z3)}<span>${esc(s.bankingCheckBanner)}</span></button>` : ''}
      </div>

      <div class="c-row between">
        <div class="c-sec-lbl">${esc(s.studyFocusSection)}</div>
        ${p.dailyFocusSessions > 0 ? `<span class="c-tag tnum" style="background:${DI.themes.hexAlpha(pal.z4, 0.16)};color:${pal.z4};">${esc(s.dailyFocusBadge(p.dailyFocusSessions, p.dailyFocusMinutes))}</span>` : ''}
      </div>
      <div class="c-card stack10">
        <div class="c-row between">
          <div class="c-row gap6">${DI.icons.icon('pomo', 16, pal.z4)}<strong style="font-size:12.5px;">${esc(s.pomodoroSectionLabel)}</strong></div>
          <button type="button" class="c-chip-toggle ${p.pomodoroFocusMuteEnabled ? 'on' : ''}" style="--ct-c:${pal.z7};" data-cact="toggle-pomo-mute">
            ${DI.icons.icon('notifOff', 12, p.pomodoroFocusMuteEnabled ? pal.z7 : pal.textSecondary)}
            <span>${esc(s.pomodoroFocusMuteChip)}</span>
          </button>
        </div>
        <div class="c-row gap6">
          <button type="button" class="c-pill-chip flex1" data-cact="start-pomo" data-val="25,5">${DI.icons.icon('pomo', 14, pal.z4)}<span class="tnum">25/5</span></button>
          <button type="button" class="c-pill-chip flex1" data-cact="start-pomo" data-val="50,10">${DI.icons.icon('pomo', 14, pal.z4)}<span class="tnum">50/10</span></button>
          <button type="button" class="c-pill-chip flex1" data-cact="start-pomo" data-val="${p.pomodoroFocusMin},${p.pomodoroBreakMin}">${DI.icons.icon('timer', 14, pal.z7)}<span class="tnum">${p.pomodoroFocusMin}/${p.pomodoroBreakMin}</span></button>
          <button type="button" class="c-icon-sq" data-cact="open-dlg" data-val="customPomo" title="${esc(s.pomodoroCustomTitle)}">${DI.icons.icon('tune', 15, pal.z7)}</button>
        </div>
        <div class="c-div"></div>
        <div class="c-row between">
          <div class="c-row gap6">${DI.icons.icon('pin', 15, pal.z4)}<strong style="font-size:12.5px;">${esc(s.studyPinCardTitle)}</strong></div>
          ${p.quickStudyPinText ? `<button type="button" class="c-tag" style="background:${DI.themes.hexAlpha(pal.z9, 0.14)};color:${pal.z9};cursor:pointer;" data-cact="clear-pin">${esc(s.studyPinClear)}</button>` : ''}
        </div>
        <div class="c-row gap6">
          <input type="text" class="c-input flex1" id="home-pin-input" value="${esc(p.quickStudyPinText)}" placeholder="${esc(s.studyPinHint)}" maxlength="120" />
          <button type="button" class="c-icon-sq accent" style="background:${pal.z4};color:${pal.onPrimary};" data-cact="save-pin">${DI.icons.icon('check', 16, pal.onPrimary)}</button>
        </div>
      </div>

      <div class="c-sec-lbl">${esc(s.quickLiveActivities)}</div>
      <div class="c-card stack8">
        <div class="c-row gap6">
          <button type="button" class="c-pill-chip flex1" data-cact="quick-timer" data-val="1">${DI.icons.icon('hourglass', 14, pal.z4)}<span>${esc(s.timer1m)}</span></button>
          <button type="button" class="c-pill-chip flex1" data-cact="quick-timer" data-val="5">${DI.icons.icon('hourglass', 14, pal.z4)}<span>${esc(s.timer5m)}</span></button>
          <button type="button" class="c-pill-chip flex1" data-cact="quick-timer" data-val="15">${DI.icons.icon('hourglass', 14, pal.z4)}<span>${esc(s.timer15m)}</span></button>
        </div>
        <div class="c-row gap6">
          <button type="button" class="c-pill-chip flex1" data-cact="quick-sw">${DI.icons.icon('timer', 14, pal.z4)}<span>${esc(s.stopwatch)}</span></button>
          <button type="button" class="c-pill-chip flex1" data-cact="open-qp">${DI.icons.icon('widgets', 14, pal.z1)}<span>${esc(s.quickPanel)}</span></button>
          <button type="button" class="c-pill-chip" style="padding:0 10px;" data-cact="stop-timer">${DI.icons.icon('close', 14, pal.z9)}<span>${esc(s.stopTimer)}</span></button>
        </div>
      </div>

      <div class="c-sec-lbl">${esc(s.testStudio)}</div>
      <div class="c-card">
        <div class="c-test-grid">
          ${[
            ['layers', s.demoSplit, pal.z7, 'demo-split'],
            ['nav', s.demoMaps, pal.z6, 'demo-maps'],
            ['download', s.demoDownload, pal.z2, 'demo-dl'],
            ['chat', s.demoMessage, pal.z5, 'demo-msg'],
            ['call', s.demoCall, pal.z6, 'demo-call'],
            ['music', s.demoMedia, pal.z7, 'demo-media'],
            ['contactless', s.demoWallet, pal.z6, 'demo-wallet'],
            ['upload', s.demoSending, pal.z6, 'demo-ul'],
            ['headphones', s.demoEarbuds, pal.z2, 'demo-bt'],
            ['bolt', s.demoSuperVooc, pal.z6, 'demo-vooc'],
            ['lockOpen', s.demoUnlock, pal.z1, 'demo-unlock'],
            ['notifOff', s.demoSilent, pal.z9, 'demo-silent']
          ].map(([ic, lbl, col, act]) => `
            <button type="button" class="c-test-tile" data-cact="${act}">
              ${DI.icons.icon(ic, 19, col)}
              <span>${esc(lbl)}</span>
            </button>
          `).join('')}
        </div>
      </div>
    `;
  }

  // --- Companion Tab 1: ModulesTab (Features — 100% of every toggle, picker, slider!) ---
  function renderFeaturesTab(s, pal) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const powerDescs = [s.powerEcoDesc, s.powerBalancedDesc, s.powerSmoothDesc];
    const activeAlarmCount = p.customAlarms.filter(a => a.enabled).length;

    return `
      <div class="c-sec-lbl">${esc(s.secBatteryPerf)}</div>
      <div class="c-card stack8">
        ${segBar([s.powerEco, s.powerBalanced, s.powerSmooth], p.powerMode, 'set-power')}
        <div class="c-desc">${esc(powerDescs[p.powerMode])}</div>
        <div class="c-div"></div>
        <div class="c-row gap6">${DI.icons.icon('batteryCharging', 15, pal.z6)}<strong style="font-size:12px;">${esc(s.chargeLimitAlertTitle)}</strong></div>
        <div class="c-row gap4">
          ${[0, 80, 85, 90, 95, 100].map(pct => `
            <button type="button" class="c-mini-seg tnum ${p.chargeLimitAlertPct === pct ? 'on' : ''}" style="--ms-c:${pal.z6};" data-cact="set-charge-limit" data-val="${pct}">${pct === 0 ? esc(s.autoCollapseOff) : pct + '%'}</button>
          `).join('')}
        </div>
        <div class="c-desc">${esc(s.chargeLimitAlertDesc)}</div>
        <div class="c-div"></div>
        ${actionRow('clean', pal.z2, s.lyricsCacheTitle, s.lyricsCacheDesc(r.lyricsCacheCount, r.lyricsCacheKb), s.studyPinClear, 'clear-lyrics-cache')}
      </div>

      <div class="c-sec-lbl">${esc(s.secNotifCalls)}</div>
      <div class="c-card stack4">
        ${switchRow('chat', pal.z5, s.notifReplyTitle, s.notifReplyDesc, p.notificationsEnabled, 'pref-bool', 'notificationsEnabled')}
        <div class="c-div"></div>
        ${switchRow('filter', pal.z5, s.notifAllowlistTitle, p.notificationAllowlistOnly ? s.notifAllowlistOnDesc : s.notifAllowlistOffDesc, p.notificationAllowlistOnly, 'pref-bool', 'notificationAllowlistOnly')}
        <div class="c-div"></div>
        ${actionRow('notifActive', pal.z5, s.allowedNotifAppsTitle, s.allowedNotifAppsDesc, `${p.allowedNotificationPackages.size} ${s.appsCountSuffix}`, 'open-dlg', 'allowedNotifs')}
        <div class="c-div"></div>
        ${switchRow('pip', pal.z5, s.floatingNotifTitle, s.floatingNotifDesc, p.floatingWindowNotificationsEnabled, 'pref-bool', 'floatingWindowNotificationsEnabled')}
        <div class="c-div"></div>
        ${actionRow('apps', pal.z5, s.floatingAppsTitle, s.floatingAppsDesc, `${p.floatingWindowPackages.size} ${s.appsCountSuffix}`, 'open-dlg', 'floatingApps')}
        <div class="c-div"></div>
        ${switchRow('call', pal.z6, s.callsP0Title, s.callsP0Desc, p.callsEnabled, 'pref-bool', 'callsEnabled')}
        <div class="c-div"></div>
        ${switchRow('lock', pal.z3, s.maskLockscreenTitle, s.maskLockscreenDesc, p.maskSensitiveOnLockscreen, 'pref-bool', 'maskSensitiveOnLockscreen')}
        <div class="c-div"></div>
        ${actionRow('block', pal.z9, s.appRulesTitle, s.appRulesDesc, `${p.hiddenInAppPackages.size}•${p.mutedNotificationPackages.size}•${p.sensitiveNotificationPackages.size}`, 'open-dlg', 'appRules')}
      </div>

      <div class="c-sec-lbl">${esc(s.secLiveMulti)}</div>
      <div class="c-card stack4">
        ${switchRow('timer', pal.z4, s.liveActivitiesTitle, s.liveActivitiesDesc, p.liveActivitiesEnabled, 'pref-bool', 'liveActivitiesEnabled')}
        <div class="c-div"></div>
        ${switchRow('layers', pal.z7, s.splitIslandTitle, s.splitIslandDesc, p.splitIslandEnabled, 'pref-bool', 'splitIslandEnabled')}
        <div class="c-div"></div>
        ${actionRow('apps', pal.z4, s.quickAppsTitle, s.quickAppsDesc, `${p.quickLaunchPackages.length} / 8`, 'open-dlg', 'quickApps')}
        <div class="c-div"></div>
        ${actionRow('widgets', pal.z4, s.quickControlsCustomizeTitle, s.quickControlsCustomizeDesc, '4 / 9', 'open-dlg', 'quickControls')}
        <div class="c-div"></div>
        ${actionRow('alarm', pal.z8, s.alarmManagerTitle, s.alarmFeatureDesc, s.alarmActiveCountBadge(activeAlarmCount), 'open-dlg', 'alarmManager')}
        <div class="c-div"></div>
        ${switchRow('pin', pal.z4, s.quickStudyPinToggleTitle, s.quickStudyPinToggleDesc, p.quickStudyPinEnabled, 'pref-bool', 'quickStudyPinEnabled')}
        <div class="c-div"></div>
        ${switchRow('sunny', pal.z8, s.weatherToggleTitle, s.weatherToggleDesc, p.weatherEnabled, 'pref-bool', 'weatherEnabled')}
        <div class="c-div"></div>
        ${actionRow('location', pal.z8, s.weatherLocationTitle, p.weatherUseDeviceLocation ? s.weatherLocationAutoDesc(p.weatherCityName) : s.weatherLocationCityDesc(p.weatherCityName), `${r.weather.tempC}°C`, 'open-dlg', 'weatherCity')}
      </div>

      <div class="c-sec-lbl">${esc(s.secVisualEffects)}</div>
      <div class="c-card stack4">
        ${switchRow('shield', pal.z6, s.privacyDotsTitle, s.privacyDotsDesc, p.privacyIndicatorsEnabled, 'pref-bool', 'privacyIndicatorsEnabled')}
        <div class="c-div"></div>
        ${switchRow('visibilityOff', pal.z7, s.ghostModeTitle, s.ghostModeDesc, p.ghostModeEnabled, 'pref-bool', 'ghostModeEnabled')}
        <div class="c-div"></div>
        ${switchRow('contactless', pal.z6, s.walletEffectTitle, s.walletEffectDesc, p.walletEffectEnabled, 'pref-bool', 'walletEffectEnabled')}
        <div class="c-div"></div>
        ${switchRow('blur', pal.z7, s.ambientGlowTitle, s.ambientGlowDesc, p.ambientAlbumGlowEnabled, 'pref-bool', 'ambientAlbumGlowEnabled')}
        <div class="c-div"></div>
        ${switchRow('sparkle', pal.z7, s.adaptiveGlowTitle, s.adaptiveGlowDesc, p.adaptiveGlowEnabled, 'pref-bool', 'adaptiveGlowEnabled')}
        <div class="c-div"></div>
        ${switchRow('bolt', pal.z6, s.superVoocTitle, s.superVoocDesc, p.superVoocEffectEnabled, 'pref-bool', 'superVoocEffectEnabled')}
        <div class="c-div"></div>
        ${switchRow('lockOpen', pal.z1, s.unlockEffectTitle, s.unlockEffectDesc, p.unlockEffectEnabled, 'pref-bool', 'unlockEffectEnabled')}
        <div class="c-div"></div>
        ${switchRow('visibility', pal.z7, s.alwaysOnPillTitle, s.alwaysOnPillDesc, p.alwaysOnPill, 'pref-bool', 'alwaysOnPill')}
        <div class="c-div"></div>
        ${switchRow('speed', pal.z1, s.netSpeedIdleTitle, s.netSpeedIdleDesc, p.showNetworkSpeedOnIdlePill, 'pref-bool', 'showNetworkSpeedOnIdlePill')}
        ${(p.alwaysOnPill && p.showNetworkSpeedOnIdlePill) ? `<div style="padding-top:4px;">${segBar([s.idleModeNet, s.idleModeWeather, s.idleModeClock], p.idlePillInfoMode, 'set-idle-mode')}</div>` : ''}
      </div>

      <div class="c-sec-lbl">${esc(s.secGesturesContext)}</div>
      <div class="c-card stack6">
        ${switchRow('touch', pal.z7, s.iosGestureTitle, p.iosGestureMode ? s.iosGestureOnDesc : s.iosGestureOffDesc, p.iosGestureMode, 'pref-bool', 'iosGestureMode')}
        <div class="c-div"></div>
        ${switchRow('rotate', pal.z3, s.hideLandscapeTitle, s.hideLandscapeDesc, p.hideInLandscape, 'pref-bool', 'hideInLandscape')}
        <div class="c-div"></div>
        ${sliderRow(s.autoCollapseTitle, p.expandedAutoCollapseSec === 0 ? s.autoCollapseOff : p.expandedAutoCollapseSec + 's', p.expandedAutoCollapseSec, 0, 60, 1, 'auto-collapse')}
        <div class="c-desc">${esc(s.autoCollapseDesc)}</div>
      </div>
    `;
  }

  // --- Companion Tab 2: AppearanceTab (Style & Motion — Home / Lock / Motion + 6 Geometry Cards!) ---
  function renderAppearanceTab(s, pal) {
    const st = DI.state;
    const p = st.prefs;
    const cal = p.calibration;
    const sub = st.styleSubTab;
    const isLock = sub === 1;
    const prof = isLock ? cal.lock : cal.home;
    const profKey = isLock ? 'lock' : 'home';

    let content = segBar([s.homeScreen, s.lockScreen, s.subTabMotion], sub, 'set-style-sub');

    if (sub === 0 || sub === 1) {
      content += `
        <div class="c-card stack6">
          <div style="font-size:11px;font-weight:700;color:${pal.z1};">${esc(s.cutoutDetectedLabel)}</div>
          ${isLock ? `<div class="c-desc">${esc(s.lockscreenCalDesc)}</div>
            <button type="button" class="c-outline-btn" data-cact="copy-home-to-lock">${DI.icons.icon('copy', 13, pal.z1)}<span>${esc(s.copyAllFromHome)}</span></button>` : ''}
        </div>

        ${accordionCard(0, 'camera', pal.z1, s.secIdlePill, `${Math.round(prof.idleWidthDp)}×${Math.round(prof.idleHeightDp)} dp`, p.alwaysOnPill ? s.btnHideIdle : s.btnShowIdle, 'pref-bool', 'alwaysOnPill', `
          ${sliderRow(s.offsetX, Math.round(prof.idleOffsetXDp) + ' dp', prof.idleOffsetXDp, -40, 40, 1, `cal:${profKey}:idleOffsetXDp`)}
          ${sliderRow(s.offsetY, Math.round(prof.idleOffsetYDp) + ' dp', prof.idleOffsetYDp, 0, 56, 1, `cal:${profKey}:idleOffsetYDp`)}
          ${sliderRow(s.baseWidth, Math.round(prof.idleWidthDp) + ' dp', prof.idleWidthDp, 40, 240, 2, `cal:${profKey}:idleWidthDp`)}
          ${sliderRow(s.baseHeight, Math.round(prof.idleHeightDp) + ' dp', prof.idleHeightDp, 20, 56, 1, `cal:${profKey}:idleHeightDp`)}
          ${sliderRow(s.baseCornerRadius, Math.round(prof.idleCornerRadiusDp) + ' dp', prof.idleCornerRadiusDp, 8, 32, 1, `cal:${profKey}:idleCornerRadiusDp`)}
        `)}

        ${accordionCard(1, 'music', pal.z2, s.secCompactState, `${Math.round(prof.compactWidthDp)}×${Math.round(prof.compactHeightDp)} dp`, s.btnTestMedia, 'demo-media', '', `
          ${sliderRow(s.offsetX, Math.round(prof.compactOffsetXDp) + ' dp', prof.compactOffsetXDp, -40, 40, 1, `cal:${profKey}:compactOffsetXDp`)}
          ${sliderRow(s.offsetY, Math.round(prof.compactOffsetYDp) + ' dp', prof.compactOffsetYDp, 0, 56, 1, `cal:${profKey}:compactOffsetYDp`)}
          ${sliderRow(s.compactWidth, Math.round(prof.compactWidthDp) + ' dp', prof.compactWidthDp, 84, 350, 2, `cal:${profKey}:compactWidthDp`)}
          ${sliderRow(s.compactHeight, Math.round(prof.compactHeightDp) + ' dp', prof.compactHeightDp, 24, 64, 1, `cal:${profKey}:compactHeightDp`)}
          <button type="button" class="c-outline-btn" data-cact="sync-idle-pos" data-val="${profKey}:compact">${esc(s.copyFromIdle)}</button>
        `)}

        ${accordionCard(2, 'chat', pal.z5, s.secTransientState, `${Math.round(prof.notifWidthDp)}×${Math.round(prof.notifHeightDp)} dp`, s.btnTestNotif, 'demo-msg', '', `
          ${sliderRow(s.offsetX, Math.round(prof.notifOffsetXDp) + ' dp', prof.notifOffsetXDp, -40, 40, 1, `cal:${profKey}:notifOffsetXDp`)}
          ${sliderRow(s.offsetY, Math.round(prof.notifOffsetYDp) + ' dp', prof.notifOffsetYDp, 0, 56, 1, `cal:${profKey}:notifOffsetYDp`)}
          ${sliderRow(s.transientWidth, Math.round(prof.notifWidthDp) + ' dp', prof.notifWidthDp, 100, 350, 2, `cal:${profKey}:notifWidthDp`)}
          ${sliderRow(s.transientHeight, Math.round(prof.notifHeightDp) + ' dp', prof.notifHeightDp, 26, 96, 1, `cal:${profKey}:notifHeightDp`)}
          <button type="button" class="c-outline-btn" data-cact="sync-idle-pos" data-val="${profKey}:notif">${esc(s.copyFromIdle)}</button>
        `)}

        ${accordionCard(3, 'bolt', pal.z6, s.secSystemConfigState, `${Math.round(prof.systemWidthDp)}×${Math.round(prof.systemHeightDp)} dp`, s.btnTestMedia, 'demo-vooc', '', `
          <div class="c-desc">${esc(s.systemConfigDesc)}</div>
          <div class="c-row gap4" style="margin:6px 0;">
            <button type="button" class="c-mini-test" data-cact="demo-wallet">${DI.icons.icon('contactless', 13, pal.z6)}<span>${esc(s.demoWallet)}</span></button>
            <button type="button" class="c-mini-test" data-cact="demo-unlock">${DI.icons.icon('lockOpen', 13, pal.z1)}<span>${esc(s.demoUnlock)}</span></button>
            <button type="button" class="c-mini-test" data-cact="demo-bt">${DI.icons.icon('headphones', 13, pal.z2)}<span>${esc(s.demoEarbuds)}</span></button>
            <button type="button" class="c-mini-test" data-cact="demo-silent">${DI.icons.icon('notifOff', 13, pal.z9)}<span>${esc(s.demoSilent)}</span></button>
          </div>
          ${sliderRow(s.offsetX, Math.round(prof.systemOffsetXDp) + ' dp', prof.systemOffsetXDp, -40, 40, 1, `cal:${profKey}:systemOffsetXDp`)}
          ${sliderRow(s.offsetY, Math.round(prof.systemOffsetYDp) + ' dp', prof.systemOffsetYDp, 0, 56, 1, `cal:${profKey}:systemOffsetYDp`)}
          ${sliderRow(s.systemConfigWidth, Math.round(prof.systemWidthDp) + ' dp', prof.systemWidthDp, 104, 340, 2, `cal:${profKey}:systemWidthDp`)}
          ${sliderRow(s.systemConfigHeight, Math.round(prof.systemHeightDp) + ' dp', prof.systemHeightDp, 26, 68, 1, `cal:${profKey}:systemHeightDp`)}
          <button type="button" class="c-outline-btn" data-cact="sync-idle-pos" data-val="${profKey}:system">${esc(s.copyFromIdle)}</button>
        `)}

        ${accordionCard(4, 'openFull', pal.z7, s.secExpandedState, `${Math.round(prof.expandedWidthDp)}×${Math.round(prof.expandedHeightDp)} dp`, st.runtime.isExpanded ? s.btnCollapse : s.btnTestExpand, 'toggle-expand-preview', '', `
          ${sliderRow(s.offsetX, Math.round(prof.expandedOffsetXDp) + ' dp', prof.expandedOffsetXDp, -40, 40, 1, `cal:${profKey}:expandedOffsetXDp`)}
          ${sliderRow(s.offsetY, Math.round(prof.expandedOffsetYDp) + ' dp', prof.expandedOffsetYDp, 0, 72, 1, `cal:${profKey}:expandedOffsetYDp`)}
          ${sliderRow(s.expandedWidth, Math.round(prof.expandedWidthDp) + ' dp', prof.expandedWidthDp, 140, 348, 2, `cal:${profKey}:expandedWidthDp`)}
          ${sliderRow(s.expandedHeight, Math.round(prof.expandedHeightDp) + ' dp', prof.expandedHeightDp, 76, 320, 2, `cal:${profKey}:expandedHeightDp`)}
          ${sliderRow(s.expandedCornerRadius, Math.round(prof.expandedCornerRadiusDp) + ' dp', prof.expandedCornerRadiusDp, 8, 48, 1, `cal:${profKey}:expandedCornerRadiusDp`)}
          <button type="button" class="c-outline-btn" data-cact="sync-idle-pos" data-val="${profKey}:expanded">${esc(s.copyFromIdle)}</button>
        `)}

        ${accordionCard(5, 'layers', pal.z7, s.secSplitBubble, `${Math.round(prof.splitBubbleSizeDp)} dp • ${prof.splitBubbleOnLeft ? s.bubbleLeftShort : s.bubbleRightShort}`, s.btnTestSplit, 'demo-split', '', `
          <div style="font-size:11.5px;font-weight:600;margin-bottom:5px;">${esc(s.splitBubblePosition)}</div>
          ${segBar([s.bubbleLeft, s.bubbleRight], prof.splitBubbleOnLeft ? 0 : 1, `set-bubble-side:${profKey}`)}
          ${sliderRow(s.bubbleSize, Math.round(prof.splitBubbleSizeDp) + ' dp', prof.splitBubbleSizeDp, 22, 56, 1, `cal:${profKey}:splitBubbleSizeDp`)}
          ${sliderRow(s.bubbleGap, Math.round(prof.splitBubbleGapDp) + ' dp', prof.splitBubbleGapDp, 0, 28, 1, `cal:${profKey}:splitBubbleGapDp`)}
        `)}
      `;
    } else {
      content += `
        <div class="c-card stack8">
          <div class="c-row between">
            <div class="c-row gap8">${DI.icons.icon('animation', 16, pal.z7)}<strong style="font-size:12.5px;">${esc(s.secSpringPresets)}</strong></div>
            <button type="button" class="c-test-pill" data-cact="toggle-expand-preview">${DI.icons.icon('play', 11, pal.z1)}<span>${esc(st.runtime.isExpanded ? s.btnCollapse : s.btnTestExpand)}</span></button>
          </div>
          <div class="c-row gap6">
            ${[
              [s.presetFluidSilk, '0.96 • 460', 0.96, 460, cal.springDamping >= 0.94 && cal.springStiffness <= 520],
              [s.presetSnappy, '0.98 • 660', 0.98, 660, cal.springDamping >= 0.95 && cal.springStiffness > 560],
              [s.presetGentleElastic, '0.86 • 440', 0.86, 440, cal.springDamping < 0.92]
            ].map(([lbl, subTxt, d, k, sel]) => `
              <button type="button" class="c-spring-card flex1 ${sel ? 'on' : ''}" data-cact="set-spring" data-val="${d},${k}">
                <strong>${esc(lbl)}</strong><span class="tnum">${subTxt}</span>
              </button>
            `).join('')}
          </div>
          ${sliderRow(s.springDampingLabel, cal.springDamping.toFixed(2), cal.springDamping, 0.72, 1.0, 0.01, 'spring-damp')}
          ${sliderRow(s.springStiffnessLabel, Math.round(cal.springStiffness), cal.springStiffness, 280, 900, 10, 'spring-stiff')}
        </div>

        <div class="c-card stack8">
          <div class="c-row between">
            <div class="c-row gap8">${DI.icons.icon('music', 16, pal.z2)}<strong style="font-size:12.5px;">${esc(s.secMusicStudioVisuals)}</strong></div>
            <button type="button" class="c-test-pill" data-cact="demo-media-exp">${DI.icons.icon('play', 11, pal.z1)}<span>${esc(s.btnTestMedia)}</span></button>
          </div>
          ${sliderRow(s.ambientGlowIntensityLabel, Math.round(p.ambientGlowIntensity * 100) + '%', p.ambientGlowIntensity, 0.25, 1.50, 0.05, 'glow-intensity')}
          ${sliderRow(s.marqueeSpeedLabel, Math.round(p.marqueeSpeedDp) + ' dp/s', p.marqueeSpeedDp, 18, 60, 2, 'marquee-speed')}
          <div class="c-div"></div>
          ${switchRow('lyrics', pal.z2, s.lyricsTwoLineTitle, s.lyricsTwoLineDesc, p.lyricsTwoLineMode, 'pref-bool', 'lyricsTwoLineMode')}
        </div>
      `;
    }

    content += `<button type="button" class="c-outline-btn" data-cact="reset-cal">${DI.icons.icon('restore', 15, pal.z1)}<span>${esc(s.resetAllCalibration)}</span></button>`;
    return content;
  }

  // --- Companion Tab 3: SystemTab ---
  function renderSystemTab(s, pal) {
    const st = DI.state;
    const p = st.prefs;
    const pm = st.perms;
    const isBank = p.overlayHostMode === 0;
    const packMeta = [
      ['CATPPUCCIN', s.colorPackCatppuccin, s.colorPackCatppuccinSub],
      ['PASTEL_OCEAN', s.colorPackPastelOcean, s.colorPackPastelOceanSub],
      ['ROSE_PINE', s.colorPackRosePine, s.colorPackRosePineSub],
      ['NORD_ARCTIC', s.colorPackNord, s.colorPackNordSub],
      ['MATCHA_SAGE', s.colorPackMatcha, s.colorPackMatchaSub],
      ['GRAPHITE_PRO', s.colorPackGraphite, s.colorPackGraphiteSub]
    ];
    const fontKeys = ['IBM_PLEX_SANS', 'BE_VIETNAM_PRO', 'SYSTEM_ROBOTO'];
    const fontIdx = Math.max(0, fontKeys.indexOf(p.appFontPreset));
    const autoResOpts = [0, 3, 5, 10];
    const autoResIdx = Math.max(0, autoResOpts.indexOf(p.bankingAutoResumeMinutes));

    return `
      <div class="c-sec-lbl">${esc(s.secLanguage)}</div>
      <div class="c-card stack8">
        ${segBar(['English', 'Tiếng Việt', 'Deutsch'], p.appLanguage === 'vi' ? 1 : (p.appLanguage === 'de-DE' ? 2 : 0), 'set-lang-idx')}
        <div class="c-desc">${esc(s.languageDesc)}</div>
        <div class="c-div"></div>
        ${segBar([s.themeDark, s.themeLight, s.themeSystem], p.appThemeMode, 'set-theme')}
        <div class="c-desc">${esc(s.themeModeDesc)}</div>
      </div>

      <div class="c-sec-lbl">${esc(s.secColorPackFont)}</div>
      <div class="c-card stack8">
        <div class="c-pack-grid">
          ${packMeta.map(([key, title, sub]) => {
            const pr = DI.themes.resolveAppPalette(key, p.appThemeMode, null);
            const sel = p.appColorPack === key && !st.customColorOverrides;
            return `<button type="button" class="c-pack-card ${sel ? 'on' : ''}" data-cact="set-pack" data-val="${key}">
              <div class="c-row between"><strong>${esc(title)}</strong>${sel ? `<span class="c-pack-chk">${DI.icons.icon('check', 10, pal.onPrimary)}</span>` : ''}</div>
              <div class="c-swatch-dots">${[pr.z1, pr.z4, pr.z6, pr.z7, pr.z8].map(c => `<i style="background:${c};"></i>`).join('')}</div>
              <span class="c-pack-sub">${esc(sub)}</span>
            </button>`;
          }).join('')}
        </div>
        <div class="c-desc">${esc(s.colorPackDesc)}</div>
        <div class="c-div"></div>
        ${segBar([s.fontIbmPlex, s.fontBeVietnamPro, s.fontSystemDefault], fontIdx, 'set-font-idx')}
        <div class="c-desc">${esc(s.fontPresetDesc)}</div>
      </div>

      <div class="c-sec-lbl">${esc(s.secBankingMode)}</div>
      <div class="c-card stack6">
        ${segBar([s.hostModeBankingSafe, s.hostModeFullAccess], p.overlayHostMode, 'set-host-mode')}
        <div class="c-desc">${esc(isBank ? s.hostModeBankingSafeDesc : s.hostModeFullAccessDesc)}</div>
        <div class="c-div"></div>
        ${checkRow('layers', s.permOverlayTitle, s.permOverlayDesc, pm.overlay, s.badgeDone, s.badgeOpen, 'toggle-perm', 'overlay', pal)}
        <div class="c-div"></div>
        ${isBank
          ? checkRow('shield', s.bankingCheckAccTitle, !pm.accessibility ? s.bankingCheckAccSafe : s.bankingCheckAccWarn, !pm.accessibility, s.badgeSafe, s.badgeTurnOff, 'disable-acc', '', pal, pal.z6)
          : checkRow('accessibility', s.permAccessibilityTitle, s.permAccessibilityDesc, pm.accessibility, s.badgeDone, s.badgeOpen, 'toggle-perm', 'accessibility', pal)}
        <div class="c-div"></div>
        ${checkRow('dev', s.bankingCheckDevTitle, (!pm.devModeEnabled && !pm.usbDebuggingEnabled) ? s.bankingCheckDevSafe : s.bankingCheckDevWarn, (!pm.devModeEnabled && !pm.usbDebuggingEnabled), s.badgeSafe, s.badgeTurnOff, 'toggle-dev-clean', '', pal, pal.z6)}
        <div class="c-div"></div>
        <div class="c-row gap8" style="padding:4px 0;">
          <span class="c-circle-ico">${DI.icons.icon('tune', 15, pal.z1)}</span>
          <div class="flex1 minw0"><div class="c-row-title">${esc(s.qsTileTipTitle)}</div><div class="c-desc">${esc(s.qsTileTipDesc)}</div></div>
        </div>
        <div class="c-div"></div>
        <div class="c-row gap6">${DI.icons.icon('timer', 15, pal.z6)}<strong style="font-size:12px;">${esc(s.bankingAutoResumeTitle)}</strong></div>
        ${segBar([s.bankingAutoResumeManual, '3m', '5m', '10m'], autoResIdx, 'set-bank-resume')}
        <div class="c-desc">${esc(s.bankingAutoResumeDesc)}</div>
      </div>

      <div class="c-sec-lbl">${esc(s.secPermissions)}</div>
      <div class="c-card stack4">
        ${checkRow('shield', s.permRestrictedTitle, s.permRestrictedDesc, pm.notification || pm.accessibility, s.badgeDone, s.badgeOpen, 'toggle-perm', 'notification', pal)}
        <div class="c-div"></div>
        ${checkRow('notifActive', s.permNotifTitle, s.permNotifDesc, pm.notification, s.badgeDone, s.badgeOpen, 'toggle-perm', 'notification', pal)}
        <div class="c-div"></div>
        ${checkRow('batteryCharging', s.permBatteryTitle, s.permBatteryDesc, pm.battery, s.badgeDone, s.badgeOpen, 'toggle-perm', 'battery', pal)}
        <div class="c-div"></div>
        ${checkRow('bluetooth', s.permBluetoothTitle, s.permBluetoothDesc, pm.bluetooth, s.badgeDone, s.badgeOpen, 'toggle-perm', 'bluetooth', pal)}
        <div class="c-div"></div>
        ${checkRow('brightHigh', s.permBrightnessTitle, s.permBrightnessDesc, pm.writeSettings, s.badgeDone, s.badgeOpen, 'toggle-perm', 'writeSettings', pal)}
        <div class="c-div"></div>
        ${checkRow('calendar', s.permCalendarTitle, s.permCalendarDesc, pm.calendar, s.badgeDone, s.badgeOpen, 'toggle-perm', 'calendar', pal)}
        <div class="c-div"></div>
        ${checkRow('location', s.permLocationTitle, s.permLocationDesc, pm.location, s.badgeDone, s.badgeOpen, 'toggle-perm', 'location', pal)}
        <div class="c-div"></div>
        ${checkRow('contactless', s.permUsageNfcTitle, s.permUsageNfcDesc, pm.usageAccess, s.badgeDone, s.badgeOpen, 'toggle-perm', 'usageAccess', pal)}
      </div>

      <div class="c-sec-lbl">${esc(s.secColorOsAdb)}</div>
      <div class="c-card stack4">
        ${switchRow('notifOff', pal.z3, s.suppressHeadsUpTitle, pm.writeSecure ? s.headsUpStatusAdbGranted : s.headsUpStatusNeedAdb, p.suppressNativeHeadsUp, 'toggle-headsup', '')}
        <div class="c-div"></div>
        ${switchRow('fingerprint', pal.z1, s.fpSoundTitle, pm.fingerprintSoundDisabled ? s.fpSoundDisabledDesc : s.fpSoundEnabledDesc, pm.fingerprintSoundDisabled, 'toggle-perm', 'fingerprintSoundDisabled')}
        <div class="c-div"></div>
        <button type="button" class="c-action-row" data-cact="toggle-adb">
          <span class="c-sq-ico">${DI.icons.icon('terminal', 15, pal.z1)}</span>
          <span class="c-row-title flex1">${esc(s.adbCommandsRow)}</span>
          ${DI.icons.icon(st.showAdbCommands ? 'expandLess' : 'expandMore', 18, pal.textSecondary)}
        </button>
        ${st.showAdbCommands ? `
          <div class="c-adb-box">
            <div class="c-desc">${esc(s.adbGrantLabel)}</div>
            <div class="c-code-row"><code>adb shell pm grant com.oppo.dynamicisland android.permission.WRITE_SECURE_SETTINGS</code>
              <button type="button" data-cact="copy-adb" data-val="grant">${DI.icons.icon('copy', 13, pal.z1)}</button>
            </div>
            <div class="c-desc" style="margin-top:6px;">${esc(s.adbRestoreLabel)}</div>
            <div class="c-code-row"><code>adb shell settings put global heads_up_notifications_enabled 1</code>
              <button type="button" data-cact="copy-adb" data-val="restore">${DI.icons.icon('copy', 13, pal.z1)}</button>
            </div>
          </div>
        ` : ''}
      </div>

      <div class="c-sec-lbl">${esc(s.secSafetyUninstall)}</div>
      <div class="c-card stack8">
        <div class="c-row gap8">
          <button type="button" class="c-outline-btn flex1" data-cact="export-json">${DI.icons.icon('upload', 14, pal.z1)}<span>${esc(s.btnExportJson)}</span></button>
          <button type="button" class="c-outline-btn flex1" data-cact="import-json">${DI.icons.icon('download', 14, pal.z6)}<span>${esc(s.btnImportJson)}</span></button>
        </div>
        <button type="button" class="c-outline-btn" data-cact="open-dlg" data-val="onboarding">${DI.icons.icon('sparkle', 14, pal.z1)}<span>${esc(s.btnReopenOnboarding)}</span></button>
        <button type="button" class="c-outline-btn" data-cact="restore-sys">${DI.icons.icon('restore', 14, pal.z1)}<span>${esc(s.btnRestoreDefaults)}</span></button>
        <button type="button" class="c-danger-btn" data-cact="open-dlg" data-val="uninstall">${DI.icons.icon('trash', 15, pal.z9)}<span>${esc(s.btnSafeUninstall)}</span></button>
      </div>
    `;
  }

  // --- Shared Companion UI Builders ---
  function switchHtml(checked, act, val) {
    return `<button type="button" class="c-switch ${checked ? 'on' : ''}" role="switch" aria-checked="${checked}" data-cact="${act}" ${val ? `data-val="${val}"` : ''}><i></i></button>`;
  }

  function segBar(opts, selectedIdx, act) {
    return `<div class="c-seg-bar">${opts.map((o, i) => `<button type="button" class="${i === selectedIdx ? 'on' : ''}" data-cact="${act}" data-val="${i}">${esc(o)}</button>`).join('')}</div>`;
  }

  function switchRow(ic, tint, title, sub, checked, act, val) {
    return `<div class="c-switch-row">
      <span class="c-sq-ico" style="background:${DI.themes.hexAlpha(tint, 0.15)};">${DI.icons.icon(ic, 16, tint)}</span>
      <div class="flex1 minw0"><div class="c-row-title">${esc(title)}</div><div class="c-desc">${esc(sub)}</div></div>
      ${switchHtml(checked, act, val)}
    </div>`;
  }

  function actionRow(ic, tint, title, sub, badge, act, val) {
    return `<button type="button" class="c-action-row" data-cact="${act}" ${val ? `data-val="${val}"` : ''}>
      <span class="c-sq-ico" style="background:${DI.themes.hexAlpha(tint, 0.15)};">${DI.icons.icon(ic, 16, tint)}</span>
      <div class="flex1 minw0"><div class="c-row-title">${esc(title)}</div><div class="c-desc">${esc(sub)}</div></div>
      <span class="c-badge-sm tnum">${esc(badge)}</span>
    </button>`;
  }

  function checkRow(ic, title, sub, done, doneLbl, openLbl, act, val, pal, customCol) {
    const col = customCol || pal.z1;
    return `<button type="button" class="c-action-row" data-cact="${act}" ${val ? `data-val="${val}"` : ''}>
      <span class="c-circle-ico" style="background:${done ? DI.themes.hexAlpha(col, 0.18) : ''};">${DI.icons.icon(done ? 'check' : ic, 15, done ? col : pal.textSecondary)}</span>
      <div class="flex1 minw0"><div class="c-row-title">${esc(title)}</div><div class="c-desc">${esc(sub)}</div></div>
      <span class="c-perm-pill ${done ? 'done' : ''}" style="${done ? `color:${col};` : ''}">${esc(done ? doneLbl : openLbl)}</span>
    </button>`;
  }

  function sliderRow(label, valText, val, min, max, step, key) {
    return `<div class="c-slider-block">
      <div class="c-row between"><span class="c-sl-lbl">${esc(label)}</span><span class="c-sl-val tnum">${esc(valText)}</span></div>
      <input type="range" class="c-range" min="${min}" max="${max}" step="${step}" value="${val}" data-crange="${key}" />
    </div>`;
  }

  function accordionCard(id, ic, tint, title, summary, testLbl, testAct, testVal, bodyHtml) {
    const open = DI.state.styleOpenCards.has(id);
    const pal = appPalette();
    return `<div class="c-card acc">
      <div class="c-acc-hdr">
        <button type="button" class="c-acc-toggle flex1 minw0" data-cact="toggle-acc" data-val="${id}">
          <span class="c-sq-ico" style="background:${DI.themes.hexAlpha(tint, 0.16)};">${DI.icons.icon(ic, 16, tint)}</span>
          <div class="minw0 flex1"><div class="c-row-title">${esc(title)}</div><div class="c-desc tnum">${esc(summary)}</div></div>
        </button>
        <button type="button" class="c-test-pill" data-cact="${testAct}" ${testVal ? `data-val="${testVal}"` : ''}>${DI.icons.icon('play', 11, pal.z1)}<span>${esc(testLbl)}</span></button>
        <button type="button" class="c-acc-chev" data-cact="toggle-acc" data-val="${id}">${DI.icons.icon(open ? 'expandLess' : 'expandMore', 18, pal.textSecondary)}</button>
      </div>
      ${open ? `<div class="c-acc-body">${bodyHtml}</div>` : ''}
    </div>`;
  }

  // --- 3. ALL 9 INTERACTIVE DIALOGS + Custom Pomodoro + Safe Uninstall ---
  function renderDialogs() {
    const bd = document.getElementById('phone-dialog-backdrop');
    if (!bd) return;
    const st = DI.state;
    const name = st.activeDialog;
    if (!name) {
      bd.classList.add('hidden');
      bd.innerHTML = '';
      return;
    }
    bd.classList.remove('hidden');
    const s = DI.i18n.t(st.prefs.appLanguage);
    const pal = appPalette();
    const ovlPal = DI.themes.resolveOverlayPalette(st.prefs.appColorPack, st.customColorOverrides);

    let html = '';
    if (name === 'calendarAdd') html = renderCalendarDialog(s, pal, ovlPal);
    else if (name === 'alarmManager') html = renderAlarmDialog(s, pal);
    else if (name === 'onboarding') html = renderOnboardingDialog(s, pal);
    else if (name === 'quickControls') html = renderQuickControlsDialog(s, pal);
    else if (name === 'quickApps') html = renderQuickAppsDialog(s, pal);
    else if (name === 'allowedNotifs') html = renderAppsToggleDialog(s.allowedNotifDialogTitle, s.allowedNotifDialogDesc, st.prefs.allowedNotificationPackages, 'allowed', s, pal);
    else if (name === 'floatingApps') html = renderAppsToggleDialog(s.floatingDialogTitle, s.floatingDialogDesc, st.prefs.floatingWindowPackages, 'floating', s, pal);
    else if (name === 'appRules') html = renderAppRulesDialog(s, pal);
    else if (name === 'weatherCity') html = renderWeatherDialog(s, pal);
    else if (name === 'customPomo') html = renderCustomPomoDialog(s, pal);
    else if (name === 'uninstall') html = renderUninstallDialog(s, pal);

    bd.innerHTML = `<div class="c-dialog-surface">${html}</div>`;
    if (!dialogBound) bindDialogEvents();
  }

  function renderCalendarDialog(s, pal, ovlPal) {
    const d = drafts.cal;
    const sw = DI.themes.eventColorSwatch(ovlPal, d.colorZone);
    const rangeTxt = `${DI.util.formatMinClock(d.startMin)}–${DI.util.formatMinClock(d.startMin + d.durMin)}`;
    const todayIso = DI.util.toIsoDate(new Date());
    const tomIso = DI.util.toIsoDate(new Date(Date.now() + 86400000));
    const saved = DI.state.prefs.customCalendarEvents;

    return `
      <div class="c-row between">
        <div><div class="dlg-title">${esc(d.id ? s.calendarEditDialogTitle : s.calendarAddDialogTitle)}</div><div class="c-desc">${esc(s.calendarAddDialogSub)}</div></div>
        <button type="button" class="dlg-x" data-dact="close">${DI.icons.icon('close', 17, pal.textSecondary)}</button>
      </div>
      <!-- Live AMOLED 3-Item Card Preview -->
      <div class="dlg-amoled-preview" style="border-color:${DI.themes.hexAlpha(sw, 0.50)};">
        <span class="ov-cal-bar" style="background:${sw};height:${d.location ? 26 : 18}px;"></span>
        <span class="tnum" style="color:${sw};font-size:10.5px;font-weight:700;min-width:68px;">${rangeTxt}</span>
        <div class="minw0 flex1">
          <div style="color:#FFF;font-size:11.5px;font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(d.title || s.calendarFieldTitleHint)}</div>
          ${d.location ? `<div style="color:rgba(255,255,255,0.68);font-size:9.5px;">${esc(d.location)}</div>` : ''}
        </div>
        <span class="tnum" style="color:rgba(255,255,255,0.52);font-size:9.5px;">${d.dateIso.slice(5).split('-').reverse().join('/')}</span>
      </div>
      <input type="text" class="c-input" id="dlg-cal-title" value="${esc(d.title)}" placeholder="${esc(s.calendarFieldTitleHint)}" />
      <input type="text" class="c-input" id="dlg-cal-loc" value="${esc(d.location)}" placeholder="${esc(s.calendarFieldLocationHint)}" />
      <div class="c-row gap6">
        <button type="button" class="dlg-chip flex1 ${d.dateIso === todayIso ? 'on' : ''}" style="--dc:${sw};" data-dact="cal-date" data-val="${todayIso}">${esc(s.calendarDateToday)}</button>
        <button type="button" class="dlg-chip flex1 ${d.dateIso === tomIso ? 'on' : ''}" style="--dc:${sw};" data-dact="cal-date" data-val="${tomIso}">${esc(s.calendarDateTomorrow)}</button>
        <input type="date" class="c-input compact" id="dlg-cal-datepick" value="${d.dateIso}" style="width:118px;" />
      </div>
      <div class="c-row between"><span class="dlg-lbl">${esc(s.calendarFieldTimeLabel)}</span><span class="tnum" style="color:${sw};font-size:10.5px;font-weight:700;">${s.calendarDurationShort(d.durMin)}</span></div>
      <div class="c-row gap4">
        ${[[450, '07:30'], [570, '09:30'], [810, '13:30'], [930, '15:30']].map(([m, lbl]) =>
          `<button type="button" class="dlg-chip flex1 tnum ${d.startMin === m ? 'on' : ''}" style="--dc:${sw};" data-dact="cal-start" data-val="${m}">${lbl}</button>`
        ).join('')}
      </div>
      <div class="c-row gap4">
        ${[45, 60, 90, 120, 150].map(dur =>
          `<button type="button" class="dlg-chip flex1 tnum ${d.durMin === dur ? 'on' : ''}" style="--dc:${sw};" data-dact="cal-dur" data-val="${dur}">${s.calendarDurationShort(dur)}</button>`
        ).join('')}
      </div>
      <div class="c-row gap4">
        ${[['NONE', s.calendarRepeatOnce], ['WEEKLY', s.calendarRepeatWeekly], ['DAILY', s.calendarRepeatDaily]].map(([rp, lbl]) =>
          `<button type="button" class="dlg-chip flex1 ${d.repeat === rp ? 'on' : ''}" style="--dc:${sw};" data-dact="cal-rep" data-val="${rp}">${esc(lbl)}</button>`
        ).join('')}
      </div>
      <div class="dlg-swatch-row">
        ${[0, 1, 2, 3, 4, 5, 6, 7].map(i => {
          const c = DI.themes.eventColorSwatch(ovlPal, i);
          return `<button type="button" class="dlg-swatch ${d.colorZone === i ? 'on' : ''}" style="background:${c};" data-dact="cal-col" data-val="${i}">${d.colorZone === i ? DI.icons.icon('check', 13, '#11111B') : ''}</button>`;
        }).join('')}
      </div>
      <div class="c-row between" style="margin-top:4px;">
        <button type="button" class="c-text-btn" data-dact="close">${esc(s.cancel)}</button>
        <button type="button" class="c-solid-btn" style="background:${sw};color:#11111B;" data-dact="cal-save">${esc(s.calendarSaveBtn)}</button>
      </div>
      ${saved.length ? `<div class="c-div"></div><div class="dlg-lbl">${esc(s.calendarSavedListTitle(saved.length))}</div>
        <div class="dlg-saved-list">${saved.map(ev => {
          const ec = DI.themes.eventColorSwatch(ovlPal, ev.colorZone);
          return `<div class="dlg-saved-row">
            <span class="dlg-dot" style="background:${ec};"></span>
            <div class="minw0 flex1" data-dact="cal-load" data-id="${ev.id}" style="cursor:pointer;">
              <div class="c-row-title">${esc(ev.title)}</div>
              <div class="c-desc tnum">${ev.dateIso.slice(5)} • ${DI.util.formatMinClock(ev.startMin)}–${DI.util.formatMinClock(ev.startMin + ev.durMin)}${ev.location ? ' • ' + esc(ev.location) : ''}</div>
            </div>
            <button type="button" class="dlg-x" data-dact="cal-del" data-id="${ev.id}">${DI.icons.icon('close', 13, pal.textSecondary)}</button>
          </div>`;
        }).join('')}</div>` : ''}
    `;
  }

  function renderAlarmDialog(s, pal) {
    const a = drafts.alarm;
    const acc = pal.z8;
    const alarms = DI.state.prefs.customAlarms;
    const ringtones = ['ColorOS Morning Breeze', 'Gentle Chimes', 'Zen Bell', 'Digital Pulse'];

    return `
      <div class="c-row between">
        <div class="c-row gap8">
          <span class="c-sq-ico" style="background:${DI.themes.hexAlpha(acc, 0.18)};">${DI.icons.icon('alarm', 17, acc)}</span>
          <div><div class="dlg-title">${esc(s.alarmManagerTitle)}</div><div class="c-desc">${esc(s.alarmManagerSub)}</div></div>
        </div>
        <button type="button" class="dlg-x" data-dact="close">${DI.icons.icon('close', 17, pal.textSecondary)}</button>
      </div>
      <div class="c-row gap8">
        <button type="button" class="c-solid-btn flex1" style="background:${acc};color:${pal.onPrimary};" data-dact="alarm-new">${DI.icons.icon('add', 15, pal.onPrimary)}<span>${esc(s.alarmAddBtn)}</span></button>
        <button type="button" class="c-outline-btn flex1" data-dact="alarm-test">${DI.icons.icon('notifActive', 14, acc)}<span>${esc(s.alarmTestRingBtn)}</span></button>
      </div>
      ${a.editing ? `
        <div class="dlg-subcard" style="border-color:${DI.themes.hexAlpha(acc, 0.45)};">
          <div class="c-row gap8" style="justify-content:center;">
            <input type="time" class="dlg-time-input tnum" id="dlg-alarm-time" value="${String(a.hour).padStart(2, '0')}:${String(a.minute).padStart(2, '0')}" style="color:${acc};border-color:${DI.themes.hexAlpha(acc, 0.55)};" />
          </div>
          <div class="c-row gap4">
            ${[[5, 30, '05:30'], [6, 0, '06:00'], [6, 30, '06:30'], [7, 0, '07:00']].map(([hh, mm, lbl]) =>
              `<button type="button" class="dlg-chip flex1 tnum ${a.hour === hh && a.minute === mm ? 'on' : ''}" style="--dc:${acc};" data-dact="alarm-preset" data-val="${hh},${mm}">${lbl}</button>`
            ).join('')}
          </div>
          <input type="text" class="c-input" id="dlg-alarm-lbl" value="${esc(a.label)}" placeholder="${esc(s.alarmLabelHint)}" />
          <div class="c-row gap4">
            ${[[0, s.alarmRepeatOnce], [0b0011111, s.alarmRepeatWeekdays], [0b1111111, s.alarmRepeatEveryday]].map(([mask, lbl]) =>
              `<button type="button" class="dlg-chip flex1 ${a.repeatMask === mask ? 'on' : ''}" style="--dc:${acc};" data-dact="alarm-mask" data-val="${mask}">${esc(lbl)}</button>`
            ).join('')}
          </div>
          <div class="dlg-weekdays">
            ${s.alarmWeekdayShorts.map((wd, idx) => {
              const on = (a.repeatMask & (1 << idx)) !== 0;
              return `<button type="button" class="dlg-wd ${on ? 'on' : ''}" style="--dc:${acc};" data-dact="alarm-bit" data-val="${idx}">${esc(wd)}</button>`;
            }).join('')}
          </div>
          <button type="button" class="c-action-row" data-dact="alarm-ringtone">
            ${DI.icons.icon('music', 15, acc)}
            <div class="flex1 minw0"><div class="c-row-title">${esc(s.alarmRingtoneLabel)}</div><div class="c-desc">${esc(a.ringtone || ringtones[0])}</div></div>
            <span style="color:${acc};font-size:10.5px;font-weight:700;">${esc(s.alarmChooseRingtone)}</span>
          </button>
          <div class="c-row between" style="padding:2px 4px;">
            <div class="c-row gap6">${DI.icons.icon('vibration', 15, acc)}<span style="font-size:11.5px;font-weight:600;">${esc(s.alarmVibrateLabel)}</span></div>
            <button type="button" class="c-switch ${a.vibrate ? 'on' : ''}" data-dact="alarm-vib"><i></i></button>
          </div>
          <div class="c-row between">
            <button type="button" class="c-text-btn" data-dact="alarm-cancel">${esc(s.cancel)}</button>
            <button type="button" class="c-solid-btn" style="background:${acc};color:${pal.onPrimary};" data-dact="alarm-save">${esc(s.alarmSaveBtn)}</button>
          </div>
        </div>
      ` : ''}
      <div class="dlg-saved-list">
        ${alarms.map(al => `
          <div class="dlg-saved-row ${al.enabled ? 'on' : ''}">
            <div class="minw0 flex1" data-dact="alarm-edit" data-id="${al.id}" style="cursor:pointer;">
              <div class="c-row gap6">
                <strong class="tnum" style="font-size:17px;">${String(al.hour).padStart(2, '0')}:${String(al.minute).padStart(2, '0')}</strong>
                <span style="color:${acc};font-size:11px;font-weight:600;">${esc(al.label || s.alarmDefaultLabel)}</span>
              </div>
              <div class="c-desc">${al.repeatDaysMask === 0 ? esc(s.alarmRepeatOnce) : (al.repeatDaysMask === 0b1111111 ? esc(s.alarmRepeatEveryday) : (al.repeatDaysMask === 0b0011111 ? esc(s.alarmRepeatWeekdays) : 'Custom'))} • ${esc(al.ringtoneTitle || s.alarmRingtoneDefault)}</div>
            </div>
            <button type="button" class="c-switch ${al.enabled ? 'on' : ''}" data-dact="alarm-toggle" data-id="${al.id}"><i></i></button>
            <button type="button" class="dlg-x" data-dact="alarm-del" data-id="${al.id}">${DI.icons.icon('close', 14, pal.textSecondary)}</button>
          </div>
        `).join('')}
      </div>
    `;
  }

  function renderOnboardingDialog(s, pal) {
    const st = DI.state;
    const p = st.prefs;
    const step = st.onboardingStep;
    let body = '';
    if (step === 0) {
      body = `
        <div class="dlg-sub-h">${esc(s.onboardingStep1Title)}</div>
        ${segBar(['EN', 'VI', 'DE'], p.appLanguage === 'vi' ? 1 : (p.appLanguage === 'de-DE' ? 2 : 0), 'ob-lang')}
        <div class="c-row gap4">
          ${DI.themes.PACK_ORDER.map(k => {
            const pr = DI.themes.resolveAppPalette(k, p.appThemeMode, null);
            return `<button type="button" class="dlg-pack-mini ${p.appColorPack === k ? 'on' : ''}" data-dact="ob-pack" data-val="${k}">
              <i style="background:${pr.z1};"></i><i style="background:${pr.z4};"></i><i style="background:${pr.z6};"></i>
            </button>`;
          }).join('')}
        </div>
        ${segBar([s.hostModeBankingSafe, s.hostModeFullAccess], p.overlayHostMode, 'ob-host')}
        <div class="c-desc">${esc(p.overlayHostMode === 0 ? s.hostModeBankingSafeDesc : s.hostModeFullAccessDesc)}</div>
      `;
    } else if (step === 1) {
      body = `
        <div class="dlg-sub-h">${esc(s.onboardingStep2Title)}</div>
        <div class="c-desc">${esc(s.onboardingStep2Desc)}</div>
        ${checkRow('layers', p.overlayHostMode === 0 ? s.permOverlayTitle : s.permAccessibilityTitle, p.overlayHostMode === 0 ? s.permOverlayDesc : s.permAccessibilityDesc, p.overlayHostMode === 0 ? st.perms.overlay : st.perms.accessibility, s.badgeDone, s.badgeOpen, 'ob-perm', p.overlayHostMode === 0 ? 'overlay' : 'accessibility', pal, pal.z6)}
        ${checkRow('notifActive', s.permNotifTitle, s.permNotifDesc, st.perms.notification, s.badgeDone, s.badgeOpen, 'ob-perm', 'notification', pal, pal.z6)}
      `;
    } else {
      const y = p.calibration.home.idleOffsetYDp;
      body = `
        <div class="dlg-sub-h">${esc(s.onboardingStep3Title)}</div>
        <div class="c-desc">${esc(s.onboardingStep3Desc)}</div>
        ${sliderRow(s.offsetY, Math.round(y) + ' dp', y, 0, 56, 1, 'ob-offset-y')}
        <button type="button" class="c-outline-btn" data-dact="ob-try-live">${DI.icons.icon('play', 15, pal.z7)}<span>${esc(s.onboardingTryLiveBtn)}</span></button>
      `;
    }
    return `
      <div class="c-row between">
        <div class="c-row gap8">
          <span class="c-sq-ico" style="background:${DI.themes.hexAlpha(pal.z1, 0.16)};">${DI.icons.icon('sparkle', 17, pal.z1)}</span>
          <div><div class="dlg-title">${esc(s.onboardingTitle)}</div><div class="c-desc">OPPO A6 Pro 5G • ${esc(s.onboardingStepOf(step + 1, 3))}</div></div>
        </div>
        <button type="button" class="c-text-btn" data-dact="close">${esc(s.onboardingSkip)}</button>
      </div>
      <div class="c-row gap6">${[0, 1, 2].map(i => `<span class="ob-prog ${i <= step ? 'on' : ''}"></span>`).join('')}</div>
      ${body}
      <div class="c-row between" style="margin-top:6px;">
        ${step > 0 ? `<button type="button" class="c-text-btn" data-dact="ob-step" data-val="${step - 1}">${esc(s.onboardingBack)}</button>` : '<span></span>'}
        <button type="button" class="c-solid-btn" style="background:${pal.z1};color:${pal.onPrimary};" data-dact="${step < 2 ? 'ob-step' : 'close'}" data-val="${step + 1}">${esc(step < 2 ? s.onboardingNext : s.onboardingFinish)}</button>
      </div>
    `;
  }

  function renderQuickControlsDialog(s, pal) {
    const items = [
      ['torch', 'torchOn', s.torchOff, s.quickControlTorchDesc, pal.z3, false],
      ['pomodoro', 'pomo', s.pomodoroShort, s.quickControlPomodoroDesc, pal.z4, false],
      ['timer_5m', 'hourglass', s.timer5mShort, s.quickControlTimer5mDesc, pal.z4, false],
      ['calculator', 'calc', s.calculatorShort, s.quickControlCalcDesc, pal.z1, false],
      ['alarm', 'alarm', s.alarmShort, s.quickControlAlarmDesc, pal.z8, false],
      ['banking_pause', 'pauseCircle', s.bankingPauseShort, s.quickControlBankDesc, pal.z6, false],
      ['sleep_timer', 'bedtime', s.sleepTileShort, s.quickControlSleepDesc, pal.z7, false],
      ['screenshot', 'screenshot', s.screenshot, s.quickControlShotDesc, pal.z1, true],
      ['lock_screen', 'lock', s.lockScreenBtn, s.quickControlLockDesc, pal.z1, true]
    ];
    const sel = drafts.qcSlots;
    return `
      <div class="c-row between">
        <div class="minw0 flex1"><div class="dlg-title">${esc(s.quickControlsDialogTitle(sel.length))}</div><div class="c-desc">${esc(s.quickControlsDialogDesc)}</div></div>
        <button type="button" class="c-text-btn" data-dact="qc-reset">${esc(s.defaultBtn)}</button>
        <button type="button" class="c-text-btn strong" ${sel.length !== 4 ? 'disabled' : ''} data-dact="qc-done">${esc(s.done)}</button>
      </div>
      <div class="dlg-scroll-list">
        ${items.map(([key, ic, lbl, desc, col, reqAcc]) => {
          const idx = sel.indexOf(key);
          const on = idx >= 0;
          return `<button type="button" class="dlg-list-row" data-dact="qc-toggle" data-val="${key}">
            <span class="c-sq-ico" style="background:${DI.themes.hexAlpha(col, 0.16)};">${DI.icons.icon(ic, 16, col)}</span>
            <div class="minw0 flex1">
              <div class="c-row gap6"><span class="c-row-title">${esc(lbl)}</span>${reqAcc ? `<span class="c-tag" style="font-size:8.5px;background:${DI.themes.hexAlpha(pal.z6, 0.14)};color:${pal.z6};">${esc(s.quickControlFullModeTag)}</span>` : ''}</div>
              <div class="c-desc">${esc(desc)}</div>
            </div>
            <span class="dlg-num-badge ${on ? 'on' : ''}">${on ? idx + 1 : ''}</span>
          </button>`;
        }).join('')}
      </div>
    `;
  }

  function renderQuickAppsDialog(s, pal) {
    const sel = DI.state.prefs.quickLaunchPackages;
    const q = drafts.searchQuery.toLowerCase();
    const apps = DI.icons.APP_CATALOG.filter(a => !q || a.name.toLowerCase().includes(q) || a.pkg.includes(q));
    return `
      <div class="c-row between">
        <div class="minw0 flex1"><div class="dlg-title">${esc(s.quickAppsDialogTitle(sel.length))}</div><div class="c-desc">${esc(s.quickAppsDialogDesc)}</div></div>
        <button type="button" class="c-text-btn strong" data-dact="close">${esc(s.done)}</button>
      </div>
      <input type="text" class="c-input" id="dlg-search" value="${esc(drafts.searchQuery)}" placeholder="${esc(s.searchAppsHint)}" />
      <div class="dlg-scroll-list">
        ${apps.map(a => {
          const on = sel.includes(a.pkg);
          return `<button type="button" class="dlg-list-row" data-dact="qa-toggle" data-val="${a.pkg}">
            ${DI.icons.appBadgeHtml(a.pkg, 30, false)}
            <div class="minw0 flex1"><div class="c-row-title">${esc(a.name)}</div><div class="c-desc">${esc(a.pkg)}</div></div>
            <span class="dlg-chk ${on ? 'on' : ''}">${on ? DI.icons.icon('check', 13, pal.onPrimary) : ''}</span>
          </button>`;
        }).join('')}
      </div>
    `;
  }

  function renderAppsToggleDialog(title, desc, pkgSet, mode, s, pal) {
    const q = drafts.searchQuery.toLowerCase();
    const apps = DI.icons.APP_CATALOG.filter(a => !q || a.name.toLowerCase().includes(q) || a.pkg.includes(q));
    return `
      <div class="c-row between">
        <div class="minw0 flex1"><div class="dlg-title">${esc(title)}</div><div class="c-desc">${esc(desc)}</div></div>
        <button type="button" class="c-text-btn" data-dact="apps-reset" data-val="${mode}">${esc(s.defaultBtn)}</button>
        <button type="button" class="c-text-btn strong" data-dact="close">${esc(s.done)}</button>
      </div>
      <input type="text" class="c-input" id="dlg-search" value="${esc(drafts.searchQuery)}" placeholder="${esc(s.searchAppsHint)}" />
      <div class="dlg-scroll-list">
        ${apps.map(a => {
          const on = pkgSet.has(a.pkg);
          return `<button type="button" class="dlg-list-row" data-dact="apps-toggle" data-val="${mode}:${a.pkg}">
            ${DI.icons.appBadgeHtml(a.pkg, 28, false)}
            <div class="minw0 flex1"><div class="c-row-title">${esc(a.name)}</div><div class="c-desc">${esc(a.pkg)}</div></div>
            <span class="dlg-chk ${on ? 'on' : ''}">${on ? DI.icons.icon('check', 13, pal.onPrimary) : ''}</span>
          </button>`;
        }).join('')}
      </div>
    `;
  }

  function renderAppRulesDialog(s, pal) {
    const p = DI.state.prefs;
    const q = drafts.searchQuery.toLowerCase();
    const apps = DI.icons.APP_CATALOG.filter(a => !q || a.name.toLowerCase().includes(q));
    return `
      <div class="c-row between">
        <div class="minw0 flex1"><div class="dlg-title">${esc(s.appRulesDialogTitle)}</div><div class="c-desc">${esc(s.appRulesDialogDesc)}</div></div>
        <button type="button" class="c-text-btn strong" data-dact="close">${esc(s.close)}</button>
      </div>
      <input type="text" class="c-input" id="dlg-search" value="${esc(drafts.searchQuery)}" placeholder="${esc(s.searchAppsHint)}" />
      <div class="dlg-rules-hdr">
        <span class="flex1">${esc(s.colApp)}</span>
        <span class="rcol">${esc(s.colHide)}</span>
        <span class="rcol">${esc(s.colMute)}</span>
        <span class="rcol" style="color:${pal.z3};">${esc(s.colSensitive)}</span>
      </div>
      <div class="dlg-scroll-list">
        ${apps.map(a => {
          const h = p.hiddenInAppPackages.has(a.pkg);
          const m = p.mutedNotificationPackages.has(a.pkg);
          const l = p.sensitiveNotificationPackages.has(a.pkg);
          return `<div class="dlg-rules-row">
            <div class="minw0 flex1"><div class="c-row-title">${esc(a.name)}</div><div class="c-desc">${esc(a.cat)}</div></div>
            <button type="button" class="dlg-chk sm ${h ? 'on' : ''}" data-dact="rule-toggle" data-val="hide:${a.pkg}">${h ? DI.icons.icon('check', 11, pal.onPrimary) : ''}</button>
            <button type="button" class="dlg-chk sm ${m ? 'on' : ''}" data-dact="rule-toggle" data-val="mute:${a.pkg}">${m ? DI.icons.icon('check', 11, pal.onPrimary) : ''}</button>
            <button type="button" class="dlg-chk sm warn ${l ? 'on' : ''}" data-dact="rule-toggle" data-val="sens:${a.pkg}">${l ? DI.icons.icon('check', 11, pal.onPrimary) : ''}</button>
          </div>`;
        }).join('')}
      </div>
    `;
  }

  function renderWeatherDialog(s, pal) {
    const st = DI.state;
    const p = st.prefs;
    const q = drafts.searchQuery.toLowerCase();
    const list = DI.util.WEATHER_PRESETS.filter(c => !q || c.city.toLowerCase().includes(q) || c.country.toLowerCase().includes(q));
    return `
      <div class="c-row between">
        <div class="minw0 flex1"><div class="dlg-title">${esc(s.weatherDialogTitle)}</div><div class="c-desc">${esc(s.weatherDialogDesc)}</div></div>
        <button type="button" class="c-text-btn strong" data-dact="close">${esc(s.done)}</button>
      </div>
      <div class="dlg-subcard">
        <div class="c-row between">
          <div class="c-row gap8 flex1 minw0">
            ${DI.icons.icon('myLocation', 17, pal.z1)}
            <div class="minw0 flex1"><div class="c-row-title">${esc(s.weatherUseLocTitle)}</div><div class="c-desc">${esc(st.perms.location ? s.weatherUseLocGranted : s.weatherUseLocNeedPerm)}</div></div>
          </div>
          <button type="button" class="c-switch ${p.weatherUseDeviceLocation ? 'on' : ''}" data-dact="weather-loc"><i></i></button>
        </div>
      </div>
      <input type="text" class="c-input" id="dlg-search" value="${esc(drafts.searchQuery)}" placeholder="${esc(s.weatherSearchHint)}" />
      <div style="font-size:11px;font-weight:700;color:${pal.z1};">${esc(s.weatherCurrentCityLabel(p.weatherCityName))}</div>
      <div class="dlg-scroll-list">
        ${list.map(c => {
          const cur = c.city === p.weatherCityName;
          return `<button type="button" class="dlg-list-row" data-dact="weather-pick" data-val="${esc(c.city)}">
            ${DI.icons.icon('location', 16, cur ? pal.z1 : pal.textSecondary)}
            <div class="minw0 flex1"><div class="c-row-title" style="${cur ? `color:${pal.z1};font-weight:700;` : ''}">${esc(c.city)}</div><div class="c-desc">${esc(c.country)}</div></div>
            <span class="tnum" style="font-weight:700;color:${pal.z8};">${c.tempC}°C</span>
          </button>`;
        }).join('')}
      </div>
    `;
  }

  function renderCustomPomoDialog(s, pal) {
    return `
      <div class="dlg-title">${esc(s.pomodoroCustomTitle)}</div>
      ${sliderRow(s.pomodoroFocusMinLabel, drafts.pomoFocus + 'm', drafts.pomoFocus, 5, 120, 5, 'pomo-focus')}
      ${sliderRow(s.pomodoroBreakMinLabel, drafts.pomoBreak + 'm', drafts.pomoBreak, 1, 30, 1, 'pomo-break')}
      <div class="c-row between" style="margin-top:8px;">
        <button type="button" class="c-text-btn" data-dact="close">${esc(s.done)}</button>
        <button type="button" class="c-solid-btn" style="background:${pal.z4};color:${pal.onPrimary};" data-dact="pomo-start">${esc(s.pomodoroStartBtn)}</button>
      </div>
    `;
  }

  function renderUninstallDialog(s, pal) {
    return `
      <div class="dlg-title" style="color:${pal.z9};">${esc(s.uninstallDialogTitle)}</div>
      <div class="c-desc" style="font-size:12px;line-height:1.5;">${esc(s.uninstallDialogBody)}</div>
      <div class="c-row between" style="margin-top:10px;">
        <button type="button" class="c-text-btn" data-dact="close">${esc(s.cancel)}</button>
        <button type="button" class="c-solid-btn" style="background:${pal.z9};color:#FFF;" data-dact="uninstall-confirm">${esc(s.uninstallConfirm)}</button>
      </div>
    `;
  }

  // --- Event Delegation for Companion App, Environment, and Dialogs ---
  function bindEnvEvents() {
    envBound = true;
    const screen = document.getElementById('phone-screen');
    if (!screen) return;
    screen.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-env]');
      if (!btn) return;
      const st = DI.state;
      switch (btn.dataset.env) {
        case 'open-app': st.openCompanionApp(0); break;
        case 'play-spotify': st.ensureMedia(0, true); break;
        case 'open-bank': st.phoneScreenMode = 'bank'; st.runtime.isLocked = false; st.runtime.isLandscape = false; st.runtime.foregroundPackage = 'com.vietinbank.ipay'; st.emit('all'); break;
        case 'open-game': st.phoneScreenMode = 'game'; st.runtime.isLocked = false; st.runtime.isLandscape = true; st.runtime.foregroundPackage = 'com.tencent.ig'; st.emit('all'); break;
        case 'hs-maps': st.toggleNavigation(true); st.runtime.isExpanded = true; st.emit('all'); break;
        case 'hs-social': st.triggerNotification('normal', false); break;
        case 'hs-tools': st.openQuickActions(0); break;
        case 'hs-messenger': st.triggerNotification('normal', true); st.runtime.isReplyInputOpen = true; st.emit('all'); break;
        case 'hs-tiktok': st.postTransient({ id: 'notif_tt_' + Date.now(), type: 'notification', priority: 1, sourcePackage: 'com.ss.android.ugc.trill', appName: 'TikTok', senderTitle: 'TikTok LIVE', messageText: 'Tap to open TikTok in ColorOS Floating Window (mode=100)!', isSensitive: false, forceMaskAlways: false, canDirectReply: false }, 7000); break;
        case 'hs-chrome': st.toggleDownload(false); st.runtime.isExpanded = true; st.emit('all'); break;
        case 'open-qs': st.qsShadeOpen = true; st.emit('all'); break;
        case 'close-qs': st.qsShadeOpen = false; st.emit('all'); break;
        case 'go-wallpaper': st.phoneScreenMode = 'wallpaper'; st.runtime.isLandscape = false; st.runtime.foregroundPackage = null; st.emit('all'); break;
        case 'unlock-fp': st.triggerUnlock(); break;
        case 'lock-test-notif': st.triggerNotification('lockscreen', false); break;
        case 'toggle-bank-pause': st.toggleBankingPause(); break;
        case 'disable-acc-now': st.perms.accessibility = false; st.prefs.overlayHostMode = 0; st.showToast('AccessibilityService.disableSelf() completed ✓'); st.emit('all'); break;
        case 'bank-test-otp': st.triggerNotification('applock', true); break;
        case 'toggle-hide-land': st.prefs.hideInLandscape = !st.prefs.hideInLandscape; st.emit('all'); break;
        case 'game-p0-call': st.triggerCall(true, false); break;
        case 'qs-bt': st.qsShadeOpen = false; st.triggerBluetooth(true); break;
        case 'qs-torch': st.runtime.isTorchOn = !st.runtime.isTorchOn; st.emit('all'); break;
        case 'qs-ringer': st.qsShadeOpen = false; st.triggerRinger('SILENT'); break;
      }
    });
  }

  function bindCompanionEvents() {
    companionBound = true;
    const shell = document.getElementById('companion-app-shell');
    if (!shell) return;

    shell.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-cact]');
      if (!btn) return;
      const st = DI.state;
      const p = st.prefs;
      const act = btn.dataset.cact;
      const val = btn.dataset.val;

      switch (act) {
        case 'nav-tab': st.appTab = parseInt(val, 10); st.emit('all'); break;
        case 'set-theme': p.appThemeMode = parseInt(val, 10); st.emit('all'); break;
        case 'set-lang': p.appLanguage = val; st.emit('all'); break;
        case 'set-lang-idx': p.appLanguage = ['en-US', 'vi', 'de-DE'][parseInt(val, 10)] || 'en-US'; st.emit('all'); break;
        case 'toggle-master': p.masterEnabled = !p.masterEnabled; st.emit('all'); break;
        case 'bank-pause': st.toggleBankingPause(); break;
        case 'toggle-pomo-mute': p.pomodoroFocusMuteEnabled = !p.pomodoroFocusMuteEnabled; st.emit('all'); break;
        case 'start-pomo': {
          const [fm, bm] = val.split(',').map(Number);
          st.startPomodoro(fm, bm, 'focus');
          break;
        }
        case 'save-pin': {
          const inp = document.getElementById('home-pin-input');
          if (inp) p.quickStudyPinText = inp.value.trim();
          st.showToast('Quick Study Pin saved & synced to Island!');
          st.emit('all');
          break;
        }
        case 'clear-pin': p.quickStudyPinText = ''; st.emit('all'); break;
        case 'quick-timer': st.startTimer('COUNTDOWN', parseInt(val, 10)); break;
        case 'quick-sw': st.startTimer('STOPWATCH'); break;
        case 'open-qp': st.openQuickActions(0); break;
        case 'stop-timer': st.stopTimer(); break;
        case 'demo-split': st.triggerSplitIsland(false); break;
        case 'demo-maps': st.toggleNavigation(false); break;
        case 'demo-dl': st.toggleDownload(false); break;
        case 'demo-ul': st.toggleDownload(true); break;
        case 'demo-msg': st.triggerNotification('normal', false); break;
        case 'demo-call': st.toggleDemoCall(); break;
        case 'demo-media': st.toggleDemoMedia(); break;
        case 'demo-media-exp': st.ensureMedia(st.runtime.selectedSessionIdx, true); break;
        case 'demo-wallet': st.triggerWallet(); break;
        case 'demo-bt': st.triggerBluetooth(false); break;
        case 'demo-vooc': st.triggerSuperVooc(); break;
        case 'demo-unlock': st.triggerUnlock(); break;
        case 'demo-silent': st.triggerRinger('SILENT'); break;
        case 'set-power': p.powerMode = parseInt(val, 10); st.emit('all'); break;
        case 'set-charge-limit': p.chargeLimitAlertPct = parseInt(val, 10); if (p.chargeLimitAlertPct > 0) st.triggerChargeLimitAlert(); else st.emit('all'); break;
        case 'clear-lyrics-cache': st.runtime.lyricsCacheCount = 0; st.runtime.lyricsCacheKb = 0; st.showToast('Cleared offline LRC disk cache'); st.emit('all'); break;
        case 'pref-bool': p[val] = !p[val]; st.emit('all'); break;
        case 'set-idle-mode': p.idlePillInfoMode = parseInt(val, 10); st.emit('all'); break;
        case 'set-style-sub': st.styleSubTab = parseInt(val, 10); st.runtime.isLocked = (st.styleSubTab === 1); st.emit('all'); break;
        case 'toggle-acc': {
          const id = parseInt(val, 10);
          if (st.styleOpenCards.has(id)) st.styleOpenCards.delete(id); else st.styleOpenCards.add(id);
          st.emit('all');
          break;
        }
        case 'copy-home-to-lock': p.calibration.lock = { ...p.calibration.home }; st.showToast('Copied all 6 geometries from Home → Lock'); st.emit('all'); break;
        case 'sync-idle-pos': {
          const [pk, target] = val.split(':');
          const pr = p.calibration[pk];
          pr[target + 'OffsetXDp'] = pr.idleOffsetXDp;
          pr[target + 'OffsetYDp'] = pr.idleOffsetYDp;
          st.showToast('Synced X/Y position with Idle Pill');
          st.emit('all');
          break;
        }
        case 'toggle-expand-preview':
          if (st.runtime.isExpanded) st.collapse(true); else st.openQuickActions(0);
          break;
        case 'set-spring': {
          const [d, k] = val.split(',').map(Number);
          p.calibration.springDamping = d;
          p.calibration.springStiffness = k;
          st.emit('all');
          break;
        }
        case 'reset-cal': p.calibration = DI.util.defaultCalibration(); st.showToast('Reset all Home & Lock calibration to defaults'); st.emit('all'); break;
        case 'set-pack': p.appColorPack = val; st.customColorOverrides = null; st.emit('all'); break;
        case 'set-font-idx': p.appFontPreset = ['IBM_PLEX_SANS', 'BE_VIETNAM_PRO', 'SYSTEM_ROBOTO'][parseInt(val, 10)] || 'IBM_PLEX_SANS'; st.emit('all'); break;
        case 'set-host-mode': {
          const m = parseInt(val, 10);
          p.overlayHostMode = m;
          st.perms.accessibility = (m === 1);
          st.showToast(m === 0 ? 'Switched to Banking-Safe Mode (0 Accessibility)' : 'Switched to Full Lockscreen Mode (Accessibility Active)');
          st.emit('all');
          break;
        }
        case 'disable-acc': st.perms.accessibility = false; p.overlayHostMode = 0; st.showToast('AccessibilityService.disableSelf() executed ✓'); st.emit('all'); break;
        case 'toggle-dev-clean': st.perms.devModeEnabled = !st.perms.devModeEnabled; st.perms.usbDebuggingEnabled = st.perms.devModeEnabled; st.emit('all'); break;
        case 'set-bank-resume': p.bankingAutoResumeMinutes = [0, 3, 5, 10][parseInt(val, 10)] || 0; st.emit('all'); break;
        case 'toggle-perm': st.perms[val] = !st.perms[val]; st.emit('all'); break;
        case 'toggle-headsup':
          if (!st.perms.writeSecure) { st.perms.writeSecure = true; p.suppressNativeHeadsUp = true; st.showToast('Simulated ADB WRITE_SECURE_SETTINGS granted & Heads-Up suppressed'); }
          else p.suppressNativeHeadsUp = !p.suppressNativeHeadsUp;
          st.emit('all');
          break;
        case 'toggle-adb': st.showAdbCommands = !st.showAdbCommands; st.emit('all'); break;
        case 'copy-adb': {
          const cmd = val === 'grant'
            ? 'adb shell pm grant com.oppo.dynamicisland android.permission.WRITE_SECURE_SETTINGS'
            : 'adb shell settings put global heads_up_notifications_enabled 1';
          if (navigator.clipboard) navigator.clipboard.writeText(cmd).catch(() => {});
          st.showToast('Copied ADB command to clipboard!');
          break;
        }
        case 'export-json': st.exportSettingsJson(); break;
        case 'import-json': document.getElementById('json-import-input')?.click(); break;
        case 'restore-sys': p.suppressNativeHeadsUp = false; st.perms.fingerprintSoundDisabled = false; st.showToast('3-Layer Safe Restore: System defaults restored ✓'); st.emit('all'); break;
        case 'open-dlg': openPreparedDialog(val); break;
        default:
          if (act.startsWith('set-bubble-side:')) {
            const pk = act.split(':')[1];
            p.calibration[pk].splitBubbleOnLeft = parseInt(val, 10) === 0;
            st.emit('all');
          }
      }
    });

    shell.addEventListener('input', (e) => {
      const rng = e.target.closest('[data-crange]');
      if (!rng) return;
      const st = DI.state;
      const p = st.prefs;
      const key = rng.dataset.crange;
      const num = parseFloat(rng.value);
      if (key === 'auto-collapse') p.expandedAutoCollapseSec = num <= 2 ? 0 : Math.round(num);
      else if (key === 'spring-damp') p.calibration.springDamping = num;
      else if (key === 'spring-stiff') p.calibration.springStiffness = num;
      else if (key === 'glow-intensity') p.ambientGlowIntensity = num;
      else if (key === 'marquee-speed') p.marqueeSpeedDp = num;
      else if (key.startsWith('cal:')) {
        const [, pk, field] = key.split(':');
        p.calibration[pk][field] = num;
      }
      // Update label live & refresh overlay immediately without losing slider drag!
      const lbl = rng.closest('.c-slider-block')?.querySelector('.c-sl-val');
      if (lbl) {
        if (key === 'auto-collapse') lbl.textContent = p.expandedAutoCollapseSec === 0 ? 'Off' : p.expandedAutoCollapseSec + 's';
        else if (key === 'spring-damp') lbl.textContent = num.toFixed(2);
        else if (key === 'spring-stiff') lbl.textContent = String(Math.round(num));
        else if (key === 'glow-intensity') lbl.textContent = Math.round(num * 100) + '%';
        else if (key === 'marquee-speed') lbl.textContent = Math.round(num) + ' dp/s';
        else lbl.textContent = Math.round(num) + ' dp';
      }
      DI.overlay.render();
    });
  }

  function openPreparedDialog(name, meta) {
    const st = DI.state;
    drafts.searchQuery = '';
    if (name === 'quickControls') drafts.qcSlots = [...st.prefs.quickControlSlots];
    if (name === 'customPomo') { drafts.pomoFocus = st.prefs.pomodoroFocusMin; drafts.pomoBreak = st.prefs.pomodoroBreakMin; }
    if (name === 'alarmManager') drafts.alarm.editing = st.prefs.customAlarms.length === 0;
    if (name === 'onboarding') st.onboardingStep = 0;
    if (name === 'calendarAdd') {
      const editEv = meta?.editId ? st.prefs.customCalendarEvents.find(e => e.id === meta.editId) : null;
      drafts.cal = editEv
        ? { ...editEv }
        : { id: 0, title: '', location: '', dateIso: DI.util.toIsoDate(new Date()), startMin: 450, durMin: 90, repeat: 'NONE', colorZone: 0 };
    }
    st.openDialog(name, meta);
  }

  function bindDialogEvents() {
    dialogBound = true;
    const bd = document.getElementById('phone-dialog-backdrop');
    if (!bd) return;

    bd.addEventListener('click', (e) => {
      if (e.target === bd) { DI.state.closeDialog(); return; }
      const btn = e.target.closest('[data-dact],[data-cact]');
      if (!btn) return;
      const st = DI.state;
      const p = st.prefs;
      const act = btn.dataset.dact || btn.dataset.cact;
      const val = btn.dataset.val;
      const id = btn.dataset.id ? parseInt(btn.dataset.id, 10) : 0;

      switch (act) {
        case 'close': st.closeDialog(); break;
        case 'cal-date': drafts.cal.dateIso = val; renderDialogs(); break;
        case 'cal-start': drafts.cal.startMin = parseInt(val, 10); renderDialogs(); break;
        case 'cal-dur': drafts.cal.durMin = parseInt(val, 10); renderDialogs(); break;
        case 'cal-rep': drafts.cal.repeat = val; renderDialogs(); break;
        case 'cal-col': drafts.cal.colorZone = parseInt(val, 10); renderDialogs(); break;
        case 'cal-load': {
          const ev = p.customCalendarEvents.find(x => x.id === id);
          if (ev) { drafts.cal = { ...ev }; renderDialogs(); }
          break;
        }
        case 'cal-del':
          p.customCalendarEvents = p.customCalendarEvents.filter(x => x.id !== id);
          st.emit('all');
          break;
        case 'cal-save': {
          const title = (document.getElementById('dlg-cal-title')?.value || drafts.cal.title).trim();
          const location = (document.getElementById('dlg-cal-loc')?.value || drafts.cal.location).trim();
          if (!title) { st.showToast('Please enter a subject/title'); return; }
          const entry = { ...drafts.cal, id: drafts.cal.id || Date.now(), title, location, isCustom: true };
          const idx = p.customCalendarEvents.findIndex(x => x.id === entry.id);
          if (idx >= 0) p.customCalendarEvents[idx] = entry; else p.customCalendarEvents.push(entry);
          st.closeDialog();
          st.openQuickActions(2);
          st.showToast(`Saved "${title}" to Island Calendar!`);
          break;
        }
        case 'alarm-new':
          drafts.alarm = { editing: true, id: 0, label: '', hour: 6, minute: 30, repeatMask: 0, ringtone: 'ColorOS Morning Breeze', vibrate: true };
          renderDialogs();
          break;
        case 'alarm-test':
          st.closeDialog();
          st.triggerAlarmRinging();
          break;
        case 'alarm-preset': {
          const [hh, mm] = val.split(',').map(Number);
          drafts.alarm.hour = hh; drafts.alarm.minute = mm; renderDialogs(); break;
        }
        case 'alarm-mask': drafts.alarm.repeatMask = parseInt(val, 10); renderDialogs(); break;
        case 'alarm-bit': drafts.alarm.repeatMask ^= (1 << parseInt(val, 10)); renderDialogs(); break;
        case 'alarm-ringtone': {
          const list = ['ColorOS Morning Breeze', 'Gentle Chimes', 'Zen Bell', 'Digital Pulse'];
          drafts.alarm.ringtone = list[(list.indexOf(drafts.alarm.ringtone) + 1) % list.length];
          renderDialogs();
          break;
        }
        case 'alarm-vib': drafts.alarm.vibrate = !drafts.alarm.vibrate; renderDialogs(); break;
        case 'alarm-cancel': drafts.alarm.editing = false; renderDialogs(); break;
        case 'alarm-edit': {
          const found = p.customAlarms.find(x => x.id === id);
          if (found) { drafts.alarm = { editing: true, id: found.id, label: found.label, hour: found.hour, minute: found.minute, repeatMask: found.repeatDaysMask, ringtone: found.ringtoneTitle, vibrate: found.vibrate }; renderDialogs(); }
          break;
        }
        case 'alarm-save': {
          const lbl = (document.getElementById('dlg-alarm-lbl')?.value || drafts.alarm.label).trim();
          const tVal = document.getElementById('dlg-alarm-time')?.value;
          if (tVal && tVal.includes(':')) { const [h, m] = tVal.split(':').map(Number); drafts.alarm.hour = h; drafts.alarm.minute = m; }
          const entry = { id: drafts.alarm.id || Date.now(), label: lbl, hour: drafts.alarm.hour, minute: drafts.alarm.minute, repeatDaysMask: drafts.alarm.repeatMask, ringtoneTitle: drafts.alarm.ringtone, vibrate: drafts.alarm.vibrate, enabled: true };
          const idx = p.customAlarms.findIndex(x => x.id === entry.id);
          if (idx >= 0) p.customAlarms[idx] = entry; else p.customAlarms.push(entry);
          drafts.alarm.editing = false;
          st.showToast(`Alarm set for ${String(entry.hour).padStart(2, '0')}:${String(entry.minute).padStart(2, '0')}`);
          st.emit('all');
          break;
        }
        case 'alarm-toggle': {
          const al = p.customAlarms.find(x => x.id === id);
          if (al) al.enabled = !al.enabled;
          st.emit('all');
          break;
        }
        case 'alarm-del':
          p.customAlarms = p.customAlarms.filter(x => x.id !== id);
          st.emit('all');
          break;
        case 'ob-lang': p.appLanguage = ['en-US', 'vi', 'de-DE'][parseInt(val, 10)]; st.emit('all'); break;
        case 'ob-pack': p.appColorPack = val; st.customColorOverrides = null; st.emit('all'); break;
        case 'ob-host': p.overlayHostMode = parseInt(val, 10); st.perms.accessibility = (p.overlayHostMode === 1); st.emit('all'); break;
        case 'ob-perm': st.perms[val] = !st.perms[val]; st.emit('all'); break;
        case 'ob-step': st.onboardingStep = parseInt(val, 10); renderDialogs(); break;
        case 'ob-try-live': st.ensureMedia(0, false); st.showToast('Look at the Dynamic Island at the top!'); break;
        case 'qc-toggle': {
          const i = drafts.qcSlots.indexOf(val);
          if (i >= 0) drafts.qcSlots.splice(i, 1);
          else if (drafts.qcSlots.length < 4) drafts.qcSlots.push(val);
          renderDialogs();
          break;
        }
        case 'qc-reset': drafts.qcSlots = [...DI.util.DEFAULT_QUICK_CONTROLS]; renderDialogs(); break;
        case 'qc-done':
          if (drafts.qcSlots.length === 4) { p.quickControlSlots = [...drafts.qcSlots]; st.closeDialog(); st.showToast('Updated 4 Quick Control slots!'); }
          break;
        case 'qa-toggle': {
          const idx = p.quickLaunchPackages.indexOf(val);
          if (idx >= 0) p.quickLaunchPackages.splice(idx, 1);
          else if (p.quickLaunchPackages.length < 8) p.quickLaunchPackages.push(val);
          st.emit('all');
          break;
        }
        case 'apps-toggle': {
          const [mode, pkg] = val.split(':');
          const set = mode === 'allowed' ? p.allowedNotificationPackages : p.floatingWindowPackages;
          if (set.has(pkg)) set.delete(pkg); else set.add(pkg);
          st.emit('all');
          break;
        }
        case 'apps-reset':
          if (val === 'allowed') p.allowedNotificationPackages = new Set(DI.util.DEFAULT_ALLOWED_NOTIFS);
          else p.floatingWindowPackages = new Set(DI.util.DEFAULT_FLOATING_APPS);
          st.emit('all');
          break;
        case 'rule-toggle': {
          const [kind, pkg] = val.split(':');
          const set = kind === 'hide' ? p.hiddenInAppPackages : (kind === 'mute' ? p.mutedNotificationPackages : p.sensitiveNotificationPackages);
          if (set.has(pkg)) set.delete(pkg); else set.add(pkg);
          st.emit('all');
          break;
        }
        case 'weather-loc': p.weatherUseDeviceLocation = !p.weatherUseDeviceLocation; st.emit('all'); break;
        case 'weather-pick': {
          const c = DI.util.WEATHER_PRESETS.find(x => x.city === val);
          if (c) { p.weatherCityName = c.city; st.runtime.weather = { tempC: c.tempC, condition: c.condition, locationLabel: c.city }; }
          st.closeDialog();
          st.showToast(`Weather city set to ${val}`);
          break;
        }
        case 'pomo-start':
          p.pomodoroFocusMin = drafts.pomoFocus;
          p.pomodoroBreakMin = drafts.pomoBreak;
          st.closeDialog();
          st.startPomodoro(drafts.pomoFocus, drafts.pomoBreak, 'focus');
          break;
        case 'uninstall-confirm':
          st.closeDialog();
          st.showToast('Safe Uninstall: 3-layer system defaults restored & overlay detached ✓');
          break;
      }
    });

    bd.addEventListener('input', (e) => {
      if (e.target.id === 'dlg-cal-title') { drafts.cal.title = e.target.value; updateCalPreviewLive(); }
      else if (e.target.id === 'dlg-cal-loc') { drafts.cal.location = e.target.value; updateCalPreviewLive(); }
      else if (e.target.id === 'dlg-cal-datepick') { drafts.cal.dateIso = e.target.value; renderDialogs(); }
      else if (e.target.id === 'dlg-alarm-lbl') { drafts.alarm.label = e.target.value; }
      else if (e.target.id === 'dlg-search') {
        drafts.searchQuery = e.target.value;
        renderDialogs();
        const inp = document.getElementById('dlg-search');
        if (inp) { inp.focus(); inp.setSelectionRange(inp.value.length, inp.value.length); }
      } else if (e.target.dataset.crange === 'ob-offset-y') {
        const y = parseFloat(e.target.value);
        const h = DI.state.prefs.calibration.home;
        h.idleOffsetYDp = h.compactOffsetYDp = h.notifOffsetYDp = h.systemOffsetYDp = h.expandedOffsetYDp = y;
        const lbl = e.target.closest('.c-slider-block')?.querySelector('.c-sl-val');
        if (lbl) lbl.textContent = Math.round(y) + ' dp';
        DI.overlay.render();
      } else if (e.target.dataset.crange === 'pomo-focus') {
        drafts.pomoFocus = parseInt(e.target.value, 10);
        const lbl = e.target.closest('.c-slider-block')?.querySelector('.c-sl-val');
        if (lbl) lbl.textContent = drafts.pomoFocus + 'm';
      } else if (e.target.dataset.crange === 'pomo-break') {
        drafts.pomoBreak = parseInt(e.target.value, 10);
        const lbl = e.target.closest('.c-slider-block')?.querySelector('.c-sl-val');
        if (lbl) lbl.textContent = drafts.pomoBreak + 'm';
      }
    });
  }

  function updateCalPreviewLive() {
    const prev = document.querySelector('.dlg-amoled-preview');
    if (!prev) return;
    const s = DI.i18n.t(DI.state.prefs.appLanguage);
    const titleEl = prev.querySelector('.minw0 > div:first-child');
    if (titleEl) titleEl.textContent = drafts.cal.title.trim() || s.calendarFieldTitleHint;
  }

  DI.companion = {
    render() {
      renderPhoneEnvironment();
      renderCompanionApp();
      renderDialogs();
    },
    openPreparedDialog
  };
})();
