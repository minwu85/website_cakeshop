// Generates the demo cake pictures (SVG) in src/main/webapp/images/cakes/.
// The artwork is drawn by this script, so it is original and free of copyright.
// Usage (from the project folder):  node tools/make-cake-art.js
'use strict';
const fs = require('fs');
const path = require('path');

const OUT = path.join(__dirname, '..', 'src', 'main', 'webapp', 'images', 'cakes');
fs.mkdirSync(OUT, { recursive: true });

// ---------- helpers ----------
function rng(seed) { let s = seed >>> 0; return () => { s = (s * 1664525 + 1013904223) >>> 0; return s / 4294967296; }; }
function hex(c) { return [1, 3, 5].map(i => parseInt(c.slice(i, i + 2), 16)); }
function toHex(a) { return '#' + a.map(v => Math.max(0, Math.min(255, Math.round(v))).toString(16).padStart(2, '0')).join(''); }
function mix(c, t, k) { const a = hex(c), b = hex(t); return toHex(a.map((v, i) => v + (b[i] - v) * k)); }
const lighten = (c, k) => mix(c, '#ffffff', k);
const darken = (c, k) => mix(c, '#000000', k);
const f = n => Math.round(n * 10) / 10;

// ---------- toppings (each draws at the middle of the cake top) ----------
const T = {
  strawberry(cx, y, r, n = 5) {
    let s = '';
    for (let i = 0; i < n; i++) {
      const x = cx + (i - (n - 1) / 2) * 38, yy = y + 6 + (i % 2) * 10 - 20;
      s += `<g transform="translate(${f(x)} ${f(yy)})"><path d="M0 -14 C14 -14 20 -2 0 20 C-20 -2 -14 -14 0 -14Z" fill="#e63950"/><path d="M-8 -12 L0 -22 L8 -12 L0 -8Z" fill="#3f9a4b"/><g fill="#ffd9d9"><circle cx="-5" cy="-2" r="1.4"/><circle cx="4" cy="1" r="1.4"/><circle cx="-1" cy="8" r="1.4"/></g></g>`;
    }
    return s;
  },
  berries(cx, y, r, color = '#3d4fa8', n = 9, rnd) {
    let s = '';
    for (let i = 0; i < n; i++) {
      const a = rnd() * Math.PI * 2, d = rnd() * r * 0.72, x = cx + Math.cos(a) * d, yy = y + Math.sin(a) * d * 0.35 - 8, rr = 8 + rnd() * 3;
      s += `<circle cx="${f(x)}" cy="${f(yy)}" r="${f(rr)}" fill="${color}"/><circle cx="${f(x - 2.5)}" cy="${f(yy - 3)}" r="2.4" fill="#fff" opacity=".45"/><circle cx="${f(x)}" cy="${f(yy + 1)}" r="2" fill="${darken(color, .35)}"/>`;
    }
    return s;
  },
  cherry(cx, y) {
    return `<path d="M${cx} ${y - 16} q8 -26 24 -30" stroke="#4d7a2e" stroke-width="3" fill="none"/><circle cx="${cx}" cy="${y - 8}" r="13" fill="#b3122b"/><circle cx="${cx - 4}" cy="${y - 13}" r="3.5" fill="#fff" opacity=".5"/>`;
  },
  candles(cx, y, r, n = 3) {
    const cols = ['#ff6fa5', '#4fc3f7', '#ffd54f', '#81c784'];
    let s = '';
    for (let i = 0; i < n; i++) {
      const x = cx + (i - (n - 1) / 2) * 34, c = cols[i % cols.length];
      s += `<rect x="${f(x - 4)}" y="${y - 44}" width="8" height="38" rx="3" fill="${c}"/><rect x="${f(x - 4)}" y="${y - 36}" width="8" height="4" fill="#fff" opacity=".55"/><path d="M${f(x)} ${y - 66} q7 10 0 18 q-7 -8 0 -18Z" fill="#ffb300"/><path d="M${f(x)} ${y - 60} q3 5 0 9 q-3 -4 0 -9Z" fill="#fff3c4"/>`;
    }
    return s;
  },
  sprinkles(cx, y, r, rnd, n = 40) {
    const cols = ['#ff5a8a', '#ffd23f', '#3ec1d3', '#8e6bd9', '#ff8a3d', '#5ed38b'];
    let s = '';
    for (let i = 0; i < n; i++) {
      const a = rnd() * Math.PI * 2, d = Math.sqrt(rnd()) * r, x = cx + Math.cos(a) * d, yy = y + Math.sin(a) * d * 0.3 - 4;
      s += `<rect x="${f(x)}" y="${f(yy)}" width="9" height="3.2" rx="1.6" fill="${cols[i % cols.length]}" transform="rotate(${Math.round(rnd() * 180)} ${f(x)} ${f(yy)})"/>`;
    }
    return s;
  },
  flower(x, y, color = '#ff8fb1', size = 1, center = '#ffd54f') {
    let s = `<g transform="translate(${f(x)} ${f(y)}) scale(${size})">`;
    for (let i = 0; i < 5; i++) s += `<ellipse cx="0" cy="-11" rx="7" ry="11" fill="${color}" transform="rotate(${i * 72})"/>`;
    return s + `<circle r="5.5" fill="${center}"/></g>`;
  },
  flowers(cx, y, r, colors, rnd, n = 6) {
    let s = '';
    for (let i = 0; i < n; i++) {
      const x = cx + (i - (n - 1) / 2) * (r * 1.5 / n);
      s += T.leaf(x - 12, y - 4 + (i % 2) * 6, 30 + (i % 3) * 25) + T.flower(x, y - 8 + (i % 2) * 6, colors[i % colors.length], 0.8 + (i % 3) * 0.12);
    }
    return s;
  },
  leaf(x, y, rot = 0) {
    return `<path d="M${f(x)} ${f(y)} q10 -16 24 -8 q-8 16 -24 8Z" fill="#4c9a52" transform="rotate(${rot} ${f(x)} ${f(y)})"/>`;
  },
  rose(x, y, color = '#e8436a', size = 1) {
    let s = `<g transform="translate(${f(x)} ${f(y)}) scale(${size})"><circle r="15" fill="${darken(color, .1)}"/>`;
    [11, 7.5, 4.5].forEach((rr, i) => { s += `<circle r="${rr}" fill="${i % 2 ? darken(color, .18) : color}" stroke="${darken(color, .3)}" stroke-width="1"/>`; });
    return s + '</g>';
  },
  lemon(x, y, size = 1) {
    let s = `<g transform="translate(${f(x)} ${f(y)}) scale(${size})"><ellipse rx="22" ry="12" fill="#ffe14d" stroke="#f3b800" stroke-width="2"/><ellipse rx="17" ry="8.5" fill="#fff3a8"/>`;
    for (let i = 0; i < 6; i++) s += `<line x1="0" y1="0" x2="${f(Math.cos(i * 1.047) * 16)}" y2="${f(Math.sin(i * 1.047) * 8)}" stroke="#ffd633" stroke-width="1.4"/>`;
    return s + '</g>';
  },
  curls(cx, y, r, rnd, color = '#4a2a1a', n = 12) {
    let s = '';
    for (let i = 0; i < n; i++) {
      const a = rnd() * Math.PI * 2, d = Math.sqrt(rnd()) * r * 0.8, x = cx + Math.cos(a) * d, yy = y + Math.sin(a) * d * 0.3 - 6;
      s += `<rect x="${f(x)}" y="${f(yy)}" width="20" height="7" rx="3.5" fill="${i % 3 ? color : lighten(color, .2)}" transform="rotate(${Math.round(rnd() * 80 - 40)} ${f(x)} ${f(yy)})"/>`;
    }
    return s;
  },
  gold(cx, y, r, rnd, n = 14) {
    let s = '';
    for (let i = 0; i < n; i++) {
      const a = rnd() * Math.PI * 2, d = Math.sqrt(rnd()) * r * 0.85, x = cx + Math.cos(a) * d, yy = y + Math.sin(a) * d * 0.3 - 4, k = 4 + rnd() * 6;
      s += `<path d="M${f(x)} ${f(yy)} l${f(k)} ${f(-k * 0.4)} l${f(k * 0.6)} ${f(k * 0.7)} l${f(-k)} ${f(k * 0.3)}Z" fill="#e8b923" opacity=".95"/>`;
    }
    return s;
  },
  cubes(cx, y, r, rnd, color = '#ffa726', n = 10) {
    let s = '';
    for (let i = 0; i < n; i++) {
      const a = rnd() * Math.PI * 2, d = Math.sqrt(rnd()) * r * 0.75, x = cx + Math.cos(a) * d, yy = y + Math.sin(a) * d * 0.3 - 6;
      s += `<rect x="${f(x)}" y="${f(yy)}" width="14" height="14" rx="3" fill="${i % 2 ? color : lighten(color, .18)}" transform="rotate(${Math.round(rnd() * 60 - 30)} ${f(x)} ${f(yy)})"/>`;
    }
    return s;
  },
  dust(cx, y, r, rnd, color = '#5a3524', n = 60) {
    let s = '';
    for (let i = 0; i < n; i++) {
      const a = rnd() * Math.PI * 2, d = Math.sqrt(rnd()) * r * 0.95;
      s += `<circle cx="${f(cx + Math.cos(a) * d)}" cy="${f(y + Math.sin(a) * d * 0.32)}" r="${f(1 + rnd() * 2.2)}" fill="${color}" opacity=".75"/>`;
    }
    return s;
  },
  pearls(cx, y, r, n = 10, rnd) {
    let s = '';
    for (let i = 0; i < n; i++) {
      const a = (i / n) * Math.PI * 2, x = cx + Math.cos(a) * r * 0.82, yy = y + Math.sin(a) * r * 0.82 * 0.2;
      s += `<circle cx="${f(x)}" cy="${f(yy)}" r="5" fill="#fff" stroke="#e6dccf"/><circle cx="${f(x - 1.5)}" cy="${f(yy - 1.5)}" r="1.5" fill="#fff"/>`;
    }
    return s;
  },
  pumpkin(x, y) {
    return `<g transform="translate(${f(x)} ${f(y)})"><ellipse rx="19" ry="14" fill="#f08a24"/><ellipse rx="9" ry="14" fill="#f9a53f"/><rect x="-2" y="-20" width="4" height="8" rx="2" fill="#5a7d2b"/></g>`;
  },
  holly(x, y) {
    return T.leaf(x - 20, y, -20) + T.leaf(x + 4, y, 200) + `<circle cx="${f(x - 3)}" cy="${f(y - 2)}" r="5" fill="#d32f2f"/><circle cx="${f(x + 5)}" cy="${f(y - 1)}" r="5" fill="#c62828"/>`;
  },
};

// ---------- cake shapes ----------
function layerBlock(cx, base, w, h, color, edge) {
  const ry = w / 10;
  return `<ellipse cx="${cx}" cy="${base}" rx="${w / 2}" ry="${ry}" fill="${darken(color, .12)}"/>` +
    `<rect x="${f(cx - w / 2)}" y="${f(base - h)}" width="${w}" height="${h}" fill="${color}"/>` +
    `<rect x="${f(cx - w / 2)}" y="${f(base - h)}" width="${f(w * 0.12)}" height="${h}" fill="#fff" opacity=".10"/>` +
    `<ellipse cx="${cx}" cy="${base - h}" rx="${w / 2}" ry="${ry}" fill="${edge || lighten(color, .18)}"/>`;
}
function drip(cx, topY, w, color, rnd) {
  const n = Math.round(w / 38), seg = w / n, x0 = cx - w / 2;
  let d = `M${f(x0)} ${f(topY)}`;
  for (let i = 0; i < n; i++) {
    const x1 = x0 + i * seg, len = 16 + rnd() * 34;
    d += ` L${f(x1 + seg * .16)} ${f(topY)} L${f(x1 + seg * .16)} ${f(topY + len)} Q${f(x1 + seg * .5)} ${f(topY + len + 18)} ${f(x1 + seg * .84)} ${f(topY + len)} L${f(x1 + seg * .84)} ${f(topY)}`;
  }
  return `<path d="${d} L${f(x0 + w)} ${f(topY - 6)} L${f(x0)} ${f(topY - 6)}Z" fill="${color}"/>`;
}

function layered(spec, rnd) {
  const cx = 300, base0 = 360, w = spec.width || 290, h = spec.layerHeight || 58;
  let s = '', base = base0, top = base0;
  spec.layers.forEach((c, i) => {
    s += layerBlock(cx, base, w, h, c, i === spec.layers.length - 1 ? spec.frosting : null);
    if (i < spec.layers.length - 1) s += `<rect x="${f(cx - w / 2)}" y="${f(base - h - 4)}" width="${w}" height="8" fill="${spec.filling || spec.frosting}"/>`;
    top = base - h;
    base -= h;
  });
  if (spec.frostedSides) {
    const totalH = h * spec.layers.length;
    s = `<ellipse cx="${cx}" cy="${base0}" rx="${w / 2}" ry="${w / 10}" fill="${darken(spec.frosting, .12)}"/><rect x="${f(cx - w / 2)}" y="${f(base0 - totalH)}" width="${w}" height="${totalH}" fill="${spec.frosting}"/>` +
      `<rect x="${f(cx - w / 2)}" y="${f(base0 - totalH)}" width="${f(w * .12)}" height="${totalH}" fill="#fff" opacity=".18"/>` +
      spec.layers.map((c, i) => `<rect x="${f(cx - w / 2 + 6)}" y="${f(base0 - h * (i + 1) + h * .35)}" width="${w - 12}" height="${f(h * .3)}" rx="8" fill="${c}" opacity=".9"/>`).join('') +
      `<ellipse cx="${cx}" cy="${top}" rx="${w / 2}" ry="${w / 10}" fill="${lighten(spec.frosting, .2)}"/>`;
  }
  if (spec.drip) s += drip(cx, top, w, spec.drip, rnd) + `<ellipse cx="${cx}" cy="${top}" rx="${w / 2}" ry="${w / 10}" fill="${spec.dripTop || lighten(spec.drip, .1)}"/>`;
  return { svg: s, cx, top, w };
}

function tiers(spec, rnd) {
  let s = '', base = 362;
  const widths = [300, 220, 150], h = 62;
  widths.forEach((w, i) => {
    s += layerBlock(300, base, w, h, spec.layers[i % spec.layers.length], spec.frosting);
    s += T.pearls(300, base - 2, w / 2 * 0.98, Math.round(w / 22), rnd).replace(/cy="/g, 'cy="');
    base -= h;
  });
  return { svg: s, cx: 300, top: base, w: 150 };
}

function naked(spec, rnd) {
  const cx = 300, w = 270, h = 60;
  let s = '', base = 360;
  for (let i = 0; i < 3; i++) {
    s += layerBlock(cx, base, w, h, spec.layers[0], lighten(spec.layers[0], .25));
    s += `<rect x="${cx - w / 2}" y="${base - h - 6}" width="${w}" height="12" rx="6" fill="${spec.frosting}"/>`;
    for (let k = 0; k < 6; k++) s += `<circle cx="${f(cx - w / 2 + 18 + k * 46)}" cy="${base - h - 6}" r="9" fill="${spec.frosting}"/>`;
    base -= h;
  }
  s += `<ellipse cx="${cx}" cy="${base}" rx="${w / 2}" ry="${w / 10}" fill="${spec.frosting}"/>`;
  return { svg: s, cx, top: base, w };
}

function cheesecake(spec, rnd) {
  const cx = 300, w = 300;
  let s = layerBlock(cx, 362, w, 30, '#c58a4e', '#d9a266');
  s += layerBlock(cx, 332, w, 82, '#fff3d6', '#fffaf0');
  s += `<ellipse cx="${cx}" cy="250" rx="${w / 2}" ry="${w / 10}" fill="${spec.sauce}"/>`;
  s += drip(cx, 250, w, spec.sauce, rnd) + `<ellipse cx="${cx}" cy="250" rx="${w / 2}" ry="${w / 10}" fill="${lighten(spec.sauce, .12)}"/>`;
  return { svg: s, cx, top: 250, w };
}

function cupcake(x, y, liner, frost, rnd, top) {
  let s = `<g transform="translate(${x} ${y}) scale(1.3)">`;
  s += `<path d="M-46 0 L-36 -62 L36 -62 L46 0 Q0 14 -46 0Z" fill="${liner}"/>`;
  for (let i = -3; i <= 3; i++) s += `<path d="M${i * 11} -62 L${i * 12.5} 4" stroke="${darken(liner, .15)}" stroke-width="2" opacity=".6"/>`;
  s += `<ellipse cx="0" cy="-62" rx="44" ry="12" fill="${darken(frost, .08)}"/><ellipse cx="0" cy="-76" rx="36" ry="12" fill="${frost}"/><ellipse cx="0" cy="-90" rx="26" ry="10" fill="${lighten(frost, .08)}"/><ellipse cx="0" cy="-102" rx="14" ry="7" fill="${lighten(frost, .16)}"/>`;
  if (top === 'cherry') s += `<circle cx="0" cy="-112" r="9" fill="#c2182b"/><circle cx="-3" cy="-115" r="2.5" fill="#fff" opacity=".5"/>`;
  if (top === 'sprinkles') s += T.sprinkles(0, -90, 24, rnd, 14);
  if (top === 'berry') s += `<circle cx="0" cy="-113" r="9" fill="#d63a5c"/><circle cx="-3" cy="-116" r="2.4" fill="#fff" opacity=".5"/>`;
  if (top === 'choc') s += `<rect x="-10" y="-120" width="20" height="9" rx="3" fill="#4a2a1a"/>`;
  return s + '</g>';
}
function cupcakes(spec, rnd) {
  let s = cupcake(168, 352, spec.liners[0], spec.frostings[0], rnd, spec.tops[0]) + cupcake(432, 352, spec.liners[2 % spec.liners.length], spec.frostings[2 % spec.frostings.length], rnd, spec.tops[2 % spec.tops.length]);
  s += cupcake(300, 376, spec.liners[1], spec.frostings[1], rnd, spec.tops[1]);
  return { svg: s, cx: 300, top: 0, w: 0, noTop: true };
}

// ---------- scene ----------
function scene(spec, seed) {
  const rnd = rng(seed);
  let body;
  if (spec.shape === 'tiers') body = tiers(spec, rnd);
  else if (spec.shape === 'naked') body = naked(spec, rnd);
  else if (spec.shape === 'cheese') body = cheesecake(spec, rnd);
  else if (spec.shape === 'cupcakes') body = cupcakes(spec, rnd);
  else body = layered(spec, rnd);
  let top = '';
  if (!body.noTop) top = (spec.toppings || []).map(t => t(body.cx, body.top, body.w / 2, rnd)).join('');
  const [c1, c2] = spec.bg;
  const label = spec.title.replace(/&/g, '&amp;');
  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="60 78 480 384" role="img" aria-label="${label}">
<title>${label}</title>
<defs>
  <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${c1}"/><stop offset="1" stop-color="${c2}"/></linearGradient>
  <filter id="blur" x="-20%" y="-50%" width="140%" height="200%"><feGaussianBlur stdDeviation="7"/></filter>
</defs>
<rect width="600" height="480" fill="url(#bg)"/>
<circle cx="300" cy="235" r="205" fill="#fff" opacity=".38"/>
<circle cx="92" cy="92" r="46" fill="#fff" opacity=".22"/><circle cx="520" cy="130" r="30" fill="#fff" opacity=".28"/><circle cx="505" cy="395" r="54" fill="#fff" opacity=".18"/>
<ellipse cx="300" cy="402" rx="215" ry="22" fill="#000" opacity=".16" filter="url(#blur)"/>
<ellipse cx="300" cy="386" rx="226" ry="32" fill="#ffffff"/>
<ellipse cx="300" cy="383" rx="192" ry="24" fill="#f4ece3"/>
${body.svg}
${top}
</svg>
`;
}

// ---------- the demo range ----------
const berryBg = ['#ffe3ea', '#ffd0dc'], creamBg = ['#fff1dc', '#ffe0b8'], mintBg = ['#e1f6ec', '#c9ecdc'], choBg = ['#f3e0d2', '#e3c3ab'], skyBg = ['#e3efff', '#cfe0fb'], lilacBg = ['#efe6fb', '#ddd0f5'], sunBg = ['#fff6c9', '#ffe99a'];
const R = {}; // helper factories for toppings
const top = {
  strawberry: (n) => (cx, y, r) => T.strawberry(cx, y, r, n),
  berries: (color, n) => (cx, y, r, rnd) => T.berries(cx, y, r, color, n, rnd),
  cherry: () => (cx, y) => T.cherry(cx + 4, y),
  candles: (n) => (cx, y, r) => T.candles(cx, y, r, n),
  sprinkles: (n) => (cx, y, r, rnd) => T.sprinkles(cx, y, r, rnd, n),
  flowers: (cols) => (cx, y, r, rnd) => T.flowers(cx, y, r, cols, rnd),
  lemons: () => (cx, y) => T.lemon(cx - 48, y - 4, 1) + T.lemon(cx + 40, y + 2, 0.85) + T.leaf(cx - 12, y - 6, -30) + T.leaf(cx + 6, y - 4, 210),
  curls: (color) => (cx, y, r, rnd) => T.curls(cx, y, r, rnd, color),
  gold: () => (cx, y, r, rnd) => T.gold(cx, y, r, rnd),
  cubes: (color) => (cx, y, r, rnd) => T.cubes(cx, y, r, rnd, color),
  dust: (color) => (cx, y, r, rnd) => T.dust(cx, y, r, rnd, color),
  roses: (color) => (cx, y) => T.leaf(cx - 56, y - 2, -25) + T.leaf(cx + 30, y - 2, 205) + T.rose(cx - 40, y - 6, color, 1) + T.rose(cx + 6, y - 14, lighten(color, .1), 1.2) + T.rose(cx + 52, y - 4, color, 0.9),
  pumpkins: () => (cx, y) => T.pumpkin(cx - 30, y - 6) + T.pumpkin(cx + 28, y - 4) + T.leaf(cx - 4, y - 12, -20),
  holly: () => (cx, y, r) => T.holly(cx - 60, y - 2) + T.holly(cx, y - 8) + T.holly(cx + 60, y - 2),
};

const CAKES = [
  { code: 'C001', title: 'Chocolate Birthday Cake', bg: berryBg, layers: ['#6b3a22', '#5a2f1b', '#6b3a22'], frosting: '#7a4a30', filling: '#c9967a', drip: '#3b1d10', toppings: [top.sprinkles(46), top.candles(3)] },
  { code: 'C002', title: 'Strawberry Fresh Cake', bg: berryBg, layers: ['#fff0d2', '#ffe6bd'], frosting: '#fff9f2', filling: '#ff7b93', frostedSides: true, toppings: [top.strawberry(5)] },
  { code: 'C003', title: 'New York Cheesecake', bg: skyBg, shape: 'cheese', sauce: '#c2284f', toppings: [top.berries('#d6335c', 7), top.berries('#3d4fa8', 5)] },
  { code: 'C004', title: 'Red Velvet Dream', bg: berryBg, layers: ['#b3202f', '#a31c2a', '#b3202f'], frosting: '#fff7ee', filling: '#fffaf3', frostedSides: false, toppings: [top.dust('#b3202f'), top.cherry()] },
  { code: 'C005', title: 'Rainbow Celebration Cake', bg: lilacBg, layers: ['#ff6b8b', '#ffb347', '#ffe066', '#6bd6a2', '#5aa9ff'], layerHeight: 40, frosting: '#fffaf4', filling: '#ffffff', toppings: [top.sprinkles(60), top.candles(1)] },
  { code: 'C006', title: 'Classic Wedding Tiers', bg: creamBg, shape: 'tiers', layers: ['#fffdf8'], frosting: '#ffffff', toppings: [top.flowers(['#ffb7c9', '#ffffff', '#ffd6e0'])] },
  { code: 'C007', title: 'Blueberry Cloud Cake', bg: skyBg, layers: ['#fff7e6', '#fff1d1'], frosting: '#f6f2ff', filling: '#6a5acd', frostedSides: true, toppings: [top.berries('#3d4fa8', 12)] },
  { code: 'C008', title: 'Matcha Green Tea Cake', bg: mintBg, layers: ['#a9cf7a', '#9bc46c', '#a9cf7a'], frosting: '#f4fbe9', filling: '#e5f2d0', toppings: [top.gold(), top.berries('#d6335c', 3)] },
  { code: 'C009', title: 'Lemon Sunshine Cake', bg: sunBg, layers: ['#ffe589', '#ffd964'], frosting: '#fffbe6', filling: '#ffe14d', frostedSides: true, toppings: [top.lemons()] },
  { code: 'C010', title: 'Salted Caramel Drip', bg: creamBg, layers: ['#e9b878', '#dcab68', '#e9b878'], frosting: '#f6dcb3', filling: '#c98a3c', drip: '#b86f1f', toppings: [top.gold(), top.curls('#7a4a22')] },
  { code: 'C011', title: 'Triple Chocolate Fudge', bg: choBg, layers: ['#3d2314', '#2f1a0e', '#3d2314'], frosting: '#4a2a1a', filling: '#7a4a30', drip: '#241108', dripTop: '#35190c', toppings: [top.curls('#7a4a22'), top.cherry()] },
  { code: 'C012', title: 'Mango Passion Mousse', bg: sunBg, layers: ['#ffd27a', '#ffc45c'], frosting: '#fff0c8', filling: '#ff9f1c', drip: '#ff9f1c', toppings: [top.cubes('#ffa726')] },
  { code: 'C013', title: 'Coffee Tiramisu Cake', bg: choBg, layers: ['#f2dcc0', '#7a5338', '#f2dcc0', '#7a5338'], layerHeight: 44, frosting: '#fbf1e0', filling: '#fffaf0', toppings: [top.dust('#4a2a1a')] },
  { code: 'C014', title: 'Pumpkin Spice Autumn Cake', bg: creamBg, layers: ['#e48a2e', '#d97c20', '#e48a2e'], frosting: '#fff4e0', filling: '#fff4e0', drip: '#fff4e0', dripTop: '#fffaf0', toppings: [top.pumpkins(), top.dust('#8a4a1c')] },
  { code: 'C015', title: 'Winter Berry Wreath Cake', bg: mintBg, layers: ['#fffdf8', '#fff7ec'], frosting: '#ffffff', filling: '#ffffff', frostedSides: true, toppings: [top.holly(), top.pearls ? (cx, y, r, rnd) => T.pearls(cx, y - 2, r * .9, 14, rnd) : null].filter(Boolean) },
  { code: 'C016', title: 'Cupcake Party Box', bg: lilacBg, shape: 'cupcakes', liners: ['#ff7aa8', '#5aa9ff', '#ffc94d'], frostings: ['#ffd6e6', '#fff1c9', '#dff0ff'], tops: ['sprinkles', 'cherry', 'berry'] },
  { code: 'C017', title: 'Rose Garden Naked Cake', bg: berryBg, shape: 'naked', layers: ['#f7e3c3'], frosting: '#fffaf3', toppings: [top.roses('#e8436a')] },
  { code: 'C018', title: 'Vanilla Bean Cupcakes', bg: creamBg, shape: 'cupcakes', liners: ['#f2d7a8', '#e6bd7a', '#f2d7a8'], frostings: ['#fff8ec', '#ffffff', '#fff3df'], tops: ['choc', 'cherry', 'berry'] },
];

CAKES.forEach((c, i) => {
  fs.writeFileSync(path.join(OUT, c.code.toLowerCase() + '.svg'), scene(c, 1000 + i * 77));
});

// hero picture (wide, no plate shadow tricks): reuse the chocolate-drip cake on a pink scene
const hero = { code: 'hero', title: 'A chocolate drip birthday cake with strawberries', bg: ['#ffe3ea', '#ffc9d6'], layers: ['#6b3a22', '#7c4630', '#6b3a22'], frosting: '#f6dcb3', filling: '#f3c9a6', drip: '#3b1d10', toppings: [top.strawberry(5), top.candles(3)] };
fs.writeFileSync(path.join(OUT, 'hero.svg'), scene(hero, 4242));

console.log('wrote', CAKES.length + 1, 'pictures to', OUT);
