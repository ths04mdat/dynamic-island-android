#!/usr/bin/env node
import fs from 'node:fs';
import path from 'node:path';

const ROOT = path.resolve(import.meta.dirname, '..');
const CATALOG_PATH = path.join(ROOT, 'design-system', 'chalk-icons-catalog.json');
const KT_OUT = path.join(ROOT, 'app', 'src', 'main', 'java', 'com', 'oppo', 'dynamicisland', 'ui', 'icons', 'ChalkIcons.kt');
const WEB_OUT = path.join(ROOT, 'docs', 'js', 'icons.js');

const catalog = JSON.parse(fs.readFileSync(CATALOG_PATH, 'utf8'));
const icons = catalog.icons;

// 1. Build Android ChalkIcons.kt
const androidMap = new Map(); // androidName -> { id, tier, paths }
const heroAndroidNames = new Set();

for (const [id, entry] of Object.entries(icons)) {
  const normPaths = entry.paths.map(p => (
    typeof p === 'string'
      ? { d: p, w: 1.85 }
      : { d: p.d, w: Number((p.w ?? 1.85).toFixed(2)) }
  ));
  for (const aName of (entry.android || [])) {
    androidMap.set(aName, { id, tier: entry.tier, paths: normPaths });
    if (entry.tier === 'hero20') heroAndroidNames.add(aName);
  }
}

const sortedAndroidNames = [...androidMap.keys()].sort();

const ktLines = [
  'package com.oppo.dynamicisland.ui.icons',
  '',
  'import androidx.compose.ui.graphics.Color',
  'import androidx.compose.ui.graphics.SolidColor',
  'import androidx.compose.ui.graphics.StrokeCap',
  'import androidx.compose.ui.graphics.StrokeJoin',
  'import androidx.compose.ui.graphics.vector.ImageVector',
  'import androidx.compose.ui.graphics.vector.PathParser',
  'import androidx.compose.ui.unit.dp',
  '',
  '/**',
  ' * AUTO-GENERATED from design-system/chalk-icons-catalog.json by scripts/generate_chalk_icons.mjs.',
  ' * 100% pure-vector Chalk-on-Blackboard x ToQGer Rainbow Line icon set (zero filters/bitmaps).',
  ' * Every icon uses a 24x24 viewport, StrokeCap.Round, StrokeJoin.Round, organic Q-curves,',
  ' * and deliberate open-path chalk gaps complying with DESIGN.md (80/20 rule).',
  ' */',
  'data class ChalkStrokePath(',
  '    val d: String,',
  '    val strokeWidth: Float = 1.85f',
  ')',
  '',
  'object ChalkIcons {',
  '    private val cache = HashMap<String, ImageVector>(160)',
  '',
  '    val heroIconNames: Set<String> = setOf(',
  ...[...heroAndroidNames].sort().map((n, i, arr) => `        "${n}"${i < arr.length - 1 ? ',' : ''}`),
  '    )',
  '',
  '    val allIconSpecs: Map<String, List<ChalkStrokePath>> = linkedMapOf('
];

for (let i = 0; i < sortedAndroidNames.length; i++) {
  const name = sortedAndroidNames[i];
  const { paths } = androidMap.get(name);
  const pathExprs = paths.map(p => `ChalkStrokePath("${p.d}", ${p.w}f)`).join(', ');
  const comma = i < sortedAndroidNames.length - 1 ? ',' : '';
  ktLines.push(`        "${name}" to listOf(${pathExprs})${comma}`);
}

ktLines.push(
  '    )',
  '',
  '    private fun buildVector(name: String): ImageVector {',
  '        val specs = allIconSpecs[name] ?: allIconSpecs["AutoAwesome"]!!',
  '        val builder = ImageVector.Builder(',
  '            name = "Chalk_$name",',
  '            defaultWidth = 24.dp,',
  '            defaultHeight = 24.dp,',
  '            viewportWidth = 24f,',
  '            viewportHeight = 24f',
  '        )',
  '        val parser = PathParser()',
  '        for (stroke in specs) {',
  '            val nodes = parser.parsePathString(stroke.d).toNodes()',
  '            builder.addPath(',
  '                pathData = nodes,',
  '                fill = null,',
  '                stroke = SolidColor(Color.Black),',
  '                strokeLineWidth = stroke.strokeWidth,',
  '                strokeLineCap = StrokeCap.Round,',
  '                strokeLineJoin = StrokeJoin.Round,',
  '                strokeLineMiter = 4f',
  '            )',
  '        }',
  '        return builder.build()',
  '    }',
  '',
  '    fun byName(name: String): ImageVector = cache.getOrPut(name) { buildVector(name) }',
  ''
);

for (const name of sortedAndroidNames) {
  ktLines.push(`    val ${name}: ImageVector get() = byName("${name}")`);
}
ktLines.push('}', '');

fs.mkdirSync(path.dirname(KT_OUT), { recursive: true });
fs.writeFileSync(KT_OUT, ktLines.join('\n'), 'utf8');

// 2. Build Web docs/js/icons.js (preserving shuffleSvg, repeatSvg, ALBUM_ARTS, APP_CATALOG, appBadgeHtml)
const existingWeb = fs.readFileSync(WEB_OUT, 'utf8');
const helperMarker = '  // Exact Spotify/YTM curved Shuffle SVG';
const helperIdx = existingWeb.indexOf(helperMarker);
if (helperIdx === -1) {
  throw new Error('Could not find helper marker in docs/js/icons.js');
}
const preservedTail = existingWeb.slice(helperIdx);

const webMap = new Map();
for (const [id, entry] of Object.entries(icons)) {
  const normPaths = entry.paths.map(p => (
    typeof p === 'string' ? [p, 1.85] : [p.d, Number((p.w ?? 1.85).toFixed(2))]
  ));
  for (const wKey of (entry.web || [])) {
    webMap.set(wKey, normPaths);
  }
}

const webLines = [
  '/* Dynamic Island v5.3.0 — Pure-Vector Chalk-on-Blackboard x ToQGer SVG Icon Library (Zero Filter) */',
  '/* AUTO-GENERATED icon table from design-system/chalk-icons-catalog.json via scripts/generate_chalk_icons.mjs */',
  '(function () {',
  '  const DI = (window.DI = window.DI || {});',
  '',
  '  const CHALK_PATHS = {'
];

const sortedWebKeys = [...webMap.keys()].sort();
for (let i = 0; i < sortedWebKeys.length; i++) {
  const key = sortedWebKeys[i];
  const paths = webMap.get(key);
  const comma = i < sortedWebKeys.length - 1 ? ',' : '';
  webLines.push(`    ${key}: ${JSON.stringify(paths)}${comma}`);
}

webLines.push(
  '  };',
  '',
  '  function icon(name, size, color, cls) {',
  '    const strokes = CHALK_PATHS[name] || CHALK_PATHS.sparkle;',
  '    const sz = size || 16;',
  '    const strokeCol = color || \'currentColor\';',
  '    const c = cls ? ` class="di-svg ${cls}"` : \' class="di-svg"\';',
  '    const inner = strokes.map(([d, w]) => `<path d="${d}" stroke="${strokeCol}" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round" fill="none"/>`).join(\'\');',
  '    return `<svg${c} width="${sz}" height="${sz}" viewBox="0 0 24 24" fill="none" aria-hidden="true">${inner}</svg>`;',
  '  }',
  '',
  preservedTail
);

fs.writeFileSync(WEB_OUT, webLines.join('\n'), 'utf8');
console.log(`GENERATED: ${KT_OUT} (${sortedAndroidNames.length} Android icons) & ${WEB_OUT} (${sortedWebKeys.length} Web icons)`);
