/* Dynamic Island v5.1.0 — 120Hz Streamlined Pastel Interactive Overlay Renderer & Pointer Gesture Engine */
(function () {
  const DI = (window.DI = window.DI || {});

  const esc = s => String(s == null ? '' : s)
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

  let lastViewKey = '';
  let lastBubbleKey = '';
  let gesturesBound = false;

  function activeProfile() {
    const st = DI.state;
    return st.runtime.isLocked ? st.prefs.calibration.lock : st.prefs.calibration.home;
  }

  function resolveOverlayPalette() {
    const st = DI.state;
    return DI.themes.resolveOverlayPalette(st.prefs.appColorPack, st.customColorOverrides);
  }

  function resolveAmbientColors(item, z) {
    if (!item) return [z.overlayExpandedBg, z.overlayExpandedBg];
    switch (item.type) {
      case 'media': return [item.ambientGlowColor || '#2B4A62', item.ambientSecondaryColor || '#142433'];
      case 'call':
      case 'charging':
      case 'wallet':
      case 'nav': return DI.themes.deriveZoneAmbientPair(z.z6);
      case 'vn_live': return DI.themes.deriveZoneAmbientPair(item.brandColor || z.z6);
      case 'alarm': return DI.themes.deriveZoneAmbientPair(z.z8);
      case 'notification': return DI.themes.deriveZoneAmbientPair(z.z5);
      case 'bluetooth':
      case 'download': return DI.themes.deriveZoneAmbientPair(z.z2);
      case 'timer': return DI.themes.deriveZoneAmbientPair(item.kind === 'POMODORO_BREAK' ? z.z6 : z.z4);
      case 'quick_actions': return DI.themes.deriveZoneAmbientPair(item.pageIndex === 2 ? z.z4 : z.z1);
      default: return DI.themes.deriveZoneAmbientPair(z.z1);
    }
  }

  function computeMetrics(disp, z) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const prof = activeProfile();
    const isSplit = disp.displayMode === 'SPLIT_DUAL' && !!disp.secondary;
    const isIdleWithBubble = isSplit && !disp.primary;
    const showPrivacy = p.privacyIndicatorsEnabled && (r.isCameraInUse || r.isMicInUse);
    const isSystemAlert = disp.primary && ['unlock', 'charging', 'bluetooth', 'wallet', 'ringer'].includes(disp.primary.type);

    let w = prof.idleWidthDp, h = prof.idleHeightDp, rad = prof.idleCornerRadiusDp, ox = prof.idleOffsetXDp, oy = prof.idleOffsetYDp;

    switch (disp.displayMode) {
      case 'HIDDEN':
        w = 48; h = prof.idleHeightDp; rad = prof.idleCornerRadiusDp; break;
      case 'ALWAYS_ON_PILL': {
        const minW = (p.alwaysOnPill && p.showNetworkSpeedOnIdlePill) ? 182 : (showPrivacy ? 118 : 40);
        w = Math.min(260, Math.max(prof.idleWidthDp, minW));
        h = Math.min(56, Math.max(20, prof.idleHeightDp));
        rad = prof.idleCornerRadiusDp;
        break;
      }
      case 'COMPACT_SINGLE':
      case 'SPLIT_DUAL':
        if (isIdleWithBubble) {
          const minW = (p.alwaysOnPill && p.showNetworkSpeedOnIdlePill) ? 174 : 48;
          w = Math.min(224, Math.max(prof.idleWidthDp, minW));
          h = Math.min(52, Math.max(22, prof.idleHeightDp));
          rad = prof.idleCornerRadiusDp;
        } else {
          const maxW = isSplit ? 248 : 350;
          w = Math.min(maxW, Math.max(84, prof.compactWidthDp));
          h = Math.min(68, Math.max(24, prof.compactHeightDp));
          rad = Math.max(15, h / 2);
          ox = prof.compactOffsetXDp; oy = prof.compactOffsetYDp;
        }
        break;
      case 'TRANSIENT_ALERT':
        if (isSystemAlert) {
          w = Math.min(340, Math.max(104, prof.systemWidthDp));
          h = Math.min(68, Math.max(26, prof.systemHeightDp));
          rad = Math.max(16, h / 2);
          ox = prof.systemOffsetXDp; oy = prof.systemOffsetYDp;
        } else {
          w = Math.min(350, Math.max(100, prof.notifWidthDp));
          h = Math.min(96, Math.max(26, prof.notifHeightDp));
          rad = Math.max(18, h / 2);
          ox = prof.notifOffsetXDp; oy = prof.notifOffsetYDp;
        }
        break;
      case 'EXPANDED': {
        w = Math.min(360, Math.max(140, prof.expandedWidthDp));
        const baseH = Math.min(340, Math.max(76, prof.expandedHeightDp));
        const item = disp.primary;
        if (item?.type === 'notification') h = Math.max(baseH, r.isReplyInputOpen ? 226 : 176);
        else if (item?.type === 'quick_actions') {
          const hasPin = item.pageIndex === 0 && p.quickStudyPinEnabled;
          const hasTorch = item.pageIndex === 0 && r.isTorchOn;
          const minQ = (hasTorch && hasPin) ? 324 : (hasTorch ? 294 : (hasPin ? 292 : (item.pageIndex === 2 ? (r.calendarWeekMode ? 304 : 278) : 256)));
          h = Math.max(baseH, minQ);
        } else if (item?.type === 'media') {
          const minM = r.isQueueOpen ? Math.max(baseH + 120, 358)
            : (r.isLyricsEnabled && p.lyricsTwoLineMode ? Math.max(baseH + 122, 366)
            : (r.isLyricsEnabled ? Math.max(baseH + 84, 326)
            : (r.isSleepTimerMenuOpen ? Math.max(baseH + 54, 298) : Math.max(baseH, 254))));
          h = minM;
        } else if (item?.type === 'alarm') h = Math.max(baseH, 188);
        else if (item?.type === 'call') h = Math.max(baseH, 208);
        else if (item?.type === 'wallet') h = Math.max(baseH, 174);
        else if (item?.type === 'timer') h = Math.max(baseH, item.isPomodoro ? 206 : 178);
        else if (item?.type === 'nav') h = Math.max(baseH, 174);
        else if (item?.type === 'vn_live') h = Math.max(baseH, 184);
        else if (item?.type === 'download') h = Math.max(baseH, 168);
        else h = Math.max(baseH, 158);
        rad = Math.min(48, Math.max(8, prof.expandedCornerRadiusDp));
        ox = prof.expandedOffsetXDp; oy = prof.expandedOffsetYDp;
        break;
      }
    }

    // Border accent color matching DynamicIslandOverlay.kt
    let borderCol = DI.themes.hexAlpha(z.z1, 0.24);
    const it = disp.primary;
    if (disp.displayMode === 'HIDDEN') borderCol = 'transparent';
    else if (it?.type === 'call') borderCol = DI.themes.hexAlpha(z.z6, 0.65);
    else if (it?.type === 'charging' && p.superVoocEffectEnabled) borderCol = DI.themes.hexAlpha(z.z6, 0.65);
    else if (it?.type === 'wallet') borderCol = DI.themes.hexAlpha(z.z6, 0.65);
    else if (it?.type === 'vn_live') borderCol = DI.themes.hexAlpha(it.brandColor || z.z6, 0.68);
    else if (it?.type === 'alarm') borderCol = DI.themes.hexAlpha(z.z8, 0.72);
    else if (it?.type === 'timer') borderCol = DI.themes.hexAlpha(it.kind === 'POMODORO_BREAK' ? z.z6 : z.z4, 0.62);
    else if (it?.type === 'quick_actions') borderCol = DI.themes.hexAlpha(it.pageIndex === 2 ? z.z4 : z.z1, 0.54);
    else if (it?.type === 'bluetooth' || it?.type === 'download') borderCol = DI.themes.hexAlpha(z.z2, 0.60);
    else if (it?.type === 'unlock') borderCol = DI.themes.hexAlpha(z.z1, 0.70);
    else if (p.adaptiveGlowEnabled && it) borderCol = DI.themes.hexAlpha(it.accentColor || z.z1, 0.55);
    else if (showPrivacy) borderCol = DI.themes.hexAlpha(r.isCameraInUse ? z.z6 : z.z8, 0.48);

    return { w, h, rad, ox, oy, borderCol, isSplit, showPrivacy, prof };
  }

  function ringBadgeHtml(progress, color, label, liveAttr) {
    const pct = Math.max(0, Math.min(1, progress));
    const r = 7;
    const circ = 2 * Math.PI * r;
    const dash = (circ * pct).toFixed(2);
    return `<span class="ov-ring-badge">
      <svg width="18" height="18" viewBox="0 0 18 18" aria-hidden="true">
        <circle cx="9" cy="9" r="${r}" fill="none" stroke="${DI.themes.hexAlpha(color, 0.24)}" stroke-width="2.2"/>
        <circle cx="9" cy="9" r="${r}" fill="none" stroke="${color}" stroke-width="2.2" stroke-linecap="round"
          stroke-dasharray="${dash} ${circ.toFixed(2)}" transform="rotate(-90 9 9)" ${liveAttr ? `data-live-ring="${liveAttr}"` : ''}/>
      </svg>
      <span class="tnum" style="color:${color};font-size:11px;font-weight:700;" ${liveAttr ? `data-live="${liveAttr}"` : ''}>${esc(label)}</span>
    </span>`;
  }

  function privacyDotsHtml(cam, mic, sizePx, z) {
    if (!cam && !mic) return '';
    const dot = (col) => `<span class="ov-glow-dot" style="--dot-c:${col};width:${sizePx}px;height:${sizePx}px;"></span>`;
    return `<span class="ov-privacy-dots">${cam ? dot(z.z6) : ''}${mic ? dot(z.z8) : ''}</span>`;
  }

  function visualizerHtml(active, color, powerMode, compact) {
    const speed = powerMode === 2 ? '0.45s' : (powerMode === 1 ? '0.68s' : '1.05s');
    return `<span class="ov-viz ${active ? 'active' : ''} ${compact ? 'mini' : ''}" style="--viz-c:${color};--viz-spd:${speed};">
      <i></i><i></i><i></i><i></i>
    </span>`;
  }

  function weatherChipHtml(weather, z) {
    if (!weather) return '';
    const map = {
      CLEAR_DAY: ['sunny', z.z8], PARTLY_CLOUDY: ['cloud', z.z8],
      CLOUDY: ['cloud', '#BAC2DE'], RAIN: ['rain', z.z2], STORM: ['bolt', z.z3]
    };
    const [ic, tint] = map[weather.condition] || ['sunny', z.z8];
    return `<button type="button" class="ov-mini-chip" data-action="cycle-weather" style="--chip-c:${tint};" title="${esc(weather.locationLabel)}">
      ${DI.icons.icon(ic, 10.5, tint)}
      <span class="tnum">${weather.tempC}°C</span>
    </button>`;
  }

  function earbudsChipHtml(eb, accent) {
    if (!eb) return '';
    return `<button type="button" class="ov-mini-chip" data-action="audio-output" style="--chip-c:${accent};" title="${esc(eb.deviceName)}">
      ${DI.icons.icon('headphones', 10.5, accent)}
      <span class="tnum">${eb.batteryPct != null ? eb.batteryPct + '%' : 'BT'}</span>
    </button>`;
  }

  function getLyricPair(media, offsetMs, s) {
    if (!media.lyrics || !media.lyrics.length) return [s.lyricsNotFound, null, true];
    const probe = media.positionMs + 180 + offsetMs;
    let idx = -1;
    for (let i = 0; i < media.lyrics.length; i++) {
      if (media.lyrics[i].timeMs <= probe) idx = i;
    }
    if (idx < 0) return ['•  •  •', media.lyrics[0].text, false];
    return [media.lyrics[idx].text, media.lyrics[idx + 1]?.text || null, false];
  }

  function navIconName(dir) {
    return ({ LEFT: 'turnLeft', RIGHT: 'turnRight', UTURN: 'uturn', ARRIVE: 'flag' })[dir] || 'straight';
  }

  // --- Render Pill Content (Compact / Idle / Transient / Expanded) ---
  function renderContentHtml(disp, z) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const s = DI.i18n.t(p.appLanguage);
    const item = disp.primary;
    const showPrivacy = p.privacyIndicatorsEnabled && (r.isCameraInUse || r.isMicInUse);
    const maskLocked = r.isLocked && p.maskSensitiveOnLockscreen;

    if (disp.displayMode === 'HIDDEN') return '';

    // 1. IDLE PILL (or Split Dual with null primary)
    if (disp.displayMode === 'ALWAYS_ON_PILL' || (disp.displayMode === 'SPLIT_DUAL' && !item)) {
      const showStrip = p.alwaysOnPill && p.showNetworkSpeedOnIdlePill;
      if (!showStrip && !showPrivacy) return '<div class="ov-blank"></div>';
      if (!showStrip && showPrivacy) {
        return `<div class="ov-split-row">
          <div class="ov-side left">${DI.icons.icon(r.isCameraInUse ? 'camera' : 'mic', 13, r.isCameraInUse ? z.z6 : z.z8)}</div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right">${privacyDotsHtml(r.isCameraInUse, r.isMicInUse, 6.5, z)}</div>
        </div>`;
      }
      const battCol = r.isCharging ? z.z6 : (r.batteryPct <= 20 ? z.z3 : 'rgba(255,255,255,0.78)');
      let leftHtml = '';
      if (p.idlePillInfoMode === 0) {
        leftHtml = `${DI.icons.icon('wifi', 11.5, z.z1)}<span class="ov-idle-txt tnum" data-live="netSpeed">${esc(r.netSpeedLabel)}</span>`;
      } else if (p.idlePillInfoMode === 1) {
        leftHtml = weatherChipHtml(r.weather, z);
      } else {
        const now = new Date();
        const clk = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
        leftHtml = `${DI.icons.icon('clock', 11, z.z4)}<span class="ov-idle-txt tnum" data-live="idleClock">${clk}</span>`;
      }
      return `<div class="ov-split-row">
        <div class="ov-side left">${leftHtml}</div>
        <div class="ov-cam-gap"></div>
        <div class="ov-side right">
          ${showPrivacy ? privacyDotsHtml(r.isCameraInUse, r.isMicInUse, 5.5, z) : ''}
          ${DI.icons.icon(r.isCharging ? 'bolt' : 'battery', 11.5, battCol)}
          <span class="ov-idle-txt tnum" style="color:${battCol}">${r.batteryPct}%</span>
        </div>
      </div>`;
    }

    // 2. COMPACT SINGLE & SPLIT DUAL (Primary Side)
    if (disp.displayMode === 'COMPACT_SINGLE' || disp.displayMode === 'SPLIT_DUAL') {
      const isSplitDual = disp.displayMode === 'SPLIT_DUAL' && !!disp.secondary;
      if (item.type === 'media') {
        const acc = item.accentColor || z.z1;
        const art = item.albumArt
          ? `<img src="${item.albumArt}" class="ov-compact-art" style="border-color:${DI.themes.hexAlpha(acc, 0.45)};" alt=""/>`
          : DI.icons.appBadgeHtml(item.sourcePackage, 23, true);
        return `<div class="ov-split-row">
          <div class="ov-side left">${art}</div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right">${visualizerHtml(item.isPlaying, acc, p.powerMode, false)}</div>
        </div>`;
      }
      if (item.type === 'call') {
        const elapsed = DI.util.formatMMSS(Date.now() - item.startTimeMs);
        const callCol = item.isMuted ? z.z9 : z.z6;
        return `<div class="ov-split-row">
          <div class="ov-side left">
            <span class="ov-dot-icon" style="width:22px;height:22px;background:${DI.themes.hexAlpha(callCol, 0.24)};border:0.8px solid ${DI.themes.hexAlpha(callCol, 0.50)};">${DI.icons.icon(item.isMuted ? 'micOff' : 'call', 11.5, callCol)}</span>
            <span class="ov-compact-title">${esc(item.callerName)}</span>
          </div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right" style="gap:5px;">
            ${!item.isMuted ? visualizerHtml(true, z.z6, p.powerMode, true) : ''}
            <span class="tnum" data-live="callElapsed" style="color:${callCol};font-size:11px;font-weight:700;">${elapsed}</span>
          </div>
        </div>`;
      }
      if (item.type === 'alarm') {
        return `<div class="ov-split-row">
          <div class="ov-side left">
            <span class="bell-swing">${DI.icons.icon('alarm', 15, z.z8)}</span>
            <span class="ov-compact-title tnum" style="font-weight:800;">${esc(item.timeText)}</span>
          </div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right"><span class="ov-compact-sub" style="color:${z.z8};">${esc(item.label)}</span></div>
        </div>`;
      }
      if (item.type === 'timer') {
        const col = item.kind === 'POMODORO_BREAK' ? z.z6 : z.z4;
        const ic = ({ COUNTDOWN: 'hourglass', STOPWATCH: 'timer', RECORDER: 'mic', POMODORO_FOCUS: 'pomo', POMODORO_BREAK: 'cafe' })[item.kind] || 'timer';
        const frac = item.totalDurationMs > 0 ? Math.max(0, Math.min(100, (item.remainingOrElapsedMs / item.totalDurationMs) * 100)) : 55;
        return `<div class="ov-split-row">
          <div class="ov-side left" style="gap:5px;">
            <span class="ov-dot-icon" style="width:21px;height:21px;background:${DI.themes.hexAlpha(col, 0.22)};border:0.75px solid ${DI.themes.hexAlpha(col, 0.45)};">${DI.icons.icon(ic, 12, col)}</span>
            ${isSplitDual
              ? `<span class="ov-mini-prog"><i data-live-width="timerBar" style="width:${frac.toFixed(1)}%;background:${col};"></i></span>`
              : `<span class="ov-compact-title-full">${esc(item.label)}</span>`}
          </div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right">
            ${item.focusMuteActive ? DI.icons.icon('notifOff', 11, z.z7) : ''}
            <span class="tnum" data-live="timerClock" style="color:${col};font-size:11.5px;font-weight:700;">${DI.util.formatMMSS(item.remainingOrElapsedMs)}</span>
          </div>
        </div>`;
      }
      if (item.type === 'nav') {
        return `<div class="ov-split-row">
          <div class="ov-side left">
            ${DI.icons.icon(navIconName(item.direction), 15.5, z.z6)}
            <span class="ov-compact-title" style="font-weight:700;">${esc(item.distanceText)}</span>
          </div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right"><span style="color:${z.z6};font-size:11px;font-weight:600;">${esc(item.etaText)}</span></div>
        </div>`;
      }
      if (item.type === 'download') {
        const col = item.isUploading ? z.z6 : z.z2;
        const prof = activeProfile();
        const isNarrow = isSplitDual || prof.compactWidthDp < 185;
        if (isNarrow) {
          const pct = Math.max(0, Math.min(1, item.progress / 100));
          const r = 9;
          const circ = 2 * Math.PI * r;
          const dash = (circ * pct).toFixed(2);
          return `<div class="ov-split-row" style="padding:0 8px;">
            <div class="ov-side left">
              <span style="position:relative;width:22px;height:22px;display:inline-flex;align-items:center;justify-content:center;">
                <svg width="22" height="22" viewBox="0 0 22 22" style="position:absolute;inset:0;">
                  <circle cx="11" cy="11" r="${r}" fill="none" stroke="${DI.themes.hexAlpha(col, 0.24)}" stroke-width="2"/>
                  <circle cx="11" cy="11" r="${r}" fill="none" stroke="${col}" stroke-width="2" stroke-linecap="round" stroke-dasharray="${dash} ${circ.toFixed(2)}" transform="rotate(-90 11 11)" data-live-ring="dlPct"/>
                </svg>
                ${DI.icons.icon(item.isUploading ? 'upload' : 'download', 11.5, col)}
              </span>
            </div>
            <div class="ov-cam-gap"></div>
            <div class="ov-side right"><span class="tnum" data-live="dlPct" style="color:${col};font-size:11px;font-weight:700;white-space:nowrap;">${item.progress}%</span></div>
          </div>`;
        }
        return `<div class="ov-split-row">
          <div class="ov-side left"><span class="ov-bob ${item.isUploading ? 'up' : 'down'}">${DI.icons.icon(item.isUploading ? 'upload' : 'download', 16, col)}</span></div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right">${ringBadgeHtml(item.progress / 100, col, item.progress + '%', 'dlPct')}</div>
        </div>`;
      }
      if (item.type === 'vn_live') {
        const col = item.brandColor || z.z6;
        return `<div class="ov-split-row">
          <div class="ov-side left">
            ${DI.icons.appBadgeHtml(item.sourcePackage, 20, false)}
            <span class="ov-compact-title tnum" style="font-weight:700;">${esc(item.plate)}</span>
          </div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right">
            ${DI.icons.icon(item.iconName || 'car', 13, col)}
            <span class="tnum" style="color:${col};font-size:11px;font-weight:700;">${esc(item.etaText)}</span>
          </div>
        </div>`;
      }
    }

    // 3. TRANSIENT ALERTS (P1)
    if (disp.displayMode === 'TRANSIENT_ALERT') {
      if (item.type === 'unlock') {
        const col = item.unlocked ? z.z6 : z.z1;
        return `<div class="ov-split-row">
          <div class="ov-side left"><span class="ov-unlock-icon ${item.unlocked ? 'open' : ''}">${DI.icons.icon(item.unlocked ? 'lockOpen' : 'lock', 17, col)}</span></div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right"><span class="ov-unlock-check ${item.unlocked ? 'open' : ''}">${DI.icons.icon('checkCircle', 15, col)}</span></div>
        </div>`;
      }
      if (item.type === 'charging') {
        const col = z.z6;
        const watt = item.isLimitAlert ? `${item.batteryPct}% MAX` : (item.estimatedWatts ? `${item.estimatedWatts}W` : 'VOOC');
        return `<div class="ov-split-row">
          <div class="ov-side left">
            ${DI.icons.icon(item.isSuperVooc && p.superVoocEffectEnabled ? 'bolt' : 'batteryCharging', 17, col)}
            <span class="ov-compact-title tnum" style="font-weight:700;">${esc(watt)}</span>
          </div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right">${ringBadgeHtml(item.batteryPct / 100, col, item.batteryPct + '%')}</div>
        </div>`;
      }
      if (item.type === 'bluetooth') {
        const col = item.isConnected ? z.z2 : 'rgba(255,255,255,0.65)';
        return `<div class="ov-split-row">
          <div class="ov-side left">${DI.icons.icon('headphones', 17, col)}</div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right">
            ${item.isConnected && item.batteryPct != null
              ? ringBadgeHtml(item.batteryPct / 100, col, item.batteryPct + '%')
              : `<span style="color:${col};font-size:11px;font-weight:700;">${esc(item.isConnected ? s.earbudsPaired : s.earbudsDisconnected)}</span>`}
          </div>
        </div>`;
      }
      if (item.type === 'wallet') {
        const readyOrPulsing = item.isProcessing || !item.verified;
        const col = readyOrPulsing ? z.z1 : z.z6;
        return `<div class="ov-split-row">
          <div class="ov-side left">
            <span class="ov-nfc-radar-wrap ${readyOrPulsing ? 'pulsing' : ''}" style="--radar-c:${col};">
              ${readyOrPulsing ? '<i class="r1"></i><i class="r2"></i>' : ''}
              ${DI.icons.icon(item.isTransitTap || item.isProcessing ? 'contactless' : 'creditCard', 16, col)}
            </span>
            <span class="ov-compact-title">${item.isTransitTap ? 'NFC' : 'Wallet'}</span>
          </div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right">
            <span class="tnum" style="color:${col};font-size:11px;font-weight:700;">${esc(item.amountText)}</span>
            ${DI.icons.icon(readyOrPulsing ? 'contactless' : 'checkCircle', 14.5, col)}
          </div>
        </div>`;
      }
      if (item.type === 'ringer') {
        const meta = {
          NORMAL: ['notifActive', s.ringerRing, s.ringerOn, z.z1],
          VIBRATE: ['vibration', s.ringerVibrate, s.ringerVibrate, z.z3],
          SILENT: ['notifOff', s.ringerSilent, s.ringerMuted, z.z9]
        }[item.mode] || ['notifOff', s.ringerSilent, s.ringerMuted, z.z9];
        return `<div class="ov-split-row">
          <div class="ov-side left">${DI.icons.icon(meta[0], 16, meta[3])}<span class="ov-compact-title">${esc(meta[1])}</span></div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right"><span class="ov-badge-pill" style="background:${DI.themes.hexAlpha(meta[3], 0.22)};color:${meta[3]};">${esc(meta[2])}</span></div>
        </div>`;
      }
      if (item.type === 'call') {
        return `<div class="ov-split-row">
          <div class="ov-side left">
            <span class="ov-dot-icon" style="width:26px;height:26px;background:radial-gradient(circle,${DI.themes.hexAlpha(z.z6, 0.34)},${DI.themes.hexAlpha(z.z6, 0.14)});border:0.85px solid ${DI.themes.hexAlpha(z.z6, 0.56)};">${DI.icons.icon('call', 13, z.z6)}</span>
            <span class="ov-compact-title">${esc(item.callerName)}</span>
          </div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right" style="gap:6px;">
            <button type="button" class="ov-call-mini glass" data-action="call-decline" style="--cm-c:${z.z9};color:#FFF;">${DI.icons.icon('callEnd', 13.5, '#FFF')}</button>
            <button type="button" class="ov-call-mini glass" data-action="call-answer" style="--cm-c:${z.z6};color:${z.onPrimary};">${DI.icons.icon('call', 13.5, z.onPrimary)}</button>
          </div>
        </div>`;
      }
      if (item.type === 'notification') {
        const hidden = item.forceMaskAlways || (maskLocked && item.isSensitive);
        const showOtp = !hidden && item.otpCode && p.smartOtpCopyEnabled;
        return `<div class="ov-split-row">
          <div class="ov-side left">
            ${DI.icons.appBadgeHtml(item.sourcePackage, 22, false)}
            <span class="ov-compact-title">${esc(hidden ? item.appName : item.senderTitle)}</span>
          </div>
          <div class="ov-cam-gap"></div>
          <div class="ov-side right">
            ${showOtp
              ? `<button type="button" class="ov-otp-mini-btn tnum" style="background:${DI.themes.hexAlpha(z.z6, 0.24)};border-color:${DI.themes.hexAlpha(z.z6, 0.55)};color:${z.z6};" data-action="otp-copy" data-val="${esc(item.otpCode)}">${DI.icons.icon('copy', 10.5, z.z6)}<span>${esc(item.otpCode)}</span></button>`
              : `<span class="ov-compact-sub">${esc(hidden ? s.sensitiveNotifShort : item.messageText)}</span>${hidden ? DI.icons.icon('lock', 12.5, z.z5) : `<span style="width:7px;height:7px;border-radius:50%;background:${z.z5};flex:none;"></span>`}`}
          </div>
        </div>`;
      }
    }

    // 4. EXPANDED PANELS
    if (disp.displayMode === 'EXPANDED') {
      if (item.type === 'media') return renderExpandedMedia(item, z, s);
      if (item.type === 'call') return renderExpandedCall(item, z, s);
      if (item.type === 'alarm') return renderExpandedAlarm(item, z, s);
      if (item.type === 'notification') return renderExpandedNotif(item, maskLocked, z, s);
      if (item.type === 'timer') return renderExpandedTimer(item, z, s);
      if (item.type === 'nav') return renderExpandedNav(item, z, s);
      if (item.type === 'vn_live') return renderExpandedVnLive(item, z, s);
      if (item.type === 'download') return renderExpandedDownload(item, z, s);
      if (item.type === 'charging') return renderExpandedCharging(item, z, s);
      if (item.type === 'bluetooth') return renderExpandedBluetooth(item, z, s);
      if (item.type === 'wallet') return renderExpandedWallet(item, z, s);
      if (item.type === 'quick_actions') return renderExpandedQuickPanel(item, z, s);
    }

    return '';
  }

  // --- Expanded Media Studio (100% Album-Synced!) ---
  function renderExpandedMedia(item, z, s) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const acc = item.accentColor || z.z1;
    const seekFrac = item.durationMs > 0 ? Math.min(1, item.positionMs / item.durationMs) : 0;
    const volPct = Math.round(r.volumeFrac * 100);
    const isMuted = r.volumeFrac <= 0.01;
    const marqueeDur = Math.max(4, Math.round(280 / (p.marqueeSpeedDp || 34))) + 's';

    const artHtml = item.albumArt
      ? `<img src="${item.albumArt}" class="ov-exp-art" alt=""/>`
      : `<div class="ov-exp-art fallback">${DI.icons.appBadgeHtml(item.sourcePackage, 36, true)}</div>`;

    let drawerHtml = '';
    if (r.isLyricsEnabled) {
      const [curLine, nextLine, isStatus] = getLyricPair(item, r.lyricsOffsetMs, s);
      const offSec = r.lyricsOffsetMs === 0 ? '0.0s' : ((r.lyricsOffsetMs > 0 ? '+' : '') + (r.lyricsOffsetMs / 1000).toFixed(1) + 's');
      drawerHtml = `<div class="ov-lyrics-stage" style="border-color:${DI.themes.hexAlpha(acc, 0.30)};">
        <div class="ov-lyrics-main" data-action="copy-lyric" data-lyric="${esc(curLine)}" title="Tap to copy lyric line">
          ${!isStatus ? DI.icons.icon('music', 12, acc) : ''}
          <span class="ov-lyric-cur ${p.lyricsTwoLineMode ? 'two-line' : ''}" data-live="lyricCur">${esc(curLine)}</span>
          ${!isStatus ? DI.icons.icon('music', 12, acc) : ''}
        </div>
        ${p.lyricsTwoLineMode && !isStatus ? `<div class="ov-lyric-next" data-live="lyricNext">${esc(nextLine || '')}</div>` : ''}
        ${!isStatus ? `<div class="ov-lyrics-bar">
          <div class="ov-row gap4">
            <button type="button" class="ov-micro-chip" data-action="lyric-off" data-val="-500">-0.5s</button>
            <button type="button" class="ov-micro-chip ${r.lyricsOffsetMs !== 0 ? 'on' : ''}" style="--chip-c:${acc};" data-action="lyric-reset" data-live="lyricOff">${offSec}</button>
            <button type="button" class="ov-micro-chip" data-action="lyric-off" data-val="500">+0.5s</button>
          </div>
          <button type="button" class="ov-micro-chip ${p.lyricsTwoLineMode ? 'on' : ''}" style="--chip-c:${acc};" data-action="lyric-2l">${p.lyricsTwoLineMode ? '2L' : '1L'}</button>
        </div>` : ''}
      </div>`;
    } else if (r.isQueueOpen) {
      drawerHtml = `<div class="ov-queue-drawer">
        <div class="ov-queue-hdr">
          <span class="ov-row gap4" style="color:${acc};">${DI.icons.icon('queue', 12.5, acc)}<strong>${esc(item.queueTitle)}</strong></span>
          <span class="tnum" style="opacity:0.6;font-size:9.5px;">${item.queueTracks.length}</span>
        </div>
        <div class="ov-queue-list">
          ${item.queueTracks.map(tr => `<button type="button" class="ov-queue-item ${tr.isCurrent ? 'cur' : ''}" style="--q-c:${acc};" data-action="queue-pick" data-id="${tr.queueId}">
            ${DI.icons.icon(tr.isCurrent ? 'graphicEq' : 'music', 11.5, tr.isCurrent ? acc : 'rgba(255,255,255,0.45)')}
            <div class="ov-queue-meta"><div class="ov-queue-t">${esc(tr.title)}</div><div class="ov-queue-a">${esc(tr.artist)}</div></div>
          </button>`).join('')}
        </div>
      </div>`;
    } else if (r.isSleepTimerMenuOpen) {
      const opts = [['OFF', s.sleepOff], ['END_OF_TRACK', s.sleepEndTrack], ['15', '15m'], ['30', '30m'], ['45', '45m']];
      drawerHtml = `<div class="ov-sleep-bar" style="border-color:${DI.themes.hexAlpha(acc, 0.30)};">
        ${DI.icons.icon('bedtime', 13, acc)}
        ${r.sleepTimerMode !== 'OFF' && r.sleepTimerRemainingMs > 0 ? `<span class="tnum" data-live="sleepRem" style="color:${acc};font-size:9.5px;font-weight:700;">${DI.util.formatMMSS(r.sleepTimerRemainingMs)}</span>` : ''}
        ${opts.map(([m, lbl]) => `<button type="button" class="ov-sleep-chip ${r.sleepTimerMode === m ? 'on' : ''}" style="--chip-c:${acc};" data-action="sleep-set" data-val="${m}">${esc(lbl)}</button>`).join('')}
      </div>`;
    }

    return `<div class="ov-exp-col">
      <div class="ov-media-top">
        <button type="button" class="ov-art-btn" data-action="open-media-app" style="--btn-c:${acc};border-color:${DI.themes.hexAlpha(acc, 0.36)};">${artHtml}</button>
        <div class="ov-media-info">
          <div class="ov-media-strip">
            <div class="ov-row gap4">
              <button type="button" class="ov-source-pill" data-action="cycle-media" style="color:${acc};background:#141820;border-color:${DI.themes.hexAlpha(acc, 0.56)};">${DI.icons.icon('trainBadge', 11, acc)}<span>${esc(item.appName)} ▾</span></button>
              ${visualizerHtml(item.isPlaying, acc, p.powerMode, true)}
            </div>
            <div class="ov-row gap4">
              ${earbudsChipHtml(r.connectedEarbuds, acc)}
              <span class="ov-mini-chip" style="--chip-c:${acc};">${DI.icons.icon(r.isCharging ? 'bolt' : 'battery', 10, acc)}<span class="tnum">${r.batteryPct}%</span></span>
              <button type="button" class="ov-circle-btn sm on" style="--btn-c:${acc};" data-action="open-settings" title="Settings">${DI.icons.icon('settings', 12.5, acc)}</button>
            </div>
          </div>
          <div class="ov-marquee-wrap" style="--mq-dur:${marqueeDur};"><div class="ov-media-title">${esc(item.title)}</div></div>
          <div class="ov-media-artist">${esc(item.artist)}</div>
        </div>
      </div>

      ${drawerHtml}

      <div class="ov-slider-row">
        <span class="ov-time-lbl tnum" data-live="mediaPos">${DI.util.formatMMSS(item.positionMs)}</span>
        <div class="ov-slim-slider" data-slider="media-seek" style="--sl-c:${acc};">
          <div class="ov-sl-track"></div>
          <div class="ov-sl-fill" data-live-width="mediaSeek" style="width:${(seekFrac * 100).toFixed(1)}%;"></div>
          <div class="ov-sl-thumb" data-live-left="mediaSeek" style="left:${(seekFrac * 100).toFixed(1)}%;"></div>
        </div>
        <span class="ov-time-lbl tnum">${DI.util.formatMMSS(item.durationMs)}</span>
      </div>

      <div class="ov-media-controls">
        <button type="button" class="ov-soft-toggle ${item.shuffleEnabled ? 'on' : ''}" style="--btn-c:${acc};" data-action="media-shuffle" title="Shuffle">
          ${DI.icons.shuffleSvg(item.shuffleEnabled ? acc : 'rgba(255,255,255,0.68)')}
          <i class="ov-active-dot" style="background:${acc};"></i>
        </button>
        <button type="button" class="ov-transport-btn" data-action="media-prev" title="Previous">${DI.icons.icon('prev', 23, '#FFF')}</button>
        <div class="ov-play-halo" style="--btn-c:${acc};">
          <button type="button" class="ov-play-morph ${item.isPlaying ? 'playing' : ''}" style="--btn-c:${acc};" data-action="media-play" title="Play/Pause">
            ${DI.icons.icon(item.isPlaying ? 'pause' : 'play', 25, '#0A1018')}
          </button>
        </div>
        <button type="button" class="ov-transport-btn" data-action="media-next" title="Next">${DI.icons.icon('next', 23, '#FFF')}</button>
        <button type="button" class="ov-soft-toggle ${item.loopMode !== 'OFF' ? 'on' : ''}" style="--btn-c:${acc};" data-action="media-loop" title="Repeat (${item.loopMode})">
          ${DI.icons.repeatSvg(item.loopMode !== 'OFF' ? acc : 'rgba(255,255,255,0.68)', item.loopMode === 'ONE')}
          <i class="ov-active-dot" style="background:${acc};"></i>
        </button>
        <button type="button" class="ov-close-player-btn" data-action="media-close" title="Close Media Player">
          ${DI.icons.icon('close', 15, 'rgba(255,255,255,0.82)')}
        </button>
      </div>

      <div class="ov-slider-row">
        <button type="button" class="ov-circle-btn sm ${!isMuted ? 'on' : ''}" style="--btn-c:${isMuted ? z.z9 : acc};" data-action="vol-mute">
          ${DI.icons.icon(isMuted ? 'volOff' : 'volUp', 13, isMuted ? z.z9 : acc)}
        </button>
        <div class="ov-slim-slider" data-slider="volume" style="--sl-c:${acc};">
          <div class="ov-sl-track"></div>
          <div class="ov-sl-fill" data-live-width="volFill" style="width:${volPct}%;"></div>
          <div class="ov-sl-thumb" data-live-left="volFill" style="left:${volPct}%;"></div>
        </div>
        <span class="ov-pct-lbl tnum" data-live="volPct" style="color:${acc};">${volPct}%</span>
        <div class="ov-util-capsule" style="--btn-c:${acc};">
          ${item.hasLikeAction ? `<button type="button" class="ov-util-btn ${item.isLiked ? 'on' : ''}" style="--btn-c:${acc};" data-action="media-like" title="Like">${DI.icons.icon(item.isLiked ? 'heart' : 'heartOutline', 13, item.isLiked ? acc : 'rgba(255,255,255,0.80)')}</button>` : ''}
          <button type="button" class="ov-util-btn ${r.isSleepTimerMenuOpen || r.sleepTimerMode !== 'OFF' ? 'on' : ''}" style="--btn-c:${acc};" data-action="media-sleep" title="Sleep Timer">${DI.icons.icon('bedtime', 13, (r.isSleepTimerMenuOpen || r.sleepTimerMode !== 'OFF') ? acc : 'rgba(255,255,255,0.80)')}</button>
          <button type="button" class="ov-util-btn ${r.isLyricsEnabled ? 'on' : ''}" style="--btn-c:${acc};" data-action="media-lyrics" title="Synced Lyrics">${DI.icons.icon('lyrics', 13, r.isLyricsEnabled ? acc : 'rgba(255,255,255,0.80)')}</button>
          <button type="button" class="ov-util-btn ${r.isQueueOpen ? 'on' : ''}" style="--btn-c:${acc};" data-action="media-queue" title="Play Queue">${DI.icons.icon('queue', 13, r.isQueueOpen ? acc : 'rgba(255,255,255,0.80)')}</button>
        </div>
      </div>
    </div>`;
  }

  // --- Expanded Call / Google Meet (v5.1.0 Streamlined Pastel, No Duplicate Text/Settings, Tone-Matched Controls) ---
  function renderExpandedCall(item, z, s) {
    const p = DI.state.prefs;
    const elapsed = item.isOngoing ? DI.util.formatMMSS(Date.now() - item.startTimeMs) : s.incomingCall;
    const callAccent = item.isMuted ? z.z9 : z.z6;
    return `<div class="ov-exp-col">
      <div class="ov-exp-hdr">
        <div class="ov-row gap10 flex1 minw0" data-action="open-call-app" style="cursor:pointer;">
          <div class="ov-avatar-lg" style="background:${DI.themes.hexAlpha(callAccent, 0.18)};border:1px solid ${DI.themes.hexAlpha(callAccent, 0.36)};">
            ${DI.icons.icon(item.isMuted ? 'micOff' : 'call', 20, callAccent)}
          </div>
          <div class="minw0 flex1">
            <div class="ov-row gap6">
              <span class="tnum" data-live="callStatus" style="color:${callAccent};font-size:11px;font-weight:700;">${esc(item.appName)} · ${esc(elapsed)}</span>
              ${item.isOngoing && !item.isMuted ? visualizerHtml(true, z.z6, p.powerMode, true) : ''}
            </div>
            <div class="ov-call-name">${esc(item.callerName)}</div>
          </div>
        </div>
        <button type="button" class="ov-circle-btn sm on" style="--btn-c:${callAccent};" data-action="open-quick" title="Quick Panel">${DI.icons.icon('widgets', 13.5, callAccent)}</button>
      </div>
      <div class="ov-btn-row">
        ${(!item.isOngoing && item.hasAnswerAction) ? `
          <button type="button" class="ov-call-solid flex1" style="--cs-c:${z.z9};color:#FFF;" data-action="call-decline">${DI.icons.icon('callEnd', 16, '#FFF')}<span>${esc(s.declineCall)}</span></button>
          <button type="button" class="ov-call-solid flex1" style="--cs-c:${z.z6};color:${z.onPrimary};" data-action="call-answer">${DI.icons.icon('call', 16, z.onPrimary)}<span>${esc(s.answerCall)}</span></button>
        ` : `
          <button type="button" class="ov-call-pill flex1" style="--btn-c:${z.z6};" data-action="open-call-app">${DI.icons.icon('openNew', 14.5, z.z6)}<span>${esc(s.returnToCall)}</span></button>
          ${item.hasMuteAction !== false ? `<button type="button" class="ov-circle-btn call-mute ${item.isMuted ? 'on' : ''}" style="--btn-c:${z.z9};" data-action="call-mute" title="Mute">${DI.icons.icon(item.isMuted ? 'micOff' : 'mic', 17, item.isMuted ? z.z9 : '#FFF')}</button>` : ''}
          <button type="button" class="ov-call-solid" style="--cs-c:${z.z9};color:#FFF;padding:0 15px;" data-action="call-decline">${DI.icons.icon('callEnd', 15, '#FFF')}<span>${esc(s.endCall)}</span></button>
        `}
      </div>
    </div>`;
  }

  // --- Expanded Ringing Alarm (P0 — Concentric Radar + Swinging Bell + Swipe-to-Dismiss) ---
  function renderExpandedAlarm(item, z, s) {
    return `<div class="ov-exp-col">
      <div class="ov-exp-hdr">
        <div class="ov-row gap10 flex1 minw0">
          <div class="ov-alarm-radar" style="--a-c:${z.z8};--d-c:${z.z9};">
            <i class="ar1"></i><i class="ar2"></i>
            <span class="ov-alarm-core">${DI.icons.icon('alarm', 20, z.z8, 'bell-swing')}</span>
          </div>
          <div class="minw0 flex1">
            <div class="tnum" style="color:#FFF;font-size:22px;font-weight:800;line-height:1.1;">${esc(item.timeText)}</div>
            <div style="color:${z.z8};font-size:12px;font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(item.label)}</div>
          </div>
        </div>
        <button type="button" class="ov-snooze-btn" data-action="alarm-snooze">${DI.icons.icon('snooze', 14, '#FFF')}<span>${esc(s.alarmSnooze5m)}</span></button>
      </div>
      <button type="button" class="ov-alarm-swipe-bar" data-action="alarm-dismiss" style="--a-c:${z.z8};--d-c:${z.z9};">
        ${DI.icons.icon('swipe', 16, '#FFF')}
        <span>${esc(s.alarmSwipeToDismiss)}</span>
      </button>
    </div>`;
  }

  // --- Expanded Smart Notification (v5.3.0 ToQGer Station Dispatch + Chalk Blackboard Ticket) ---
  function renderExpandedNotif(item, maskLocked, z, s) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const acc = item.accentColor || z.z5;
    const hidden = item.forceMaskAlways || (maskLocked && item.isSensitive);
    const bodyText = item.forceMaskAlways ? s.sensitiveNotifAppLockBody : (hidden ? s.sensitiveNotifLockedBody : item.messageText);
    const nowLabel = p.appLanguage === 'vi' ? 'Vừa xong' : (p.appLanguage === 'de-DE' ? 'Jetzt' : 'Now');

    return `<div class="ov-exp-col">
      <div class="ov-notif-dispatch">
        <span class="ov-source-pill" style="color:${acc};background:#141820;border-color:${DI.themes.hexAlpha(acc, 0.56)};">${DI.icons.icon('trainBadge', 11, acc)}<span>${esc(item.appName)}</span></span>
        <span class="ov-rail-divider" style="--rail-c:${acc};"></span>
        <span class="ov-notif-time"><i class="ov-signal-dot" style="background:${DI.themes.hexAlpha(acc, 0.85)};"></i><span class="tnum">${esc(nowLabel)}</span></span>
      </div>
      <div class="ov-exp-hdr top" data-action="notif-open" style="cursor:pointer;">
        <div class="ov-row gap10 flex1 minw0 top">
          <span class="ov-notif-avatar-ring" style="--nt-c:${acc};">${DI.icons.appBadgeHtml(item.sourcePackage, 38, false)}</span>
          <div class="minw0 flex1">
            <span class="ov-notif-sender">${esc(hidden ? item.appName : item.senderTitle)}</span>
            <div class="ov-notif-body" style="--nt-c:${acc};">${esc(bodyText)}</div>
          </div>
        </div>
      </div>
      ${(r.isReplyInputOpen && !hidden && item.canDirectReply) ? `
        <div class="ov-reply-box">
          <div class="ov-row gap6">
            ${s.replyPresets.map(pr => `<button type="button" class="ov-preset-chip" data-action="notif-send" data-val="${esc(pr)}">${esc(pr)}</button>`).join('')}
          </div>
          <div class="ov-reply-input-row">
            <input type="text" class="ov-reply-input" id="ov-reply-field" placeholder="${esc(s.replyInputHint)}" />
            <button type="button" class="ov-send-btn" style="background:${z.z5};color:${z.onPrimary};" data-action="notif-send-input">${DI.icons.icon('send', 13.5, z.onPrimary)}</button>
          </div>
        </div>
      ` : `
        <div class="ov-btn-row">
          ${(!hidden && item.otpCode && p.smartOtpCopyEnabled) ? `<button type="button" class="ov-solid-btn flex1 tnum" style="background:${z.z6};color:${z.onPrimary};" data-action="otp-copy" data-val="${esc(item.otpCode)}">${DI.icons.icon('copy', 14, z.onPrimary)}<span>${esc(s.otpCopyBtn(item.otpCode))}</span></button>` : ''}
          ${(item.canDirectReply && !hidden) ? `<button type="button" class="ov-pill-btn ov-chalk-action on flex1" style="--btn-c:${z.z5};" data-action="notif-reply-open">${DI.icons.icon('reply', 15, '#111318')}<span>${esc(s.quickReply)}</span></button>` : ''}
          <button type="button" class="ov-pill-btn ov-chalk-action flex1" style="--btn-c:${z.z5};" data-action="notif-mark-read">${DI.icons.icon('doneAll', 15, z.z5)}<span>${esc(s.markRead)}</span></button>
        </div>
      `}
    </div>`;
  }

  // --- Expanded Timer / Pomodoro / Stopwatch / Recorder ---
  function renderExpandedTimer(item, z, s) {
    const p = DI.state.prefs;
    const acc = item.kind === 'POMODORO_BREAK' ? z.z6 : z.z4;
    const ic = ({ COUNTDOWN: 'hourglass', STOPWATCH: 'timer', RECORDER: 'mic', POMODORO_FOCUS: 'pomo', POMODORO_BREAK: 'cafe' })[item.kind] || 'timer';
    const sub = item.isPomodoro && p.dailyFocusSessions > 0
      ? `${item.isRunning ? s.timerRunning : s.timerPaused} • ${s.dailyFocusShort(p.dailyFocusSessions, p.dailyFocusMinutes)}`
      : (item.isRunning ? s.timerRunning : s.timerPaused);

    const frac = item.totalDurationMs > 0 ? Math.max(0, Math.min(100, (item.remainingOrElapsedMs / item.totalDurationMs) * 100)) : null;

    return `<div class="ov-exp-col">
      <div class="ov-exp-hdr">
        <div class="ov-row gap10 flex1 minw0">
          <div class="ov-avatar-lg" style="background:${DI.themes.hexAlpha(acc, 0.22)};border-color:${DI.themes.hexAlpha(acc, 0.45)};">${DI.icons.icon(ic, 20, acc)}</div>
          <div class="minw0 flex1">
            <div class="ov-h-title">${esc(item.label)}</div>
            <div class="ov-h-sub tnum">${esc(sub)}</div>
          </div>
        </div>
        <div class="tnum" data-live="timerClock" style="color:${acc};font-size:23px;font-weight:800;">${DI.util.formatMMSS(item.remainingOrElapsedMs)}</div>
      </div>
      ${frac != null ? `<div class="ov-prog-track"><div class="ov-prog-fill" data-live-width="timerBar" style="width:${frac.toFixed(1)}%;background:linear-gradient(90deg,${DI.themes.hexAlpha(acc, 0.72)},${acc});"></div></div>` : ''}
      ${item.isPomodoro ? `<div class="ov-row between gap6">
        <button type="button" class="ov-focus-mute-pill ${item.focusMuteActive ? 'on' : ''}" style="--fm-c:${z.z7};" data-action="pomo-mute">
          ${DI.icons.icon(item.focusMuteActive ? 'notifOff' : 'notifActive', 12, item.focusMuteActive ? z.z7 : 'rgba(255,255,255,0.65)')}
          <span class="tnum">${esc(item.focusMuteActive && item.mutedNotifCount > 0 ? s.pomodoroMutedBadge(item.mutedNotifCount) : (item.focusMuteActive ? s.pomodoroFocusMuteOn : s.pomodoroFocusMuteOff))}</span>
        </button>
        <button type="button" class="ov-add-min-chip" style="color:${acc};background:${DI.themes.hexAlpha(acc, 0.14)};border-color:${DI.themes.hexAlpha(acc, 0.35)};" data-action="timer-add1m">+1m</button>
      </div>` : ''}
      <div class="ov-btn-row">
        <button type="button" class="ov-pill-btn on flex1" style="--btn-c:${acc};" data-action="timer-toggle">${DI.icons.icon(item.isRunning ? 'pause' : 'play', 14, acc)}<span>${esc(item.isRunning ? s.pause : s.resume)}</span></button>
        ${item.isPomodoro ? `<button type="button" class="ov-pill-btn flex1" style="--btn-c:${item.kind === 'POMODORO_FOCUS' ? z.z6 : z.z4};" data-action="pomo-skip">${DI.icons.icon('next', 14, '#FFF')}<span>${esc(item.kind === 'POMODORO_FOCUS' ? s.pomodoroSkipToBreak : s.pomodoroSkipToFocus)}</span></button>` : ''}
        ${!item.isPomodoro && item.kind === 'COUNTDOWN' ? `<button type="button" class="ov-pill-btn" style="padding:0 11px;" data-action="timer-add1m">${DI.icons.icon('add', 14, acc)}<span>+1m</span></button>` : ''}
        <button type="button" class="ov-pill-btn" style="--btn-c:${z.z9};padding:0 11px;" data-action="timer-stop">${DI.icons.icon('close', 14, z.z9)}<span>${esc(s.stop)}</span></button>
      </div>
    </div>`;
  }

  function renderExpandedNav(item, z, s) {
    return `<div class="ov-exp-col">
      <div class="ov-exp-hdr">
        <button type="button" class="ov-nav-box" style="background:${DI.themes.hexAlpha(z.z6, 0.2)};" data-action="nav-cycle" title="Tap to cycle turn direction">
          ${DI.icons.icon(navIconName(item.direction), 24, z.z6)}
        </button>
        <div class="minw0 flex1" style="margin-left:10px;">
          <div class="ov-h-title" style="white-space:normal;line-height:1.25;">${esc(item.instruction)}</div>
          <div style="color:${z.z6};font-size:11.5px;font-weight:600;margin-top:2px;">${esc(item.distanceText)} • ${esc(item.etaText)}</div>
        </div>
      </div>
      <div class="ov-btn-row">
        <button type="button" class="ov-pill-btn on flex1" style="--btn-c:${z.z6};" data-action="nav-open">${DI.icons.icon('nav', 14, z.z6)}<span>${esc(s.openGoogleMaps)}</span></button>
        <button type="button" class="ov-pill-btn" style="padding:0 12px;" data-action="nav-close">${DI.icons.icon('close', 14, z.z9)}<span>${esc(s.close)}</span></button>
      </div>
    </div>`;
  }

  function renderExpandedVnLive(item, z, s) {
    const col = item.brandColor || z.z6;
    return `<div class="ov-exp-col">
      <div class="ov-exp-hdr">
        <div class="ov-row gap10 flex1 minw0">
          ${DI.icons.appBadgeHtml(item.sourcePackage, 36, false)}
          <div class="minw0 flex1">
            <div class="ov-row gap6">
              <span style="color:${col};font-size:10.5px;font-weight:800;">${esc(item.appName)}</span>
              <span class="ov-badge-pill tnum" style="background:${DI.themes.hexAlpha(col, 0.22)};color:${col};">${esc(item.plate)}</span>
            </div>
            <div class="ov-h-title" style="margin-top:2px;">${esc(item.status)}</div>
            <div class="ov-h-sub">${esc(item.driver)}</div>
          </div>
        </div>
        <div style="text-align:right;">
          <div class="tnum" style="color:${col};font-size:17px;font-weight:800;">${esc(item.etaText)}</div>
          <div style="color:rgba(255,255,255,0.55);font-size:9.5px;font-weight:600;">ETA</div>
        </div>
      </div>
      <div class="ov-prog-track"><div class="ov-prog-fill" style="width:${item.progress || 70}%;background:${col};"></div></div>
      <div class="ov-btn-row">
        <button type="button" class="ov-pill-btn on flex1" style="--btn-c:${col};" data-action="vn-open" data-val="${esc(item.appName)}">${DI.icons.icon(item.iconName || 'car', 14, col)}<span>${esc(s.openAppCd)}</span></button>
        <button type="button" class="ov-pill-btn" style="padding:0 12px;" data-action="vn-close">${DI.icons.icon('close', 14, z.z9)}<span>${esc(s.close)}</span></button>
      </div>
    </div>`;
  }

  function renderExpandedDownload(item, z, s) {
    const col = item.isUploading ? z.z6 : z.z2;
    return `<div class="ov-exp-col">
      <div class="ov-exp-hdr">
        <div class="ov-row gap10 flex1 minw0">
          <div class="ov-avatar-lg" style="border-radius:13px;background:${DI.themes.hexAlpha(col, 0.18)};border:1px solid ${DI.themes.hexAlpha(col, 0.36)};">${DI.icons.icon(item.isUploading ? 'upload' : 'download', 20, col)}</div>
          <div class="minw0 flex1">
            <div class="ov-h-title tnum" data-live="dlPct">${esc(item.appName)} · ${item.progress}%</div>
            <div class="ov-h-sub">${esc(item.title)}</div>
          </div>
        </div>
        <button type="button" class="ov-circle-btn sm on" style="--btn-c:${col};" data-action="open-quick">${DI.icons.icon('widgets', 13, col)}</button>
      </div>
      <div class="ov-prog-track"><div class="ov-prog-fill" data-live-width="dlBar" style="width:${item.progress}%;background:${col};"></div></div>
    </div>`;
  }

  function renderExpandedCharging(item, z, s) {
    const col = z.z6;
    const watts = item.estimatedWatts || 80;
    return `<div class="ov-exp-col center-v">
      <div class="ov-exp-hdr" style="gap:10px;">
        <div class="ov-avatar-lg" style="width:46px;height:46px;background:${DI.themes.hexAlpha(col, 0.16)};border:2px dashed ${col};">${DI.icons.icon('bolt', 22, col)}</div>
        <div class="flex1" style="display:flex;justify-content:space-evenly;align-items:center;gap:6px;">
          <div>
            <div style="font-size:10px;color:rgba(255,255,255,0.65);">${esc(item.isSuperVooc ? s.superVoocTitleShort : s.charging)}</div>
            <div class="tnum" style="color:${col};font-size:15.5px;font-weight:800;">${item.batteryPct}%</div>
          </div>
          <div>
            <div class="tnum" style="font-size:11px;font-weight:700;color:rgba(255,255,255,0.90);">4.3 V</div>
            <div class="tnum" style="font-size:11px;color:rgba(255,255,255,0.70);">34.8°C</div>
          </div>
          <div>
            <div class="tnum" style="font-size:11px;font-weight:700;color:rgba(255,255,255,0.90);">≈ 7.40 A</div>
            <div class="tnum" style="font-size:11px;font-weight:700;color:${col};">${watts} W</div>
          </div>
        </div>
        <button type="button" class="ov-circle-btn sm on" style="--btn-c:${col};" data-action="open-quick">${DI.icons.icon('widgets', 13, col)}</button>
      </div>
    </div>`;
  }

  function renderExpandedBluetooth(item, z, s) {
    const col = item.isConnected ? z.z2 : 'rgba(255,255,255,0.65)';
    return `<div class="ov-exp-col center-v">
      <div class="ov-exp-hdr">
        <div class="ov-row gap10 flex1 minw0">
          <div class="ov-avatar-lg" style="background:${DI.themes.hexAlpha(col, 0.18)};border:1px solid ${DI.themes.hexAlpha(col, 0.36)};">${DI.icons.icon('headphones', 21, col)}</div>
          <div class="minw0 flex1">
            <div class="ov-h-title">${esc(item.deviceName)}</div>
            <div class="ov-h-sub" style="color:${col};">${esc(item.isConnected ? s.earbudsConnected : s.earbudsDisconnected)}</div>
          </div>
        </div>
        <div class="ov-row gap8">
          ${item.batteryPct != null ? `<span class="tnum" style="color:${col};font-size:20px;font-weight:800;">${item.batteryPct}%</span>` : ''}
          <button type="button" class="ov-circle-btn sm on" style="--btn-c:${col};" data-action="open-quick">${DI.icons.icon('widgets', 13, col)}</button>
        </div>
      </div>
    </div>`;
  }

  function renderExpandedWallet(item, z, s) {
    const col = item.isProcessing ? z.z1 : z.z6;
    const statusTxt = item.isProcessing ? s.walletReady : (item.isTransitTap ? s.walletNfcVerified : s.walletPaid);
    return `<div class="ov-exp-col">
      <div class="ov-exp-hdr">
        <div class="ov-row gap10 flex1 minw0">
          <div class="ov-nav-box" style="background:linear-gradient(135deg,${DI.themes.hexAlpha(z.z1, 0.28)},${DI.themes.hexAlpha(col, 0.24)});border:1px solid ${DI.themes.hexAlpha(z.z1, 0.48)};">
            ${DI.icons.icon(item.isTransitTap || item.isProcessing ? 'contactless' : 'creditCard', 21, z.z1)}
          </div>
          <div class="minw0 flex1">
            <div class="ov-h-title">${esc(item.merchant)}</div>
            <div class="ov-h-sub">${esc(item.cardLabel)}</div>
          </div>
        </div>
        <div style="text-align:right;">
          <div class="tnum" style="color:${col};font-size:15px;font-weight:800;">${esc(item.amountText)}</div>
          <div class="ov-row gap4" style="justify-content:flex-end;color:${col};font-size:9.5px;font-weight:600;">
            ${DI.icons.icon(item.isProcessing ? 'contactless' : 'checkCircle', 11.5, col)}<span>${esc(statusTxt)}</span>
          </div>
        </div>
      </div>
      <button type="button" class="ov-pill-btn on" style="--btn-c:${z.z1};width:100%;" data-action="wallet-open">
        ${DI.icons.icon('contactless', 14.5, z.z1)}<span>${esc(s.openWallet)}</span>
      </button>
    </div>`;
  }

  // --- Expanded Quick Actions 3-Page Panel (Controls / Apps / Calendar) ---
  function renderExpandedQuickPanel(item, z, s) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const page = item.pageIndex || 0;
    const hasCall = !!r.activeItems.call;
    const hasMedia = !!r.activeItems.media;
    const nextSoon = st.getNextClassWithinTwoHours();

    let rightHeader = '';
    if (page === 0) {
      const battCol = r.isCharging ? z.z6 : (r.batteryPct <= 20 ? z.z3 : 'rgba(255,255,255,0.88)');
      rightHeader = `<div class="ov-row gap4">
        ${p.weatherEnabled && r.weather ? weatherChipHtml(r.weather, z) : earbudsChipHtml(r.connectedEarbuds, z.z2)}
        <span class="ov-mini-chip" style="--chip-c:${z.z1};">${DI.icons.icon('wifi', 9.5, z.z1)}<span class="tnum" data-live="netSpeed">${esc(r.netSpeedLabel)}</span></span>
        <span class="ov-mini-chip" style="--chip-c:${battCol};">${DI.icons.icon(r.isCharging ? 'bolt' : 'battery', 9.5, battCol)}<span class="tnum">${r.batteryPct}%</span></span>
      </div>`;
    } else if (page === 1) {
      rightHeader = `<button type="button" class="ov-mini-chip" style="--chip-c:${z.z1};padding:3px 7px;" data-action="open-quick-apps">${DI.icons.icon('add', 11, z.z1)}<span>${esc(s.editApps)}</span></button>`;
    } else {
      const hasAlarm = p.customAlarms.some(a => a.enabled);
      rightHeader = `<div class="ov-row gap6">
        <button type="button" class="ov-circle-btn sm ${hasAlarm ? 'on' : ''}" style="--btn-c:${z.z8};" data-action="open-alarm-mgr" title="${esc(s.alarmManagerTitle)}">${DI.icons.icon('alarm', 13, hasAlarm ? z.z8 : 'rgba(255,255,255,0.85)')}</button>
        <button type="button" class="ov-circle-btn sm on" style="--btn-c:${z.z4};" data-action="open-cal-add" title="${esc(s.calendarAddDialogTitle)}">${DI.icons.icon('add', 14, z.z4)}</button>
        <button type="button" class="ov-circle-btn sm" data-action="cal-refresh" title="Refresh">${DI.icons.icon('refresh', 12.5, 'rgba(255,255,255,0.85)')}</button>
      </div>`;
    }

    let bodyHtml = '';
    if (page === 0) bodyHtml = renderQuickControlsPage(z, s);
    else if (page === 1) bodyHtml = renderQuickAppsPage(z, s);
    else bodyHtml = renderQuickCalendarPage(nextSoon, z, s);

    return `<div class="ov-exp-col">
      <div class="ov-row between gap8">
        <div class="ov-page-switcher">
          ${hasCall ? `<button type="button" class="ov-ret-pill" style="--ret-c:${z.z6};" data-action="ret-call" title="Return to Call">${DI.icons.icon('call', 12, z.z6)}</button>`
            : (hasMedia ? `<button type="button" class="ov-ret-pill" style="--ret-c:${z.z1};" data-action="ret-media" title="Return to Music">${DI.icons.icon('music', 12, z.z1)}</button>` : '')}
          <button type="button" class="ov-page-pill ${page === 0 ? 'on' : ''}" style="--pg-c:${z.z1};" data-action="qp-page" data-val="0" title="${esc(s.pageControls)}">
            ${DI.icons.icon('tune', 12, page === 0 ? '#11111B' : 'rgba(255,255,255,0.78)')}
            ${page === 0 ? `<span>${esc(s.pageControls)}</span>` : ''}
          </button>
          <button type="button" class="ov-page-pill ${page === 1 ? 'on' : ''}" style="--pg-c:${z.z1};" data-action="qp-page" data-val="1" title="${esc(s.pageApps)}">
            ${DI.icons.icon('apps', 12, page === 1 ? '#11111B' : 'rgba(255,255,255,0.78)')}
            ${page === 1 ? `<span>${esc(s.pageApps)}</span>` : ''}
          </button>
          <button type="button" class="ov-page-pill ${page === 2 ? 'on' : ''}" style="--pg-c:${z.z4};" data-action="qp-page" data-val="2" title="${esc(s.pageCalendar)}">
            ${DI.icons.icon('calendar', 12, page === 2 ? '#11111B' : 'rgba(255,255,255,0.78)')}
            ${page === 2 ? `<span>${esc(s.pageCalendar)}</span>` : ''}
            ${nextSoon && page !== 2 ? `<i class="ov-alert-dot" style="background:${z.z4};"></i>` : ''}
          </button>
        </div>
        ${rightHeader}
      </div>
      <div class="ov-qp-body">${bodyHtml}</div>
    </div>`;
  }

  function renderQuickControlsPage(z, s) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const slots = st.getEffectiveQuickControlSlots();
    const hasAlarm = p.customAlarms.some(a => a.enabled);
    const sleepOn = r.sleepTimerMode !== 'OFF';

    const metaMap = {
      torch: [r.isTorchOn ? 'torchOn' : 'torchOff', r.isTorchOn ? s.torchOn : s.torchOff, r.isTorchOn, z.z3],
      pomodoro: ['pomo', s.pomodoroShort, !!r.activeItems.timer?.isPomodoro, z.z4],
      timer_5m: ['hourglass', s.timer5mShort, false, z.z4],
      calculator: ['calc', s.calculatorShort, false, z.z1],
      alarm: ['alarm', s.alarmShort, hasAlarm, z.z8],
      banking_pause: ['pauseCircle', s.bankingPauseShort, false, z.z6],
      sleep_timer: ['bedtime', s.sleepTileShort, sleepOn, z.z7],
      screenshot: ['screenshot', s.screenshot, false, z.z1],
      lock_screen: ['lock', s.lockScreenBtn, false, z.z1]
    };

    let pinHtml = '';
    if (p.quickStudyPinEnabled) {
      if (r.isEditingStudyPin) {
        pinHtml = `<div class="ov-pin-bar edit" style="border-color:${DI.themes.hexAlpha(z.z4, 0.55)};background:${DI.themes.hexAlpha(z.z4, 0.14)};">
          ${DI.icons.icon('pin', 12, z.z4)}
          <input type="text" class="ov-pin-input" id="ov-pin-field" value="${esc(p.quickStudyPinText)}" placeholder="${esc(s.studyPinHint)}" maxlength="120" />
          <button type="button" class="ov-pin-ok" style="background:${z.z4};color:${z.onPrimary};" data-action="pin-save">${DI.icons.icon('check', 12, z.onPrimary)}</button>
        </div>`;
      } else if (p.quickStudyPinText.trim()) {
        pinHtml = `<div class="ov-pin-bar" style="border-color:${DI.themes.hexAlpha(z.z4, 0.34)};background:${DI.themes.hexAlpha(z.z4, 0.13)};">
          <div class="ov-row gap6 flex1 minw0" data-action="pin-edit" style="cursor:pointer;">
            ${DI.icons.icon('pin', 11.5, z.z4)}
            <span class="ov-pin-text">${esc(p.quickStudyPinText)}</span>
          </div>
          <button type="button" class="ov-pin-done" style="background:${DI.themes.hexAlpha(z.z6, 0.22)};" data-action="pin-clear">${DI.icons.icon('check', 11.5, z.z6)}</button>
        </div>`;
      } else {
        pinHtml = `<button type="button" class="ov-pin-bar empty" data-action="pin-edit">
          ${DI.icons.icon('pin', 11.5, z.z4)}<span style="opacity:0.5;font-size:10.5px;">${esc(s.studyPinHint)}</span>
        </button>`;
      }
    }

    const torchBar = r.isTorchOn ? `<div class="ov-torch-stepper" style="background:${DI.themes.hexAlpha(z.z3, 0.11)};border-color:${DI.themes.hexAlpha(z.z3, 0.32)};">
      ${DI.icons.icon('torchOn', 13, z.z3)}
      ${[0, 1, 2, 3, 4].map(step => `<button type="button" class="ov-torch-step ${r.torchLevel === step && step > 0 ? 'on' : ''}" style="--st-c:${z.z3};" data-action="torch-step" data-val="${step}">${step === 0 ? esc(s.torchStepOff) : step}</button>`).join('')}
    </div>` : '';

    const volPct = Math.round(r.volumeFrac * 100);
    const isMuted = r.volumeFrac <= 0.01;
    const brPct = Math.round(r.brightnessFrac * 100);
    const canBr = st.perms.writeSettings;

    return `<div class="ov-controls-stack">
      <div class="ov-tiles-row">
        ${slots.map(k => {
          const [ic, lbl, hi, acc] = metaMap[k] || metaMap.torch;
          return `<button type="button" class="ov-quick-tile ${hi ? 'on' : ''}" style="--tile-c:${acc};" data-action="qc-tile" data-val="${k}">
            ${DI.icons.icon(ic, 17, hi ? acc : 'rgba(255,255,255,0.9)')}
            <span>${esc(lbl)}</span>
          </button>`;
        }).join('')}
      </div>
      ${pinHtml}
      ${torchBar}
      <div class="ov-slider-row">
        <button type="button" class="ov-circle-btn sm" data-action="vol-mute">${DI.icons.icon(isMuted ? 'volOff' : 'volUp', 13.5, isMuted ? z.z9 : z.z2)}</button>
        <div class="ov-slim-slider" data-slider="volume" style="--sl-c:${z.z2};">
          <div class="ov-sl-track"></div>
          <div class="ov-sl-fill" data-live-width="volFill" style="width:${volPct}%;"></div>
          <div class="ov-sl-thumb" data-live-left="volFill" style="left:${volPct}%;"></div>
        </div>
        <span class="ov-pct-lbl tnum" data-live="volPct">${volPct}%</span>
      </div>
      <div class="ov-slider-row">
        <button type="button" class="ov-circle-btn sm ${r.isAutoBrightness && canBr ? 'on' : ''}" style="--btn-c:${z.z3};" data-action="br-auto">
          ${DI.icons.icon(r.isAutoBrightness ? 'brightAuto' : 'brightHigh', 14, z.z3)}
        </button>
        <div class="ov-slim-slider" data-slider="brightness" style="--sl-c:${z.z3};">
          <div class="ov-sl-track"></div>
          <div class="ov-sl-fill" data-live-width="brFill" style="width:${brPct}%;"></div>
          <div class="ov-sl-thumb" data-live-left="brFill" style="left:${brPct}%;"></div>
        </div>
        <button type="button" class="ov-pct-btn tnum" style="color:${z.z3};" data-action="br-auto" data-live="brPct">${!canBr ? esc(s.grantShort) : (r.isAutoBrightness ? esc(s.brightnessAutoShort) : brPct + '%')}</button>
      </div>
    </div>`;
  }

  function renderQuickAppsPage(z, s) {
    const pkgs = DI.state.prefs.quickLaunchPackages;
    if (!pkgs.length) {
      return `<button type="button" class="ov-empty-box" data-action="open-quick-apps">
        ${DI.icons.icon('apps', 26, z.z1)}
        <div style="color:#FFF;font-size:12px;font-weight:600;margin-top:4px;">${esc(s.noQuickAppsTitle)}</div>
        <div style="color:rgba(255,255,255,0.62);font-size:10px;">${esc(s.noQuickAppsDesc)}</div>
      </button>`;
    }
    return `<div class="ov-apps-grid">
      ${pkgs.slice(0, 8).map(pkg => {
        const app = DI.icons.APP_CATALOG.find(a => a.pkg === pkg) || { name: pkg };
        return `<button type="button" class="ov-app-tile" data-action="launch-app" data-val="${esc(pkg)}">
          <div class="ov-app-box">${DI.icons.appBadgeHtml(pkg, 29, false)}</div>
          <span>${esc(app.name)}</span>
        </button>`;
      }).join('')}
    </div>`;
  }

  function renderQuickCalendarPage(nextSoon, z, s) {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const now = new Date();
    const todayIso = DI.util.toIsoDate(now);
    const nowMin = now.getHours() * 60 + now.getMinutes();
    const weekOffset = r.calendarWeekMode ? r.calendarWeekOffset : 0;
    const isoW = DI.util.isoWeekNumber(new Date(now.getTime() + weekOffset * 7 * 86400000));
    const weekBadge = `${s.weekPrefix}${isoW}`;
    const locale = p.appLanguage === 'vi' ? 'vi-VN' : (p.appLanguage === 'de-DE' ? 'de-DE' : 'en-US');
    const hdrDate = (r.calendarWeekMode && weekOffset === 1)
      ? s.calendarNextWeekHeader
      : now.toLocaleDateString(locale, { weekday: 'short', day: '2-digit', month: 'short' });

    const allEvents = st.getMergedCalendarEvents();
    const hasCustom = p.customCalendarEvents.length > 0;

    let soonBanner = '';
    if ((st.perms.calendar || hasCustom) && nextSoon && !(r.calendarWeekMode && weekOffset === 1)) {
      const diff = nextSoon.startMin - nowMin;
      const badge = diff <= 0 ? s.calendarOngoingNow : (diff >= 60 ? s.calendarInHoursMins(Math.floor(diff / 60), diff % 60) : s.calendarInMins(diff));
      soonBanner = `<div class="ov-cal-soon" style="background:${DI.themes.hexAlpha(z.z4, 0.16)};border-color:${DI.themes.hexAlpha(z.z4, 0.44)};">
        ${DI.icons.icon('clock', 11.5, z.z4)}
        <span class="tnum" style="color:${z.z4};font-size:9.5px;font-weight:700;white-space:nowrap;">${esc(badge)}</span>
        <span class="ov-cal-soon-t">${esc(nextSoon.title)}</span>
      </div>`;
    }

    const rowHtml = (ev) => {
      const col = DI.themes.eventColorSwatch(z, ev.colorZone);
      const timeStr = `${DI.util.formatMinClock(ev.startMin)}–${DI.util.formatMinClock(ev.startMin + ev.durMin)}`;
      const isNow = ev.dateIso === todayIso && nowMin >= ev.startMin && nowMin <= (ev.startMin + ev.durMin);
      return `<div class="ov-cal-row ${isNow ? 'now' : ''}" style="--ev-c:${col};" data-action="${ev.isCustom ? 'cal-edit' : 'cal-open'}" data-id="${ev.id}">
        <span class="ov-cal-bar" style="background:${col};"></span>
        <span class="ov-cal-time tnum" style="color:${col};">${timeStr}</span>
        <div class="minw0 flex1">
          <div class="ov-cal-title">${esc(ev.title)}</div>
          ${ev.location ? `<div class="ov-cal-loc">${DI.icons.icon('location', 9.5, 'rgba(255,255,255,0.55)')}<span>${esc(ev.location)}</span></div>` : ''}
        </div>
        ${ev.isCustom ? `<button type="button" class="ov-cal-del" data-action="cal-del" data-id="${ev.id}" title="Delete">${DI.icons.icon('close', 10.5, 'rgba(255,255,255,0.65)')}</button>` : ''}
      </div>`;
    };

    let listHtml = '';
    if (!st.perms.calendar && !hasCustom) {
      listHtml = `<button type="button" class="ov-empty-box" style="border-color:${DI.themes.hexAlpha(z.z4, 0.35)};" data-action="cal-grant">
        <div style="color:#FFF;font-size:11.5px;font-weight:700;">${esc(s.calendarGrantTitle)}</div>
        <div style="color:rgba(255,255,255,0.65);font-size:9.8px;margin:3px 0 6px;">${esc(s.calendarGrantDesc)}</div>
        <span class="ov-badge-pill" style="background:${z.z4};color:${z.onPrimary};padding:3px 10px;">${esc(s.calendarGrantBtn)}</span>
      </button>`;
    } else if (!r.calendarWeekMode) {
      const todayEvs = allEvents.filter(e => e.dateIso === todayIso);
      listHtml = todayEvs.length
        ? `<div class="ov-cal-list">${todayEvs.map(rowHtml).join('')}</div>`
        : `<div class="ov-empty-box">${DI.icons.icon('eventAvail', 22, z.z4)}<div style="font-size:11px;margin-top:4px;opacity:0.8;">${esc(s.calendarTodayEmpty)}</div></div>`;
    } else {
      const startDate = new Date(now.getTime() + weekOffset * 7 * 86400000);
      const dayOfWeek = (startDate.getDay() + 6) % 7; // Mon=0
      const monday = new Date(startDate.getTime() - dayOfWeek * 86400000);
      const blocks = [];
      for (let i = 0; i < 7; i++) {
        const d = new Date(monday.getTime() + i * 86400000);
        const iso = DI.util.toIsoDate(d);
        const evs = allEvents.filter(e => e.dateIso === iso || (e.repeat === 'DAILY') || (e.repeat === 'WEEKLY' && new Date(e.dateIso + 'T00:00:00').getDay() === d.getDay()));
        const isToday = iso === todayIso;
        const dLbl = d.toLocaleDateString(locale, { weekday: 'short', day: '2-digit', month: '2-digit' });
        blocks.push(`<div class="ov-cal-dayhdr ${isToday ? 'today' : ''}" style="--ev-c:${z.z4};">
          <span>${esc(dLbl)}</span>
          ${isToday ? `<span class="ov-today-tag" style="background:${DI.themes.hexAlpha(z.z4, 0.22)};color:${z.z4};">${esc(s.calendarTodayBadge)}</span>` : ''}
        </div>`);
        if (evs.length) blocks.push(evs.map(rowHtml).join(''));
        else blocks.push(`<div class="ov-cal-free">${esc(s.calendarDayFree)}</div>`);
      }
      listHtml = `<div class="ov-cal-list">${blocks.join('')}</div>`;
    }

    return `<div class="ov-cal-stack">
      <div class="ov-cal-topbar">
        <div class="ov-row gap4 minw0 flex1">
          ${DI.icons.icon('calendar', 13, z.z4)}
          <span class="ov-cal-datelbl">${esc(hdrDate)}</span>
          <button type="button" class="ov-iso-badge tnum" style="background:${DI.themes.hexAlpha(z.z4, 0.20)};border-color:${DI.themes.hexAlpha(z.z4, 0.45)};color:${z.z4};" data-action="cal-week-toggle">
            ${r.calendarWeekMode && weekOffset === 1 ? DI.icons.icon('chevLeft', 10.5, z.z4) : ''}
            <span>${weekBadge}</span>
            ${r.calendarWeekMode && weekOffset === 0 ? DI.icons.icon('chevRight', 10.5, z.z4) : ''}
          </button>
          <button type="button" class="ov-cal-ext-btn" data-action="cal-open" title="Open Calendar App">
            ${DI.icons.icon('openNew', 11, 'rgba(255,255,255,0.72)')}
          </button>
        </div>
        <div class="ov-cal-seg">
          <button type="button" class="${!r.calendarWeekMode ? 'on' : ''}" style="--seg-c:${z.z4};" data-action="cal-mode" data-val="day">${esc(s.calendarDayTab)}</button>
          <button type="button" class="${r.calendarWeekMode ? 'on' : ''}" style="--seg-c:${z.z4};" data-action="cal-mode" data-val="week">${esc(s.calendarWeekTab)}</button>
        </div>
      </div>
      ${soonBanner}
      ${listHtml}
    </div>`;
  }

  // --- Split Island Secondary Bubble + SVG Metaball Liquid Bridge ---
  function renderSplitBubble(disp, m, z) {
    const leftSlot = document.getElementById('di-slot-left');
    const rightSlot = document.getElementById('di-slot-right');
    const sec = disp.secondary;
    const active = m.isSplit && !!sec;
    const onLeft = m.prof.splitBubbleOnLeft;
    const sz = Math.min(56, Math.max(22, m.prof.splitBubbleSizeDp));
    const gap = Math.min(28, Math.max(0, m.prof.splitBubbleGapDp));

    const key = active ? `${sec.id}|${sec.type}|${sec.isPlaying}|${sec.albumArt ? 1 : 0}|${onLeft}|${sz}|${gap}|${DI.state.prefs.powerMode}|${DI.state.prefs.appColorPack}` : 'none';
    if (key === lastBubbleKey) return;
    lastBubbleKey = key;

    if (!active) {
      leftSlot.innerHTML = '';
      rightSlot.innerHTML = '';
      leftSlot.style.width = '0px';
      rightSlot.style.width = '0px';
      return;
    }

    let accent = sec.accentColor || z.z1;
    if (sec.type === 'timer') accent = sec.kind === 'POMODORO_BREAK' ? z.z6 : z.z4;
    else if (sec.type === 'download') accent = sec.isUploading ? z.z6 : z.z2;
    else if (sec.type === 'vn_live') accent = sec.brandColor || z.z6;
    else if (sec.type === 'call' || sec.type === 'nav') accent = z.z6;

    const ringProg = sec.type === 'timer' && sec.totalDurationMs > 0
      ? sec.remainingOrElapsedMs / sec.totalDurationMs
      : (sec.type === 'download' ? sec.progress / 100 : (sec.type === 'vn_live' && sec.progress ? sec.progress / 100 : null));

    let inner = '';
    if (sec.type === 'media') {
      const spinDur = DI.state.prefs.powerMode === 2 ? '6s' : (DI.state.prefs.powerMode === 1 ? '8s' : '11s');
      if (sec.albumArt) {
        inner = `<div class="ov-vinyl ${sec.isPlaying ? 'spin' : ''}" style="--spin-dur:${spinDur};">
          <img src="${sec.albumArt}" alt=""/>
          <span class="ov-vinyl-spindle"></span>
        </div>`;
      } else {
        inner = `<div class="ov-vinyl fallback ${sec.isPlaying ? 'spin' : ''}" style="--spin-dur:${spinDur};">
          ${DI.icons.appBadgeHtml(sec.sourcePackage, sz - 6, true)}
        </div>`;
      }
    } else if (sec.type === 'call') inner = DI.icons.icon('call', sz * 0.44, z.z6);
    else if (sec.type === 'timer') {
      const ic = ({ COUNTDOWN: 'hourglass', STOPWATCH: 'timer', RECORDER: 'mic', POMODORO_FOCUS: 'pomo', POMODORO_BREAK: 'cafe' })[sec.kind] || 'timer';
      inner = DI.icons.icon(ic, sz * 0.44, accent);
    } else if (sec.type === 'nav') inner = DI.icons.icon(navIconName(sec.direction), sz * 0.44, z.z6);
    else if (sec.type === 'vn_live') inner = DI.icons.icon(sec.iconName || 'car', sz * 0.46, accent);
    else if (sec.type === 'download') inner = DI.icons.icon(sec.isUploading ? 'upload' : 'download', sz * 0.44, accent);

    const ringSvg = ringProg != null ? `<svg class="ov-bubble-ring" viewBox="0 0 36 36">
      <circle cx="18" cy="18" r="15" fill="none" stroke="${DI.themes.hexAlpha(accent, 0.22)}" stroke-width="2.4"/>
      <circle cx="18" cy="18" r="15" fill="none" stroke="${accent}" stroke-width="2.4" stroke-linecap="round"
        stroke-dasharray="${(2 * Math.PI * 15 * Math.max(0, Math.min(1, ringProg))).toFixed(1)} 95" transform="rotate(-90 18 18)"/>
    </svg>` : '';

    const bridgeSvg = gap > 1 ? `<svg class="ov-metaball-bridge" width="${gap}" height="${sz}" viewBox="0 0 ${gap} ${sz}" aria-hidden="true">
      <path d="M-2,${sz * 0.12} Q${gap / 2},${sz * 0.42} ${gap + 2},${sz * 0.12} L${gap + 2},${sz * 0.88} Q${gap / 2},${sz * 0.58} -2,${sz * 0.88} Z" fill="#000000" opacity="0.55"/>
    </svg>` : '';

    const bubbleBtn = `<button type="button" class="ov-split-bubble" data-action="bubble-tap"
      style="width:${sz}px;height:${sz}px;border-color:${DI.state.prefs.adaptiveGlowEnabled ? DI.themes.hexAlpha(accent, 0.72) : DI.themes.hexAlpha(z.z1, 0.34)};"
      title="Tap Split Bubble to promote & expand">
      ${ringSvg}${inner}
    </button>`;

    const balW = sz + gap;
    if (onLeft) {
      leftSlot.style.width = balW + 'px';
      rightSlot.style.width = balW + 'px';
      leftSlot.innerHTML = bubbleBtn + bridgeSvg;
      rightSlot.innerHTML = '';
    } else {
      leftSlot.style.width = balW + 'px';
      rightSlot.style.width = balW + 'px';
      leftSlot.innerHTML = '';
      rightSlot.innerHTML = bridgeSvg + bubbleBtn;
    }
  }

  // --- Main Render (Preserves Shell DOM for Smooth Fluid Silk / Spring Morphing!) ---
  function render() {
    const st = DI.state;
    const p = st.prefs;
    const r = st.runtime;
    const z = resolveOverlayPalette();
    const disp = st.computeDisplay();
    const m = computeMetrics(disp, z);

    const host = document.getElementById('di-overlay-host');
    const assembly = document.getElementById('di-assembly');
    const pill = document.getElementById('di-pill');
    const ambient = document.getElementById('di-ambient');
    const content = document.getElementById('di-content');
    const cornerDots = document.getElementById('di-privacy-corner');
    if (!pill || !content) return;

    // Physics transition curve derived from calibration springDamping & springStiffness
    const damp = p.calibration.springDamping;
    const stiff = p.calibration.springStiffness;
    const durMs = disp.displayMode === 'EXPANDED' ? 300 : Math.round(Math.max(190, Math.min(420, 140000 / stiff)));
    const curve = damp < 0.91
      ? 'cubic-bezier(0.34, 1.32, 0.64, 1)' // Gentle Elastic overshoot
      : (stiff > 560 ? 'cubic-bezier(0.18, 1, 0.32, 1)' : 'cubic-bezier(0.22, 1, 0.36, 1)'); // Snappy vs Fluid Silk
    pill.style.setProperty('--di-dur', durMs + 'ms');
    pill.style.setProperty('--di-curve', curve);

    const visible = disp.displayMode !== 'HIDDEN';
    host.classList.toggle('di-removed', !visible);
    assembly.style.transform = `translate3d(${m.ox}px, ${m.oy}px, 0)`;

    pill.style.width = m.w + 'px';
    pill.style.height = m.h + 'px';
    pill.style.borderRadius = m.rad + 'px';
    pill.style.borderColor = m.borderCol;
    pill.classList.toggle('is-expanded', disp.displayMode === 'EXPANDED');

    // Static Velvety Matte OLED Backdrop inside Expanded Panel (matches Android v5.2.0 AmbientPanelBackdrop)
    if (disp.displayMode === 'EXPANDED' && p.ambientAlbumGlowEnabled) {
      const [amb1, amb2] = resolveAmbientColors(disp.primary, z);
      const inten = Math.max(0.25, Math.min(1.5, p.ambientGlowIntensity || 1));
      ambient.style.opacity = '1';
      ambient.style.background = `
        linear-gradient(to bottom, #000000 0%, rgba(0,0,0,0.60) 12%, transparent 24%),
        radial-gradient(circle at 22% 36%, ${DI.themes.hexAlpha(amb1, Math.min(0.40, 0.28 * inten))} 0%, ${DI.themes.hexAlpha(amb2, Math.min(0.24, 0.14 * inten))} 45%, transparent 88%),
        radial-gradient(circle at 82% 84%, ${DI.themes.hexAlpha(amb2, Math.min(0.28, 0.18 * inten))} 0%, transparent 78%),
        ${z.overlayExpandedBg}
      `;
    } else if (disp.displayMode === 'EXPANDED') {
      ambient.style.opacity = '1';
      ambient.style.background = z.overlayExpandedBg;
    } else {
      ambient.style.opacity = '0';
    }

    // Privacy dots overlay corner when busy/expanded
    const showCornerPrivacy = m.showPrivacy && disp.displayMode !== 'ALWAYS_ON_PILL' && !(disp.displayMode === 'SPLIT_DUAL' && !disp.primary);
    if (showCornerPrivacy) {
      cornerDots.classList.remove('hidden');
      cornerDots.innerHTML = privacyDotsHtml(r.isCameraInUse, r.isMicInUse, disp.displayMode === 'EXPANDED' ? 6.5 : 5, z);
    } else {
      cornerDots.classList.add('hidden');
      cornerDots.innerHTML = '';
    }

    // Split Bubble rendering
    renderSplitBubble(disp, m, z);

    // Build structural view key so inner HTML only re-renders on actual structural changes!
    const it = disp.primary;
    const viewKey = [
      disp.displayMode, it?.id, it?.type, it?.isPlaying, it?.isOngoing, it?.isMuted,
      it?.shuffleEnabled, it?.loopMode, it?.isLiked, it?.albumArt ? 1 : 0, it?.unlocked,
      it?.verified, it?.isProcessing, it?.mode, it?.direction, it?.kind, it?.isRunning,
      it?.focusMuteActive, it?.mutedNotifCount, it?.pageIndex, it?.otpCode, it?.plate, it?.etaText,
      r.isLyricsEnabled, r.isQueueOpen, r.isSleepTimerMenuOpen, r.sleepTimerMode,
      r.isReplyInputOpen, r.isEditingStudyPin, r.isTorchOn, r.torchLevel,
      r.isAutoBrightness, r.volumeFrac <= 0.01, r.calendarWeekMode, r.calendarWeekOffset,
      r.isCameraInUse, r.isMicInUse, r.weather?.tempC, r.weather?.condition,
      r.connectedEarbuds?.batteryPct, r.batteryPct, r.isCharging, r.isLocked,
      p.appLanguage, p.appColorPack, JSON.stringify(st.customColorOverrides),
      p.alwaysOnPill, p.showNetworkSpeedOnIdlePill, p.idlePillInfoMode,
      p.lyricsTwoLineMode, p.quickStudyPinEnabled, p.quickStudyPinText, p.smartOtpCopyEnabled,
      p.quickControlSlots.join(','), p.quickLaunchPackages.join(','),
      p.customCalendarEvents.length, p.customAlarms.map(a => a.enabled).join(''),
      st.perms.calendar, st.perms.accessibility, st.perms.writeSettings,
      r.lyricsOffsetMs, p.marqueeSpeedDp, p.powerMode,
      p.floatingWindowNotificationsEnabled, p.floatingWindowPackages.size,
      p.maskSensitiveOnLockscreen, p.dailyFocusSessions
    ].join('|');

    if (viewKey !== lastViewKey) {
      lastViewKey = viewKey;
      content.innerHTML = renderContentHtml(disp, z);
      // Focus reply or pin input if just opened
      if (r.isReplyInputOpen) {
        setTimeout(() => document.getElementById('ov-reply-field')?.focus(), 40);
      } else if (r.isEditingStudyPin) {
        setTimeout(() => document.getElementById('ov-pin-field')?.focus(), 40);
      }
    }

    if (!gesturesBound) bindOverlayInteractions();
  }

  // Lightweight 250ms In-Place DOM Patcher (zero marquee/vinyl/slider jitter!)
  function patchLive() {
    const st = DI.state;
    const r = st.runtime;
    const s = DI.i18n.t(st.prefs.appLanguage);
    const root = document.getElementById('di-content');
    if (!root) return;

    const setTxt = (k, v) => root.querySelectorAll(`[data-live="${k}"]`).forEach(el => { if (el.textContent !== v) el.textContent = v; });
    const setW = (k, pct) => root.querySelectorAll(`[data-live-width="${k}"]`).forEach(el => { el.style.width = pct; });
    const setL = (k, pct) => root.querySelectorAll(`[data-live-left="${k}"]`).forEach(el => { el.style.left = pct; });

    setTxt('netSpeed', r.netSpeedLabel);
    const now = new Date();
    setTxt('idleClock', `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`);

    const m = r.activeItems.media;
    if (m) {
      setTxt('mediaPos', DI.util.formatMMSS(m.positionMs));
      const frac = m.durationMs > 0 ? Math.min(100, (m.positionMs / m.durationMs) * 100) : 0;
      setW('mediaSeek', frac.toFixed(1) + '%');
      setL('mediaSeek', frac.toFixed(1) + '%');
      if (r.isLyricsEnabled) {
        const [cur, nxt] = getLyricPair(m, r.lyricsOffsetMs, s);
        setTxt('lyricCur', cur);
        if (nxt != null) setTxt('lyricNext', nxt);
      }
      if (r.sleepTimerMode !== 'OFF' && r.sleepTimerRemainingMs > 0) {
        setTxt('sleepRem', DI.util.formatMMSS(r.sleepTimerRemainingMs));
      }
    }

    const tm = r.activeItems.timer;
    if (tm) {
      setTxt('timerClock', DI.util.formatMMSS(tm.remainingOrElapsedMs));
      if (tm.totalDurationMs > 0) {
        const tf = Math.max(0, Math.min(100, (tm.remainingOrElapsedMs / tm.totalDurationMs) * 100));
        setW('timerBar', tf.toFixed(1) + '%');
      }
    }

    const c = r.activeItems.call;
    if (c && c.isOngoing) {
      const elStr = DI.util.formatMMSS(Date.now() - c.startTimeMs);
      setTxt('callElapsed', elStr);
      setTxt('callStatus', `${c.statusText} • ${elStr}`);
    }

    const volPct = Math.round(r.volumeFrac * 100);
    setTxt('volPct', volPct + '%');
    setW('volFill', volPct + '%');
    setL('volFill', volPct + '%');

    const brPct = Math.round(r.brightnessFrac * 100);
    setW('brFill', brPct + '%');
    setL('brFill', brPct + '%');
    if (st.perms.writeSettings && !r.isAutoBrightness) {
      setTxt('brPct', brPct + '%');
    }
  }

  // --- Interactive Clicks, Sliders & Real Touch/Mouse Gestures on Dynamic Island ---
  function bindOverlayInteractions() {
    gesturesBound = true;
    const host = document.getElementById('di-overlay-host');
    const pill = document.getElementById('di-pill');
    const assembly = document.getElementById('di-assembly');
    if (!host || !pill) return;

    // 1. Delegated button actions inside Island & Split Bubble
    host.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-action]');
      if (!btn) return;
      e.stopPropagation();
      const st = DI.state;
      const r = st.runtime;
      const act = btn.dataset.action;
      const val = btn.dataset.val;
      st.notifyInteraction();

      switch (act) {
        case 'bubble-tap': st.onSecondaryBubbleTap(); break;
        case 'open-settings': st.openCompanionApp(0); st.collapse(true); break;
        case 'open-quick': st.openQuickActions(0, 1); break;
        case 'open-quick-apps': st.collapse(true); st.openCompanionApp(1); st.openDialog('quickApps'); break;
        case 'open-alarm-mgr': st.collapse(true); st.openDialog('alarmManager'); break;
        case 'open-cal-add': st.collapse(true); st.openDialog('calendarAdd'); break;
        case 'open-media-app': st.showToast(`Opened ${r.activeItems.media?.appName || 'Spotify'}`); st.collapse(true); break;
        case 'cycle-media': st.cycleMediaSession(); break;
        case 'media-play': st.toggleMediaPlayPause(); break;
        case 'media-prev': st.skipMediaTrack(-1); break;
        case 'media-next': st.skipMediaTrack(1); break;
        case 'media-shuffle': st.toggleMediaShuffle(); break;
        case 'media-loop': st.cycleMediaLoop(); break;
        case 'media-close': st.closeActiveMediaPlayer(); break;
        case 'media-like': st.toggleMediaLike(); break;
        case 'media-lyrics': st.toggleMediaDrawer('lyrics'); break;
        case 'media-queue': st.toggleMediaDrawer('queue'); break;
        case 'media-sleep': st.toggleMediaDrawer('sleep'); break;
        case 'lyric-off': r.lyricsOffsetMs = Math.max(-5000, Math.min(5000, r.lyricsOffsetMs + parseInt(val, 10))); st.emit('all'); break;
        case 'lyric-reset': r.lyricsOffsetMs = 0; st.emit('all'); break;
        case 'lyric-2l': st.prefs.lyricsTwoLineMode = !st.prefs.lyricsTwoLineMode; st.emit('all'); break;
        case 'copy-lyric': {
          const txt = btn.dataset.lyric || '';
          if (txt && navigator.clipboard) navigator.clipboard.writeText(txt).catch(() => {});
          st.showToast(`Copied lyric: "${txt.slice(0, 34)}..."`);
          break;
        }
        case 'queue-pick': st.selectQueueTrack(parseInt(btn.dataset.id, 10)); break;
        case 'sleep-set': st.setSleepTimer(val); break;
        case 'vol-mute':
          if (r.volumeFrac > 0.01) { r.lastNonZeroVol = r.volumeFrac; r.volumeFrac = 0; }
          else r.volumeFrac = Math.max(0.35, r.lastNonZeroVol);
          st.emit('all');
          break;
        case 'br-auto':
          if (!st.perms.writeSettings) { st.perms.writeSettings = true; st.showToast('Granted Modify System Settings'); }
          else { r.isAutoBrightness = !r.isAutoBrightness; if (r.isAutoBrightness) r.brightnessFrac = 0.85; }
          st.emit('all');
          break;
        case 'audio-output': st.showToast('Opened ColorOS Audio Output Switcher'); break;
        case 'cycle-weather': {
          const list = DI.util.WEATHER_PRESETS;
          const curIdx = list.findIndex(w => w.city === r.weather.locationLabel);
          const next = list[(curIdx + 1) % list.length];
          r.weather = { tempC: next.tempC, condition: next.condition, locationLabel: next.city };
          st.prefs.weatherCityName = next.city;
          st.showToast(`Weather refreshed: ${next.city} ${next.tempC}°C`);
          st.emit('all');
          break;
        }
        case 'call-answer': st.answerCall(); break;
        case 'call-decline': st.declineCall(); break;
        case 'call-mute': st.toggleCallMute(); break;
        case 'open-call-app': st.showToast(`Returned to ${r.activeItems.call?.appName || 'Call'}`); st.collapse(true); break;
        case 'alarm-snooze': st.snoozeRingingAlarm(); break;
        case 'alarm-dismiss': st.dismissRingingAlarm(); break;
        case 'notif-open': {
          const floatOn = st.prefs.floatingWindowNotificationsEnabled && st.prefs.floatingWindowPackages.has(r.transientItem?.sourcePackage);
          st.showToast(floatOn ? `Opened ${r.transientItem?.appName} in ColorOS Floating Window (mode=100)` : `Opened ${r.transientItem?.appName}`);
          st.collapse(true);
          break;
        }
        case 'notif-reply-open': r.isReplyInputOpen = true; st.emit('all'); break;
        case 'notif-send': st.showToast(`Direct Reply sent: "${val}"`); st.collapse(true); break;
        case 'notif-send-input': {
          const inp = document.getElementById('ov-reply-field');
          const txt = inp ? inp.value.trim() : '';
          if (txt) { st.showToast(`Direct Reply sent: "${txt}"`); st.collapse(true); }
          break;
        }
        case 'notif-mark-read': st.showToast('Marked notification as read ✓'); st.collapse(true); break;
        case 'otp-copy':
          if (val && navigator.clipboard) navigator.clipboard.writeText(val).catch(() => {});
          st.showToast(`${DI.i18n.t(st.prefs.appLanguage).toastOtpCopied} (${val})`);
          st.collapse(true);
          break;
        case 'vn-open': st.showToast(`Opened ${val || 'VN Live App'}`); st.collapse(true); break;
        case 'vn-close': delete r.activeItems.vn_live; st.collapse(true); break;
        case 'timer-toggle': st.toggleTimerPause(); break;
        case 'timer-add1m': st.addTimerOneMinute(); break;
        case 'timer-stop': st.stopTimer(); break;
        case 'pomo-skip': st.skipPomodoroPhase(); break;
        case 'pomo-mute': st.toggleTimerFocusMute(); break;
        case 'nav-cycle': st.toggleNavigation(true); break;
        case 'nav-open': st.showToast('Opened Google Maps Navigation'); st.collapse(true); break;
        case 'nav-close': delete r.activeItems.nav; st.collapse(true); break;
        case 'ret-call': st.returnToExpandedItem('call', -1); break;
        case 'ret-media': st.returnToExpandedItem('media', -1); break;
        case 'qp-page': st.setQuickActionsPage(parseInt(val, 10)); break;
        case 'qc-tile': st.triggerQuickControlAction(val); break;
        case 'torch-step': st.setTorchStep(parseInt(val, 10)); break;
        case 'pin-edit': r.isEditingStudyPin = true; st.emit('all'); break;
        case 'pin-save': {
          const f = document.getElementById('ov-pin-field');
          if (f) st.prefs.quickStudyPinText = f.value.trim();
          r.isEditingStudyPin = false;
          st.showToast('Study Pin synced with Home tab!');
          st.emit('all');
          break;
        }
        case 'pin-clear': st.prefs.quickStudyPinText = ''; st.showToast('Study Pin cleared ✓'); st.emit('all'); break;
        case 'launch-app': {
          const app = DI.icons.APP_CATALOG.find(a => a.pkg === val);
          st.showToast(`Launched ${app ? app.name : val}`);
          st.collapse(true);
          break;
        }
        case 'cal-mode': r.calendarWeekMode = val === 'week'; st.emit('all'); break;
        case 'cal-week-toggle':
          if (r.calendarWeekMode) { r.calendarWeekOffset = r.calendarWeekOffset === 0 ? 1 : 0; st.emit('all'); }
          break;
        case 'cal-refresh': st.showToast('Calendar synced (0% background polling)'); st.emit('all'); break;
        case 'cal-open': st.showToast('Opened Google Calendar'); st.collapse(true); break;
        case 'cal-grant': st.perms.calendar = true; st.showToast('Calendar permission granted'); st.emit('all'); break;
        case 'cal-edit': st.collapse(true); st.openDialog('calendarAdd', { editId: parseInt(btn.dataset.id, 10) }); break;
        case 'cal-del': {
          const id = parseInt(btn.dataset.id, 10);
          st.prefs.customCalendarEvents = st.prefs.customCalendarEvents.filter(ev => ev.id !== id);
          st.showToast('Custom event deleted');
          st.emit('all');
          break;
        }
        case 'wallet-open': st.showToast('Opened Google Wallet'); st.collapse(true); break;
      }
    });

    // Enter key inside inline reply / study pin inputs
    host.addEventListener('keydown', (e) => {
      if (e.key !== 'Enter') return;
      if (e.target.id === 'ov-reply-field') {
        const txt = e.target.value.trim();
        if (txt) { DI.state.showToast(`Direct Reply sent: "${txt}"`); DI.state.collapse(true); }
      } else if (e.target.id === 'ov-pin-field') {
        DI.state.prefs.quickStudyPinText = e.target.value.trim();
        DI.state.runtime.isEditingStudyPin = false;
        DI.state.showToast('Study Pin synced with Home tab!');
        DI.state.emit('all');
      }
    });

    // 2. Smooth Pointer-Capture Draggable Sliders (Seekbar, Volume, Brightness)
    host.addEventListener('pointerdown', (e) => {
      const sl = e.target.closest('[data-slider]');
      if (!sl) return;
      e.stopPropagation();
      const kind = sl.dataset.slider;
      sl.setPointerCapture(e.pointerId);

      const apply = (clientX) => {
        const rect = sl.getBoundingClientRect();
        const frac = Math.max(0, Math.min(1, (clientX - rect.left) / Math.max(1, rect.width)));
        const st = DI.state;
        const r = st.runtime;
        st.notifyInteraction();
        if (kind === 'media-seek' && r.activeItems.media) {
          r.activeItems.media.positionMs = Math.round(frac * r.activeItems.media.durationMs);
          patchLive();
        } else if (kind === 'volume') {
          r.volumeFrac = frac;
          if (frac > 0.02) r.lastNonZeroVol = frac;
          patchLive();
        } else if (kind === 'brightness') {
          if (!st.perms.writeSettings) { st.perms.writeSettings = true; }
          r.isAutoBrightness = false;
          r.brightnessFrac = frac;
          const dim = document.getElementById('brightness-dimmer');
          if (dim) dim.style.opacity = ((1 - frac) * 0.62).toFixed(3);
          const pct = Math.round(frac * 100);
          host.querySelectorAll('[data-live-width="brFill"]').forEach(el => el.style.width = pct + '%');
          host.querySelectorAll('[data-live-left="brFill"]').forEach(el => el.style.left = pct + '%');
          host.querySelectorAll('[data-live="brPct"]').forEach(el => el.textContent = pct + '%');
        }
      };

      apply(e.clientX);
      const onMove = (ev) => apply(ev.clientX);
      const onUp = () => {
        sl.removeEventListener('pointermove', onMove);
        sl.removeEventListener('pointerup', onUp);
        sl.removeEventListener('pointercancel', onUp);
        DI.state.emit('all');
      };
      sl.addEventListener('pointermove', onMove);
      sl.addEventListener('pointerup', onUp);
      sl.addEventListener('pointercancel', onUp);
    });

    // 3. Full Pill Gesture Engine (Tap, Long-Press, Swipe Up/Down/Left/Right + Live Drag Fade on Notif/Alarm!)
    let startX = 0, startY = 0, downAt = 0, moved = false, longTimer = null, longFired = false, tracking = false;

    pill.addEventListener('pointerdown', (e) => {
      if (e.target.closest('button, input, [data-slider], [data-action]')) return;
      tracking = true;
      moved = false;
      longFired = false;
      startX = e.clientX;
      startY = e.clientY;
      downAt = Date.now();
      pill.setPointerCapture(e.pointerId);

      clearTimeout(longTimer);
      longTimer = setTimeout(() => {
        if (tracking && !moved) {
          longFired = true;
          DI.state.onLongPress();
        }
      }, 460);
    });

    pill.addEventListener('pointermove', (e) => {
      if (!tracking) return;
      const dx = e.clientX - startX;
      const dy = e.clientY - startY;
      if (Math.hypot(dx, dy) > 10) {
        moved = true;
        clearTimeout(longTimer);
      }
      const d = DI.state.computeDisplay();
      const swipeDismissable = d.displayMode === 'EXPANDED' && (d.primary?.type === 'notification' || d.primary?.type === 'alarm');
      if (swipeDismissable && Math.abs(dx) > Math.abs(dy)) {
        const clamped = Math.max(-180, Math.min(180, dx));
        const alpha = Math.max(0.32, 1 - Math.abs(clamped) / 220);
        pill.style.transition = 'none';
        pill.style.transform = `translate3d(${clamped * 0.55}px, 0, 0)`;
        pill.style.opacity = alpha.toFixed(2);
      }
    });

    const finishGesture = (e) => {
      if (!tracking) return;
      tracking = false;
      clearTimeout(longTimer);
      pill.style.transition = '';
      pill.style.transform = '';
      pill.style.opacity = '';

      if (longFired) return;
      const dx = e.clientX - startX;
      const dy = e.clientY - startY;
      const ax = Math.abs(dx), ay = Math.abs(dy);

      if (ax > 36 && ax > ay * 1.15) {
        DI.state.onHorizontalSwipe(dx);
      } else if (ay > 42 && ay > ax * 1.25) {
        if (dy > 0) DI.state.onSwipeDown();
        else DI.state.onSwipeUp();
      } else if (!moved && (Date.now() - downAt) < 460) {
        DI.state.onShortTap();
      }
    };

    pill.addEventListener('pointerup', finishGesture);
    pill.addEventListener('pointercancel', finishGesture);

    // Right-click on pill also triggers Long-Press for easy desktop mouse exploration!
    pill.addEventListener('contextmenu', (e) => {
      e.preventDefault();
      DI.state.onLongPress();
    });
  }

  DI.overlay = { render, patchLive };
})();
