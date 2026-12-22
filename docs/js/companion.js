/* Dynamic Island v5.1.0 — Streamlined Pastel 4-Tab Companion App, 9 Semantic Dialogs, Lockscreen, Bank App & ColorOS QS Shade */
(function () {
  const DI = (window.DI = window.DI || {});

  const esc = s => String(s == null ? '' : s)
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

  let companionBound = false;
  let dialogBound = false;
  let envBound = false;

  // Ephemeral form drafts for interactive dialogs (preserved across live ticks)
  const drafts = {
    cal: { id: 0, title: '', location: '', dateIso: DI.util.toIsoDate(new Date()), startMin: 450, durMin: 90, repeat: 'NONE', colorZone: 0, reminderMin: 15, syncGoogle: true },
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

  function packShortName(key, s) {
    const map = {
      CATPPUCCIN: s.colorPackCatppuccin,
      PASTEL_OCEAN: s.colorPackPastelOcean,
      ROSE_PINE: s.colorPackRosePine,
      NORD_ARCTIC: s.colorPackNord,
      MATCHA_SAGE: s.colorPackMatcha,
      GRAPHITE_PRO: s.colorPackGraphite
    };
    return map[key] || 'Catppuccin';
  }

  // --- Miniature SVG Step-Response Spring Curve (exact damped oscillator physics matching AppearanceTab.kt!) ---
  function springCurveSvg(damping, stiffness, color) {
    const zeta = Math.max(0.55, Math.min(1.0, damping));
    const wn = Math.sqrt(Math.max(120, stiffness)) * 0.42;
    const pts = [];
    const W = 72, H = 26, padX = 3, topY = 5, botY = 23, targetY = 9;
    const steps = 28;
    for (let i = 0; i <= steps; i++) {
      const u = i / steps;
      const t = u * 1.15;
      let yNorm;
      if (zeta < 0.999) {
        const wd = wn * Math.sqrt(1 - zeta * zeta);
        const env = Math.exp(-zeta * wn * t);
        yNorm = 1 - env * (Math.cos(wd * t) + (zeta / Math.sqrt(1 - zeta * zeta)) * Math.sin(wd * t));
      } else {
        const env = Math.exp(-wn * t);
        yNorm = 1 - env * (1 + wn * t);
      }
      const x = (padX + u * (W - padX * 2)).toFixed(1);
      const y = Math.max(2, Math.min(H - 2, botY - yNorm * (botY - targetY))).toFixed(1);
      pts.push(`${x},${y}`);
    }
    return `<svg class="c-spring-svg" viewBox="0 0 ${W} ${H}" aria-hidden="true">
      <line x1="${padX}" y1="${targetY}" x2="${W - padX}" y2="${targetY}" stroke="${DI.themes.hexAlpha(color, 0.25)}" stroke-width="1" stroke-dasharray="2.5 2.5"/>
      <polyline fill="none" stroke="${color}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" points="${pts.join(' ')}"/>
    </svg>`;
  }

  // --- 1. Home Wallpaper Lower Dock + Lockscreen + Banking/Game Sim + ColorOS QS Shade ---
  function renderPhoneEnvironment() {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const s = DI.i18n.t(p.appLanguage);
    const pal = appPalette();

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

    const appLayer = document.getElementById('companion-app-layer');
    if (appLayer) {
      appLayer.classList.toggle('hidden', st.phoneScreenMode !== 'app' || r.isLocked || st.viewport === 'top');
    }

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
              ${DI.icons.icon(safe ? 'verified' : 'warn', 26, safe ? '#A6E3A1' : '#F9E2AF')}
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
              <button type="button" class="sim-act-btn" data-env="bank-test-otp">${DI.icons.icon('lock', 16, '#89B4FA')}<span>Simulate Masked Bank OTP (App-Lock)</span></button>
              <button type="button" class="sim-act-btn" data-env="bank-test-smart-otp">${DI.icons.icon('otp', 16, '#A6E3A1')}<span>Simulate SMS OTP 1-Tap Copy</span></button>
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

    const dim = document.getElementById('brightness-dimmer');
    if (dim) dim.style.opacity = ((1 - r.brightnessFrac) * 0.58).toFixed(3);

    if (!envBound) bindEnvEvents();
  }

  // --- 2. Full 4-Tab Liquid Glass Companion App (`MainScreen.kt` v5.0.0) ---
  function renderCompanionApp() {
    const shell = document.getElementById('companion-app-shell');
    if (!shell) return;
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const s = DI.i18n.t(p.appLanguage);
    const pal = appPalette();

    const prevScroll = shell.querySelector('.comp-scroll')?.scrollTop || 0;
    const activeInputId = document.activeElement?.closest('#companion-app-shell')?.id || null;

    const tabTitles = [s.topBarHome, s.topBarFeatures, s.topBarAppearance, s.topBarSystem];
    const tabZones = [pal.z1, pal.z5, pal.z7, pal.z6];
    const activeTabCol = tabZones[st.appTab] || pal.z1;

    shell.setAttribute('data-tab', String(st.appTab));
    shell.style.setProperty('--tab-accent', activeTabCol);
    shell.style.setProperty('--tab-glow', DI.themes.hexAlpha(activeTabCol, pal.isDark ? 0.16 : 0.10));

    const liveDotCol = !p.masterEnabled ? pal.textSecondary : (r.isBankingPaused ? pal.z3 : pal.z6);

    let bodyHtml = '';
    if (st.appTab === 0) bodyHtml = renderHomeTab(s, pal);
    else if (st.appTab === 1) bodyHtml = renderFeaturesTab(s, pal);
    else if (st.appTab === 2) bodyHtml = renderAppearanceTab(s, pal);
    else bodyHtml = renderSystemTab(s, pal);

    shell.innerHTML = `
      <div class="comp-topbar" style="flex-direction:column;align-items:stretch;gap:7px;">
        <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;">
          <div class="comp-brand-left minw0 flex1">
            <div class="comp-mini-island" title="Live Island Status">
              <span class="c-status-dot sm ${p.masterEnabled && !r.isBankingPaused ? 'on' : ''}" style="--dot-c:${liveDotCol};"></span>
              <span class="comp-mini-lens"></span>
            </div>
            <div class="comp-title">${esc(tabTitles[st.appTab])}</div>
          </div>
          <span class="tnum" style="font-size:9.5px;font-weight:700;color:${activeTabCol};background:${DI.themes.hexAlpha(activeTabCol, 0.15)};border:1px solid ${DI.themes.hexAlpha(activeTabCol, 0.36)};border-radius:9px;padding:2px 7px;white-space:nowrap;">v5.1.0 · 120Hz</span>
        </div>
        <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;">
          <div class="comp-sub" style="color:${activeTabCol};font-weight:600;">OPPO CPH2781</div>
          <div class="comp-top-actions">
            <div class="comp-seg-mini">
              ${[[0, 'dark'], [1, 'light'], [2, 'brightAuto']].map(([m, ic]) =>
                `<button type="button" class="${p.appThemeMode === m ? 'on' : ''}" data-cact="set-theme" data-val="${m}">${DI.icons.icon(ic, 11.5, p.appThemeMode === m ? pal.onPrimary : pal.textSecondary)}</button>`
              ).join('')}
            </div>
            <div class="comp-seg-mini">
              ${[['en-US', 'EN'], ['vi', 'VI'], ['de-DE', 'DE']].map(([code, lbl]) =>
                `<button type="button" class="${p.appLanguage === code ? 'on' : ''}" data-cact="set-lang" data-val="${code}">${lbl}</button>`
              ).join('')}
            </div>
          </div>
        </div>
      </div>

      <div class="comp-scroll">${bodyHtml}</div>

      <nav class="comp-navbar" aria-label="Companion Navigation">
        ${[
          [0, 'home', s.tabHome, pal.z1],
          [1, 'widgets', s.tabFeatures, pal.z5],
          [2, 'tune', s.tabAppearance, pal.z7],
          [3, 'phone', s.tabSystem, pal.z6]
        ].map(([idx, ic, lbl, zCol]) => `
          <button type="button" class="comp-nav-item ${st.appTab === idx ? 'on' : ''}" style="--nav-c:${zCol};" data-cact="nav-tab" data-val="${idx}">
            <span class="comp-nav-pill">${DI.icons.icon(ic, 17, st.appTab === idx ? zCol : pal.textSecondary)}</span>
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

  // --- Companion Tab 0: HomeTab (Mission Control Deck + Cutout Silhouette + 3-Tile Telemetry + 9-Zone Bento) ---
  function renderHomeTab(s, pal) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const isBankPref = p.overlayHostMode === 0;
    const missing = [!st.perms.overlay, !st.perms.notification].filter(Boolean).length;
    const bankWarn = isBankPref && (st.perms.accessibility || st.perms.devModeEnabled || st.perms.usbDebuggingEnabled);
    const badgeTxt = r.isBankingPaused ? s.modeBadgePaused : (isBankPref ? s.modeBadgeBankingSafe : s.modeBadgeFullMode);
    const heroCol = !p.masterEnabled ? pal.z1 : (r.isBankingPaused ? pal.z3 : (isBankPref && !st.perms.accessibility ? pal.z6 : pal.z1));
    const cdStr = r.bankingResumeRemainingSec > 0
      ? `${String(Math.floor(r.bankingResumeRemainingSec / 60)).padStart(2, '0')}:${String(r.bankingResumeRemainingSec % 60).padStart(2, '0')}` : '';

    return `
      <div class="c-card hero" style="--card-c:${heroCol};">
        <div class="c-row between">
          <div class="flex1 minw0">
            <div class="c-row gap8">
              <span class="c-status-dot ${p.masterEnabled && !r.isBankingPaused ? 'on' : ''}" style="--dot-c:${heroCol};"></span>
              <span class="c-hero-title">${esc(r.isBankingPaused ? s.islandPausedBanking : (p.masterEnabled ? s.islandActive : s.islandDisabled))}</span>
            </div>
            <div class="c-row gap6" style="margin-top:5px;">
              <span class="c-zone-badge" style="--zb-c:${heroCol};">${esc(badgeTxt)}</span>
              <span class="c-muted tnum">v5.1.0 • Streamlined Pastel</span>
            </div>
          </div>
          ${switchHtml(p.masterEnabled, 'toggle-master', '', heroCol)}
        </div>

        <!-- Centered Live AMOLED Cutout Silhouette Preview Strip -->
        <div class="c-cutout-hero-wrap">
          <div class="c-cutout-hero-pill" style="--pill-c:${heroCol};">
            <div class="c-row gap6">
              <span class="c-status-dot sm ${p.masterEnabled && !r.isBankingPaused ? 'on' : ''}" style="--dot-c:${heroCol};"></span>
              <span class="c-chp-txt">${esc(badgeTxt)}</span>
            </div>
            <span class="c-chp-lens"></span>
            <span class="c-chp-right tnum" style="color:${heroCol};">${esc(r.isBankingPaused && cdStr ? cdStr : '120Hz')}</span>
          </div>
        </div>

        <!-- 3-Column Live Telemetry Strip (Engine Z6 | Palette Z7 | Core Z6/Z3) -->
        <div class="c-telemetry-strip">
          <button type="button" class="c-tel-tile" style="--tt-c:${isBankPref ? pal.z6 : pal.z1};" data-cact="nav-tab" data-val="3">
            <span class="c-tel-lbl">${esc(s.telemetryHostLabel)}</span>
            <strong class="c-tel-val">${esc(isBankPref ? 'Bank-Safe' : 'Full Mode')}</strong>
          </button>
          <button type="button" class="c-tel-tile" style="--tt-c:${pal.z7};" data-cact="nav-tab" data-val="3">
            <span class="c-tel-lbl">${esc(s.telemetryThemeLabel)}</span>
            <strong class="c-tel-val">${esc(packShortName(p.appColorPack, s))}</strong>
          </button>
          <button type="button" class="c-tel-tile" style="--tt-c:${missing === 0 ? pal.z6 : pal.z3};" data-cact="nav-tab" data-val="3">
            <span class="c-tel-lbl">${esc(s.telemetryPermsLabel)}</span>
            <strong class="c-tel-val tnum">${esc(missing === 0 ? s.telemetryReady : s.telemetryNeedsSetup(missing))}</strong>
          </button>
        </div>

        ${p.masterEnabled ? `<button type="button" class="c-bank-bar ${r.isBankingPaused ? 'paused' : ''}" style="--bb-c:${r.isBankingPaused ? pal.z6 : pal.z1};" data-cact="bank-pause">
          ${DI.icons.icon(r.isBankingPaused ? 'playCircle' : 'pauseCircle', 16, r.isBankingPaused ? pal.z6 : pal.z1)}
          <span class="tnum">${esc(r.isBankingPaused ? (cdStr ? s.resumeFromBankingCountdown(cdStr) : s.resumeFromBankingBtn) : s.pauseForBankingBtn)}</span>
        </button>` : ''}

        ${missing > 0 ? `<button type="button" class="c-warn-bar" style="--wb-c:${pal.z3};" data-cact="nav-tab" data-val="3">${DI.icons.icon('warn', 15, pal.z3)}<span>${esc(s.missingPermsBanner(missing))}</span></button>` : ''}
        ${missing === 0 && bankWarn ? `<button type="button" class="c-warn-bar" style="--wb-c:${pal.z3};" data-cact="nav-tab" data-val="3">${DI.icons.icon('shield', 15, pal.z3)}<span>${esc(s.bankingCheckBanner)}</span></button>` : ''}
      </div>

      ${secLabel(s.studyFocusSection, pal.z4, p.dailyFocusSessions > 0 ? s.dailyFocusBadge(p.dailyFocusSessions, p.dailyFocusMinutes) : '')}
      <div class="c-card stack10" style="--card-c:${pal.z4};">
        <div class="c-row between">
          <div class="c-row gap8">
            ${iconBadge('pomo', pal.z4, 28)}
            <strong style="font-size:12.5px;">${esc(s.pomodoroSectionLabel)}</strong>
          </div>
          <button type="button" class="c-chip-toggle ${p.pomodoroFocusMuteEnabled ? 'on' : ''}" style="--ct-c:${pal.z7};" data-cact="toggle-pomo-mute">
            ${DI.icons.icon('notifOff', 11.5, p.pomodoroFocusMuteEnabled ? pal.z7 : pal.textSecondary)}
            <span>${esc(s.pomodoroFocusMuteChip)}</span>
          </button>
        </div>
        <div class="c-row gap6">
          <button type="button" class="c-pill-chip flex1" style="--pc-c:${pal.z4};" data-cact="start-pomo" data-val="25,5">${DI.icons.icon('pomo', 13.5, pal.z4)}<span class="tnum">25/5</span></button>
          <button type="button" class="c-pill-chip flex1" style="--pc-c:${pal.z4};" data-cact="start-pomo" data-val="50,10">${DI.icons.icon('pomo', 13.5, pal.z4)}<span class="tnum">50/10</span></button>
          <button type="button" class="c-pill-chip flex1" style="--pc-c:${pal.z7};" data-cact="start-pomo" data-val="${p.pomodoroFocusMin},${p.pomodoroBreakMin}">${DI.icons.icon('timer', 13.5, pal.z7)}<span class="tnum">${p.pomodoroFocusMin}/${p.pomodoroBreakMin}</span></button>
          <button type="button" class="c-icon-sq" style="--sq-c:${pal.z7};" data-cact="open-dlg" data-val="customPomo" title="${esc(s.pomodoroCustomTitle)}">${DI.icons.icon('tune', 15, pal.z7)}</button>
        </div>
        <div class="c-div"></div>
        <div class="c-row between">
          <div class="c-row gap8">${iconBadge('pin', pal.z4, 26)}<strong style="font-size:12px;">${esc(s.studyPinCardTitle)}</strong></div>
          ${p.quickStudyPinText ? `<button type="button" class="c-zone-badge click" style="--zb-c:${pal.z9};" data-cact="clear-pin">${esc(s.studyPinClear)}</button>` : ''}
        </div>
        <div class="c-row gap6">
          <input type="text" class="c-input flex1" id="home-pin-input" value="${esc(p.quickStudyPinText)}" placeholder="${esc(s.studyPinHint)}" maxlength="120" />
          <button type="button" class="c-icon-sq accent" style="background:${pal.z4};color:${pal.onPrimary};" data-cact="save-pin">${DI.icons.icon('check', 16, pal.onPrimary)}</button>
        </div>
      </div>

      ${secLabel(s.quickLiveActivities, pal.z4)}
      <div class="c-card stack8" style="--card-c:${pal.z4};">
        <div class="c-row gap6">
          <button type="button" class="c-pill-chip flex1" style="--pc-c:${pal.z4};" data-cact="quick-timer" data-val="1">${DI.icons.icon('hourglass', 13.5, pal.z4)}<span>${esc(s.timer1m)}</span></button>
          <button type="button" class="c-pill-chip flex1" style="--pc-c:${pal.z4};" data-cact="quick-timer" data-val="5">${DI.icons.icon('hourglass', 13.5, pal.z4)}<span>${esc(s.timer5m)}</span></button>
          <button type="button" class="c-pill-chip flex1" style="--pc-c:${pal.z4};" data-cact="quick-timer" data-val="15">${DI.icons.icon('hourglass', 13.5, pal.z4)}<span>${esc(s.timer15m)}</span></button>
        </div>
        <div class="c-row gap6">
          <button type="button" class="c-pill-chip flex1" style="--pc-c:${pal.z4};" data-cact="quick-sw">${DI.icons.icon('timer', 13.5, pal.z4)}<span>${esc(s.stopwatch)}</span></button>
          <button type="button" class="c-pill-chip flex1" style="--pc-c:${pal.z1};" data-cact="open-qp">${DI.icons.icon('widgets', 13.5, pal.z1)}<span>${esc(s.quickPanel)}</span></button>
          <button type="button" class="c-pill-chip" style="--pc-c:${pal.z9};padding:0 10px;" data-cact="stop-timer">${DI.icons.icon('close', 13.5, pal.z9)}<span>${esc(s.stopTimer)}</span></button>
        </div>
      </div>

      ${secLabel(s.testStudio, pal.z1, '4×3')}
      <div class="c-card stack8" style="--card-c:${pal.z1};">
        <div class="c-desc">${esc(s.homeLivePreviewHint)}</div>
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
            <button type="button" class="c-test-tile" style="--tile-c:${col};" data-cact="${act}">
              <span class="c-tile-ico">${DI.icons.icon(ic, 16, col)}</span>
              <span>${esc(lbl)}</span>
            </button>
          `).join('')}
        </div>
      </div>
    `;
  }

  // --- Companion Tab 1: ModulesTab (Zone-Coded Liquid Glass Feature Deck + v4.6 VN Live & Smart OTP) ---
  function renderFeaturesTab(s, pal) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const powerLabels = [s.powerEco, s.powerBalanced, s.powerSmooth];
    const powerDescs = [s.powerEcoDesc, s.powerBalancedDesc, s.powerSmoothDesc];
    const activeAlarmCount = p.customAlarms.filter(a => a.enabled).length;

    return `
      ${secLabel(s.secBatteryPerf, pal.z6, powerLabels[p.powerMode])}
      <div class="c-card stack8" style="--card-c:${pal.z6};">
        ${segBar(powerLabels, p.powerMode, 'set-power', pal.z6)}
        <div class="c-desc">${esc(powerDescs[p.powerMode])}</div>
        <div class="c-div"></div>
        <div class="c-row gap8">${iconBadge('batteryCharging', pal.z6, 26)}<strong style="font-size:12px;">${esc(s.chargeLimitAlertTitle)}</strong></div>
        <div class="c-row gap4">
          ${[0, 80, 85, 90, 95, 100].map(pct => `
            <button type="button" class="c-mini-seg tnum ${p.chargeLimitAlertPct === pct ? 'on' : ''}" style="--ms-c:${pal.z6};" data-cact="set-charge-limit" data-val="${pct}">${pct === 0 ? esc(s.autoCollapseOff) : pct + '%'}</button>
          `).join('')}
        </div>
        <div class="c-desc">${esc(s.chargeLimitAlertDesc)}</div>
        <div class="c-div"></div>
        ${actionRow('clean', pal.z2, s.lyricsCacheTitle, s.lyricsCacheDesc(r.lyricsCacheCount, r.lyricsCacheKb), s.studyPinClear, 'clear-lyrics-cache')}
      </div>

      ${secLabel(s.secNotifCalls, pal.z5, 'Z5')}
      <div class="c-card stack4" style="--card-c:${pal.z5};">
        ${switchRow('chat', pal.z5, s.notifReplyTitle, s.notifReplyDesc, p.notificationsEnabled, 'pref-bool', 'notificationsEnabled')}
        <div class="c-div"></div>
        ${switchRow('otp', pal.z6, s.smartOtpTitle, s.smartOtpDesc, p.smartOtpCopyEnabled, 'pref-bool', 'smartOtpCopyEnabled')}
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

      ${secLabel(s.secLiveMulti, pal.z4, 'Z4')}
      <div class="c-card stack4" style="--card-c:${pal.z4};">
        ${switchRow('timer', pal.z4, s.liveActivitiesTitle, s.liveActivitiesDesc, p.liveActivitiesEnabled, 'pref-bool', 'liveActivitiesEnabled')}
        <div class="c-div"></div>
        ${switchRow('car', pal.z6, s.vnLiveActivitiesTitle, s.vnLiveActivitiesDesc, p.vnLiveActivitiesEnabled, 'pref-bool', 'vnLiveActivitiesEnabled')}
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

      ${secLabel(s.secVisualEffects, pal.z7, 'Z7')}
      <div class="c-card stack4" style="--card-c:${pal.z7};">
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
        ${(p.alwaysOnPill && p.showNetworkSpeedOnIdlePill) ? `<div style="padding-top:4px;">${segBar([s.idleModeNet, s.idleModeWeather, s.idleModeClock], p.idlePillInfoMode, 'set-idle-mode', pal.z1)}</div>` : ''}
      </div>

      ${secLabel(s.secGesturesContext, pal.z7)}
      <div class="c-card stack6" style="--card-c:${pal.z7};">
        ${switchRow('touch', pal.z7, s.iosGestureTitle, p.iosGestureMode ? s.iosGestureOnDesc : s.iosGestureOffDesc, p.iosGestureMode, 'pref-bool', 'iosGestureMode')}
        <div class="c-div"></div>
        ${switchRow('rotate', pal.z3, s.hideLandscapeTitle, s.hideLandscapeDesc, p.hideInLandscape, 'pref-bool', 'hideInLandscape')}
        <div class="c-div"></div>
        ${sliderRow(s.autoCollapseTitle, p.expandedAutoCollapseSec === 0 ? s.autoCollapseOff : p.expandedAutoCollapseSec + 's', p.expandedAutoCollapseSec, 0, 60, 1, 'auto-collapse', pal.z7)}
        <div class="c-desc">${esc(s.autoCollapseDesc)}</div>
      </div>
    `;
  }

  // --- Companion Tab 2: AppearanceTab (Cutout Schematic + 6 Zone Accordions + Live SVG Spring Curves!) ---
  function renderAppearanceTab(s, pal) {
    const st = DI.state;
    const p = st.prefs;
    const cal = p.calibration;
    const sub = st.styleSubTab;
    const isLock = sub === 1;
    const prof = isLock ? cal.lock : cal.home;
    const profKey = isLock ? 'lock' : 'home';

    let content = segBar([s.homeScreen, s.lockScreen, s.subTabMotion], sub, 'set-style-sub', pal.z7);

    if (sub === 0 || sub === 1) {
      content += `
        <div class="c-card stack8" style="--card-c:${pal.z1};">
          <div class="c-row gap10">
            <div class="c-cutout-schematic">
              <span class="c-cs-pill"><i class="c-cs-lens"></i></span>
            </div>
            <div class="flex1 minw0">
              <div style="font-size:11.5px;font-weight:700;color:${pal.z1};">${esc(s.cutoutDetectedLabel)}</div>
              <div class="c-desc">${isLock ? esc(s.lockscreenCalDesc) : '6-type independent geometry • real-time cutout telemetry'}</div>
            </div>
          </div>
          ${isLock ? `<button type="button" class="c-outline-btn" style="--ob-c:${pal.z7};" data-cact="copy-home-to-lock">${DI.icons.icon('copy', 13, pal.z7)}<span>${esc(s.copyAllFromHome)}</span></button>` : ''}
        </div>

        ${accordionCard(0, 'camera', pal.z1, s.secIdlePill, `${Math.round(prof.idleWidthDp)}×${Math.round(prof.idleHeightDp)} dp`, p.alwaysOnPill ? s.btnHideIdle : s.btnShowIdle, 'pref-bool', 'alwaysOnPill', `
          ${sliderRow(s.offsetX, Math.round(prof.idleOffsetXDp) + ' dp', prof.idleOffsetXDp, -40, 40, 1, `cal:${profKey}:idleOffsetXDp`, pal.z1)}
          ${sliderRow(s.offsetY, Math.round(prof.idleOffsetYDp) + ' dp', prof.idleOffsetYDp, 0, 56, 1, `cal:${profKey}:idleOffsetYDp`, pal.z1)}
          ${sliderRow(s.baseWidth, Math.round(prof.idleWidthDp) + ' dp', prof.idleWidthDp, 40, 240, 2, `cal:${profKey}:idleWidthDp`, pal.z1)}
          ${sliderRow(s.baseHeight, Math.round(prof.idleHeightDp) + ' dp', prof.idleHeightDp, 20, 56, 1, `cal:${profKey}:idleHeightDp`, pal.z1)}
          ${sliderRow(s.baseCornerRadius, Math.round(prof.idleCornerRadiusDp) + ' dp', prof.idleCornerRadiusDp, 8, 32, 1, `cal:${profKey}:idleCornerRadiusDp`, pal.z1)}
        `)}

        ${accordionCard(1, 'music', pal.z2, s.secCompactState, `${Math.round(prof.compactWidthDp)}×${Math.round(prof.compactHeightDp)} dp`, s.btnTestMedia, 'demo-media', '', `
          ${sliderRow(s.offsetX, Math.round(prof.compactOffsetXDp) + ' dp', prof.compactOffsetXDp, -40, 40, 1, `cal:${profKey}:compactOffsetXDp`, pal.z2)}
          ${sliderRow(s.offsetY, Math.round(prof.compactOffsetYDp) + ' dp', prof.compactOffsetYDp, 0, 56, 1, `cal:${profKey}:compactOffsetYDp`, pal.z2)}
          ${sliderRow(s.compactWidth, Math.round(prof.compactWidthDp) + ' dp', prof.compactWidthDp, 84, 350, 2, `cal:${profKey}:compactWidthDp`, pal.z2)}
          ${sliderRow(s.compactHeight, Math.round(prof.compactHeightDp) + ' dp', prof.compactHeightDp, 24, 64, 1, `cal:${profKey}:compactHeightDp`, pal.z2)}
          <button type="button" class="c-outline-btn" style="--ob-c:${pal.z2};" data-cact="sync-idle-pos" data-val="${profKey}:compact">${esc(s.copyFromIdle)}</button>
        `)}

        ${accordionCard(2, 'chat', pal.z5, s.secTransientState, `${Math.round(prof.notifWidthDp)}×${Math.round(prof.notifHeightDp)} dp`, s.btnTestNotif, 'demo-msg', '', `
          ${sliderRow(s.offsetX, Math.round(prof.notifOffsetXDp) + ' dp', prof.notifOffsetXDp, -40, 40, 1, `cal:${profKey}:notifOffsetXDp`, pal.z5)}
          ${sliderRow(s.offsetY, Math.round(prof.notifOffsetYDp) + ' dp', prof.notifOffsetYDp, 0, 56, 1, `cal:${profKey}:notifOffsetYDp`, pal.z5)}
          ${sliderRow(s.transientWidth, Math.round(prof.notifWidthDp) + ' dp', prof.notifWidthDp, 100, 350, 2, `cal:${profKey}:notifWidthDp`, pal.z5)}
          ${sliderRow(s.transientHeight, Math.round(prof.notifHeightDp) + ' dp', prof.notifHeightDp, 26, 96, 1, `cal:${profKey}:notifHeightDp`, pal.z5)}
          <button type="button" class="c-outline-btn" style="--ob-c:${pal.z5};" data-cact="sync-idle-pos" data-val="${profKey}:notif">${esc(s.copyFromIdle)}</button>
        `)}

        ${accordionCard(3, 'bolt', pal.z6, s.secSystemConfigState, `${Math.round(prof.systemWidthDp)}×${Math.round(prof.systemHeightDp)} dp`, s.btnTestMedia, 'demo-vooc', '', `
          <div class="c-desc">${esc(s.systemConfigDesc)}</div>
          <div class="c-row gap4" style="margin:6px 0;">
            <button type="button" class="c-mini-test" data-cact="demo-wallet">${DI.icons.icon('contactless', 13, pal.z6)}<span>${esc(s.demoWallet)}</span></button>
            <button type="button" class="c-mini-test" data-cact="demo-unlock">${DI.icons.icon('lockOpen', 13, pal.z1)}<span>${esc(s.demoUnlock)}</span></button>
            <button type="button" class="c-mini-test" data-cact="demo-bt">${DI.icons.icon('headphones', 13, pal.z2)}<span>${esc(s.demoEarbuds)}</span></button>
            <button type="button" class="c-mini-test" data-cact="demo-silent">${DI.icons.icon('notifOff', 13, pal.z9)}<span>${esc(s.demoSilent)}</span></button>
          </div>
          ${sliderRow(s.offsetX, Math.round(prof.systemOffsetXDp) + ' dp', prof.systemOffsetXDp, -40, 40, 1, `cal:${profKey}:systemOffsetXDp`, pal.z6)}
          ${sliderRow(s.offsetY, Math.round(prof.systemOffsetYDp) + ' dp', prof.systemOffsetYDp, 0, 56, 1, `cal:${profKey}:systemOffsetYDp`, pal.z6)}
          ${sliderRow(s.systemConfigWidth, Math.round(prof.systemWidthDp) + ' dp', prof.systemWidthDp, 104, 340, 2, `cal:${profKey}:systemWidthDp`, pal.z6)}
          ${sliderRow(s.systemConfigHeight, Math.round(prof.systemHeightDp) + ' dp', prof.systemHeightDp, 26, 68, 1, `cal:${profKey}:systemHeightDp`, pal.z6)}
          <button type="button" class="c-outline-btn" style="--ob-c:${pal.z6};" data-cact="sync-idle-pos" data-val="${profKey}:system">${esc(s.copyFromIdle)}</button>
        `)}

        ${accordionCard(4, 'openFull', pal.z7, s.secExpandedState, `${Math.round(prof.expandedWidthDp)}×${Math.round(prof.expandedHeightDp)} dp`, st.runtime.isExpanded ? s.btnCollapse : s.btnTestExpand, 'toggle-expand-preview', '', `
          ${sliderRow(s.offsetX, Math.round(prof.expandedOffsetXDp) + ' dp', prof.expandedOffsetXDp, -40, 40, 1, `cal:${profKey}:expandedOffsetXDp`, pal.z7)}
          ${sliderRow(s.offsetY, Math.round(prof.expandedOffsetYDp) + ' dp', prof.expandedOffsetYDp, 0, 72, 1, `cal:${profKey}:expandedOffsetYDp`, pal.z7)}
          ${sliderRow(s.expandedWidth, Math.round(prof.expandedWidthDp) + ' dp', prof.expandedWidthDp, 140, 348, 2, `cal:${profKey}:expandedWidthDp`, pal.z7)}
          ${sliderRow(s.expandedHeight, Math.round(prof.expandedHeightDp) + ' dp', prof.expandedHeightDp, 76, 320, 2, `cal:${profKey}:expandedHeightDp`, pal.z7)}
          ${sliderRow(s.expandedCornerRadius, Math.round(prof.expandedCornerRadiusDp) + ' dp', prof.expandedCornerRadiusDp, 8, 48, 1, `cal:${profKey}:expandedCornerRadiusDp`, pal.z7)}
          <button type="button" class="c-outline-btn" style="--ob-c:${pal.z7};" data-cact="sync-idle-pos" data-val="${profKey}:expanded">${esc(s.copyFromIdle)}</button>
        `)}

        ${accordionCard(5, 'layers', pal.z7, s.secSplitBubble, `${Math.round(prof.splitBubbleSizeDp)} dp • ${prof.splitBubbleOnLeft ? s.bubbleLeftShort : s.bubbleRightShort}`, s.btnTestSplit, 'demo-split', '', `
          <div style="font-size:11.5px;font-weight:600;margin-bottom:5px;">${esc(s.splitBubblePosition)}</div>
          ${segBar([s.bubbleLeft, s.bubbleRight], prof.splitBubbleOnLeft ? 0 : 1, `set-bubble-side:${profKey}`, pal.z7)}
          ${sliderRow(s.bubbleSize, Math.round(prof.splitBubbleSizeDp) + ' dp', prof.splitBubbleSizeDp, 22, 56, 1, `cal:${profKey}:splitBubbleSizeDp`, pal.z7)}
          ${sliderRow(s.bubbleGap, Math.round(prof.splitBubbleGapDp) + ' dp', prof.splitBubbleGapDp, 0, 28, 1, `cal:${profKey}:splitBubbleGapDp`, pal.z7)}
        `)}
      `;
    } else {
      content += `
        <div class="c-card stack8" style="--card-c:${pal.z7};">
          <div class="c-row between">
            <div class="c-row gap8">${iconBadge('animation', pal.z7, 28)}<strong style="font-size:12.5px;">${esc(s.secSpringPresets)}</strong></div>
            <button type="button" class="c-test-pill" style="--tp-c:${pal.z7};" data-cact="toggle-expand-preview">${DI.icons.icon('play', 11, pal.z7)}<span>${esc(st.runtime.isExpanded ? s.btnCollapse : s.btnTestExpand)}</span></button>
          </div>
          <div class="c-row gap6">
            ${[
              [s.presetFluidSilk, '0.96 • 460', 0.96, 460, cal.springDamping >= 0.94 && cal.springStiffness <= 520],
              [s.presetSnappy, '0.98 • 660', 0.98, 660, cal.springDamping >= 0.95 && cal.springStiffness > 560],
              [s.presetGentleElastic, '0.86 • 440', 0.86, 440, cal.springDamping < 0.92]
            ].map(([lbl, subTxt, d, k, sel]) => `
              <button type="button" class="c-spring-card flex1 ${sel ? 'on' : ''}" style="--sp-c:${pal.z7};" data-cact="set-spring" data-val="${d},${k}">
                ${springCurveSvg(d, k, sel ? pal.z7 : pal.textSecondary)}
                <strong>${esc(lbl)}</strong>
                <span class="tnum">${subTxt}</span>
              </button>
            `).join('')}
          </div>
          ${sliderRow(s.springDampingLabel, cal.springDamping.toFixed(2), cal.springDamping, 0.72, 1.0, 0.01, 'spring-damp', pal.z7)}
          ${sliderRow(s.springStiffnessLabel, Math.round(cal.springStiffness), cal.springStiffness, 280, 900, 10, 'spring-stiff', pal.z7)}
        </div>

        <div class="c-card stack8" style="--card-c:${pal.z2};">
          <div class="c-row between">
            <div class="c-row gap8">${iconBadge('music', pal.z2, 28)}<strong style="font-size:12.5px;">${esc(s.secMusicStudioVisuals)}</strong></div>
            <button type="button" class="c-test-pill" style="--tp-c:${pal.z2};" data-cact="demo-media-exp">${DI.icons.icon('play', 11, pal.z2)}<span>${esc(s.btnTestMedia)}</span></button>
          </div>
          ${sliderRow(s.ambientGlowIntensityLabel, Math.round(p.ambientGlowIntensity * 100) + '%', p.ambientGlowIntensity, 0.25, 1.50, 0.05, 'glow-intensity', pal.z2)}
          ${sliderRow(s.marqueeSpeedLabel, Math.round(p.marqueeSpeedDp) + ' dp/s', p.marqueeSpeedDp, 18, 60, 2, 'marquee-speed', pal.z2)}
          <div class="c-div"></div>
          ${switchRow('lyrics', pal.z2, s.lyricsTwoLineTitle, s.lyricsTwoLineDesc, p.lyricsTwoLineMode, 'pref-bool', 'lyricsTwoLineMode')}
        </div>
      `;
    }

    content += `<button type="button" class="c-outline-btn" style="--ob-c:${pal.z1};" data-cact="reset-cal">${DI.icons.icon('restore', 15, pal.z1)}<span>${esc(s.resetAllCalibration)}</span></button>`;
    return content;
  }

  // --- Companion Tab 3: SystemTab (9-Dot Packs + In-App 9-Zone Map + Banking Readiness + Routines + X/8 Perms) ---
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

    const bankReady = isBank && !pm.accessibility && !pm.devModeEnabled && !pm.usbDebuggingEnabled;
    const permsGrantedCount = [
      pm.notification || pm.accessibility,
      pm.notification,
      pm.battery,
      pm.bluetooth,
      pm.writeSettings,
      pm.calendar,
      pm.location,
      pm.usageAccess
    ].filter(Boolean).length;

    const zoneColors = [pal.z1, pal.z2, pal.z3, pal.z4, pal.z5, pal.z6, pal.z7, pal.z8, pal.z9];

    return `
      ${secLabel(s.secLanguage, pal.z1)}
      <div class="c-card stack8" style="--card-c:${pal.z1};">
        ${segBar(['English', 'Tiếng Việt', 'Deutsch'], p.appLanguage === 'vi' ? 1 : (p.appLanguage === 'de-DE' ? 2 : 0), 'set-lang-idx', pal.z1)}
        <div class="c-desc">${esc(s.languageDesc)}</div>
        <div class="c-div"></div>
        ${segBar([s.themeDark, s.themeLight, s.themeSystem], p.appThemeMode, 'set-theme', pal.z1)}
        <div class="c-desc">${esc(s.themeModeDesc)}</div>
      </div>

      ${secLabel(s.secColorPackFont, pal.z7, '9 Zones')}
      <div class="c-card stack8" style="--card-c:${pal.z7};">
        <div class="c-pack-grid">
          ${packMeta.map(([key, title, sub]) => {
            const pr = DI.themes.resolveAppPalette(key, p.appThemeMode, null);
            const sel = p.appColorPack === key && !st.customColorOverrides;
            const dots = [pr.z1, pr.z2, pr.z3, pr.z4, pr.z5, pr.z6, pr.z7, pr.z8, pr.z9];
            return `<button type="button" class="c-pack-card ${sel ? 'on' : ''}" style="--pk-c:${pr.z1};" data-cact="set-pack" data-val="${key}">
              <div class="c-row between"><strong>${esc(title)}</strong>${sel ? `<span class="c-pack-chk" style="background:${pr.z1};">${DI.icons.icon('check', 10, pr.onPrimary)}</span>` : ''}</div>
              <div class="c-swatch-dots nine">${dots.map(c => `<i style="background:${c};"></i>`).join('')}</div>
              <span class="c-pack-sub">${esc(sub)}</span>
            </button>`;
          }).join('')}
        </div>
        <div class="c-desc">${esc(s.colorPackDesc)}</div>

        <div class="c-div"></div>
        <!-- Collapsible In-App 9-Zone Semantic Color System Map (v5.0.0) -->
        <button type="button" class="c-action-row" data-cact="toggle-zone-map">
          ${iconBadge('palette', pal.z7, 28)}
          <div class="flex1 minw0">
            <div class="c-row-title">${esc(s.zoneMapTitle)}</div>
            <div class="c-desc">${esc(s.zoneMapSubtitle)}</div>
          </div>
          ${DI.icons.icon(st.showZoneMap ? 'expandLess' : 'expandMore', 18, pal.z7)}
        </button>
        ${st.showZoneMap ? `
          <div class="c-zone-map-box">
            ${zoneColors.map((zc, idx) => `
              <div class="c-zone-map-row" style="--zm-c:${zc};">
                <span class="c-zm-swatch" style="background:${zc};"></span>
                <div class="flex1 minw0">
                  <div class="c-zm-name" style="color:${zc};">${esc(s.zoneNames[idx])}</div>
                  <div class="c-zm-role">${esc(s.zoneRoles[idx])}</div>
                </div>
                <code class="c-zm-hex tnum">${zc.toUpperCase()}</code>
              </div>
            `).join('')}
            <div class="c-zm-exempt">
              ${DI.icons.icon('music', 13, pal.z2)}
              <span>${esc(s.zoneMapMediaExemptNote)}</span>
            </div>
          </div>
        ` : ''}

        <div class="c-div"></div>
        <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:7px;">
          ${[['IBM Plex', 'Sans', 0], ['Be Vietnam', 'Pro', 1], [s.fontSystemDefault, s.defaultBtn || 'Default', 2]].map(([l1, l2, idx]) => {
            const on = fontIdx === idx;
            return `<button type="button" data-cact="set-font-idx" data-val="${idx}" style="border-radius:12px;padding:8px 4px;text-align:center;cursor:pointer;border:1px solid ${on ? pal.z7 : DI.themes.hexAlpha(pal.z7, 0.28)};background:${on ? pal.z7 : DI.themes.hexAlpha(pal.z7, 0.08)};color:${on ? pal.onPrimary : pal.textPrimary};">
              <div style="font-size:11px;font-weight:700;line-height:1.2;">${esc(l1)}</div>
              <div style="font-size:10px;opacity:${on ? '0.88' : '0.70'};line-height:1.2;">${esc(l2)}</div>
            </button>`;
          }).join('')}
        </div>
        <div class="c-desc">${esc(s.fontPresetDesc)}</div>
      </div>

      ${secLabel(s.secBankingMode, bankReady ? pal.z6 : pal.z3, bankReady ? s.bankingEnvReady : s.bankingEnvAction)}
      <div class="c-card stack6" style="--card-c:${bankReady ? pal.z6 : pal.z3};">
        ${segBar([s.hostModeBankingSafe, s.hostModeFullAccess], p.overlayHostMode, 'set-host-mode', pal.z6)}
        <div class="c-desc">${esc(isBank ? s.hostModeBankingSafeDesc : s.hostModeFullAccessDesc)}</div>
        <div class="c-div"></div>
        ${checkRow('layers', s.permOverlayTitle, s.permOverlayDesc, pm.overlay, s.badgeDone, s.badgeOpen, 'toggle-perm', 'overlay', pal, pal.z6)}
        <div class="c-div"></div>
        ${isBank
          ? checkRow('verified', s.bankingCheckAccTitle, !pm.accessibility ? s.bankingCheckAccSafe : s.bankingCheckAccWarn, !pm.accessibility, s.badgeSafe, s.badgeTurnOff, 'disable-acc', '', pal, pal.z6)
          : checkRow('accessibility', s.permAccessibilityTitle, s.permAccessibilityDesc, pm.accessibility, s.badgeDone, s.badgeOpen, 'toggle-perm', 'accessibility', pal, pal.z1)}
        <div class="c-div"></div>
        ${checkRow('dev', s.bankingCheckDevTitle, (!pm.devModeEnabled && !pm.usbDebuggingEnabled) ? s.bankingCheckDevSafe : s.bankingCheckDevWarn, (!pm.devModeEnabled && !pm.usbDebuggingEnabled), s.badgeSafe, s.badgeTurnOff, 'toggle-dev-clean', '', pal, pal.z6)}
        <div class="c-div"></div>
        <div class="c-row gap8" style="padding:3px 0;">
          ${iconBadge('timer', pal.z6, 26)}
          <div class="flex1 minw0"><div class="c-row-title">${esc(s.bankingAutoResumeTitle)}</div><div class="c-desc">${esc(s.bankingAutoResumeDesc)}</div></div>
        </div>
        ${segBar([s.bankingAutoResumeManual, '3m', '5m', '10m'], autoResIdx, 'set-bank-resume', pal.z6)}
        <div class="c-div"></div>
        ${switchRow('autoMode', pal.z6, s.bankingAutoTitle, s.bankingAutoDesc, p.bankingAutomationEnabled, 'pref-bool', 'bankingAutomationEnabled')}
        ${p.bankingAutomationEnabled ? `
          <div class="c-token-box" style="--tk-c:${pal.z6};">
            <div class="c-row between">
              <span class="c-desc">${esc(s.bankingAutoTokenLabel)}</span>
              <code class="c-token-code tnum">${esc(p.bankingAutomationToken)}</code>
            </div>
            <button type="button" class="c-outline-btn" style="--ob-c:${pal.z6};margin-top:6px;" data-cact="copy-bank-auto">
              ${DI.icons.icon('copy', 13, pal.z6)}<span>${esc(s.bankingAutoCopySetupBtn)}</span>
            </button>
          </div>
        ` : ''}
      </div>

      ${secLabel(s.secPermissions, pal.z1, s.permsProgressBadge(permsGrantedCount, 8))}
      <div class="c-card stack4" style="--card-c:${pal.z1};">
        ${checkRow('shield', s.permRestrictedTitle, s.permRestrictedDesc, pm.notification || pm.accessibility, s.badgeDone, s.badgeOpen, 'toggle-perm', 'notification', pal, pal.z6)}
        <div class="c-div"></div>
        ${checkRow('notifActive', s.permNotifTitle, s.permNotifDesc, pm.notification, s.badgeDone, s.badgeOpen, 'toggle-perm', 'notification', pal, pal.z5)}
        <div class="c-div"></div>
        ${checkRow('batteryCharging', s.permBatteryTitle, s.permBatteryDesc, pm.battery, s.badgeDone, s.badgeOpen, 'toggle-perm', 'battery', pal, pal.z6)}
        <div class="c-div"></div>
        ${checkRow('bluetooth', s.permBluetoothTitle, s.permBluetoothDesc, pm.bluetooth, s.badgeDone, s.badgeOpen, 'toggle-perm', 'bluetooth', pal, pal.z2)}
        <div class="c-div"></div>
        ${checkRow('brightHigh', s.permBrightnessTitle, s.permBrightnessDesc, pm.writeSettings, s.badgeDone, s.badgeOpen, 'toggle-perm', 'writeSettings', pal, pal.z3)}
        <div class="c-div"></div>
        ${checkRow('calendar', s.permCalendarTitle, s.permCalendarDesc, pm.calendar, s.badgeDone, s.badgeOpen, 'toggle-perm', 'calendar', pal, pal.z4)}
        <div class="c-div"></div>
        ${checkRow('location', s.permLocationTitle, s.permLocationDesc, pm.location, s.badgeDone, s.badgeOpen, 'toggle-perm', 'location', pal, pal.z8)}
        <div class="c-div"></div>
        ${checkRow('contactless', s.permUsageNfcTitle, s.permUsageNfcDesc, pm.usageAccess, s.badgeDone, s.badgeOpen, 'toggle-perm', 'usageAccess', pal, pal.z6)}
      </div>

      ${secLabel(s.secColorOsAdb, pal.z3)}
      <div class="c-card stack4" style="--card-c:${pal.z3};">
        ${switchRow('notifOff', pal.z3, s.suppressHeadsUpTitle, pm.writeSecure ? s.headsUpStatusAdbGranted : s.headsUpStatusNeedAdb, p.suppressNativeHeadsUp, 'toggle-headsup', '')}
        <div class="c-div"></div>
        ${switchRow('fingerprint', pal.z1, s.fpSoundTitle, pm.fingerprintSoundDisabled ? s.fpSoundDisabledDesc : s.fpSoundEnabledDesc, pm.fingerprintSoundDisabled, 'toggle-perm', 'fingerprintSoundDisabled')}
        <div class="c-div"></div>
        <button type="button" class="c-action-row" data-cact="toggle-adb">
          ${iconBadge('terminal', pal.z3, 28)}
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

      ${secLabel(s.secSafetyUninstall, pal.z9)}
      <div class="c-card stack8" style="--card-c:${pal.z9};">
        <div class="c-row gap8">
          <button type="button" class="c-outline-btn flex1" style="--ob-c:${pal.z1};" data-cact="export-json">${DI.icons.icon('upload', 14, pal.z1)}<span>${esc(s.btnExportJson)}</span></button>
          <button type="button" class="c-outline-btn flex1" style="--ob-c:${pal.z6};" data-cact="import-json">${DI.icons.icon('download', 14, pal.z6)}<span>${esc(s.btnImportJson)}</span></button>
        </div>
        <button type="button" class="c-outline-btn" style="--ob-c:${pal.z2};" data-cact="copy-diag">${DI.icons.icon('bug', 14, pal.z2)}<span>${esc(s.btnCopyDiagLog)}</span></button>
        <button type="button" class="c-outline-btn" style="--ob-c:${pal.z1};" data-cact="open-dlg" data-val="onboarding">${DI.icons.icon('sparkle', 14, pal.z1)}<span>${esc(s.btnReopenOnboarding)}</span></button>
        <button type="button" class="c-outline-btn" style="--ob-c:${pal.z1};" data-cact="restore-sys">${DI.icons.icon('restore', 14, pal.z1)}<span>${esc(s.btnRestoreDefaults)}</span></button>
        <button type="button" class="c-danger-btn" data-cact="open-dlg" data-val="uninstall">${DI.icons.icon('trash', 15, pal.z9)}<span>${esc(s.btnSafeUninstall)}</span></button>
      </div>
    `;
  }

  // --- Shared Liquid Glass Companion UI Builders (`LiquidGlass.kt` + `UiComponents.kt`) ---
  function secLabel(text, col, trailingBadge) {
    return `<div class="c-sec-hdr">
      <div class="c-row gap6 minw0">
        <span class="c-sec-pip" style="background:${col};box-shadow:0 0 8px ${DI.themes.hexAlpha(col, 0.7)};"></span>
        <div class="c-sec-lbl">${esc(text)}</div>
      </div>
      ${trailingBadge ? `<span class="c-zone-badge tnum" style="--zb-c:${col};">${esc(trailingBadge)}</span>` : ''}
    </div>`;
  }

  function iconBadge(ic, tint, size) {
    const sz = size || 30;
    const icoSz = Math.round(sz * 0.54);
    return `<span class="c-sq-ico glass" style="width:${sz}px;height:${sz}px;--ib-c:${tint};background:linear-gradient(145deg,${DI.themes.hexAlpha(tint, 0.24)},${DI.themes.hexAlpha(tint, 0.08)});border-color:${DI.themes.hexAlpha(tint, 0.34)};">${DI.icons.icon(ic, icoSz, tint)}</span>`;
  }

  function switchHtml(checked, act, val, accentCol) {
    const style = accentCol ? `style="--sw-c:${accentCol};"` : '';
    return `<button type="button" class="c-switch ${checked ? 'on' : ''}" ${style} role="switch" aria-checked="${checked}" data-cact="${act}" ${val ? `data-val="${val}"` : ''}><i></i></button>`;
  }

  function segBar(opts, selectedIdx, act, accentCol) {
    const style = accentCol ? `style="--seg-c:${accentCol};"` : '';
    return `<div class="c-seg-bar" ${style}>${opts.map((o, i) => `<button type="button" class="${i === selectedIdx ? 'on' : ''}" data-cact="${act}" data-val="${i}">${esc(o)}</button>`).join('')}</div>`;
  }

  function switchRow(ic, tint, title, sub, checked, act, val) {
    return `<div class="c-switch-row">
      ${iconBadge(ic, tint, 30)}
      <div class="flex1 minw0"><div class="c-row-title">${esc(title)}</div><div class="c-desc">${esc(sub)}</div></div>
      ${switchHtml(checked, act, val, tint)}
    </div>`;
  }

  function actionRow(ic, tint, title, sub, badge, act, val) {
    return `<button type="button" class="c-action-row" data-cact="${act}" ${val ? `data-val="${val}"` : ''}>
      ${iconBadge(ic, tint, 30)}
      <div class="flex1 minw0"><div class="c-row-title">${esc(title)}</div><div class="c-desc">${esc(sub)}</div></div>
      <span class="c-badge-sm tnum" style="--bd-c:${tint};">${esc(badge)}</span>
    </button>`;
  }

  function checkRow(ic, title, sub, done, doneLbl, openLbl, act, val, pal, customCol) {
    const col = customCol || pal.z1;
    return `<button type="button" class="c-action-row" data-cact="${act}" ${val ? `data-val="${val}"` : ''}>
      <span class="c-circle-ico" style="${done ? `background:${DI.themes.hexAlpha(col, 0.20)};border-color:${DI.themes.hexAlpha(col, 0.42)};` : ''}">${DI.icons.icon(done ? 'check' : ic, 14.5, done ? col : pal.textSecondary)}</span>
      <div class="flex1 minw0"><div class="c-row-title">${esc(title)}</div><div class="c-desc">${esc(sub)}</div></div>
      <span class="c-perm-pill ${done ? 'done' : ''}" style="${done ? `color:${col};border-color:${DI.themes.hexAlpha(col, 0.35)};background:${DI.themes.hexAlpha(col, 0.14)};` : ''}">${esc(done ? doneLbl : openLbl)}</span>
    </button>`;
  }

  function sliderRow(label, valText, val, min, max, step, key, accentCol) {
    const sty = accentCol ? `style="--sl-c:${accentCol};"` : '';
    return `<div class="c-slider-block" ${sty}>
      <div class="c-row between"><span class="c-sl-lbl">${esc(label)}</span><span class="c-sl-val tnum">${esc(valText)}</span></div>
      <input type="range" class="c-range" min="${min}" max="${max}" step="${step}" value="${val}" data-crange="${key}" />
    </div>`;
  }

  function accordionCard(id, ic, tint, title, summary, testLbl, testAct, testVal, bodyHtml) {
    const open = DI.state.styleOpenCards.has(id);
    const pal = appPalette();
    return `<div class="c-card acc ${open ? 'open' : ''}" style="--card-c:${tint};">
      <div class="c-acc-hdr">
        <button type="button" class="c-acc-toggle flex1 minw0" data-cact="toggle-acc" data-val="${id}">
          ${iconBadge(ic, tint, 30)}
          <div class="minw0 flex1"><div class="c-row-title">${esc(title)}</div><div class="c-desc tnum">${esc(summary)}</div></div>
        </button>
        <button type="button" class="c-test-pill" style="--tp-c:${tint};" data-cact="${testAct}" ${testVal ? `data-val="${testVal}"` : ''}>${DI.icons.icon('play', 11, tint)}<span>${esc(testLbl)}</span></button>
        <button type="button" class="c-acc-chev ${open ? 'open' : ''}" data-cact="toggle-acc" data-val="${id}">${DI.icons.icon('expandMore', 18, open ? tint : pal.textSecondary)}</button>
      </div>
      ${open ? `<div class="c-acc-body">${bodyHtml}</div>` : ''}
    </div>`;
  }

  function searchFieldHtml(value, placeholder, accentCol, pal) {
    return `<div class="c-search-field" style="--sf-c:${accentCol};">
      ${DI.icons.icon('search', 14, accentCol)}
      <input type="text" class="c-search-inp" id="dlg-search" value="${esc(value)}" placeholder="${esc(placeholder)}" />
      ${value ? `<button type="button" class="c-search-clr" data-dact="clear-search">${DI.icons.icon('close', 12.5, pal.textSecondary)}</button>` : ''}
    </div>`;
  }

  // --- 3. ALL 9 INTERACTIVE LIQUID GLASS DIALOGS + Custom Pomodoro + Safe Uninstall ---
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

    const dlgZones = {
      calendarAdd: pal.z4,
      alarmManager: pal.z8,
      onboarding: [pal.z1, pal.z6, pal.z7][st.onboardingStep] || pal.z1,
      quickControls: pal.z4,
      quickApps: pal.z1,
      allowedNotifs: pal.z5,
      floatingApps: pal.z5,
      appRules: pal.z9,
      weatherCity: pal.z8,
      customPomo: pal.z4,
      uninstall: pal.z9
    };
    const dlgCol = dlgZones[name] || pal.z1;

    let html = '';
    if (name === 'calendarAdd') html = renderCalendarDialog(s, pal, ovlPal);
    else if (name === 'alarmManager') html = renderAlarmDialog(s, pal);
    else if (name === 'onboarding') html = renderOnboardingDialog(s, pal);
    else if (name === 'quickControls') html = renderQuickControlsDialog(s, pal);
    else if (name === 'quickApps') html = renderQuickAppsDialog(s, pal);
    else if (name === 'allowedNotifs') html = renderAppsToggleDialog(s.allowedNotifDialogTitle, s.allowedNotifDialogDesc, st.prefs.allowedNotificationPackages, 'allowed', 'notifActive', pal.z5, s, pal);
    else if (name === 'floatingApps') html = renderAppsToggleDialog(s.floatingDialogTitle, s.floatingDialogDesc, st.prefs.floatingWindowPackages, 'floating', 'pip', pal.z5, s, pal);
    else if (name === 'appRules') html = renderAppRulesDialog(s, pal);
    else if (name === 'weatherCity') html = renderWeatherDialog(s, pal);
    else if (name === 'customPomo') html = renderCustomPomoDialog(s, pal);
    else if (name === 'uninstall') html = renderUninstallDialog(s, pal);

    bd.innerHTML = `<div class="c-dialog-surface" style="--dlg-c:${dlgCol};">${html}</div>`;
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
      <div class="c-row between gap6">
        <div class="c-row gap8 flex1 minw0">
          ${iconBadge('calendar', pal.z4, 30)}
          <div class="minw0 flex1">
            <div class="dlg-title">${esc(d.id ? s.calendarEditDialogTitle : s.calendarAddDialogTitle)}</div>
            <div class="c-desc">${esc(s.calendarAddDialogSub)}</div>
          </div>
        </div>
        <button type="button" class="dlg-x" data-dact="close">${DI.icons.icon('close', 16, pal.textSecondary)}</button>
      </div>
      <!-- Google Calendar 2-Way Sync Pill -->
      <div class="c-row between" style="padding:2px 0;">
        <span class="dlg-lbl">${esc(s.calendarSyncTargetLabel)}</span>
        <button type="button" class="c-zone-badge click" style="--zb-c:${d.syncGoogle ? pal.z6 : pal.z4};" data-dact="cal-sync-toggle">
          ${DI.icons.icon('cloudSync', 11, d.syncGoogle ? pal.z6 : pal.z4)}
          <span>${esc(d.syncGoogle ? s.calendarSyncGoogleBadge : s.calendarSyncLocalBadge)}</span>
        </button>
      </div>
      <!-- Live AMOLED 3-Item Card Preview -->
      <div class="dlg-amoled-preview" style="border-color:${DI.themes.hexAlpha(sw, 0.55)};">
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
      <div class="c-row between"><span class="dlg-lbl">${esc(s.calendarReminderLabel)}</span>
        <div class="c-row gap4">
          ${[0, 15, 30, 60].map(rm =>
            `<button type="button" class="dlg-chip tnum ${d.reminderMin === rm ? 'on' : ''}" style="--dc:${sw};padding:4px 8px;" data-dact="cal-rem" data-val="${rm}">${esc(rm === 0 ? s.calendarReminderOff : s.calendarReminderMins(rm))}</button>`
          ).join('')}
        </div>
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
    const p = DI.state.prefs;
    const acc = pal.z8;
    const alarms = p.customAlarms;
    const ringtones = ['ColorOS Morning Breeze', 'Gentle Chimes', 'Zen Bell', 'Digital Pulse'];

    return `
      <div class="c-row between">
        <div class="c-row gap8">
          ${iconBadge('alarm', acc, 30)}
          <div><div class="dlg-title">${esc(s.alarmManagerTitle)}</div><div class="c-desc">${esc(s.alarmManagerSub)}</div></div>
        </div>
        <button type="button" class="dlg-x" data-dact="close">${DI.icons.icon('close', 16, pal.textSecondary)}</button>
      </div>
      <!-- Dual-Engine Target Switcher (v4.5.0 System Clock vs Island Alarm) -->
      ${segBar([s.alarmTargetSystem, s.alarmTargetIsland], p.alarmSaveToSystemClock ? 0 : 1, 'alarm-target', acc)}
      <div class="c-desc">${esc(p.alarmSaveToSystemClock ? s.alarmTargetSystemHint : s.alarmTargetIslandHint)}</div>
      <div class="c-row gap6">
        <button type="button" class="c-solid-btn flex1" style="background:${acc};color:${pal.onPrimary};" data-dact="alarm-new">${DI.icons.icon('add', 14, pal.onPrimary)}<span>${esc(s.alarmAddBtn)}</span></button>
        <button type="button" class="c-outline-btn flex1" style="--ob-c:${acc};" data-dact="alarm-test">${DI.icons.icon('notifActive', 13.5, acc)}<span>${esc(s.alarmTestRingBtn)}</span></button>
      </div>
      ${p.alarmSaveToSystemClock ? `<button type="button" class="c-outline-btn" style="--ob-c:${pal.z1};" data-dact="alarm-open-sys">${DI.icons.icon('openNew', 13.5, pal.z1)}<span>${esc(s.alarmOpenNativeClockBtn)}</span></button>` : ''}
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
            <button type="button" class="c-switch ${a.vibrate ? 'on' : ''}" style="--sw-c:${acc};" data-dact="alarm-vib"><i></i></button>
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
            <button type="button" class="c-switch ${al.enabled ? 'on' : ''}" style="--sw-c:${acc};" data-dact="alarm-toggle" data-id="${al.id}"><i></i></button>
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
    const stepCols = [pal.z1, pal.z6, pal.z7];
    const stepCol = stepCols[step] || pal.z1;

    let body = '';
    if (step === 0) {
      body = `
        <div class="dlg-sub-h">${esc(s.onboardingStep1Title)}</div>
        ${segBar(['EN', 'VI', 'DE'], p.appLanguage === 'vi' ? 1 : (p.appLanguage === 'de-DE' ? 2 : 0), 'ob-lang', pal.z1)}
        <div class="c-row gap4">
          ${DI.themes.PACK_ORDER.map(k => {
            const pr = DI.themes.resolveAppPalette(k, p.appThemeMode, null);
            return `<button type="button" class="dlg-pack-mini ${p.appColorPack === k ? 'on' : ''}" style="--pm-c:${pr.z1};" data-dact="ob-pack" data-val="${k}">
              <i style="background:${pr.z1};"></i><i style="background:${pr.z4};"></i><i style="background:${pr.z6};"></i><i style="background:${pr.z7};"></i>
            </button>`;
          }).join('')}
        </div>
        ${segBar([s.hostModeBankingSafe, s.hostModeFullAccess], p.overlayHostMode, 'ob-host', pal.z6)}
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
        ${sliderRow(s.offsetY, Math.round(y) + ' dp', y, 0, 56, 1, 'ob-offset-y', pal.z7)}
        <button type="button" class="c-outline-btn" style="--ob-c:${pal.z7};" data-dact="ob-try-live">${DI.icons.icon('play', 15, pal.z7)}<span>${esc(s.onboardingTryLiveBtn)}</span></button>
      `;
    }
    return `
      <div class="c-row between">
        <div class="c-row gap8">
          ${iconBadge('sparkle', stepCol, 30)}
          <div><div class="dlg-title">${esc(s.onboardingTitle)}</div><div class="c-desc">OPPO A6 Pro 5G • ${esc(s.onboardingStepOf(step + 1, 3))}</div></div>
        </div>
        <button type="button" class="c-text-btn" data-dact="close">${esc(s.onboardingSkip)}</button>
      </div>
      <div class="c-row gap6">${[0, 1, 2].map(i => `<span class="ob-prog ${i <= step ? 'on' : ''}" style="${i <= step ? `background:${stepCols[i]};` : ''}"></span>`).join('')}</div>
      ${body}
      <div class="c-row between" style="margin-top:6px;">
        ${step > 0 ? `<button type="button" class="c-text-btn" data-dact="ob-step" data-val="${step - 1}">${esc(s.onboardingBack)}</button>` : '<span></span>'}
        <button type="button" class="c-solid-btn" style="background:${stepCol};color:${pal.onPrimary};" data-dact="${step < 2 ? 'ob-step' : 'close'}" data-val="${step + 1}">${esc(step < 2 ? s.onboardingNext : s.onboardingFinish)}</button>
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
      <div class="c-row between gap6">
        <div class="c-row gap8 minw0 flex1">
          ${iconBadge('widgets', pal.z4, 28)}
          <div class="minw0 flex1"><div class="dlg-title">${esc(s.quickControlsDialogTitle(sel.length))}</div><div class="c-desc">${esc(s.quickControlsDialogDesc)}</div></div>
        </div>
        <button type="button" class="c-text-btn" data-dact="qc-reset">${esc(s.defaultBtn)}</button>
        <button type="button" class="c-text-btn strong" style="color:${pal.z4};" ${sel.length !== 4 ? 'disabled' : ''} data-dact="qc-done">${esc(s.done)}</button>
      </div>
      <div class="dlg-scroll-list">
        ${items.map(([key, ic, lbl, desc, col, reqAcc]) => {
          const idx = sel.indexOf(key);
          const on = idx >= 0;
          return `<button type="button" class="dlg-list-row ${on ? 'selected' : ''}" style="--lr-c:${col};" data-dact="qc-toggle" data-val="${key}">
            ${iconBadge(ic, col, 28)}
            <div class="minw0 flex1">
              <div class="c-row gap6"><span class="c-row-title">${esc(lbl)}</span>${reqAcc ? `<span class="c-zone-badge" style="--zb-c:${pal.z6};font-size:8.5px;">${esc(s.quickControlFullModeTag)}</span>` : ''}</div>
              <div class="c-desc">${esc(desc)}</div>
            </div>
            <span class="dlg-num-badge ${on ? 'on' : ''}" style="${on ? `background:${col};border-color:${col};` : ''}">${on ? idx + 1 : ''}</span>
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
      <div class="c-row between gap6">
        <div class="c-row gap8 minw0 flex1">
          ${iconBadge('apps', pal.z1, 28)}
          <div class="minw0 flex1"><div class="dlg-title">${esc(s.quickAppsDialogTitle(sel.length))}</div><div class="c-desc">${esc(s.quickAppsDialogDesc)}</div></div>
        </div>
        <button type="button" class="c-text-btn strong" data-dact="close">${esc(s.done)}</button>
      </div>
      ${searchFieldHtml(drafts.searchQuery, s.searchAppsHint, pal.z1, pal)}
      <div class="dlg-scroll-list">
        ${apps.map(a => {
          const on = sel.includes(a.pkg);
          return `<button type="button" class="dlg-list-row ${on ? 'selected' : ''}" style="--lr-c:${pal.z1};" data-dact="qa-toggle" data-val="${a.pkg}">
            ${DI.icons.appBadgeHtml(a.pkg, 30, false)}
            <div class="minw0 flex1"><div class="c-row-title">${esc(a.name)}</div><div class="c-desc">${esc(a.pkg)}</div></div>
            <span class="dlg-chk ${on ? 'on' : ''}" style="--ck-c:${pal.z1};">${on ? DI.icons.icon('check', 13, pal.onPrimary) : ''}</span>
          </button>`;
        }).join('')}
      </div>
    `;
  }

  function renderAppsToggleDialog(title, desc, pkgSet, mode, ic, col, s, pal) {
    const q = drafts.searchQuery.toLowerCase();
    const apps = DI.icons.APP_CATALOG.filter(a => !q || a.name.toLowerCase().includes(q) || a.pkg.includes(q));
    return `
      <div class="c-row between gap6">
        <div class="c-row gap8 minw0 flex1">
          ${iconBadge(ic, col, 28)}
          <div class="minw0 flex1"><div class="dlg-title">${esc(title)}</div><div class="c-desc">${esc(desc)}</div></div>
        </div>
        <button type="button" class="c-text-btn" data-dact="apps-reset" data-val="${mode}">${esc(s.defaultBtn)}</button>
        <button type="button" class="c-text-btn strong" style="color:${col};" data-dact="close">${esc(s.done)}</button>
      </div>
      ${searchFieldHtml(drafts.searchQuery, s.searchAppsHint, col, pal)}
      <div class="dlg-scroll-list">
        ${apps.map(a => {
          const on = pkgSet.has(a.pkg);
          return `<button type="button" class="dlg-list-row ${on ? 'selected' : ''}" style="--lr-c:${col};" data-dact="apps-toggle" data-val="${mode}:${a.pkg}">
            ${DI.icons.appBadgeHtml(a.pkg, 28, false)}
            <div class="minw0 flex1"><div class="c-row-title">${esc(a.name)}</div><div class="c-desc">${esc(a.pkg)}</div></div>
            <span class="dlg-chk ${on ? 'on' : ''}" style="--ck-c:${col};">${on ? DI.icons.icon('check', 13, pal.onPrimary) : ''}</span>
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
      <div class="c-row between gap6">
        <div class="c-row gap8 minw0 flex1">
          ${iconBadge('block', pal.z9, 28)}
          <div class="minw0 flex1"><div class="dlg-title">${esc(s.appRulesDialogTitle)}</div><div class="c-desc">${esc(s.appRulesDialogDesc)}</div></div>
        </div>
        <button type="button" class="c-text-btn strong" style="color:${pal.z9};" data-dact="close">${esc(s.close)}</button>
      </div>
      ${searchFieldHtml(drafts.searchQuery, s.searchAppsHint, pal.z9, pal)}
      <div class="dlg-rules-hdr">
        <span class="flex1">${esc(s.colApp)}</span>
        <span class="rcol" style="color:${pal.z1};">${esc(s.colHide)}</span>
        <span class="rcol" style="color:${pal.z5};">${esc(s.colMute)}</span>
        <span class="rcol" style="color:${pal.z3};">${esc(s.colSensitive)}</span>
      </div>
      <div class="dlg-scroll-list">
        ${apps.map(a => {
          const h = p.hiddenInAppPackages.has(a.pkg);
          const m = p.mutedNotificationPackages.has(a.pkg);
          const l = p.sensitiveNotificationPackages.has(a.pkg);
          return `<div class="dlg-rules-row">
            <div class="minw0 flex1"><div class="c-row-title">${esc(a.name)}</div><div class="c-desc">${esc(a.cat)}</div></div>
            <button type="button" class="dlg-chk sm ${h ? 'on' : ''}" style="--ck-c:${pal.z1};" data-dact="rule-toggle" data-val="hide:${a.pkg}">${h ? DI.icons.icon('check', 11, pal.onPrimary) : ''}</button>
            <button type="button" class="dlg-chk sm ${m ? 'on' : ''}" style="--ck-c:${pal.z5};" data-dact="rule-toggle" data-val="mute:${a.pkg}">${m ? DI.icons.icon('check', 11, pal.onPrimary) : ''}</button>
            <button type="button" class="dlg-chk sm ${l ? 'on' : ''}" style="--ck-c:${pal.z3};" data-dact="rule-toggle" data-val="sens:${a.pkg}">${l ? DI.icons.icon('check', 11, pal.onPrimary) : ''}</button>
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
      <div class="c-row between gap6">
        <div class="c-row gap8 minw0 flex1">
          ${iconBadge('sunny', pal.z8, 28)}
          <div class="minw0 flex1"><div class="dlg-title">${esc(s.weatherDialogTitle)}</div><div class="c-desc">${esc(s.weatherDialogDesc)}</div></div>
        </div>
        <button type="button" class="c-text-btn strong" style="color:${pal.z8};" data-dact="close">${esc(s.done)}</button>
      </div>
      <div class="dlg-subcard">
        <div class="c-row between">
          <div class="c-row gap8 flex1 minw0">
            ${DI.icons.icon('myLocation', 17, pal.z8)}
            <div class="minw0 flex1"><div class="c-row-title">${esc(s.weatherUseLocTitle)}</div><div class="c-desc">${esc(st.perms.location ? s.weatherUseLocGranted : s.weatherUseLocNeedPerm)}</div></div>
          </div>
          <button type="button" class="c-switch ${p.weatherUseDeviceLocation ? 'on' : ''}" style="--sw-c:${pal.z8};" data-dact="weather-loc"><i></i></button>
        </div>
      </div>
      ${searchFieldHtml(drafts.searchQuery, s.weatherSearchHint, pal.z8, pal)}
      <div style="font-size:11px;font-weight:700;color:${pal.z8};">${esc(s.weatherCurrentCityLabel(p.weatherCityName))}</div>
      <div class="dlg-scroll-list">
        ${list.map(c => {
          const cur = c.city === p.weatherCityName;
          return `<button type="button" class="dlg-list-row ${cur ? 'selected' : ''}" style="--lr-c:${pal.z8};" data-dact="weather-pick" data-val="${esc(c.city)}">
            ${DI.icons.icon('location', 16, cur ? pal.z8 : pal.textSecondary)}
            <div class="minw0 flex1"><div class="c-row-title" style="${cur ? `color:${pal.z8};font-weight:700;` : ''}">${esc(c.city)}</div><div class="c-desc">${esc(c.country)}</div></div>
            <span class="tnum" style="font-weight:700;color:${pal.z8};">${c.tempC}°C</span>
          </button>`;
        }).join('')}
      </div>
    `;
  }

  function renderCustomPomoDialog(s, pal) {
    return `
      <div class="c-row between">
        <div class="c-row gap8">${iconBadge('pomo', pal.z4, 28)}<div class="dlg-title">${esc(s.pomodoroCustomTitle)}</div></div>
        <button type="button" class="dlg-x" data-dact="close">${DI.icons.icon('close', 16, pal.textSecondary)}</button>
      </div>
      ${sliderRow(s.pomodoroFocusMinLabel, drafts.pomoFocus + 'm', drafts.pomoFocus, 5, 120, 5, 'pomo-focus', pal.z4)}
      ${sliderRow(s.pomodoroBreakMinLabel, drafts.pomoBreak + 'm', drafts.pomoBreak, 1, 30, 1, 'pomo-break', pal.z6)}
      <div class="c-row between" style="margin-top:8px;">
        <button type="button" class="c-text-btn" data-dact="close">${esc(s.done)}</button>
        <button type="button" class="c-solid-btn" style="background:${pal.z4};color:${pal.onPrimary};" data-dact="pomo-start">${esc(s.pomodoroStartBtn)}</button>
      </div>
    `;
  }

  function renderUninstallDialog(s, pal) {
    return `
      <div class="c-row gap8">
        ${iconBadge('trash', pal.z9, 30)}
        <div class="dlg-title" style="color:${pal.z9};">${esc(s.uninstallDialogTitle)}</div>
      </div>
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
        case 'bank-test-smart-otp': st.triggerSmartOtp(false); break;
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
        case 'toggle-zone-map': st.showZoneMap = !st.showZoneMap; st.emit('all'); break;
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
        case 'copy-bank-auto': {
          const txt = `Action: com.oppo.dynamicisland.ACTION_BANKING_PAUSE\nExtra token: ${p.bankingAutomationToken}`;
          if (navigator.clipboard) navigator.clipboard.writeText(txt).catch(() => {});
          st.showToast(DI.i18n.t(p.appLanguage).toastBankingAutoCopied);
          break;
        }
        case 'copy-diag': {
          const txt = `DynamicIsland v5.1.0 | Pack=${p.appColorPack} | Host=${p.overlayHostMode === 0 ? 'BANKING_SAFE' : 'FULL'} | Redacted=true`;
          if (navigator.clipboard) navigator.clipboard.writeText(txt).catch(() => {});
          st.showToast('Copied redacted diagnostic log (12 entries) ✓');
          break;
        }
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
        ? { reminderMin: 15, syncGoogle: true, ...editEv }
        : { id: 0, title: '', location: '', dateIso: DI.util.toIsoDate(new Date()), startMin: 450, durMin: 90, repeat: 'NONE', colorZone: 0, reminderMin: 15, syncGoogle: true };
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
        case 'clear-search': drafts.searchQuery = ''; renderDialogs(); document.getElementById('dlg-search')?.focus(); break;
        case 'cal-sync-toggle': drafts.cal.syncGoogle = !drafts.cal.syncGoogle; renderDialogs(); break;
        case 'cal-date': drafts.cal.dateIso = val; renderDialogs(); break;
        case 'cal-start': drafts.cal.startMin = parseInt(val, 10); renderDialogs(); break;
        case 'cal-dur': drafts.cal.durMin = parseInt(val, 10); renderDialogs(); break;
        case 'cal-rep': drafts.cal.repeat = val; renderDialogs(); break;
        case 'cal-rem': drafts.cal.reminderMin = parseInt(val, 10); renderDialogs(); break;
        case 'cal-col': drafts.cal.colorZone = parseInt(val, 10); renderDialogs(); break;
        case 'cal-load': {
          const ev = p.customCalendarEvents.find(x => x.id === id);
          if (ev) { drafts.cal = { reminderMin: 15, syncGoogle: true, ...ev }; renderDialogs(); }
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
          st.showToast(drafts.cal.syncGoogle ? `Synced "${title}" to Google Calendar ✓` : `Saved "${title}" locally!`);
          break;
        }
        case 'alarm-target':
          p.alarmSaveToSystemClock = parseInt(val, 10) === 0;
          renderDialogs();
          break;
        case 'alarm-open-sys':
          st.showToast('Opened OPPO / Google System Clock (P0 Island Mirror Active)');
          break;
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
          const timeS = `${String(entry.hour).padStart(2, '0')}:${String(entry.minute).padStart(2, '0')}`;
          st.showToast(p.alarmSaveToSystemClock ? `Sent ${timeS} alarm to System Clock (P0 mirror ready)` : `Island Alarm set for ${timeS}`);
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
    openPreparedDialog,
    springCurveSvg
  };
})();
