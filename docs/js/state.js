/* Dynamic Island v5.0.0 — Faithful State Coordinator, Timers, Media, VN Live, Smart OTP, Calendar, Alarms & Backup Engine */
(function () {
  const DI = (window.DI = window.DI || {});

  function defaultProfile() {
    return {
      idleOffsetXDp: 0, idleOffsetYDp: 10, idleWidthDp: 112, idleHeightDp: 32, idleCornerRadiusDp: 20,
      compactOffsetXDp: 0, compactOffsetYDp: 10, compactWidthDp: 196, compactHeightDp: 36,
      notifOffsetXDp: 0, notifOffsetYDp: 10, notifWidthDp: 276, notifHeightDp: 46,
      systemOffsetXDp: 0, systemOffsetYDp: 10, systemWidthDp: 216, systemHeightDp: 38,
      expandedOffsetXDp: 0, expandedOffsetYDp: 10, expandedWidthDp: 334, expandedHeightDp: 186, expandedCornerRadiusDp: 32,
      splitBubbleOnLeft: false, splitBubbleSizeDp: 34, splitBubbleGapDp: 8
    };
  }

  function defaultCalibration() {
    return {
      home: defaultProfile(),
      lock: defaultProfile(),
      springDamping: 0.96,
      springStiffness: 460
    };
  }

  function createMediaSessions() {
    const arts = DI.icons.ALBUM_ARTS;
    return [
      {
        id: 'sess_spotify',
        sourcePackage: 'com.spotify.music',
        appName: 'SPOTIFY',
        title: 'Midnight City (Pastel Extended Mix — Demo Track)',
        artist: "M83 • Hurry Up, We're Dreaming",
        albumArt: arts.midnight,
        accentColor: '#8FD3FE',
        ambientGlowColor: '#2B4A62',
        ambientSecondaryColor: '#142433',
        durationMs: 243000,
        positionMs: 14500,
        isPlaying: true,
        shuffleEnabled: true,
        loopMode: 'OFF',
        hasLikeAction: true,
        isLiked: false,
        queueTitle: 'Spotify • Play Queue',
        queueTracks: [
          { queueId: 1, title: 'Midnight City (Pastel Extended Mix)', artist: 'M83', isCurrent: true },
          { queueId: 2, title: 'Wait', artist: 'M83', isCurrent: false },
          { queueId: 3, title: 'Intro (feat. Zola Jesus)', artist: 'M83', isCurrent: false },
          { queueId: 4, title: 'Outro', artist: 'M83', isCurrent: false },
          { queueId: 5, title: 'Reunion', artist: 'M83', isCurrent: false }
        ],
        lyrics: [
          { timeMs: 0, text: 'Waiting in a car, waiting for a ride in the dark' },
          { timeMs: 8000, text: 'The night city grows, look and see her eyes, they glow' },
          { timeMs: 14000, text: 'Waiting in a car, waiting for the right time under neon twilight skies across the boulevard' },
          { timeMs: 22000, text: 'Waiting in a car, waiting for a ride in the dark' },
          { timeMs: 30000, text: 'Drinking in the lounge, following the neon signs' },
          { timeMs: 38000, text: 'Waiting for a word, looking at the milky skyline' },
          { timeMs: 46000, text: 'The city is my church, it wraps me in the sparkling twilight' },
          { timeMs: 56000, text: 'Midnight neon echoes rolling smoothly at 120Hz' }
        ]
      },
      {
        id: 'sess_ytm',
        sourcePackage: 'com.google.android.apps.youtube.music',
        appName: 'YT MUSIC',
        title: 'Blinding Lights (Synthwave Sunset Session)',
        artist: 'The Weeknd • After Hours',
        albumArt: arts.synthwave,
        accentColor: '#FFD08E',
        ambientGlowColor: '#73294E',
        ambientSecondaryColor: '#2D0F24',
        durationMs: 200000,
        positionMs: 19000,
        isPlaying: true,
        shuffleEnabled: false,
        loopMode: 'ALL',
        hasLikeAction: true,
        isLiked: true,
        queueTitle: 'YouTube Music • Up Next',
        queueTracks: [
          { queueId: 11, title: 'Blinding Lights (Synthwave Sunset)', artist: 'The Weeknd', isCurrent: true },
          { queueId: 12, title: 'Save Your Tears', artist: 'The Weeknd', isCurrent: false },
          { queueId: 13, title: 'In Your Eyes', artist: 'The Weeknd', isCurrent: false },
          { queueId: 14, title: 'After Hours', artist: 'The Weeknd', isCurrent: false }
        ],
        lyrics: [
          { timeMs: 0, text: "I've been tryna call, I've been on my own for long enough" },
          { timeMs: 12000, text: 'Maybe you can show me how to love, maybe' },
          { timeMs: 18500, text: "I said, ooh, I'm blinded by the lights — no, I can't sleep until I feel your touch" },
          { timeMs: 28000, text: "I said, ooh, I'm drowning in the night" },
          { timeMs: 37000, text: "Oh, when I'm like this, you're the one I trust" }
        ]
      },
      {
        id: 'sess_local',
        sourcePackage: 'com.spotify.music',
        appName: 'LOCAL AUDIO',
        title: 'Lecture_09_Algorithms_Review.mp3',
        artist: 'Local Audio • Grayscale App Icon Fallback',
        albumArt: null, // Explicitly null to showcase v4.3.0 Grayscale App Icon Fallback!
        accentColor: '#A6E3A1',
        ambientGlowColor: '#1E3C31',
        ambientSecondaryColor: '#0E1F19',
        durationMs: 318000,
        positionMs: 42000,
        isPlaying: true,
        shuffleEnabled: false,
        loopMode: 'ONE',
        hasLikeAction: false,
        isLiked: false,
        queueTitle: 'Local Folder Queue',
        queueTracks: [
          { queueId: 21, title: 'Lecture_09_Algorithms_Review.mp3', artist: 'CS301 Recording', isCurrent: true },
          { queueId: 22, title: 'Lecture_10_Dynamic_Programming.mp3', artist: 'CS301 Recording', isCurrent: false }
        ],
        lyrics: []
      }
    ];
  }

  function createInitialCalendarEvents() {
    const now = new Date();
    const todayIso = toIsoDate(now);
    const tomorrow = new Date(now.getTime() + 86400000);
    const tomorrowIso = toIsoDate(tomorrow);
    const plus2 = new Date(now.getTime() + 2 * 86400000);
    const nextWeekDay = new Date(now.getTime() + 7 * 86400000);

    // Anchor one event 35 minutes from now so <= 2h Next-Class Countdown Banner is ALWAYS live!
    const soonMin = Math.min(22 * 60, now.getHours() * 60 + now.getMinutes() + 35);

    return {
      googleEvents: [
        { id: 1001, title: 'Linear Algebra Seminar', location: 'Hall C2-104', dateIso: todayIso, startMin: Math.max(8 * 60, soonMin - 150), durMin: 90, colorZone: 5, isCustom: false },
        { id: 1002, title: 'Distributed Systems Lecture', location: 'Room B4-302', dateIso: todayIso, startMin: soonMin, durMin: 90, colorZone: 6, isCustom: false },
        { id: 1003, title: 'Product Sync • Android Team', location: 'Google Meet', dateIso: tomorrowIso, startMin: 10 * 60, durMin: 60, colorZone: 3, isCustom: false },
        { id: 1004, title: 'AI Lab Weekly Checkpoint', location: 'Lab A5-201', dateIso: toIsoDate(plus2), startMin: 14 * 60, durMin: 120, colorZone: 4, isCustom: false },
        { id: 1005, title: 'Capstone Architecture Demo', location: 'Auditorium 1', dateIso: toIsoDate(nextWeekDay), startMin: 9 * 60 + 30, durMin: 120, colorZone: 7, isCustom: false }
      ],
      customEvents: [
        { id: 5001, title: 'Calculus II Final Exam', location: 'Room B4-305', dateIso: tomorrowIso, startMin: 7 * 60 + 30, durMin: 90, repeat: 'NONE', colorZone: 0, isCustom: true },
        { id: 5002, title: 'German B1 Speaking Practice', location: 'Goethe Library', dateIso: toIsoDate(nextWeekDay), startMin: 15 * 60 + 30, durMin: 90, repeat: 'WEEKLY', colorZone: 1, isCustom: true }
      ]
    };
  }

  function toIsoDate(d) {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  function isoWeekNumber(date) {
    const tmp = new Date(Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()));
    const dayNum = tmp.getUTCDay() || 7;
    tmp.setUTCDate(tmp.getUTCDate() + 4 - dayNum);
    const yearStart = new Date(Date.UTC(tmp.getUTCFullYear(), 0, 1));
    return Math.ceil((((tmp - yearStart) / 86400000) + 1) / 7);
  }

  function formatMMSS(ms) {
    const sec = Math.max(0, Math.floor(ms / 1000));
    const h = Math.floor(sec / 3600);
    const m = Math.floor((sec % 3600) / 60);
    const s = sec % 60;
    if (h > 0) return `${h}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
    return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  }

  function formatMinClock(min) {
    const norm = ((min % 1440) + 1440) % 1440;
    return `${String(Math.floor(norm / 60)).padStart(2, '0')}:${String(norm % 60).padStart(2, '0')}`;
  }

  // Optional subtle Web Audio synthesizer (muted by default)
  const audio = {
    enabled: false,
    ctx: null,
    beep(freq, durMs, type, gainVal) {
      if (!this.enabled) return;
      try {
        const AC = window.AudioContext || window.webkitAudioContext;
        if (!AC) return;
        if (!this.ctx) this.ctx = new AC();
        if (this.ctx.state === 'suspended') this.ctx.resume();
        const osc = this.ctx.createOscillator();
        const g = this.ctx.createGain();
        osc.type = type || 'sine';
        osc.frequency.value = freq;
        g.gain.setValueAtTime(gainVal || 0.06, this.ctx.currentTime);
        g.gain.exponentialRampToValueAtTime(0.0001, this.ctx.currentTime + (durMs / 1000));
        osc.connect(g);
        g.connect(this.ctx.destination);
        osc.start();
        osc.stop(this.ctx.currentTime + (durMs / 1000) + 0.02);
      } catch (_) {}
    },
    nfcChime() {
      this.beep(880, 90, 'sine', 0.05);
      setTimeout(() => this.beep(1318, 150, 'sine', 0.05), 85);
    },
    voocChime() {
      this.beep(523, 80, 'triangle', 0.05);
      setTimeout(() => this.beep(659, 80, 'triangle', 0.05), 75);
      setTimeout(() => this.beep(1046, 170, 'triangle', 0.05), 150);
    },
    alarmPulse() {
      this.beep(784, 120, 'sine', 0.05);
      setTimeout(() => this.beep(988, 120, 'sine', 0.05), 140);
    }
  };

  const DEFAULT_ALLOWED_NOTIFS = [
    'com.zing.zalo', 'com.facebook.orca', 'com.google.android.apps.messaging',
    'org.telegram.messenger', 'com.instagram.android', 'com.discord',
    'com.google.android.gm', 'com.google.android.calendar',
    'com.grabtaxi.passenger', 'com.gsm.customer', 'com.shopee.vn',
    'com.mservice.momotransfer', 'com.vietinbank.ipay', 'vn.com.techcombank.bb.app'
  ];

  const DEFAULT_FLOATING_APPS = [
    'com.google.android.apps.messaging', 'com.facebook.orca',
    'com.instagram.android', 'com.ss.android.ugc.trill'
  ];

  const DEFAULT_QUICK_APPS = [
    'com.zing.zalo', 'com.facebook.orca', 'com.spotify.music', 'com.google.android.apps.maps',
    'com.android.chrome', 'com.coloros.calculator', 'com.google.android.calendar', 'com.oplus.camera'
  ];

  const DEFAULT_QUICK_CONTROLS = ['torch', 'pomodoro', 'calculator', 'banking_pause'];

  const WEATHER_PRESETS = [
    { city: 'Ho Chi Minh City', country: 'Vietnam', tempC: 28, condition: 'CLEAR_DAY' },
    { city: 'Hanoi', country: 'Vietnam', tempC: 21, condition: 'PARTLY_CLOUDY' },
    { city: 'Da Nang', country: 'Vietnam', tempC: 25, condition: 'CLEAR_DAY' },
    { city: 'Berlin', country: 'Germany', tempC: 7, condition: 'CLOUDY' },
    { city: 'Munich', country: 'Germany', tempC: 5, condition: 'RAIN' },
    { city: 'Singapore', country: 'Singapore', tempC: 30, condition: 'STORM' }
  ];

  const calSeed = createInitialCalendarEvents();

  const store = {
    // Preview Environment State
    viewport: 'full', // 'full' | 'top'
    phoneScreenMode: 'app', // 'app' (default v5.0.0 Liquid Glass UI!) | 'wallpaper' (fullScreen.jpg) | 'cleanWall' (wallpaper.jpg) | 'bank' | 'game'
    appTab: 0, // 0=Home, 1=Features, 2=Style, 3=System
    styleSubTab: 0, // 0=Home, 1=Lock, 2=Motion
    styleOpenCards: new Set([0]),
    studioTab: 'showcase', // 'showcase' | 'theme' | 'gestures'
    qsShadeOpen: false,
    activeDialog: null, // null | 'calendarAdd' | 'alarmManager' | 'onboarding' | 'quickControls' | 'quickApps' | 'allowedNotifs' | 'floatingApps' | 'appRules' | 'weatherCity' | 'customPomo' | 'uninstall'
    dialogMeta: {},
    customColorOverrides: null, // null or { z1..z9 }
    showAdbCommands: false,
    showZoneMap: false,
    onboardingStep: 0,
    lastGestureLabel: 'Ready — Tap, Long-Press, or Swipe Island',
    toastMsg: '',
    toastTimer: null,

    // Core Island Preferences (matches IslandPreferences in IslandModels.kt 1:1)
    prefs: {
      masterEnabled: true,
      overlayHostMode: 0, // 0 = BANKING_SAFE, 1 = FULL_ACCESSIBILITY
      bankingAutoResumeMinutes: 5,
      appLanguage: 'vi',
      appThemeMode: 0, // 0=DARK, 1=LIGHT, 2=SYSTEM
      appColorPack: 'CATPPUCCIN',
      appFontPreset: 'BE_VIETNAM_PRO',
      powerMode: 0, // 0=ECO, 1=BALANCED, 2=SMOOTH
      expandedAutoCollapseSec: 15,
      alwaysOnPill: true,
      showNetworkSpeedOnIdlePill: true,
      idlePillInfoMode: 0, // 0=NET, 1=WEATHER, 2=CLOCK
      quickControlSlots: [...DEFAULT_QUICK_CONTROLS],
      chargeLimitAlertPct: 85,
      weatherEnabled: true,
      weatherUseDeviceLocation: true,
      weatherCityName: 'Ho Chi Minh City',
      pomodoroFocusMin: 25,
      pomodoroBreakMin: 5,
      pomodoroFocusMuteEnabled: true,
      dailyFocusSessions: 2,
      dailyFocusMinutes: 50,
      quickStudyPinText: 'Euler: e^(iπ) + 1 = 0 • Room B4-302',
      quickStudyPinEnabled: true,
      customCalendarEvents: calSeed.customEvents,
      customAlarms: [
        { id: 9001, label: 'Morning Exam Prep', hour: 6, minute: 30, repeatDaysMask: 0b0011111, ringtoneTitle: 'ColorOS Morning Breeze', vibrate: true, enabled: true },
        { id: 9002, label: 'Bus T10 Commute', hour: 7, minute: 15, repeatDaysMask: 0, ringtoneTitle: 'Gentle Chimes', vibrate: true, enabled: false }
      ],
      onboardingCompleted: true,
      adaptiveGlowEnabled: true,
      ambientAlbumGlowEnabled: true,
      ambientGlowIntensity: 1.0,
      marqueeSpeedDp: 34,
      lyricsTwoLineMode: true,
      superVoocEffectEnabled: true,
      unlockEffectEnabled: true,
      walletEffectEnabled: true,
      privacyIndicatorsEnabled: true,
      ghostModeEnabled: false,
      iosGestureMode: false,
      hideInLandscape: true,
      maskSensitiveOnLockscreen: true,
      notificationsEnabled: true,
      notificationAllowlistOnly: true,
      allowedNotificationPackages: new Set(DEFAULT_ALLOWED_NOTIFS),
      floatingWindowNotificationsEnabled: true,
      floatingWindowPackages: new Set(DEFAULT_FLOATING_APPS),
      callsEnabled: true,
      liveActivitiesEnabled: true,
      vnLiveActivitiesEnabled: true,
      smartOtpCopyEnabled: true,
      bankingAutomationEnabled: true,
      bankingAutomationToken: 'DI8X4K2Q',
      alarmSaveToSystemClock: true,
      splitIslandEnabled: true,
      suppressNativeHeadsUp: false,
      hiddenInAppPackages: new Set(['com.tencent.ig']),
      mutedNotificationPackages: new Set(['com.shopee.vn']),
      sensitiveNotificationPackages: new Set(['com.vietinbank.ipay']),
      quickLaunchPackages: [...DEFAULT_QUICK_APPS],
      torchStrengthLevel: 3,
      calibration: defaultCalibration()
    },

    // Simulated Android Permissions Snapshot
    perms: {
      overlay: true,
      accessibility: false,
      notification: true,
      battery: true,
      bluetooth: true,
      writeSettings: true,
      calendar: true,
      location: true,
      usageAccess: true,
      writeSecure: false,
      devModeEnabled: false,
      usbDebuggingEnabled: false,
      fingerprintSoundDisabled: true
    },

    // Live Coordinator Runtime State
    runtime: {
      isLocked: false,
      isLandscape: false,
      foregroundPackage: null,
      isBankingPaused: false,
      bankingResumeRemainingSec: 0,
      batteryPct: 85,
      isCharging: true,
      volumeFrac: 0.72,
      lastNonZeroVol: 0.72,
      brightnessFrac: 0.88,
      isAutoBrightness: false,
      isTorchOn: false,
      torchLevel: 3,
      torchMaxLevel: 4,
      isCameraInUse: false,
      isMicInUse: false,
      netSpeedLabel: '1.8 MB/s',
      connectedEarbuds: { deviceName: 'OPPO Enco Air4 Pro', batteryPct: 92, isConnected: true },
      weather: { tempC: 28, condition: 'CLEAR_DAY', locationLabel: 'Ho Chi Minh City' },
      googleEvents: calSeed.googleEvents,
      calendarWeekMode: false,
      calendarWeekOffset: 0,
      lyricsCacheCount: 14,
      lyricsCacheKb: 72,
      // Media multi-session state
      mediaSessions: createMediaSessions(),
      selectedSessionIdx: 0,
      isLyricsEnabled: false,
      isQueueOpen: false,
      isSleepTimerMenuOpen: false,
      lyricsOffsetMs: 0,
      sleepTimerMode: 'OFF', // 'OFF' | 'END_OF_TRACK' | '15' | '30' | '45'
      sleepTimerRemainingMs: 0,
      // Active items pool by key
      activeItems: {}, // media, timer, call, alarm, nav, download
      transientItem: null,
      transientExpireAt: 0,
      isExpanded: false,
      isQuickActionsOpen: false,
      quickActionsPage: 0,
      panelTransitionDir: 0,
      preferredPrimaryId: null,
      minimizedSingleToBubbleId: null,
      snoozedMediaId: null,
      isReplyInputOpen: false,
      isEditingStudyPin: false,
      lastInteractionMs: Date.now(),
      walletDemoIdx: 0,
      navDirIdx: 0,
      downloadInterval: null,
      alarmBeepTick: 0
    },

    listeners: new Set(),

    subscribe(fn) {
      this.listeners.add(fn);
    },

    emit(kind) {
      this.listeners.forEach(fn => fn(kind || 'all'));
    },

    showToast(msg) {
      this.toastMsg = msg;
      clearTimeout(this.toastTimer);
      this.toastTimer = setTimeout(() => {
        this.toastMsg = '';
        this.emit('toast');
      }, 2600);
      this.emit('toast');
    },

    // Resolve effective Quick Control 4 slots (auto-adapts Banking-Safe vs Full Mode exactly like IslandModels.kt!)
    getEffectiveQuickControlSlots() {
      const acc = this.perms.accessibility;
      const reqAcc = new Set(['screenshot', 'lock_screen']);
      const result = [];
      for (const key of this.prefs.quickControlSlots) {
        if (result.length >= 4) break;
        if (!result.includes(key) && (!reqAcc.has(key) || acc)) result.push(key);
      }
      const fallbacks = ['torch', 'pomodoro', 'calculator', 'banking_pause', 'timer_5m', 'sleep_timer'];
      for (const fb of fallbacks) {
        if (result.length >= 4) break;
        if (!result.includes(fb)) result.push(fb);
      }
      return result.slice(0, 4);
    },

    // Priority ranking matching IslandStateCoordinator.recomputeState()
    computeDisplay() {
      const p = this.prefs;
      const r = this.runtime;

      const isHiddenByLandscape = r.isLandscape && p.hideInLandscape;
      const isHiddenByApp = r.foregroundPackage && p.hiddenInAppPackages.has(r.foregroundPackage);
      const isHiddenByLockMode = r.isLocked && p.overlayHostMode === 0 && !this.perms.accessibility;

      if (!p.masterEnabled || r.isBankingPaused) {
        return { displayMode: 'HIDDEN', primary: null, secondary: null, reason: r.isBankingPaused ? 'BANKING_PAUSED (removeView)' : 'MASTER_OFF' };
      }

      const items = Object.values(r.activeItems).filter(it => {
        if (!it) return false;
        if (it.type === 'media' && r.snoozedMediaId === it.id) return false;
        return true;
      });
      items.sort((a, b) => a.priority - b.priority);

      const hasRingingP0 = items.some(it => (it.type === 'call' && !it.isOngoing) || it.type === 'alarm');

      if ((isHiddenByLandscape || isHiddenByApp) && !hasRingingP0) {
        return { displayMode: 'HIDDEN', primary: null, secondary: null, reason: isHiddenByLandscape ? 'LANDSCAPE_AUTO_HIDE' : 'APP_BLACKLIST_HIDE' };
      }

      if (isHiddenByLockMode && !hasRingingP0) {
        return { displayMode: 'HIDDEN', primary: null, secondary: null, reason: 'BANKING_SAFE_NO_LOCKSCREEN' };
      }

      // Priority 0: Ringing Alarm always dominates!
      const ringingAlarm = items.find(it => it.type === 'alarm');
      if (ringingAlarm) {
        return {
          displayMode: r.isExpanded ? 'EXPANDED' : 'COMPACT_SINGLE',
          primary: ringingAlarm,
          secondary: null,
          reason: 'P0_ALARM_RINGING'
        };
      }

      // Quick Actions Panel
      if (r.isExpanded && r.isQuickActionsOpen) {
        return {
          displayMode: 'EXPANDED',
          primary: { id: 'quick_actions', type: 'quick_actions', priority: 4, pageIndex: r.quickActionsPage, isTorchOn: r.isTorchOn },
          secondary: null,
          reason: `EXPANDED_QUICK_PAGE_${r.quickActionsPage}`
        };
      }

      // Transient alert (P1) — unless blocked or superseded by expanded
      if (r.transientItem) {
        if (r.isExpanded) {
          return { displayMode: 'EXPANDED', primary: r.transientItem, secondary: null, reason: 'EXPANDED_TRANSIENT' };
        }
        return { displayMode: 'TRANSIENT_ALERT', primary: r.transientItem, secondary: null, reason: 'P1_TRANSIENT' };
      }

      // Expanded persistent item
      if (r.isExpanded && items.length > 0) {
        const chosen = items.find(it => it.id === r.preferredPrimaryId) || items[0];
        return { displayMode: 'EXPANDED', primary: chosen, secondary: null, reason: 'EXPANDED_' + chosen.type.toUpperCase() };
      }

      // Minimized single activity into Split Bubble beside Idle Pill
      if (p.splitIslandEnabled && r.minimizedSingleToBubbleId) {
        const minItem = items.find(it => it.id === r.minimizedSingleToBubbleId);
        if (minItem) {
          return { displayMode: 'SPLIT_DUAL', primary: null, secondary: minItem, reason: 'MINIMIZED_TO_BUBBLE' };
        }
      }

      // Split Dual (2+ persistent items when splitIslandEnabled)
      if (p.splitIslandEnabled && items.length >= 2) {
        let primary = items.find(it => it.id === r.preferredPrimaryId) || items[0];
        let secondary = items.find(it => it.id !== primary.id);
        return { displayMode: 'SPLIT_DUAL', primary, secondary, reason: 'SPLIT_DUAL_MULTITASK' };
      }

      // Compact Single
      if (items.length >= 1) {
        return { displayMode: 'COMPACT_SINGLE', primary: items[0], secondary: null, reason: 'COMPACT_' + items[0].type.toUpperCase() };
      }

      // Idle Pill / Privacy Dots
      const showPrivacy = p.privacyIndicatorsEnabled && (r.isCameraInUse || r.isMicInUse);
      if (p.alwaysOnPill || showPrivacy) {
        return { displayMode: 'ALWAYS_ON_PILL', primary: null, secondary: null, reason: showPrivacy ? 'IDLE_PRIVACY_DOTS' : 'IDLE_PILL' };
      }

      return { displayMode: 'HIDDEN', primary: null, secondary: null, reason: 'IDLE_HIDDEN' };
    },

    // --- Actions & Demo Triggers ---
    notifyInteraction() {
      this.runtime.lastInteractionMs = Date.now();
    },

    postTransient(item, durationMs) {
      // Check Pomodoro Focus Mute (blocks notifications on Island, keeps P0 calls!)
      const activeTimer = this.runtime.activeItems.timer;
      if (item.type === 'notification' && activeTimer && activeTimer.isPomodoro && activeTimer.focusMuteActive) {
        activeTimer.mutedNotifCount = (activeTimer.mutedNotifCount || 0) + 1;
        this.showToast(`Focus Mute blocked "${item.senderTitle}" (${activeTimer.mutedNotifCount} saved in Android shade)`);
        this.emit('all');
        return;
      }
      this.runtime.isQuickActionsOpen = false;
      this.runtime.isReplyInputOpen = false;
      this.runtime.transientItem = item;
      this.runtime.transientExpireAt = Date.now() + (durationMs || 5200);
      this.runtime.isExpanded = false;
      this.notifyInteraction();
      this.emit('all');
    },

    collapse(force) {
      const r = this.runtime;
      r.isExpanded = false;
      r.isQuickActionsOpen = false;
      r.isReplyInputOpen = false;
      r.isEditingStudyPin = false;
      r.isLyricsEnabled = false;
      r.isQueueOpen = false;
      r.isSleepTimerMenuOpen = false;
      r.panelTransitionDir = 0;
      if (force && r.transientItem) {
        r.transientItem = null;
        r.transientExpireAt = 0;
      }
      this.emit('all');
    },

    openQuickActions(page, dirHint) {
      const r = this.runtime;
      r.transientItem = null;
      r.transientExpireAt = 0;
      r.isLyricsEnabled = false;
      r.isQueueOpen = false;
      r.isSleepTimerMenuOpen = false;
      r.isQuickActionsOpen = true;
      r.quickActionsPage = Math.max(0, Math.min(2, page || 0));
      r.panelTransitionDir = dirHint || 0;
      r.isExpanded = true;
      this.notifyInteraction();
      this.emit('all');
    },

    setQuickActionsPage(page, dirHint) {
      const r = this.runtime;
      const target = Math.max(0, Math.min(2, page));
      r.panelTransitionDir = dirHint !== undefined ? dirHint : (target >= r.quickActionsPage ? 1 : -1);
      r.quickActionsPage = target;
      r.isQuickActionsOpen = true;
      r.isExpanded = true;
      this.notifyInteraction();
      this.emit('all');
    },

    // --- Gesture Handlers (Exact port of IslandStateCoordinator.kt) ---
    onShortTap() {
      const d = this.computeDisplay();
      const s = DI.i18n.t(this.prefs.appLanguage);
      this.lastGestureLabel = this.prefs.iosGestureMode ? 'Tap (iOS Mode → Open App)' : 'Tap → Expand / Quick Panel';
      if (d.displayMode === 'HIDDEN' || d.displayMode === 'ALWAYS_ON_PILL' || (d.displayMode === 'SPLIT_DUAL' && !d.primary)) {
        if (this.prefs.iosGestureMode) {
          this.openCompanionApp();
        } else {
          this.openQuickActions(0);
        }
        return;
      }
      if (d.displayMode === 'EXPANDED') {
        this.notifyInteraction();
        this.emit('telemetry');
        return;
      }
      if (d.primary && (d.primary.type === 'unlock' || d.primary.type === 'ringer')) {
        this.runtime.transientItem = null;
        this.openQuickActions(0);
        return;
      }
      if (this.prefs.iosGestureMode) {
        this.showToast(`iOS Tap → Opened ${d.primary?.appName || 'App'}`);
        this.collapse(true);
      } else {
        this.runtime.isExpanded = true;
        this.runtime.transientExpireAt = 0; // hold open while viewing
        this.notifyInteraction();
        this.emit('all');
      }
    },

    onLongPress() {
      const d = this.computeDisplay();
      this.lastGestureLabel = this.prefs.iosGestureMode ? 'Long Press (iOS Mode → Expand)' : 'Long Press → Open Source App / Settings';
      if (d.displayMode === 'HIDDEN' || d.displayMode === 'ALWAYS_ON_PILL' || (d.displayMode === 'SPLIT_DUAL' && !d.primary)) {
        if (this.prefs.iosGestureMode) {
          this.openQuickActions(0);
        } else {
          this.openCompanionApp();
        }
        return;
      }
      if (this.prefs.iosGestureMode) {
        this.runtime.isExpanded = true;
        this.runtime.transientExpireAt = 0;
        this.notifyInteraction();
        this.emit('all');
      } else {
        this.showToast(`Long Press → Launched ${d.primary?.appName || 'Dynamic Island Settings'}`);
        this.openCompanionApp();
        this.collapse(true);
      }
    },

    onSwipeDown() {
      const d = this.computeDisplay();
      this.lastGestureLabel = 'Swipe Down → Expand Panel';
      if (d.displayMode !== 'EXPANDED') {
        if (!d.primary || d.primary.type === 'unlock' || d.primary.type === 'ringer') {
          this.openQuickActions(0);
        } else {
          this.runtime.isExpanded = true;
          this.runtime.transientExpireAt = 0;
          this.notifyInteraction();
          this.emit('all');
        }
      }
    },

    onSwipeUp() {
      this.lastGestureLabel = 'Swipe Up → Collapse';
      this.collapse(true);
    },

    onHorizontalSwipe(deltaX) {
      const d = this.computeDisplay();
      const r = this.runtime;
      const forward = deltaX < 0;
      this.lastGestureLabel = forward ? 'Swipe Left → Next / Dismiss' : 'Swipe Right → Prev / Dismiss';

      // Restore snoozed media or minimized bubble
      if (d.displayMode === 'ALWAYS_ON_PILL' || d.displayMode === 'HIDDEN') {
        if (r.snoozedMediaId) {
          r.snoozedMediaId = null;
          this.emit('all');
        }
        return;
      }
      if (d.displayMode === 'SPLIT_DUAL' && !d.primary && d.secondary) {
        r.minimizedSingleToBubbleId = null;
        this.emit('all');
        return;
      }

      // Ringing Alarm -> Swipe Left or Right dismisses immediately!
      if (d.primary && d.primary.type === 'alarm') {
        this.dismissRingingAlarm();
        return;
      }

      // Expanded Notification -> Swipe Left or Right dismisses completely!
      if (d.displayMode === 'EXPANDED' && d.primary && d.primary.type === 'notification') {
        r.transientItem = null;
        r.isExpanded = false;
        r.isReplyInputOpen = false;
        this.showToast('Notification dismissed via horizontal swipe');
        this.emit('all');
        return;
      }

      const hasCall = !!r.activeItems.call;
      const hasMedia = !!r.activeItems.media;

      // Inside 3-Page Quick Actions panel -> circular carousel!
      if (r.isExpanded && r.isQuickActionsOpen) {
        if (forward) {
          if (r.quickActionsPage === 0) this.setQuickActionsPage(1, 1);
          else if (r.quickActionsPage === 1) this.setQuickActionsPage(2, 1);
          else if (hasCall) this.returnToExpandedItem('call', 1);
          else if (hasMedia) this.returnToExpandedItem('media', 1);
          else this.setQuickActionsPage(0, 1);
        } else {
          if (r.quickActionsPage === 2) this.setQuickActionsPage(1, -1);
          else if (r.quickActionsPage === 1) this.setQuickActionsPage(0, -1);
          else if (hasCall) this.returnToExpandedItem('call', -1);
          else if (hasMedia) this.returnToExpandedItem('media', -1);
          else this.setQuickActionsPage(2, -1);
        }
        return;
      }

      // Inside Expanded Media / Ongoing Call -> circular carousel into Quick Panel!
      if (d.displayMode === 'EXPANDED' && d.primary && (d.primary.type === 'media' || (d.primary.type === 'call' && d.primary.isOngoing))) {
        this.openQuickActions(forward ? 0 : 2, forward ? 1 : -1);
        return;
      }

      // Split Dual compact -> swap activities!
      if (d.displayMode === 'SPLIT_DUAL' && d.primary && d.secondary) {
        r.preferredPrimaryId = d.secondary.id;
        this.showToast('Swapped Split Island primary & bubble');
        this.emit('all');
        return;
      }

      // Transient -> dismiss
      if (r.transientItem) {
        r.transientItem = null;
        r.isExpanded = false;
        this.emit('all');
        return;
      }

      // Single compact -> minimize to detached bubble if Split enabled!
      if (d.primary && this.prefs.splitIslandEnabled && ['media', 'timer', 'call', 'nav', 'download', 'vn_live'].includes(d.primary.type)) {
        r.minimizedSingleToBubbleId = d.primary.id;
        r.isExpanded = false;
        this.showToast('Minimized to Split Bubble (swipe or tap bubble to restore)');
        this.emit('all');
        return;
      }

      this.collapse(true);
    },

    onSecondaryBubbleTap() {
      const d = this.computeDisplay();
      if (!d.secondary) return;
      this.lastGestureLabel = 'Tap Split Bubble → Promote & Expand';
      this.runtime.minimizedSingleToBubbleId = null;
      this.runtime.preferredPrimaryId = d.secondary.id;
      this.runtime.isQuickActionsOpen = false;
      this.runtime.isExpanded = true;
      this.notifyInteraction();
      this.emit('all');
    },

    returnToExpandedItem(key, dir) {
      const item = this.runtime.activeItems[key];
      if (!item) return;
      this.runtime.snoozedMediaId = null;
      this.runtime.minimizedSingleToBubbleId = null;
      this.runtime.isQuickActionsOpen = false;
      this.runtime.preferredPrimaryId = item.id;
      this.runtime.panelTransitionDir = dir || -1;
      this.runtime.isExpanded = true;
      this.notifyInteraction();
      this.emit('all');
    },

    // --- Media Studio Triggers ---
    ensureMedia(sessionIdx, expandNow) {
      const r = this.runtime;
      if (typeof sessionIdx === 'number') r.selectedSessionIdx = sessionIdx;
      const sess = r.mediaSessions[r.selectedSessionIdx];
      r.snoozedMediaId = null;
      r.minimizedSingleToBubbleId = null;
      r.transientItem = null;
      r.isQuickActionsOpen = false;
      r.activeItems.media = { ...sess, type: 'media', priority: 3, id: 'media_active' };
      r.preferredPrimaryId = 'media_active';
      if (expandNow) r.isExpanded = true;
      this.notifyInteraction();
      this.emit('all');
    },

    toggleDemoMedia() {
      if (this.runtime.activeItems.media) {
        this.closeActiveMediaPlayer();
      } else {
        this.ensureMedia(this.runtime.selectedSessionIdx, false);
      }
    },

    cycleMediaSession() {
      const r = this.runtime;
      r.selectedSessionIdx = (r.selectedSessionIdx + 1) % r.mediaSessions.length;
      r.lyricsOffsetMs = 0;
      this.ensureMedia(r.selectedSessionIdx, r.isExpanded);
      this.showToast(`Switched audio session → ${r.mediaSessions[r.selectedSessionIdx].appName}`);
    },

    closeActiveMediaPlayer() {
      delete this.runtime.activeItems.media;
      this.runtime.isLyricsEnabled = false;
      this.runtime.isQueueOpen = false;
      this.runtime.isSleepTimerMenuOpen = false;
      this.runtime.sleepTimerMode = 'OFF';
      this.runtime.sleepTimerRemainingMs = 0;
      if (this.computeDisplay().displayMode === 'EXPANDED' && !this.runtime.isQuickActionsOpen) {
        this.runtime.isExpanded = false;
      }
      this.showToast('Media Player stopped & dismissed');
      this.emit('all');
    },

    toggleMediaPlayPause() {
      const m = this.runtime.activeItems.media;
      if (!m) return;
      m.isPlaying = !m.isPlaying;
      this.runtime.mediaSessions[this.runtime.selectedSessionIdx].isPlaying = m.isPlaying;
      this.notifyInteraction();
      this.emit('all');
    },

    skipMediaTrack(dir) {
      const m = this.runtime.activeItems.media;
      if (!m) return;
      const tracks = m.queueTracks;
      if (tracks && tracks.length > 1) {
        const curIdx = Math.max(0, tracks.findIndex(t => t.isCurrent));
        const nextIdx = (curIdx + dir + tracks.length) % tracks.length;
        this.selectQueueTrack(tracks[nextIdx].queueId);
      } else {
        m.positionMs = 0;
        this.emit('all');
      }
    },

    selectQueueTrack(queueId) {
      const m = this.runtime.activeItems.media;
      if (!m || !m.queueTracks) return;
      m.queueTracks.forEach(tr => { tr.isCurrent = tr.queueId === queueId; });
      const sel = m.queueTracks.find(tr => tr.isCurrent);
      if (sel) {
        m.title = sel.title;
        m.artist = sel.artist;
        m.positionMs = 6000;
        m.isPlaying = true;
      }
      this.notifyInteraction();
      this.emit('all');
    },

    toggleMediaShuffle() {
      const m = this.runtime.activeItems.media;
      if (!m) return;
      m.shuffleEnabled = !m.shuffleEnabled;
      this.notifyInteraction();
      this.emit('all');
    },

    cycleMediaLoop() {
      const m = this.runtime.activeItems.media;
      if (!m) return;
      m.loopMode = m.loopMode === 'OFF' ? 'ONE' : (m.loopMode === 'ONE' ? 'ALL' : 'OFF');
      this.notifyInteraction();
      this.emit('all');
    },

    toggleMediaLike() {
      const m = this.runtime.activeItems.media;
      if (!m) return;
      m.isLiked = !m.isLiked;
      this.showToast(m.isLiked ? 'Added to Liked Songs ♥' : 'Removed from Liked Songs');
      this.notifyInteraction();
      this.emit('all');
    },

    toggleMediaDrawer(drawer) {
      const r = this.runtime;
      if (drawer === 'lyrics') {
        r.isLyricsEnabled = !r.isLyricsEnabled;
        if (r.isLyricsEnabled) { r.isQueueOpen = false; r.isSleepTimerMenuOpen = false; }
      } else if (drawer === 'queue') {
        r.isQueueOpen = !r.isQueueOpen;
        if (r.isQueueOpen) { r.isLyricsEnabled = false; r.isSleepTimerMenuOpen = false; }
      } else if (drawer === 'sleep') {
        r.isSleepTimerMenuOpen = !r.isSleepTimerMenuOpen;
        if (r.isSleepTimerMenuOpen) { r.isLyricsEnabled = false; r.isQueueOpen = false; }
      }
      this.notifyInteraction();
      this.emit('all');
    },

    setSleepTimer(mode) {
      const r = this.runtime;
      r.sleepTimerMode = mode;
      if (mode === 'OFF') r.sleepTimerRemainingMs = 0;
      else if (mode === 'END_OF_TRACK') {
        const m = r.activeItems.media;
        r.sleepTimerRemainingMs = m ? Math.max(8000, m.durationMs - m.positionMs) : 25000;
      } else {
        r.sleepTimerRemainingMs = parseInt(mode, 10) * 60000;
      }
      this.showToast(mode === 'OFF' ? 'Sleep Timer off' : `Sleep Timer set (${mode === 'END_OF_TRACK' ? 'End of track' : mode + 'm'} • 5s fade-out)`);
      this.notifyInteraction();
      this.emit('all');
    },

    // --- Calls & Alarm Triggers (P0) ---
    triggerCall(incoming, expandNow) {
      const s = DI.i18n.t(this.prefs.appLanguage);
      this.runtime.transientItem = null;
      this.runtime.isQuickActionsOpen = false;
      if (incoming) {
        this.postTransient({
          id: 'call_incoming', type: 'call', priority: 0,
          appName: 'Phone • VoLTE', callerName: 'Minh Anh',
          statusText: s.incomingCallStatus, isOngoing: false,
          hasAnswerAction: true, hasDeclineAction: true, isMuted: false,
          startTimeMs: Date.now()
        }, 12000);
        if (expandNow) {
          this.runtime.isExpanded = true;
          this.runtime.transientExpireAt = 0;
          this.emit('all');
        }
      } else {
        this.runtime.activeItems.call = {
          id: 'call_active', type: 'call', priority: 0,
          appName: 'Google Meet', callerName: 'Product Sync • 4 joined',
          statusText: s.tapToReturnCall, isOngoing: true,
          hasAnswerAction: false, hasDeclineAction: true, isMuted: false,
          startTimeMs: Date.now() - 142000
        };
        this.runtime.preferredPrimaryId = 'call_active';
        if (expandNow) this.runtime.isExpanded = true;
        this.emit('all');
      }
    },

    toggleDemoCall() {
      if (this.runtime.activeItems.call) {
        delete this.runtime.activeItems.call;
        this.runtime.isExpanded = false;
        this.emit('all');
      } else {
        this.triggerCall(false, false);
      }
    },

    answerCall() {
      const tCall = this.runtime.transientItem;
      if (tCall && tCall.type === 'call') {
        this.runtime.transientItem = null;
        this.runtime.activeItems.call = {
          ...tCall, id: 'call_active', isOngoing: true, hasAnswerAction: false,
          statusText: DI.i18n.t(this.prefs.appLanguage).tapToReturnCall,
          startTimeMs: Date.now()
        };
        this.runtime.preferredPrimaryId = 'call_active';
        this.showToast('Call answered');
        this.emit('all');
      }
    },

    declineCall() {
      if (this.runtime.transientItem?.type === 'call') this.runtime.transientItem = null;
      delete this.runtime.activeItems.call;
      this.runtime.isExpanded = false;
      this.showToast('Call ended');
      this.emit('all');
    },

    toggleCallMute() {
      const c = this.runtime.activeItems.call;
      if (!c) return;
      c.isMuted = !c.isMuted;
      this.notifyInteraction();
      this.emit('all');
    },

    triggerAlarmRinging(customAlarm) {
      const a = customAlarm || this.prefs.customAlarms[0] || { id: 9999, label: 'Morning Exam Prep', hour: 6, minute: 30 };
      const timeText = `${String(a.hour).padStart(2, '0')}:${String(a.minute).padStart(2, '0')}`;
      this.runtime.transientItem = null;
      this.runtime.isQuickActionsOpen = false;
      this.runtime.activeItems.alarm = {
        id: 'alarm_ringing', type: 'alarm', priority: 0,
        alarmId: a.id, label: a.label || DI.i18n.t(this.prefs.appLanguage).alarmDefaultLabel,
        timeText
      };
      this.runtime.isExpanded = true;
      audio.alarmPulse();
      this.emit('all');
    },

    snoozeRingingAlarm() {
      delete this.runtime.activeItems.alarm;
      this.runtime.isExpanded = false;
      this.showToast('Alarm snoozed for 5 minutes');
      this.emit('all');
    },

    dismissRingingAlarm() {
      delete this.runtime.activeItems.alarm;
      this.runtime.isExpanded = false;
      this.showToast('Alarm dismissed');
      this.emit('all');
    },

    // --- Notifications ---
    triggerNotification(variant, expandNow) {
      // variant: 'normal' | 'lockscreen' | 'applock'
      if (variant === 'lockscreen') {
        this.runtime.isLocked = true;
        this.prefs.overlayHostMode = 1;
        this.perms.accessibility = true;
      }
      const isAppLock = variant === 'applock';
      const pkg = isAppLock ? 'com.vietinbank.ipay' : 'com.facebook.orca';
      const item = {
        id: 'notif_' + Date.now(),
        type: 'notification',
        priority: 1,
        sourcePackage: pkg,
        appName: isAppLock ? 'VietinBank iPay' : 'Messenger',
        senderTitle: isAppLock ? 'OTP Verification' : 'Alex Chen',
        messageText: isAppLock
          ? 'Your OTP code is 849201. Do not share with anyone.'
          : 'Tap to open Messenger in ColorOS Floating Window or reply directly!',
        isSensitive: true,
        forceMaskAlways: isAppLock || this.prefs.sensitiveNotificationPackages.has(pkg),
        canDirectReply: !isAppLock
      };
      this.postTransient(item, 9000);
      if (expandNow && this.runtime.transientItem) {
        this.runtime.isExpanded = true;
        this.runtime.transientExpireAt = 0;
        this.emit('all');
      }
    },

    triggerSmartOtp(expandNow) {
      const code = String(Math.floor(100000 + Math.random() * 900000));
      const item = {
        id: 'notif_otp_' + Date.now(),
        type: 'notification',
        priority: 1,
        sourcePackage: 'com.google.android.apps.messaging',
        appName: 'SMS • VietinBank',
        senderTitle: 'VietinBank OTP',
        messageText: this.prefs.appLanguage === 'vi'
          ? `Mã OTP xác thực giao dịch là ${code}. Hiệu lực trong 2 phút, không chia sẻ.`
          : `Your transaction OTP code is ${code}. Valid for 2 minutes. Do not share.`,
        otpCode: code,
        isSensitive: false,
        forceMaskAlways: false,
        canDirectReply: false
      };
      this.prefs.smartOtpCopyEnabled = true;
      this.postTransient(item, 10000);
      if (expandNow && this.runtime.transientItem) {
        this.runtime.isExpanded = true;
        this.runtime.transientExpireAt = 0;
        this.emit('all');
      }
    },

    triggerVnLiveActivity(kind, expandNow) {
      const presets = {
        grab: {
          id: 'live_vn_grab', kind: 'grab', sourcePackage: 'com.grabtaxi.passenger',
          appName: 'GrabCar 4 chỗ', iconName: 'car', brandColor: '#00B14F',
          plate: '51G-123.45', driver: 'Nguyễn Văn Minh • Toyota Vios',
          status: this.prefs.appLanguage === 'vi' ? 'Tài xế đang tới điểm đón' : 'Driver is arriving at pickup',
          etaText: this.prefs.appLanguage === 'vi' ? '4 phút' : '4 min',
          progress: 68
        },
        xanhsm: {
          id: 'live_vn_xanhsm', kind: 'xanhsm', sourcePackage: 'com.gsm.customer',
          appName: 'Xanh SM Taxi', iconName: 'car', brandColor: '#00BFA5',
          plate: '51K-889.20', driver: 'Trần Hoàng Phúc • VinFast VF e34',
          status: this.prefs.appLanguage === 'vi' ? 'Đang trên đường tới ĐH Bách Khoa' : 'En route to destination',
          etaText: this.prefs.appLanguage === 'vi' ? '3 phút' : '3 min',
          progress: 82
        },
        shopeefood: {
          id: 'live_vn_shopeefood', kind: 'shopeefood', sourcePackage: 'com.foody.vn',
          appName: 'ShopeeFood', iconName: 'delivery', brandColor: '#EE4D2D',
          plate: 'Đang giao', driver: 'Phúc Long Coffee & Tea • Tài xế 800m',
          status: this.prefs.appLanguage === 'vi' ? 'Shipper đang giao tới cổng chính' : 'Courier approaching drop-off',
          etaText: this.prefs.appLanguage === 'vi' ? '7 phút' : '7 min',
          progress: 74
        }
      };
      const pick = presets[kind] || presets.grab;
      this.prefs.vnLiveActivitiesEnabled = true;
      this.runtime.transientItem = null;
      this.runtime.isQuickActionsOpen = false;
      this.runtime.activeItems.vn_live = { ...pick, type: 'vn_live', priority: 2 };
      this.runtime.preferredPrimaryId = pick.id;
      this.runtime.isExpanded = !!expandNow;
      this.notifyInteraction();
      this.emit('all');
    },

    // --- Live Activities (P2): Pomodoro, Timer, Stopwatch, Recorder, Maps, Download/Upload ---
    startPomodoro(focusMin, breakMin, phase) {
      const s = DI.i18n.t(this.prefs.appLanguage);
      const isBreak = phase === 'break';
      const mins = isBreak ? (breakMin || this.prefs.pomodoroBreakMin) : (focusMin || this.prefs.pomodoroFocusMin);
      this.runtime.transientItem = null;
      this.runtime.isQuickActionsOpen = false;
      this.runtime.activeItems.timer = {
        id: 'live_timer_internal', type: 'timer', priority: 2,
        kind: isBreak ? 'POMODORO_BREAK' : 'POMODORO_FOCUS',
        isPomodoro: true,
        label: isBreak ? s.pomodoroBreakTitle(1) : s.pomodoroFocusTitle(1),
        totalDurationMs: mins * 60000,
        remainingOrElapsedMs: mins * 60000,
        isRunning: true,
        pomodoroCycle: 1,
        pomodoroFocusMin: focusMin || this.prefs.pomodoroFocusMin,
        pomodoroBreakMin: breakMin || this.prefs.pomodoroBreakMin,
        focusMuteActive: !isBreak && this.prefs.pomodoroFocusMuteEnabled,
        mutedNotifCount: 0
      };
      this.runtime.preferredPrimaryId = 'live_timer_internal';
      this.emit('all');
    },

    startTimer(kind, minutes) {
      this.runtime.transientItem = null;
      this.runtime.isQuickActionsOpen = false;
      const mins = minutes || 5;
      const labels = { COUNTDOWN: `Timer ${mins}m`, STOPWATCH: 'Stopwatch', RECORDER: 'Voice Recorder' };
      this.runtime.activeItems.timer = {
        id: 'live_timer_internal', type: 'timer', priority: 2,
        kind: kind || 'COUNTDOWN',
        isPomodoro: false,
        label: labels[kind] || 'Timer',
        totalDurationMs: kind === 'COUNTDOWN' ? mins * 60000 : 0,
        remainingOrElapsedMs: kind === 'COUNTDOWN' ? mins * 60000 : (kind === 'RECORDER' ? 18000 : 0),
        isRunning: true,
        focusMuteActive: false,
        mutedNotifCount: 0
      };
      this.runtime.preferredPrimaryId = 'live_timer_internal';
      this.emit('all');
    },

    toggleTimerPause() {
      const t = this.runtime.activeItems.timer;
      if (!t) return;
      t.isRunning = !t.isRunning;
      this.notifyInteraction();
      this.emit('all');
    },

    addTimerOneMinute() {
      const t = this.runtime.activeItems.timer;
      if (!t) return;
      t.remainingOrElapsedMs += 60000;
      t.totalDurationMs += 60000;
      this.notifyInteraction();
      this.emit('all');
    },

    skipPomodoroPhase() {
      const t = this.runtime.activeItems.timer;
      if (!t || !t.isPomodoro) return;
      const s = DI.i18n.t(this.prefs.appLanguage);
      if (t.kind === 'POMODORO_FOCUS') {
        this.prefs.dailyFocusSessions += 1;
        this.prefs.dailyFocusMinutes += t.pomodoroFocusMin;
        t.kind = 'POMODORO_BREAK';
        t.label = s.pomodoroBreakTitle(t.pomodoroCycle);
        t.totalDurationMs = t.pomodoroBreakMin * 60000;
        t.remainingOrElapsedMs = t.totalDurationMs;
        t.focusMuteActive = false;
      } else {
        t.pomodoroCycle += 1;
        t.kind = 'POMODORO_FOCUS';
        t.label = s.pomodoroFocusTitle(t.pomodoroCycle);
        t.totalDurationMs = t.pomodoroFocusMin * 60000;
        t.remainingOrElapsedMs = t.totalDurationMs;
        t.focusMuteActive = this.prefs.pomodoroFocusMuteEnabled;
      }
      this.notifyInteraction();
      this.emit('all');
    },

    toggleTimerFocusMute() {
      const t = this.runtime.activeItems.timer;
      if (!t || !t.isPomodoro) return;
      t.focusMuteActive = !t.focusMuteActive;
      this.notifyInteraction();
      this.emit('all');
    },

    stopTimer() {
      delete this.runtime.activeItems.timer;
      if (this.runtime.isExpanded && !this.runtime.isQuickActionsOpen) {
        this.runtime.isExpanded = false;
      }
      this.emit('all');
    },

    toggleNavigation(cycleDir) {
      const dirs = [
        { dir: 'RIGHT', instr: 'Turn right onto Nguyen Hue Blvd', dist: '350 m', eta: '6 min' },
        { dir: 'LEFT', instr: 'Turn left toward Vo Van Kiet', dist: '180 m', eta: '4 min' },
        { dir: 'STRAIGHT', instr: 'Continue straight on Le Loi St', dist: '620 m', eta: '3 min' },
        { dir: 'UTURN', instr: 'Make a U-turn at Bach Dang Pier', dist: '90 m', eta: '2 min' },
        { dir: 'ARRIVE', instr: 'Arriving at Bitexco Tower (Right)', dist: '20 m', eta: 'Now' }
      ];
      if (!cycleDir && this.runtime.activeItems.nav) {
        delete this.runtime.activeItems.nav;
        this.runtime.isExpanded = false;
        this.emit('all');
        return;
      }
      const pick = dirs[this.runtime.navDirIdx % dirs.length];
      this.runtime.navDirIdx++;
      this.runtime.transientItem = null;
      this.runtime.isQuickActionsOpen = false;
      this.runtime.activeItems.nav = {
        id: 'live_maps_nav', type: 'nav', priority: 2,
        appName: 'Google Maps', direction: pick.dir,
        instruction: pick.instr, distanceText: pick.dist, etaText: pick.eta
      };
      this.runtime.preferredPrimaryId = 'live_maps_nav';
      this.emit('all');
    },

    toggleDownload(isUploading) {
      const id = isUploading ? 'live_upload' : 'live_download';
      if (this.runtime.activeItems.download && this.runtime.activeItems.download.id === id) {
        clearInterval(this.runtime.downloadInterval);
        delete this.runtime.activeItems.download;
        this.runtime.isExpanded = false;
        this.emit('all');
        return;
      }
      clearInterval(this.runtime.downloadInterval);
      const steps = [18, 36, 58, 79, 94, 100];
      let idx = 0;
      const update = () => {
        this.runtime.activeItems.download = {
          id, type: 'download', priority: 2, isUploading: !!isUploading,
          appName: isUploading ? 'Google Drive' : 'Chrome',
          title: isUploading ? 'Project_Demo_4K.mp4' : 'ColorOS_Update_A6Pro.zip',
          progress: steps[idx], max: 100
        };
        this.runtime.preferredPrimaryId = id;
        this.emit('all');
      };
      this.runtime.transientItem = null;
      this.runtime.isQuickActionsOpen = false;
      update();
      this.runtime.downloadInterval = setInterval(() => {
        idx++;
        if (idx < steps.length) {
          update();
        } else {
          clearInterval(this.runtime.downloadInterval);
          setTimeout(() => {
            if (this.runtime.activeItems.download?.id === id) {
              delete this.runtime.activeItems.download;
              this.emit('all');
            }
          }, 2200);
        }
      }, 1100);
    },

    triggerSplitIsland(withPomodoro) {
      this.runtime.minimizedSingleToBubbleId = null;
      this.runtime.transientItem = null;
      this.runtime.isQuickActionsOpen = false;
      this.runtime.isExpanded = false;
      this.prefs.splitIslandEnabled = true;
      this.ensureMedia(this.runtime.selectedSessionIdx, false);
      if (withPomodoro) {
        this.startPomodoro(this.prefs.pomodoroFocusMin, this.prefs.pomodoroBreakMin, 'focus');
      } else {
        this.startTimer('COUNTDOWN', 5);
      }
      this.emit('all');
    },

    // --- System Alerts (P1) ---
    triggerSuperVooc(customPct) {
      audio.voocChime();
      const pct = customPct || 78;
      this.runtime.batteryPct = pct;
      this.runtime.isCharging = true;
      this.postTransient({
        id: 'system_charging', type: 'charging', priority: 1,
        batteryPct: pct, isSuperVooc: true, isFastCharging: true, estimatedWatts: 80
      }, 6000);
    },

    triggerChargeLimitAlert() {
      const limit = this.prefs.chargeLimitAlertPct || 85;
      audio.voocChime();
      this.runtime.batteryPct = limit;
      this.runtime.isCharging = true;
      this.postTransient({
        id: 'system_charging_limit', type: 'charging', priority: 1,
        batteryPct: limit, isSuperVooc: false, isFastCharging: true, estimatedWatts: null,
        isLimitAlert: true
      }, 6500);
      this.showToast(`Charge Limit Alert: Battery reached ${limit}% — unplug to protect Si-C health!`);
    },

    triggerBluetooth(toggleDisconnect) {
      const connected = toggleDisconnect ? !this.runtime.connectedEarbuds : true;
      this.runtime.connectedEarbuds = connected
        ? { deviceName: 'OPPO Enco Air4 Pro', batteryPct: 92, isConnected: true }
        : null;
      this.postTransient({
        id: 'system_bluetooth', type: 'bluetooth', priority: 1,
        deviceName: 'OPPO Enco Air4 Pro', batteryPct: connected ? 92 : null, isConnected: connected
      }, 5500);
    },

    triggerWallet(mode) {
      // mode: 'ready' | 'transit' | 'receipt' | undefined (alternates)
      const s = DI.i18n.t(this.prefs.appLanguage);
      let m = mode;
      if (!m) {
        const order = ['transit', 'receipt', 'ready'];
        m = order[this.runtime.walletDemoIdx % order.length];
        this.runtime.walletDemoIdx++;
      }
      audio.nfcChime();
      if (m === 'ready') {
        this.postTransient({
          id: 'system_wallet_ready_' + Date.now(), type: 'wallet', priority: 1,
          merchant: s.walletNfcReadyTitle, amountText: s.walletReady,
          cardLabel: 'Google Wallet • NFC', isProcessing: true, isTransitTap: true, verified: false
        }, 6000);
      } else if (m === 'transit') {
        const item = {
          id: 'system_wallet_transit_' + Date.now(), type: 'wallet', priority: 1,
          merchant: s.walletTransitTitle, amountText: s.walletNfcDone,
          cardLabel: 'Visa •••• 4829 • Bus T10', isProcessing: false, isTransitTap: true, verified: false
        };
        this.postTransient(item, 6000);
        // Morph NFC radar -> green checkmark after 700ms (matching TransientWalletContent!)
        setTimeout(() => {
          if (this.runtime.transientItem && this.runtime.transientItem.id === item.id) {
            this.runtime.transientItem.verified = true;
            this.emit('all');
          }
        }, 720);
      } else {
        this.postTransient({
          id: 'system_wallet_receipt_' + Date.now(), type: 'wallet', priority: 1,
          merchant: 'Starbucks Reserve', amountText: '$6.45',
          cardLabel: 'Visa •••• 4829', isProcessing: false, isTransitTap: false, verified: true
        }, 6000);
      }
    },

    triggerUnlock() {
      this.runtime.isLocked = false;
      const item = { id: 'system_unlock_' + Date.now(), type: 'unlock', priority: 1, unlocked: false };
      this.postTransient(item, 2400);
      setTimeout(() => {
        if (this.runtime.transientItem && this.runtime.transientItem.id === item.id) {
          this.runtime.transientItem.unlocked = true;
          this.emit('all');
        }
      }, 220);
    },

    triggerRinger(mode) {
      this.postTransient({
        id: 'system_ringer_' + Date.now(), type: 'ringer', priority: 1,
        mode: mode || 'SILENT' // 'NORMAL' | 'VIBRATE' | 'SILENT'
      }, 3600);
    },

    // --- Quick Control Slot Execution (All 9 actions!) ---
    triggerQuickControlAction(key) {
      this.notifyInteraction();
      switch (key) {
        case 'torch':
          this.runtime.isTorchOn = !this.runtime.isTorchOn;
          this.showToast(this.runtime.isTorchOn ? `Flashlight ON (Level ${this.runtime.torchLevel}/4)` : 'Flashlight OFF');
          this.emit('all');
          break;
        case 'pomodoro':
          this.startPomodoro(this.prefs.pomodoroFocusMin, this.prefs.pomodoroBreakMin, 'focus');
          this.runtime.isExpanded = true;
          this.emit('all');
          break;
        case 'timer_5m':
          this.startTimer('COUNTDOWN', 5);
          this.collapse(false);
          break;
        case 'calculator':
          this.collapse(true);
          this.showToast('Launched ColorOS Calculator');
          break;
        case 'alarm':
          this.collapse(true);
          this.openDialog('alarmManager');
          break;
        case 'banking_pause':
          this.toggleBankingPause();
          break;
        case 'sleep_timer':
          if (!this.runtime.activeItems.media) this.ensureMedia(0, true);
          else this.returnToExpandedItem('media', -1);
          this.runtime.isSleepTimerMenuOpen = true;
          this.runtime.isLyricsEnabled = false;
          this.runtime.isQueueOpen = false;
          this.emit('all');
          break;
        case 'screenshot':
          this.triggerScreenshotTest();
          break;
        case 'lock_screen':
          this.collapse(true);
          this.runtime.isLocked = true;
          this.showToast('Screen locked via Accessibility Action');
          this.emit('all');
          break;
      }
    },

    setTorchStep(step) {
      if (step === 0) {
        this.runtime.isTorchOn = false;
      } else {
        this.runtime.isTorchOn = true;
        this.runtime.torchLevel = step;
        this.prefs.torchStrengthLevel = step;
      }
      this.notifyInteraction();
      this.emit('all');
    },

    toggleBankingPause() {
      const r = this.runtime;
      r.isBankingPaused = !r.isBankingPaused;
      if (r.isBankingPaused) {
        r.isExpanded = false;
        r.isQuickActionsOpen = false;
        r.bankingResumeRemainingSec = this.prefs.bankingAutoResumeMinutes * 60;
        this.showToast(
          this.prefs.bankingAutoResumeMinutes > 0
            ? `WindowManager.removeView() — Auto-resume in ${this.prefs.bankingAutoResumeMinutes}m`
            : 'WindowManager.removeView() — Paused manually for Banking'
        );
      } else {
        r.bankingResumeRemainingSec = 0;
        this.showToast('Dynamic Island re-attached!');
      }
      this.emit('all');
    },

    triggerScreenshotTest() {
      const flash = document.getElementById('screenshot-flash');
      const host = document.getElementById('di-overlay-host');
      const isGhost = this.prefs.ghostModeEnabled;
      if (isGhost && host) host.classList.add('ghost-captured');
      if (flash) {
        flash.innerHTML = `<div class="shot-badge">${DI.icons.icon('screenshot', 15, '#11111B')} ${isGhost ? 'Ghost Mode (FLAG_SECURE): Island HIDDEN in screenshot!' : 'Screenshot captured (Island visible)'}</div>`;
        flash.classList.remove('hidden');
        setTimeout(() => {
          flash.classList.add('hidden');
          if (host) host.classList.remove('ghost-captured');
        }, 1600);
      }
    },

    // --- Dialogs & App Navigation ---
    openCompanionApp(tabIdx) {
      if (typeof tabIdx === 'number') this.appTab = tabIdx;
      this.phoneScreenMode = 'app';
      this.runtime.isLocked = false;
      this.runtime.isLandscape = false;
      this.runtime.foregroundPackage = null;
      this.qsShadeOpen = false;
      this.emit('all');
    },

    openDialog(name, meta) {
      this.activeDialog = name;
      this.dialogMeta = meta || {};
      this.qsShadeOpen = false;
      this.emit('all');
    },

    closeDialog() {
      this.activeDialog = null;
      this.dialogMeta = {};
      this.emit('all');
    },

    // --- Calendar Helpers ---
    getMergedCalendarEvents() {
      const all = [];
      if (this.perms.calendar) {
        this.runtime.googleEvents.forEach(e => all.push(e));
      }
      this.prefs.customCalendarEvents.forEach(e => all.push(e));
      return all.sort((a, b) => a.dateIso.localeCompare(b.dateIso) || a.startMin - b.startMin);
    },

    getNextClassWithinTwoHours() {
      const now = new Date();
      const todayIso = toIsoDate(now);
      const nowMin = now.getHours() * 60 + now.getMinutes();
      const today = this.getMergedCalendarEvents().filter(e => e.dateIso === todayIso);
      return today.find(e => (e.startMin + e.durMin) >= nowMin && (e.startMin - nowMin) <= 120) || null;
    },

    // --- JSON Export / Import (Real SAF-compatible Backup!) ---
    exportSettingsJson() {
      const payload = {
        schemaVersion: 3,
        appVersion: '5.0.0',
        exportedAt: new Date().toISOString(),
        preferences: {
          ...this.prefs,
          allowedNotificationPackages: [...this.prefs.allowedNotificationPackages],
          floatingWindowPackages: [...this.prefs.floatingWindowPackages],
          hiddenInAppPackages: [...this.prefs.hiddenInAppPackages],
          mutedNotificationPackages: [...this.prefs.mutedNotificationPackages],
          sensitiveNotificationPackages: [...this.prefs.sensitiveNotificationPackages]
        }
      };
      const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `DynamicIsland-v5.0.0-backup.json`;
      a.click();
      setTimeout(() => URL.revokeObjectURL(url), 1000);
      this.showToast('Exported DynamicIsland-v5.0.0-backup.json');
    },

    importSettingsJson(text) {
      try {
        const data = JSON.parse(text);
        const src = data.preferences || data;
        if (src.appColorPack && DI.themes.PACKS[src.appColorPack]) this.prefs.appColorPack = src.appColorPack;
        if (src.appLanguage && DI.i18n.STRINGS[src.appLanguage]) this.prefs.appLanguage = src.appLanguage;
        if (typeof src.appThemeMode === 'number') this.prefs.appThemeMode = src.appThemeMode;
        if (src.appFontPreset) this.prefs.appFontPreset = src.appFontPreset;
        if (src.calibration && src.calibration.home) this.prefs.calibration = src.calibration;
        if (Array.isArray(src.customCalendarEvents)) this.prefs.customCalendarEvents = src.customCalendarEvents;
        if (Array.isArray(src.customAlarms)) this.prefs.customAlarms = src.customAlarms;
        if (Array.isArray(src.quickControlSlots)) this.prefs.quickControlSlots = src.quickControlSlots;
        if (typeof src.quickStudyPinText === 'string') this.prefs.quickStudyPinText = src.quickStudyPinText;
        this.showToast('JSON Backup restored cleanly!');
        this.emit('all');
      } catch (e) {
        this.showToast('Invalid JSON backup file');
      }
    },

    // Live 250ms Engine Loop
    startLoop() {
      let tickCount = 0;
      setInterval(() => {
        tickCount++;
        const r = this.runtime;
        let needFull = false;
        let needLive = false;

        // Transient expiry
        if (r.transientItem && r.transientExpireAt > 0 && Date.now() >= r.transientExpireAt) {
          r.transientItem = null;
          r.transientExpireAt = 0;
          needFull = true;
        }

        // Expanded Auto-Collapse (only when not editing text & not ringing alarm)
        if (
          r.isExpanded &&
          this.prefs.expandedAutoCollapseSec > 0 &&
          !r.isReplyInputOpen &&
          !r.isEditingStudyPin &&
          !r.activeItems.alarm &&
          (Date.now() - r.lastInteractionMs) > this.prefs.expandedAutoCollapseSec * 1000
        ) {
          this.collapse(false);
          return;
        }

        // Media Playback + Sleep Timer fade-out
        const m = r.activeItems.media;
        if (m && m.isPlaying) {
          m.positionMs += 250;
          if (m.positionMs >= m.durationMs) {
            m.positionMs = 0;
            if (r.sleepTimerMode === 'END_OF_TRACK') {
              m.isPlaying = false;
              r.sleepTimerMode = 'OFF';
              r.sleepTimerRemainingMs = 0;
              this.showToast('Sleep Timer paused playback');
              needFull = true;
            }
          }
          needLive = true;
        }
        if (r.sleepTimerMode !== 'OFF' && r.sleepTimerRemainingMs > 0 && m && m.isPlaying) {
          r.sleepTimerRemainingMs = Math.max(0, r.sleepTimerRemainingMs - 250);
          if (r.sleepTimerRemainingMs <= 5000 && r.sleepTimerRemainingMs > 0) {
            r.volumeFrac = Math.max(0.05, r.lastNonZeroVol * (r.sleepTimerRemainingMs / 5000));
          }
          if (r.sleepTimerRemainingMs === 0) {
            m.isPlaying = false;
            r.sleepTimerMode = 'OFF';
            r.volumeFrac = r.lastNonZeroVol;
            this.showToast('Sleep Timer fade-out complete');
            needFull = true;
          }
          needLive = true;
        }

        // Timer / Pomodoro / Stopwatch / Recorder (every 1s = 4 ticks)
        if (tickCount % 4 === 0) {
          const tm = r.activeItems.timer;
          if (tm && tm.isRunning) {
            if (tm.kind === 'STOPWATCH' || tm.kind === 'RECORDER') {
              tm.remainingOrElapsedMs += 1000;
            } else {
              tm.remainingOrElapsedMs = Math.max(0, tm.remainingOrElapsedMs - 1000);
              if (tm.remainingOrElapsedMs === 0) {
                if (tm.isPomodoro) {
                  this.skipPomodoroPhase();
                  needFull = true;
                } else {
                  tm.isRunning = false;
                  audio.nfcChime();
                  this.showToast('Timer completed!');
                  needFull = true;
                }
              }
            }
            needLive = true;
          }

          // Banking Auto-Resume countdown
          if (r.isBankingPaused && r.bankingResumeRemainingSec > 0) {
            r.bankingResumeRemainingSec--;
            if (r.bankingResumeRemainingSec === 0) {
              r.isBankingPaused = false;
              this.showToast('Banking Auto-Resume: Dynamic Island restored!');
              needFull = true;
            } else {
              needLive = true;
            }
          }

          // Ringing alarm subtle pulse chime every 2s if sound enabled
          if (r.activeItems.alarm) {
            r.alarmBeepTick++;
            if (r.alarmBeepTick % 2 === 0) audio.alarmPulse();
          }

          // Ongoing Call live tick
          if (r.activeItems.call) needLive = true;

          // Live Network Speed jitter
          if (tickCount % 8 === 0) {
            const speeds = ['420 KB/s', '1.4 MB/s', '2.8 MB/s', '860 KB/s', '3.2 MB/s', '140 KB/s'];
            r.netSpeedLabel = speeds[Math.floor(Math.random() * speeds.length)];
            needLive = true;
          }
        }

        if (needFull) this.emit('all');
        else if (needLive) this.emit('live');
      }, 250);
    }
  };

  DI.audio = audio;
  DI.state = store;
  DI.util = { toIsoDate, isoWeekNumber, formatMMSS, formatMinClock, defaultProfile, defaultCalibration, WEATHER_PRESETS, DEFAULT_ALLOWED_NOTIFS, DEFAULT_FLOATING_APPS, DEFAULT_QUICK_CONTROLS };
})();
