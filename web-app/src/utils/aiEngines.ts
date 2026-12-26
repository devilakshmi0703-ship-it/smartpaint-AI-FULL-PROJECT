import type { Product, Sale } from '../types';

export interface ColorRecommendation {
  title: string;
  harmonyType: string;
  hex1: string;
  hex2: string;
  colorNames: string;
  reasoning: string;
  inventoryMatch: string;
}

const NAMED_COLORS: [string, string][] = [
  ['Ivory Whisper', '#FFFDF2'], ['Pure White', '#FFFFFF'], ['Warm Cream', '#FFF3D6'],
  ['Linen Beige', '#EDE3D2'], ['Soft Dove Grey', '#D8DCE3'], ['Slate Mist', '#9AA5B4'],
  ['Charcoal Matte', '#363C44'], ['Midnight Navy', '#1A237E'], ['Royal Indigo', '#3949AB'],
  ['Sky Breeze', '#8EC5FC'], ['Ocean Teal', '#008080'], ['Seafoam Calm', '#9FE2BF'],
  ['Sage Leaf', '#87A96B'], ['Emerald Luxe', '#2E8B57'], ['Olive Earth', '#6B7B3F'],
  ['Soft Lavender', '#D7C9F2'], ['Dusty Plum', '#7D5A7E'], ['Terracotta Clay', '#C86D51'],
  ['Warm Coral', '#F28B6B'], ['Sunset Ochre', '#D49B35'], ['Butter Lemon', '#F9E784'],
  ['Sandstone Tan', '#C9B193'], ['Espresso Oak', '#5B4033'], ['Blush Rose', '#E8B4B8'],
];

function hexToRgb(hex: string): [number, number, number] {
  const clean = hex.replace('#', '');
  const full = clean.length === 3 ? clean.split('').map((c) => c + c).join('') : clean;
  const num = parseInt(full, 16);
  if (Number.isNaN(num)) return [57, 73, 171];
  return [(num >> 16) & 255, (num >> 8) & 255, num & 255];
}

function rgbToHex(r: number, g: number, b: number): string {
  const toHex = (n: number) => Math.max(0, Math.min(255, Math.round(n))).toString(16).padStart(2, '0');
  return `#${toHex(r)}${toHex(g)}${toHex(b)}`.toUpperCase();
}

function rgbToHsv(r: number, g: number, b: number): [number, number, number] {
  const rf = r / 255, gf = g / 255, bf = b / 255;
  const max = Math.max(rf, gf, bf), min = Math.min(rf, gf, bf);
  const d = max - min;
  let h = 0;
  if (d !== 0) {
    if (max === rf) h = ((gf - bf) / d) % 6;
    else if (max === gf) h = (bf - rf) / d + 2;
    else h = (rf - gf) / d + 4;
    h *= 60;
    if (h < 0) h += 360;
  }
  return [h, max === 0 ? 0 : d / max, max];
}

function hsvToHex(h: number, s: number, v: number): string {
  const hh = ((h % 360) + 360) % 360;
  const c = v * s;
  const x = c * (1 - Math.abs(((hh / 60) % 2) - 1));
  const m = v - c;
  let r = 0, g = 0, b = 0;
  if (hh < 60) [r, g, b] = [c, x, 0];
  else if (hh < 120) [r, g, b] = [x, c, 0];
  else if (hh < 180) [r, g, b] = [0, c, x];
  else if (hh < 240) [r, g, b] = [0, x, c];
  else if (hh < 300) [r, g, b] = [x, 0, c];
  else [r, g, b] = [c, 0, x];
  return rgbToHex((r + m) * 255, (g + m) * 255, (b + m) * 255);
}

function clamp(v: number, min: number, max: number): number {
  return Math.max(min, Math.min(max, v));
}

export function colorDistanceRgb(r1: number, g1: number, b1: number, r2: number, g2: number, b2: number): number {
  const rMean = (r1 + r2) * 0.5;
  const dr = r1 - r2, dg = g1 - g2, db = b1 - b2;
  return Math.sqrt((2 + rMean / 256) * dr * dr + 4 * dg * dg + (2 + (255 - rMean) / 256) * db * db);
}

export function nearestColorName(hex: string): string {
  const [r, g, b] = hexToRgb(hex);
  let best = 'Custom Shade';
  let bestDist = Infinity;
  for (const [name, refHex] of NAMED_COLORS) {
    const [rr, rg, rb] = hexToRgb(refHex);
    const d = colorDistanceRgb(r, g, b, rr, rg, rb);
    if (d < bestDist) {
      bestDist = d;
      best = name;
    }
  }
  return best;
}

export function generateColorHarmonies(
  baseHex: string,
  roomType: string,
  lighting: string,
  inventory: Product[]
): ColorRecommendation[] {
  const [r, g, b] = hexToRgb(baseHex);
  let [h, s, v] = rgbToHsv(r, g, b);

  let satScale = 0.82;
  let valShift = 0.06;
  let roomHint = 'Harmonized mid-tone balance suited for living spaces.';
  switch (roomType) {
    case 'Bedroom': satScale = 0.65; valShift = 0.10; roomHint = 'Softened saturation promotes restful calm.'; break;
    case 'Kitchen': satScale = 0.85; valShift = 0.12; roomHint = 'Higher brightness enhances cleanliness and light reflection.'; break;
    case 'Office': satScale = 0.70; valShift = 0.04; roomHint = 'Balanced low-glare contrast supports sustained focus.'; break;
    case 'Bathroom': satScale = 0.55; valShift = 0.15; roomHint = 'Airy high-value tones make compact spaces feel larger.'; break;
    case 'Exterior': satScale = 0.80; valShift = -0.08; roomHint = 'Slightly deeper values resist harsh sunlight glare and fading.'; break;
    case 'Kids Room': satScale = 0.95; valShift = 0.10; roomHint = 'Playful balanced energy without overwhelming brightness.'; break;
  }

  if (lighting === 'Warm') h = (h + 6) % 360;
  else if (lighting === 'Cool') h = (h + 354) % 360;

  const tuned = hsvToHex(h, clamp(s * satScale, 0.08, 0.95), clamp(v + valShift, 0.20, 0.97));
  const comp = hsvToHex(h + 180, clamp(s * satScale * 0.85, 0.10, 0.90), clamp(v + valShift, 0.22, 0.96));
  const analog = hsvToHex(h + 30, clamp(s * satScale * 0.80, 0.10, 0.90), clamp(v + valShift + 0.04, 0.25, 0.97));
  const triad = hsvToHex(h + 120, clamp(s * satScale * 0.72, 0.12, 0.85), clamp(v + 0.05, 0.28, 0.95));
  const split = hsvToHex(h + 150, clamp(s * satScale * 0.75, 0.10, 0.85), clamp(v + valShift, 0.25, 0.95));
  const lightTint = hsvToHex(h, clamp(s * 0.28, 0.04, 0.35), 0.95);
  const darkShade = hsvToHex(h, clamp(s * 0.95, 0.25, 0.95), clamp(v * 0.48, 0.14, 0.45));

  const findMatch = (targetHex: string) => {
    const [tr, tg, tb] = hexToRgb(targetHex);
    let best: Product | null = null;
    let bestDist = Infinity;
    for (const p of inventory) {
      if (!p.color_code || !p.color_code.startsWith('#')) continue;
      const [pr, pg, pb] = hexToRgb(p.color_code);
      const d = colorDistanceRgb(tr, tg, tb, pr, pg, pb);
      if (d < bestDist) { bestDist = d; best = p; }
    }
    if (best && bestDist < 190) {
      return `In-stock match: ${best.name} (${best.color}) • ${best.quantity} left`;
    }
    return '';
  };

  const make = (title: string, harmonyType: string, hex1: string, hex2: string, reason: string): ColorRecommendation => ({
    title,
    harmonyType,
    hex1,
    hex2,
    colorNames: `${nearestColorName(hex1)} (${hex1}) & ${nearestColorName(hex2)} (${hex2})`,
    reasoning: reason,
    inventoryMatch: findMatch(hex1),
  });

  return [
    make('Signature Complementary', 'Complementary (+180°)', tuned, comp, `${roomHint} Opposite hues create vibrant focal accent contrast.`),
    make('Seamless Analogous', 'Analogous (+30°)', tuned, analog, `${roomHint} Adjacent hues deliver smooth, cohesive wall transitions.`),
    make('Balanced Triadic', 'Triadic (+120°)', tuned, triad, `${roomHint} High-harmony 120° spacing adds designer character.`),
    make('Split-Complementary Accent', 'Split-Comp (+150°)', tuned, split, `${roomHint} Softer visual tension than pure complements.`),
    make('Light & Dark Tonal Pair', 'Monochromatic', lightTint, darkShade, 'Pairs an expansive light main wall with a grounded dark trim/accent.'),
  ];
}

export interface ProductInsight {
  name: string;
  soldQty: number;
  currentStock: number;
  dailyRate: number;
  daysLeft: number;
  suggestedReorder: number;
  estCost: number;
  category: 'Fast-Moving' | 'Slow-Moving' | 'Dead Stock';
}

export interface ForecastReport {
  hasSufficientData: boolean;
  explanation: string;
  totalBills: number;
  distinctDays: number;
  forecast7d: number;
  forecast30d: number;
  dailyAverage: number;
  confidencePct: number;
  trendLabel: string;
  dailySeries: { date: string; total: number }[];
  fastMoving: ProductInsight[];
  slowMoving: ProductInsight[];
  reorderSuggestions: ProductInsight[];
}

export function analyzeBusinessForecast(sales: Sale[], inventory: Product[]): ForecastReport {
  if (!sales.length || sales.length < 3) {
    return {
      hasSufficientData: false,
      explanation: `Insufficient sales history for reliable AI forecasting. Current records: ${sales.length} bill(s). Record at least 3 sales across 2+ different days in Quick Bill to unlock trend regression, demand forecasting, and replenishment recommendations.`,
      totalBills: sales.length,
      distinctDays: 0,
      forecast7d: 0,
      forecast30d: 0,
      dailyAverage: 0,
      confidencePct: 0,
      trendLabel: 'Insufficient Data',
      dailySeries: [],
      fastMoving: [],
      slowMoving: [],
      reorderSuggestions: [],
    };
  }

  const dailyMap = new Map<string, number>();
  const qtyByProduct = new Map<string, number>();

  for (const s of sales) {
    const dateKey = s.sale_date && s.sale_date.length >= 10 ? s.sale_date.slice(0, 10) : 'unknown';
    dailyMap.set(dateKey, (dailyMap.get(dateKey) || 0) + Number(s.total_price));

    const raw = s.item_name || '';
    const base = raw.includes(' (') ? raw.slice(0, raw.indexOf(' (')).trim() : raw.trim();
    const key = base.toLowerCase();
    qtyByProduct.set(key, (qtyByProduct.get(key) || 0) + Number(s.quantity));
  }

  const dailySeries = Array.from(dailyMap.entries())
    .sort(([a], [b]) => a.localeCompare(b))
    .map(([date, total]) => ({ date, total }));

  const n = dailySeries.length;
  if (n < 2) {
    return {
      hasSufficientData: false,
      explanation: `All ${sales.length} sales occurred on a single day (${dailySeries[0]?.date || 'unknown'}). Sales spanning at least 2 distinct days are required to compute a meaningful trend slope and avoid fake predictions.`,
      totalBills: sales.length,
      distinctDays: n,
      forecast7d: 0,
      forecast30d: 0,
      dailyAverage: dailySeries[0]?.total || 0,
      confidencePct: 0,
      trendLabel: 'Single-Day Data Only',
      dailySeries,
      fastMoving: [],
      slowMoving: [],
      reorderSuggestions: [],
    };
  }

  let sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
  for (let i = 0; i < n; i++) {
    const y = dailySeries[i].total;
    sumX += i; sumY += y; sumXY += i * y; sumXX += i * i;
  }
  const denom = n * sumXX - sumX * sumX;
  const slope = denom !== 0 ? (n * sumXY - sumX * sumY) / denom : 0;
  const intercept = (sumY - slope * sumX) / n;
  const meanY = sumY / n;

  let ssTot = 0, ssRes = 0;
  for (let i = 0; i < n; i++) {
    const y = dailySeries[i].total;
    const pred = intercept + slope * i;
    ssTot += (y - meanY) ** 2;
    ssRes += (y - pred) ** 2;
  }
  const r2 = ssTot > 0 ? clamp(1 - ssRes / ssTot, 0, 1) : 0.25;
  const confidencePct = clamp(r2 * 70 + Math.min(25, n * 3), 15, 95);

  let ewma = dailySeries[0].total;
  for (let i = 1; i < n; i++) {
    ewma = 0.4 * dailySeries[i].total + 0.6 * ewma;
  }

  let f7 = 0;
  for (let k = 1; k <= 7; k++) {
    f7 += 0.55 * Math.max(0, intercept + slope * (n - 1 + k)) + 0.45 * ewma;
  }
  let f30 = 0;
  for (let k = 1; k <= 30; k++) {
    f30 += 0.45 * Math.max(0, intercept + slope * (n - 1 + Math.min(k, 14))) + 0.55 * ewma;
  }

  const slopePct = meanY > 0 ? (slope / meanY) * 100 : 0;
  const trendLabel =
    slopePct > 3 ? `Growing (+${slopePct.toFixed(1)}%/day)` :
    slopePct < -3 ? `Declining (${slopePct.toFixed(1)}%/day)` :
    'Stable';

  const fastMoving: ProductInsight[] = [];
  const slowMoving: ProductInsight[] = [];
  const reorderSuggestions: ProductInsight[] = [];

  for (const it of inventory) {
    const sold = qtyByProduct.get(it.name.trim().toLowerCase()) || 0;
    const dailyRate = sold / Math.max(1, n);
    const daysLeft = dailyRate > 0 ? Math.floor(it.quantity / dailyRate) : 999;
    const minStock = it.min_stock || 5;
    const targetStock = Math.ceil(Math.max(minStock * 2, dailyRate * 30));
    const needed = Math.max(0, targetStock - it.quantity);
    const unitCost = it.purchase_price && it.purchase_price > 0 ? it.purchase_price : it.price * 0.72;
    const category = sold === 0 ? 'Dead Stock' : dailyRate >= 1 || sold >= 5 ? 'Fast-Moving' : 'Slow-Moving';
    const insight: ProductInsight = {
      name: it.name,
      soldQty: sold,
      currentStock: it.quantity,
      dailyRate,
      daysLeft,
      suggestedReorder: needed,
      estCost: needed * unitCost,
      category,
    };
    if (category === 'Fast-Moving') fastMoving.push(insight);
    else slowMoving.push(insight);
    if (needed > 0 && (it.quantity <= minStock || daysLeft <= 14)) reorderSuggestions.push(insight);
  }

  fastMoving.sort((a, b) => b.soldQty - a.soldQty);
  slowMoving.sort((a, b) => a.soldQty - b.soldQty);
  reorderSuggestions.sort((a, b) => a.daysLeft - b.daysLeft);

  return {
    hasSufficientData: true,
    explanation: `Analyzed ${sales.length} sales entries across ${n} distinct day(s) using OLS Linear Regression blended with EWMA (α=0.4). Daily average: ₹ ${meanY.toFixed(2)}.`,
    totalBills: sales.length,
    distinctDays: n,
    forecast7d: f7,
    forecast30d: f30,
    dailyAverage: meanY,
    confidencePct,
    trendLabel,
    dailySeries,
    fastMoving,
    slowMoving,
    reorderSuggestions,
  };
}
