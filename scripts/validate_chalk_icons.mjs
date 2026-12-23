#!/usr/bin/env node
import fs from 'node:fs';
import path from 'node:path';

const ROOT = path.resolve(import.meta.dirname, '..');
const CATALOG_PATH = path.join(ROOT, 'design-system', 'chalk-icons-catalog.json');

const REQUIRED_ANDROID = [
  'AccessibilityNew', 'AcUnit', 'Add', 'Alarm', 'Animation', 'AppBlocking', 'Apps', 'AutoAwesome',
  'BatteryChargingFull', 'BatteryStd', 'Bedtime', 'Block', 'Bluetooth', 'BlurOn', 'Bolt',
  'BrightnessAuto', 'BrightnessHigh', 'Calculate', 'CalendarMonth', 'Call', 'CallEnd', 'CameraFront',
  'Check', 'CheckCircle', 'ChevronLeft', 'ChevronRight', 'CleaningServices', 'Close', 'Cloud',
  'CloudSync', 'CloudUpload', 'Contactless', 'ContentCopy', 'CreditCard', 'DarkMode', 'DashboardCustomize',
  'DeleteForever', 'DeleteOutline', 'DeliveryDining', 'DeveloperMode', 'DirectionsCar', 'DoneAll',
  'Download', 'Downloading', 'EventAvailable', 'EventNote', 'ExpandMore', 'Favorite', 'FavoriteBorder',
  'FilterDrama', 'FilterList', 'Fingerprint', 'Flag', 'FlashlightOff', 'FlashlightOn', 'Grain',
  'GraphicEq', 'Headphones', 'Home', 'HourglassTop', 'Layers', 'LightMode', 'LocalCafe', 'LocalShipping',
  'LocationOn', 'Lock', 'LockOpen', 'Lyrics', 'MarkChatUnread', 'Mic', 'MicOff', 'MusicNote',
  'MyLocation', 'Navigation', 'NightsStay', 'Notifications', 'NotificationsActive', 'NotificationsOff',
  'OpenInFull', 'OpenInNew', 'Palette', 'Password', 'Pause', 'PauseCircleOutline', 'Person',
  'PhoneAndroid', 'PhotoCamera', 'PictureInPictureAlt', 'PlayArrow', 'PlayCircleOutline', 'PrivacyTip',
  'PushPin', 'QueueMusic', 'Refresh', 'Repeat', 'Reply', 'Restore', 'Schedule', 'ScreenRotation',
  'Screenshot', 'Search', 'Security', 'SelfImprovement', 'Send', 'Settings', 'Shield',
  'SignalCellularAlt', 'SkipNext', 'SkipPrevious', 'Snooze', 'Speed', 'Straight', 'Swipe', 'Sync',
  'Terminal', 'Thunderstorm', 'Timer', 'TouchApp', 'Tune', 'TurnLeft', 'TurnRight', 'UTurnLeft',
  'Upload', 'VerifiedUser', 'Vibration', 'Visibility', 'VisibilityOff', 'VolumeOff', 'VolumeUp',
  'WarningAmber', 'WaterDrop', 'WbSunny', 'Widgets', 'Wifi', 'TrainBadge'
];

const REQUIRED_WEB = [
  'home', 'widgets', 'tune', 'phone', 'dark', 'light', 'brightAuto', 'brightHigh', 'music',
  'play', 'pause', 'prev', 'next', 'close', 'check', 'checkCircle', 'add', 'volUp', 'volOff',
  'heart', 'heartOutline', 'bedtime', 'lyrics', 'queue', 'graphicEq', 'settings', 'bolt',
  'battery', 'batteryCharging', 'headphones', 'call', 'callEnd', 'mic', 'micOff', 'camera',
  'alarm', 'snooze', 'swipe', 'lock', 'lockOpen', 'contactless', 'creditCard', 'notif',
  'notifActive', 'notifOff', 'vibration', 'reply', 'send', 'doneAll', 'pip', 'openNew',
  'hourglass', 'timer', 'pomo', 'cafe', 'nav', 'turnRight', 'turnLeft', 'straight', 'uturn',
  'flag', 'download', 'upload', 'torchOn', 'torchOff', 'calc', 'pauseCircle', 'playCircle',
  'screenshot', 'pin', 'wifi', 'clock', 'sunny', 'cloud', 'rain', 'calendar', 'location',
  'refresh', 'chevLeft', 'chevRight', 'expandMore', 'expandLess', 'apps', 'layers', 'shield',
  'sparkle', 'visibility', 'visibilityOff', 'chat', 'filter', 'block', 'speed', 'touch',
  'rotate', 'restore', 'trash', 'copy', 'terminal', 'search', 'repeat', 'bluetooth',
  'accessibility', 'fingerprint', 'warn', 'clean', 'dev', 'openFull', 'animation', 'blur',
  'myLocation', 'palette', 'font', 'bank', 'gamepad', 'swap', 'eventAvail', 'car', 'delivery',
  'otp', 'cloudSync', 'verified', 'autoMode', 'bug', 'trainBadge'
];

const catalog = JSON.parse(fs.readFileSync(CATALOG_PATH, 'utf8'));
const icons = catalog.icons || {};
const errors = [];

const androidIndex = new Set();
const webIndex = new Set();
let heroCount = 0;

for (const [id, entry] of Object.entries(icons)) {
  if (!['hero20', 'sys80'].includes(entry.tier)) {
    errors.push(`${id}: invalid tier "${entry.tier}"`);
  }
  if (entry.tier === 'hero20') heroCount++;
  for (const a of (entry.android || [])) androidIndex.add(a);
  for (const w of (entry.web || [])) webIndex.add(w);

  if (!Array.isArray(entry.paths) || entry.paths.length === 0) {
    errors.push(`${id}: empty paths`);
    continue;
  }
  for (let i = 0; i < entry.paths.length; i++) {
    const p = entry.paths[i];
    const d = typeof p === 'string' ? p : p.d;
    const w = typeof p === 'string' ? 1.85 : (p.w ?? 1.85);
    if (!d || typeof d !== 'string' || !d.trim().startsWith('M')) {
      errors.push(`${id}[${i}]: path must start with M`);
    }
    if (/filter|turbulence|blur|url\(/i.test(d)) {
      errors.push(`${id}[${i}]: forbidden filter construct in path`);
    }
    if (/[^MLHVQCAZmlhvqcaz0-9.,\-\s]/.test(d)) {
      errors.push(`${id}[${i}]: invalid SVG path character in "${d}"`);
    }
    if (w < 1.1 || w > 2.6) {
      errors.push(`${id}[${i}]: stroke width ${w} out of range [1.1..2.6]`);
    }
  }
}

for (const req of REQUIRED_ANDROID) {
  if (!androidIndex.has(req)) errors.push(`Missing Android icon: ${req}`);
}
for (const req of REQUIRED_WEB) {
  if (!webIndex.has(req)) errors.push(`Missing Web icon key: ${req}`);
}

const total = Object.keys(icons).length;
const ratio = (heroCount / Math.max(1, total)) * 100;
if (ratio < 15 || ratio > 25) {
  errors.push(`80/20 rule violation: hero20=${heroCount}/${total} (${ratio.toFixed(1)}%, expected 15%..25%)`);
}

if (errors.length > 0) {
  console.error(`VALIDATION FAILED (${errors.length} errors):`);
  for (const e of errors.slice(0, 40)) console.error(' -', e);
  process.exit(1);
}

console.log(`VALIDATION PASSED: ${total} unique chalk icons (${heroCount} hero20 = ${ratio.toFixed(1)}%, ${total - heroCount} sys80), ${androidIndex.size} Android symbols, ${webIndex.size} Web keys, 0 filters.`);
