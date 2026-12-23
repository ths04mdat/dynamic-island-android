/* Dynamic Island v5.0.0 — Liquid Glass + 9-Zone Semantic Color System, Custom Color Lab & Typography */
(function () {
  const DI = (window.DI = window.DI || {});

  const PACKS = {
    CATPPUCCIN: {
      id: 0,
      key: 'CATPPUCCIN',
      dark: {
        isDark: true,
        bg: '#0D0F12', surface: '#15181E', surfaceVariant: '#1F242E',
        textPrimary: '#F2EFE9', textSecondary: '#B8B4AC', onPrimary: '#111318',
        overlayExpandedBg: '#000000',
        z1: '#8ECAE6', z2: '#93E1D8', z3: '#F6D88C', z4: '#C5B8F6', z5: '#F4A7B9',
        z6: '#9BE0A5', z7: '#D8B4F8', z8: '#F7B28B', z9: '#F49BA4'
      },
      light: {
        isDark: false,
        bg: '#F4F1EA', surface: '#FCFBF8', surfaceVariant: '#E7E2D8',
        textPrimary: '#1F232B', textSecondary: '#535865', onPrimary: '#FFFFFF',
        overlayExpandedBg: '#000000',
        z1: '#1D6A96', z2: '#147670', z3: '#B37409', z4: '#5848B8', z5: '#B53B62',
        z6: '#237D3B', z7: '#7B3FB8', z8: '#C25B21', z9: '#C23246'
      }
    },
    PASTEL_OCEAN: {
      id: 1,
      key: 'PASTEL_OCEAN',
      dark: {
        isDark: true,
        bg: '#080C12', surface: '#111822', surfaceVariant: '#1B2533',
        textPrimary: '#F2F7FC', textSecondary: '#98A9BC', onPrimary: '#07131E',
        overlayExpandedBg: '#0B0E14',
        z1: '#8FD3FE', z2: '#7CC8FA', z3: '#FFD08E', z4: '#A8C5FF', z5: '#8FD3FE',
        z6: '#8BE5B5', z7: '#C7A6F5', z8: '#FFE082', z9: '#FF7B7B'
      },
      light: {
        isDark: false,
        bg: '#F3F6FA', surface: '#FFFFFF', surfaceVariant: '#E6EDF5',
        textPrimary: '#101B29', textSecondary: '#56677B', onPrimary: '#FFFFFF',
        overlayExpandedBg: '#0B0E14',
        z1: '#1B74B8', z2: '#1971C2', z3: '#C2730E', z4: '#3B5BDB', z5: '#1B74B8',
        z6: '#1B8A5A', z7: '#7048E8', z8: '#D97706', z9: '#D63B3B'
      }
    },
    ROSE_PINE: {
      id: 2,
      key: 'ROSE_PINE',
      dark: {
        isDark: true,
        bg: '#191724', surface: '#1F1D2E', surfaceVariant: '#26233A',
        textPrimary: '#E0DEF4', textSecondary: '#908CAA', onPrimary: '#191724',
        overlayExpandedBg: '#191724',
        z1: '#C4A7E7', z2: '#9CCFD8', z3: '#F6C177', z4: '#EBBCBA', z5: '#9CCFD8',
        z6: '#A3D9B1', z7: '#C4A7E7', z8: '#F6C177', z9: '#EB6F92'
      },
      light: {
        isDark: false,
        bg: '#FAF4ED', surface: '#FFFAF3', surfaceVariant: '#F2E9E1',
        textPrimary: '#575279', textSecondary: '#797593', onPrimary: '#FFFFFF',
        overlayExpandedBg: '#191724',
        z1: '#907AA9', z2: '#286983', z3: '#CC7A16', z4: '#B55D5B', z5: '#56949F',
        z6: '#2D8A68', z7: '#7B61A6', z8: '#C26C19', z9: '#B4637A'
      }
    },
    NORD_ARCTIC: {
      id: 3,
      key: 'NORD_ARCTIC',
      dark: {
        isDark: true,
        bg: '#1D222B', surface: '#2E3440', surfaceVariant: '#3B4252',
        textPrimary: '#ECEFF4', textSecondary: '#D8DEE9', onPrimary: '#1D222B',
        overlayExpandedBg: '#1D222B',
        z1: '#88C0D0', z2: '#8FBCBB', z3: '#EBCB8B', z4: '#81A1C1', z5: '#88C0D0',
        z6: '#A3BE8C', z7: '#B48EAD', z8: '#D08770', z9: '#BF616A'
      },
      light: {
        isDark: false,
        bg: '#ECEFF4', surface: '#FFFFFF', surfaceVariant: '#E5E9F0',
        textPrimary: '#2E3440', textSecondary: '#4C566A', onPrimary: '#FFFFFF',
        overlayExpandedBg: '#1D222B',
        z1: '#3B7A96', z2: '#2F7877', z3: '#A67418', z4: '#43648A', z5: '#3B7A96',
        z6: '#4E7A45', z7: '#84557C', z8: '#B55C3E', z9: '#A83B46'
      }
    },
    MATCHA_SAGE: {
      id: 4,
      key: 'MATCHA_SAGE',
      dark: {
        isDark: true,
        bg: '#121814', surface: '#1A231D', surfaceVariant: '#26332A',
        textPrimary: '#E8F1EA', textSecondary: '#A0B5A5', onPrimary: '#101812',
        overlayExpandedBg: '#121814',
        z1: '#98DFB2', z2: '#8CD5C8', z3: '#F2D388', z4: '#C2DC9E', z5: '#8FCDE0',
        z6: '#A8E6A1', z7: '#C8B6E2', z8: '#F3B88B', z9: '#F08A8A'
      },
      light: {
        isDark: false,
        bg: '#F3F7F2', surface: '#FFFFFF', surfaceVariant: '#E3ECE2',
        textPrimary: '#1F2E23', textSecondary: '#526657', onPrimary: '#FFFFFF',
        overlayExpandedBg: '#121814',
        z1: '#257A4B', z2: '#1E7B6D', z3: '#B57D14', z4: '#547A26', z5: '#22708B',
        z6: '#2F8A38', z7: '#6F56A0', z8: '#C46421', z9: '#C83E3E'
      }
    },
    GRAPHITE_PRO: {
      id: 5,
      key: 'GRAPHITE_PRO',
      dark: {
        isDark: true,
        bg: '#0A0A0B', surface: '#161618', surfaceVariant: '#27272A',
        textPrimary: '#FAFAFA', textSecondary: '#A1A1AA', onPrimary: '#09090B',
        overlayExpandedBg: '#0E0E10',
        z1: '#E4E4E7', z2: '#D4D4D8', z3: '#FDE08D', z4: '#C4C4CC', z5: '#E4E4E7',
        z6: '#8BE5B5', z7: '#B4B4BC', z8: '#F6C28B', z9: '#FF5A5F'
      },
      light: {
        isDark: false,
        bg: '#F4F4F5', surface: '#FFFFFF', surfaceVariant: '#E4E4E7',
        textPrimary: '#18181B', textSecondary: '#52525B', onPrimary: '#FFFFFF',
        overlayExpandedBg: '#0E0E10',
        z1: '#18181B', z2: '#3F3F46', z3: '#B47509', z4: '#3F3F46', z5: '#27272A',
        z6: '#15803D', z7: '#52525B', z8: '#C25E00', z9: '#D9262E'
      }
    }
  };

  // Extra Preview Lab Sandbox presets so visitors can experiment beyond the 6 official packs
  const LAB_COLOR_PRESETS = [
    {
      key: 'TOQGER_RAINBOW_CHALK',
      name: 'ToQGer Chalk',
      overrides: { z1: '#8ECAE6', z2: '#93E1D8', z3: '#F6D88C', z4: '#C5B8F6', z5: '#F4A7B9', z6: '#9BE0A5', z7: '#D8B4F8', z8: '#F7B28B', z9: '#F49BA4' }
    },
    {
      key: 'CATPPUCCIN_MOCHA',
      name: 'Catppuccin Mocha',
      overrides: { z1: '#89B4FA', z2: '#89DCEB', z3: '#F9E2AF', z4: '#B4BEFE', z5: '#74C7EC', z6: '#A6E3A1', z7: '#CBA6F7', z8: '#FAB387', z9: '#F38BA8' }
    },
    {
      key: 'CYBER_NEON',
      name: 'Cyber Neon',
      overrides: { z1: '#00F5D4', z2: '#00BBF9', z3: '#FEE440', z4: '#9B5DE5', z5: '#00D2FF', z6: '#38F9A5', z7: '#F15BB5', z8: '#FF9F1C', z9: '#FF4D6D' }
    },
    {
      key: 'SUNSET_AMBER',
      name: 'Sunset Amber',
      overrides: { z1: '#FFB703', z2: '#FB8500', z3: '#FFD166', z4: '#F4A261', z5: '#E9C46A', z6: '#90BE6D', z7: '#F28482', z8: '#FF758F', z9: '#E63946' }
    },
    {
      key: 'SAKURA_BLOOM',
      name: 'Sakura Bloom',
      overrides: { z1: '#FFAFCC', z2: '#BDE0FE', z3: '#FFE5B4', z4: '#CDB4DB', z5: '#A2D2FF', z6: '#B8F2E6', z7: '#FFC8DD', z8: '#FFCAD4', z9: '#FF6B9D' }
    },
    {
      key: 'ROYAL_INDIGO',
      name: 'Royal Indigo',
      overrides: { z1: '#818CF8', z2: '#38BDF8', z3: '#FACC15', z4: '#A78BFA', z5: '#60A5FA', z6: '#34D399', z7: '#E879F9', z8: '#FB923C', z9: '#F43F5E' }
    }
  ];

  const FONTS = [
    // 3 Official v5.0.0 Font Presets (exact bundled .ttf files!)
    { key: 'IBM_PLEX_SANS', id: 0, label: 'IBM Plex Sans', stack: "'IBM Plex Sans', -apple-system, BlinkMacSystemFont, sans-serif", official: true, badge: 'v5.0.0 Default' },
    { key: 'BE_VIETNAM_PRO', id: 2, label: 'Be Vietnam Pro', stack: "'Be Vietnam Pro', -apple-system, BlinkMacSystemFont, sans-serif", official: true, badge: 'VN Official' },
    { key: 'SYSTEM_ROBOTO', id: 1, label: 'System', stack: "system-ui, -apple-system, 'Segoe UI', Roboto, sans-serif", official: true, badge: 'System' },
    // Preview Lab Extra Fonts for rich typography exploration
    { key: 'PLUS_JAKARTA', id: 10, label: 'Plus Jakarta Sans', stack: "'Plus Jakarta Sans', sans-serif", official: false, badge: 'Lab' },
    { key: 'INTER', id: 11, label: 'Inter', stack: "'Inter', sans-serif", official: false, badge: 'Lab' },
    { key: 'SPACE_GROTESK', id: 12, label: 'Space Grotesk', stack: "'Space Grotesk', sans-serif", official: false, badge: 'Lab' },
    { key: 'JETBRAINS_MONO', id: 13, label: 'JetBrains Mono', stack: "'JetBrains Mono', monospace", official: false, badge: 'Lab' }
  ];

  const ZONE_META = [
    { key: 'z1', code: 'Z1', name: 'System', role: 'Core nav, switches, unlock, net speed' },
    { key: 'z2', code: 'Z2', name: 'Audio', role: 'Volume, BT earbuds, downloads, lyrics' },
    { key: 'z3', code: 'Z3', name: 'Bright', role: 'Brightness, torch, lock mask, landscape' },
    { key: 'z4', code: 'Z4', name: 'Time', role: 'Calendar, Pomodoro, timer, study pin' },
    { key: 'z5', code: 'Z5', name: 'Comms', role: 'Messages, quick reply, floating PiP' },
    { key: 'z6', code: 'Z6', name: 'Energy', role: 'Banking-Safe, VOOC, calls, NFC, VN Live, OTP' },
    { key: 'z7', code: 'Z7', name: 'Style', role: 'Geometry 6×2, Split, Ghost, glow, motion' },
    { key: 'z8', code: 'Z8', name: 'Weather', role: 'Hybrid weather, P0 alarms, location' },
    { key: 'z9', code: 'Z9', name: 'Danger', role: 'App rules, decline call, mute, uninstall' }
  ];

  function hexToRgb(hex) {
    const clean = (hex || '#89B4FA').replace('#', '');
    const full = clean.length === 3 ? clean.split('').map(c => c + c).join('') : clean;
    const num = parseInt(full, 16);
    return [(num >> 16) & 255, (num >> 8) & 255, num & 255];
  }

  function hexAlpha(hex, alpha) {
    const [r, g, b] = hexToRgb(hex);
    return `rgba(${r}, ${g}, ${b}, ${alpha})`;
  }

  function blendHex(hexA, hexB, t) {
    const [r1, g1, b1] = hexToRgb(hexA);
    const [r2, g2, b2] = hexToRgb(hexB);
    const f = clamp(t, 0, 1);
    const r = Math.round(r1 + (r2 - r1) * f);
    const g = Math.round(g1 + (g2 - g1) * f);
    const b = Math.round(b1 + (b2 - b1) * f);
    return '#' + [r, g, b].map(v => v.toString(16).padStart(2, '0')).join('');
  }

  function rgbToHsv(r, g, b) {
    r /= 255; g /= 255; b /= 255;
    const max = Math.max(r, g, b), min = Math.min(r, g, b);
    const d = max - min;
    let h = 0;
    const s = max === 0 ? 0 : d / max;
    const v = max;
    if (d !== 0) {
      switch (max) {
        case r: h = ((g - b) / d + (g < b ? 6 : 0)) * 60; break;
        case g: h = ((b - r) / d + 2) * 60; break;
        case b: h = ((r - g) / d + 4) * 60; break;
      }
    }
    return [h, s, v];
  }

  function hsvToHex(h, s, v) {
    const c = v * s;
    const x = c * (1 - Math.abs(((h / 60) % 2) - 1));
    const m = v - c;
    let r = 0, g = 0, b = 0;
    if (h < 60) [r, g, b] = [c, x, 0];
    else if (h < 120) [r, g, b] = [x, c, 0];
    else if (h < 180) [r, g, b] = [0, c, x];
    else if (h < 240) [r, g, b] = [0, x, c];
    else if (h < 300) [r, g, b] = [x, 0, c];
    else [r, g, b] = [c, 0, x];
    const toHex = n => Math.round((n + m) * 255).toString(16).padStart(2, '0');
    return `#${toHex(r)}${toHex(g)}${toHex(b)}`;
  }

  function clamp(v, min, max) {
    return Math.min(max, Math.max(min, v));
  }

  // Exact port of deriveZoneAmbientPair from ColorPacks.kt
  function deriveZoneAmbientPair(hex) {
    const [r, g, b] = hexToRgb(hex);
    const [h, s] = rgbToHsv(r, g, b);
    const primary = hsvToHex(h, clamp(s, 0.24, 0.50), 0.36);
    const secondary = hsvToHex(h, clamp(s, 0.20, 0.42), 0.19);
    return [primary, secondary];
  }

  function resolveAppPalette(packKey, themeMode, customOverrides) {
    const pack = PACKS[packKey] || PACKS.CATPPUCCIN;
    const prefersDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
    const isDark = themeMode === 0 ? true : (themeMode === 1 ? false : prefersDark);
    const base = { ...(isDark ? pack.dark : pack.light) };
    if (customOverrides) {
      Object.keys(customOverrides).forEach(k => {
        if (customOverrides[k]) base[k] = customOverrides[k];
      });
    }
    return base;
  }

  function resolveOverlayPalette(packKey, customOverrides) {
    const pack = PACKS[packKey] || PACKS.CATPPUCCIN;
    const base = { ...pack.dark };
    if (customOverrides) {
      Object.keys(customOverrides).forEach(k => {
        if (customOverrides[k]) base[k] = customOverrides[k];
      });
    }
    return base;
  }

  function eventColorSwatch(palette, index) {
    const map = [palette.z9, palette.z8, palette.z3, palette.z6, palette.z2, palette.z1, palette.z4, palette.z7];
    return map[clamp(index || 0, 0, 7)];
  }

  function getFontSpec(fontKey) {
    return FONTS.find(f => f.key === fontKey) || FONTS[0];
  }

  function applyThemeCssVars(appPal, ovlPal, fontKey) {
    const root = document.documentElement;
    root.setAttribute('data-theme', appPal.isDark ? 'dark' : 'light');

    const font = getFontSpec(fontKey);
    root.style.setProperty('--font-family', font.stack);

    // Companion App & Studio theme vars
    root.style.setProperty('--bg', appPal.bg);
    root.style.setProperty('--surface', appPal.surface);
    root.style.setProperty('--surface-var', appPal.surfaceVariant);
    root.style.setProperty('--text-primary', appPal.textPrimary);
    root.style.setProperty('--text-secondary', appPal.textSecondary);
    root.style.setProperty('--on-primary', appPal.onPrimary);
    root.style.setProperty('--z1', appPal.z1);
    root.style.setProperty('--z2', appPal.z2);
    root.style.setProperty('--z3', appPal.z3);
    root.style.setProperty('--z4', appPal.z4);
    root.style.setProperty('--z5', appPal.z5);
    root.style.setProperty('--z6', appPal.z6);
    root.style.setProperty('--z7', appPal.z7);
    root.style.setProperty('--z8', appPal.z8);
    root.style.setProperty('--z9', appPal.z9);

    // Dynamic Island Overlay AMOLED dark-tuned palette vars
    root.style.setProperty('--ov-bg', ovlPal.overlayExpandedBg);
    root.style.setProperty('--ov-on-accent', ovlPal.onPrimary);
    root.style.setProperty('--ov-z1', ovlPal.z1);
    root.style.setProperty('--ov-z2', ovlPal.z2);
    root.style.setProperty('--ov-z3', ovlPal.z3);
    root.style.setProperty('--ov-z4', ovlPal.z4);
    root.style.setProperty('--ov-z5', ovlPal.z5);
    root.style.setProperty('--ov-z6', ovlPal.z6);
    root.style.setProperty('--ov-z7', ovlPal.z7);
    root.style.setProperty('--ov-z8', ovlPal.z8);
    root.style.setProperty('--ov-z9', ovlPal.z9);
  }

  DI.themes = {
    PACKS,
    PACK_ORDER: ['CATPPUCCIN', 'PASTEL_OCEAN', 'ROSE_PINE', 'NORD_ARCTIC', 'MATCHA_SAGE', 'GRAPHITE_PRO'],
    LAB_COLOR_PRESETS,
    FONTS,
    ZONE_META,
    hexToRgb,
    hexAlpha,
    blendHex,
    deriveZoneAmbientPair,
    resolveAppPalette,
    resolveOverlayPalette,
    eventColorSwatch,
    getFontSpec,
    applyThemeCssVars
  };
})();
