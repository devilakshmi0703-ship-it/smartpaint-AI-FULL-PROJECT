import { useRef, useState, useEffect, type ChangeEvent, type MouseEvent } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Upload, RotateCcw, Download, MousePointerClick, Paintbrush, Eraser } from 'lucide-react';
import { colorDistanceRgb, nearestColorName } from '../utils/aiEngines';
import { PageHeader } from '../components/ui/Common';
import { useToast } from '../store/ToastContext';

const PRESET_COLORS = [
  '#8EC5FC', '#D7C9F2', '#C86D51', '#2E8B57', '#008080',
  '#EDE3D2', '#F9E784', '#F28B6B', '#9AA5B4', '#3949AB', '#FFF3D6', '#87A96B',
];

type TouchMode = 'tap' | 'brush' | 'erase';

interface EngineState {
  width: number;
  height: number;
  original: Uint8ClampedArray;
  luminance: Float32Array;
  edgeMag: Float32Array;
  mask: Float32Array;
}

function hexToRgb(hex: string): [number, number, number] {
  const num = parseInt(hex.replace('#', ''), 16);
  return [(num >> 16) & 255, (num >> 8) & 255, num & 255];
}

export function WallVisualizerPage() {
  const { showToast } = useToast();
  const [searchParams] = useSearchParams();
  const initialColor = searchParams.get('color');

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const engineRef = useRef<EngineState | null>(null);
  const drawingRef = useRef(false);

  const [hasImage, setHasImage] = useState(false);
  const [selectedColor, setSelectedColor] = useState(
    initialColor && /^#[0-9A-Fa-f]{6}$/.test(initialColor) ? initialColor.toUpperCase() : '#8EC5FC'
  );
  const [mode, setMode] = useState<TouchMode>('tap');
  const [tolerance, setTolerance] = useState(38);
  const [splitPct, setSplitPct] = useState(0);
  const [hint, setHint] = useState('Upload a room photo, then click directly on a wall to segment and paint it.');

  const renderCanvas = (colorHex = selectedColor, split = splitPct) => {
    const engine = engineRef.current;
    const canvas = canvasRef.current;
    if (!engine || !canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const { width, height, original, luminance, mask } = engine;
    const [pR, pG, pB] = hexToRgb(colorHex);
    const targetLum = Math.max(18, 0.299 * pR + 0.587 * pG + 0.114 * pB);

    let sumLum = 0;
    let lumCount = 0;
    for (let i = 0; i < mask.length; i++) {
      if (mask[i] > 120) { sumLum += luminance[i]; lumCount++; }
    }
    const wallMeanLum = lumCount > 0 ? Math.max(25, sumLum / lumCount) : 160;
    const splitX = Math.floor((split / 100) * width);

    const out = new Uint8ClampedArray(original.length);
    for (let y = 0; y < height; y++) {
      for (let x = 0; x < width; x++) {
        const idx = y * width + x;
        const pIdx = idx * 4;
        const alpha = mask[idx] / 255;

        if (x < splitX || alpha <= 0.01) {
          out[pIdx] = original[pIdx];
          out[pIdx + 1] = original[pIdx + 1];
          out[pIdx + 2] = original[pIdx + 2];
          out[pIdx + 3] = 255;
          continue;
        }

        const ratio = Math.max(0.28, Math.min(1.55, luminance[idx] / wallMeanLum));
        const strength = Math.min(0.92, alpha * 0.9);
        let sR = pR * ratio, sG = pG * ratio, sB = pB * ratio;
        if (targetLum < 90 && ratio > 1.15) {
          const spec = (ratio - 1.15) * 38;
          sR += spec; sG += spec; sB += spec;
        }

        out[pIdx] = Math.min(255, Math.max(0, original[pIdx] * (1 - strength) + sR * strength));
        out[pIdx + 1] = Math.min(255, Math.max(0, original[pIdx + 1] * (1 - strength) + sG * strength));
        out[pIdx + 2] = Math.min(255, Math.max(0, original[pIdx + 2] * (1 - strength) + sB * strength));
        out[pIdx + 3] = 255;
      }
    }

    ctx.putImageData(new ImageData(out, width, height), 0, 0);
    if (splitX > 2 && splitX < width - 2 && lumCount > 0) {
      ctx.beginPath();
      ctx.strokeStyle = '#FFFFFF';
      ctx.lineWidth = Math.max(2, width * 0.004);
      ctx.moveTo(splitX, 0);
      ctx.lineTo(splitX, height);
      ctx.stroke();
    }
  };

  useEffect(() => {
    if (hasImage) renderCanvas(selectedColor, splitPct);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedColor, splitPct]);

  const handleUpload = (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const url = URL.createObjectURL(file);
    const img = new Image();
    img.onload = () => {
      const maxDim = 720;
      const scale = Math.max(img.width, img.height) > maxDim ? maxDim / Math.max(img.width, img.height) : 1;
      const width = Math.max(1, Math.round(img.width * scale));
      const height = Math.max(1, Math.round(img.height * scale));

      const canvas = canvasRef.current;
      if (!canvas) return;
      canvas.width = width;
      canvas.height = height;
      const ctx = canvas.getContext('2d');
      if (!ctx) return;
      ctx.drawImage(img, 0, 0, width, height);
      const data = ctx.getImageData(0, 0, width, height).data;

      const luminance = new Float32Array(width * height);
      for (let i = 0; i < width * height; i++) {
        luminance[i] = 0.299 * data[i * 4] + 0.587 * data[i * 4 + 1] + 0.114 * data[i * 4 + 2];
      }
      const edgeMag = new Float32Array(width * height);
      for (let y = 1; y < height - 1; y++) {
        const row = y * width;
        for (let x = 1; x < width - 1; x++) {
          const gx = -luminance[row - width + x - 1] + luminance[row - width + x + 1]
            - 2 * luminance[row + x - 1] + 2 * luminance[row + x + 1]
            - luminance[row + width + x - 1] + luminance[row + width + x + 1];
          const gy = -luminance[row - width + x - 1] - 2 * luminance[row - width + x] - luminance[row - width + x + 1]
            + luminance[row + width + x - 1] + 2 * luminance[row + width + x] + luminance[row + width + x + 1];
          edgeMag[row + x] = Math.sqrt(gx * gx + gy * gy) * 0.25;
        }
      }

      engineRef.current = {
        width,
        height,
        original: new Uint8ClampedArray(data),
        luminance,
        edgeMag,
        mask: new Float32Array(width * height),
      };
      setHasImage(true);
      setSplitPct(0);
      setHint('Tap on any wall area to segment & paint (furniture and edges preserved).');
      URL.revokeObjectURL(url);
    };
    img.src = url;
  };

  const getCoords = (e: MouseEvent<HTMLCanvasElement>) => {
    const canvas = canvasRef.current;
    if (!canvas) return null;
    const rect = canvas.getBoundingClientRect();
    const x = Math.round(((e.clientX - rect.left) / rect.width) * canvas.width);
    const y = Math.round(((e.clientY - rect.top) / rect.height) * canvas.height);
    if (x < 0 || y < 0 || x >= canvas.width || y >= canvas.height) return null;
    return { x, y };
  };

  const segmentFromSeed = (sx: number, sy: number) => {
    const engine = engineRef.current;
    if (!engine) return;
    const { width, height, original, edgeMag, mask } = engine;
    const seedIdx = sy * width + sx;
    const sR = original[seedIdx * 4], sG = original[seedIdx * 4 + 1], sB = original[seedIdx * 4 + 2];

    const maxSeedDist = tolerance * 2.15;
    const maxNeighborDist = Math.max(18, tolerance * 0.95);
    const edgeBarrier = Math.max(14, 18 + tolerance * 0.45);

    const visited = new Uint8Array(width * height);
    const added = new Uint8Array(width * height);
    const queue = new Int32Array(width * height);
    let head = 0, tail = 0;

    visited[seedIdx] = 1;
    added[seedIdx] = 1;
    queue[tail++] = seedIdx;

    const dx = [-1, 1, 0, 0];
    const dy = [0, 0, -1, 1];
    while (head < tail) {
      const idx = queue[head++];
      const x = idx % width;
      const y = (idx - x) / width;
      const cR = original[idx * 4], cG = original[idx * 4 + 1], cB = original[idx * 4 + 2];
      for (let k = 0; k < 4; k++) {
        const nx = x + dx[k], ny = y + dy[k];
        if (nx < 0 || ny < 0 || nx >= width || ny >= height) continue;
        const nIdx = ny * width + nx;
        if (visited[nIdx]) continue;
        visited[nIdx] = 1;
        if (edgeMag[nIdx] > edgeBarrier) continue;
        const nR = original[nIdx * 4], nG = original[nIdx * 4 + 1], nB = original[nIdx * 4 + 2];
        if (colorDistanceRgb(cR, cG, cB, nR, nG, nB) > maxNeighborDist) continue;
        if (colorDistanceRgb(sR, sG, sB, nR, nG, nB) <= maxSeedDist) {
          added[nIdx] = 1;
          queue[tail++] = nIdx;
        }
      }
    }

    for (let y = 0; y < height; y++) {
      const row = y * width;
      for (let x = 0; x < width; x++) {
        const idx = row + x;
        if (!added[idx]) continue;
        let neighbors = 0;
        for (let oy = -1; oy <= 1; oy++) {
          const ny = y + oy;
          if (ny < 0 || ny >= height) continue;
          for (let ox = -1; ox <= 1; ox++) {
            const nx = x + ox;
            if (nx >= 0 && nx < width && added[ny * width + nx]) neighbors++;
          }
        }
        const soft = (neighbors / 9) * 255;
        if (soft > mask[idx]) mask[idx] = Math.min(255, soft * 1.15);
      }
    }

    renderCanvas();
    setHint(`Applied ${nearestColorName(selectedColor)} (${tail.toLocaleString()} px). Drag Before/After or pick another shade.`);
  };

  const paintBrush = (cx: number, cy: number) => {
    const engine = engineRef.current;
    if (!engine) return;
    const { width, height, mask } = engine;
    const radius = Math.max(12, Math.floor(width / 36));
    const r2 = radius * radius;
    for (let y = Math.max(0, cy - radius); y <= Math.min(height - 1, cy + radius); y++) {
      for (let x = Math.max(0, cx - radius); x <= Math.min(width - 1, cx + radius); x++) {
        const d2 = (x - cx) ** 2 + (y - cy) ** 2;
        if (d2 <= r2) {
          const falloff = 1 - Math.sqrt(d2) / radius;
          const idx = y * width + x;
          mask[idx] = mode === 'erase'
            ? Math.max(0, mask[idx] - falloff * 255)
            : Math.min(255, Math.max(mask[idx], falloff * 255 * 1.4));
        }
      }
    }
    renderCanvas();
  };

  const handleReset = () => {
    if (!engineRef.current) return;
    engineRef.current.mask.fill(0);
    setSplitPct(0);
    renderCanvas(selectedColor, 0);
    setHint('Mask cleared. Tap on a wall to detect and paint it.');
  };

  const handleDownload = () => {
    const canvas = canvasRef.current;
    if (!canvas || !hasImage) {
      showToast('Upload a room photo first.', 'error');
      return;
    }
    const a = document.createElement('a');
    a.download = `SmartPaintAI_${Date.now()}.png`;
    a.href = canvas.toDataURL('image/png');
    a.click();
    showToast('Visualization downloaded!', 'success');
  };

  return (
    <div>
      <PageHeader
        title="AI Wall Visualizer"
        subtitle="Browser-based edge-aware wall segmentation & shadow-preserving repaint preview"
        actions={
          <div className="flex flex-wrap gap-2">
            <label className="btn-primary cursor-pointer">
              <Upload className="h-4 w-4" />
              Upload Room Photo
              <input type="file" accept="image/*" className="hidden" onChange={handleUpload} />
            </label>
            <button onClick={handleReset} disabled={!hasImage} className="btn-secondary">
              <RotateCcw className="h-4 w-4" />
              Reset
            </button>
            <button onClick={handleDownload} disabled={!hasImage} className="btn-primary bg-emerald-600 hover:bg-emerald-700">
              <Download className="h-4 w-4" />
              Save Image
            </button>
          </div>
        }
      />

      <div className="card overflow-hidden mb-5">
        <div className="bg-slate-900 px-4 py-2 text-xs text-slate-200 text-center">{hint}</div>
        <div className="relative flex min-h-[340px] items-center justify-center bg-slate-950 p-4">
          {!hasImage && (
            <div className="text-center text-slate-400">
              <Paintbrush className="mx-auto mb-2 h-10 w-10 opacity-40" />
              <p className="text-sm">Click &ldquo;Upload Room Photo&rdquo; to preview paint colors on your wall.</p>
            </div>
          )}
          <canvas
            ref={canvasRef}
            className={`max-h-[520px] max-w-full rounded ${hasImage ? 'block cursor-crosshair' : 'hidden'}`}
            onMouseDown={(e) => {
              if (!hasImage) return;
              const pt = getCoords(e);
              if (!pt) return;
              if (mode === 'tap') {
                segmentFromSeed(pt.x, pt.y);
              } else {
                drawingRef.current = true;
                paintBrush(pt.x, pt.y);
              }
            }}
            onMouseMove={(e) => {
              if (!drawingRef.current || mode === 'tap') return;
              const pt = getCoords(e);
              if (pt) paintBrush(pt.x, pt.y);
            }}
            onMouseUp={() => { drawingRef.current = false; }}
            onMouseLeave={() => { drawingRef.current = false; }}
          />
        </div>
      </div>

      {/* Controls */}
      <div className="card p-5 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex flex-wrap gap-2">
            {([
              ['tap', 'Tap Wall', MousePointerClick],
              ['brush', 'Brush', Paintbrush],
              ['erase', 'Erase', Eraser],
            ] as [TouchMode, string, React.ComponentType<{ className?: string }>][]).map(([key, label, Icon]) => (
              <button
                key={key}
                onClick={() => setMode(key)}
                className={`inline-flex items-center gap-1.5 rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
                  mode === key
                    ? 'bg-brand text-white'
                    : 'bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300'
                }`}
              >
                <Icon className="h-3.5 w-3.5" />
                {label}
              </button>
            ))}
          </div>
          <div className="flex items-center gap-2 text-xs">
            <span className="text-slate-500">Custom Color:</span>
            <input
              type="color"
              value={selectedColor}
              onChange={(e) => setSelectedColor(e.target.value.toUpperCase())}
              className="h-8 w-10 cursor-pointer rounded border border-surface-strokeLight bg-transparent p-0.5"
            />
            <span className="font-mono text-slate-700 dark:text-slate-300">{selectedColor}</span>
          </div>
        </div>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <label className="text-xs text-slate-600 dark:text-slate-300">
            <span className="flex justify-between mb-1">
              <span>Edge Sensitivity</span><strong>{tolerance}</strong>
            </span>
            <input type="range" min={10} max={90} value={tolerance} onChange={(e) => setTolerance(Number(e.target.value))} className="w-full accent-brand" />
          </label>
          <label className="text-xs text-slate-600 dark:text-slate-300">
            <span className="flex justify-between mb-1">
              <span>Before / After Split</span><strong>{splitPct}%</strong>
            </span>
            <input type="range" min={0} max={100} value={splitPct} onChange={(e) => setSplitPct(Number(e.target.value))} className="w-full accent-brand" />
          </label>
        </div>

        <div className="flex flex-wrap gap-2.5 pt-1">
          {PRESET_COLORS.map((hex) => (
            <button
              key={hex}
              type="button"
              title={`${nearestColorName(hex)} (${hex})`}
              onClick={() => setSelectedColor(hex)}
              className={`h-9 w-9 rounded-full border-2 transition hover:scale-110 ${
                selectedColor === hex ? 'border-brand scale-110 ring-2 ring-brand/30' : 'border-slate-300 dark:border-slate-600'
              }`}
              style={{ backgroundColor: hex }}
            />
          ))}
        </div>
      </div>
    </div>
  );
}
