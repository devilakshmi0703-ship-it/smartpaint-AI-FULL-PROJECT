import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Sparkles, Paintbrush, Loader2 } from 'lucide-react';
import { predictionService, productService } from '../services/endpoints';
import { generateColorHarmonies, type ColorRecommendation } from '../utils/aiEngines';
import type { Palette, Product } from '../types';
import { PageHeader } from '../components/ui/Common';

const ROOMS = ['Living Room', 'Bedroom', 'Kitchen', 'Office', 'Bathroom', 'Kids Room', 'Exterior'];
const LIGHTING = ['Natural', 'Warm', 'Cool'];
const BASE_PRESETS = [
  '#3949AB', '#008080', '#2E8B57', '#C86D51', '#F28B6B',
  '#D49B35', '#D7C9F2', '#7D5A7E', '#8EC5FC', '#EDE3D2', '#5B4033', '#363C44',
];

export function ColorPredictorPage() {
  const navigate = useNavigate();
  const [room, setRoom] = useState('Living Room');
  const [lighting, setLighting] = useState('Natural');
  const [baseHex, setBaseHex] = useState('#3949AB');
  const [inventory, setInventory] = useState<Product[]>([]);
  const [backendPalettes, setBackendPalettes] = useState<Palette[]>([]);
  const [harmonies, setHarmonies] = useState<ColorRecommendation[]>([]);
  const [loadingApi, setLoadingApi] = useState(false);

  useEffect(() => {
    productService.getAll().then((res) => {
      if (res.status === 'success' && Array.isArray(res.data)) {
        setInventory(res.data.map((p) => ({ ...p, id: Number(p.id), price: Number(p.price), quantity: Number(p.quantity) })));
      }
    }).catch(() => {});
  }, []);

  const analyze = async () => {
    const safeHex = /^#[0-9A-Fa-f]{6}$/.test(baseHex) ? baseHex.toUpperCase() : '#3949AB';
    setHarmonies(generateColorHarmonies(safeHex, room, lighting, inventory));

    setLoadingApi(true);
    try {
      const res = await predictionService.getColorPalettes(room);
      if (res.status === 'success' && Array.isArray(res.data)) {
        setBackendPalettes(res.data);
      } else {
        setBackendPalettes([]);
      }
    } catch {
      setBackendPalettes([]);
    } finally {
      setLoadingApi(false);
    }
  };

  useEffect(() => {
    analyze();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div>
      <PageHeader
        title="AI Color Predictor"
        subtitle="HSV color-harmony engine combined with live backend room palettes"
      />

      <div className="card p-5 mb-6 space-y-4">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <div>
            <label className="label">Room Type</label>
            <select className="input" value={room} onChange={(e) => setRoom(e.target.value)}>
              {ROOMS.map((r) => <option key={r} value={r}>{r}</option>)}
            </select>
          </div>
          <div>
            <label className="label">Lighting</label>
            <select className="input" value={lighting} onChange={(e) => setLighting(e.target.value)}>
              {LIGHTING.map((l) => <option key={l} value={l}>{l}</option>)}
            </select>
          </div>
          <div>
            <label className="label">Base HEX Color</label>
            <div className="flex items-center gap-2">
              <input
                type="color"
                value={/^#[0-9A-Fa-f]{6}$/.test(baseHex) ? baseHex : '#3949AB'}
                onChange={(e) => setBaseHex(e.target.value.toUpperCase())}
                className="h-10 w-12 cursor-pointer rounded border border-surface-strokeLight bg-transparent p-0.5"
              />
              <input
                type="text"
                className="input"
                value={baseHex}
                onChange={(e) => setBaseHex(e.target.value)}
              />
            </div>
          </div>
        </div>

        <div className="flex flex-wrap gap-2 items-center">
          <span className="text-xs font-medium text-slate-500 mr-1">Presets:</span>
          {BASE_PRESETS.map((hex) => (
            <button
              key={hex}
              type="button"
              onClick={() => setBaseHex(hex)}
              title={hex}
              className={`h-7 w-7 rounded-full border-2 transition hover:scale-110 ${
                baseHex.toUpperCase() === hex ? 'border-brand scale-110' : 'border-slate-300 dark:border-slate-600'
              }`}
              style={{ backgroundColor: hex }}
            />
          ))}
        </div>

        <button onClick={analyze} className="btn-primary">
          <Sparkles className="h-4 w-4" />
          Analyze &amp; Predict
        </button>
      </div>

      {/* Server Curated Room Palettes */}
      <div className="mb-6">
        <div className="mb-3 flex items-center gap-2">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white">
            Backend Room Suggestions ({room})
          </h2>
          {loadingApi && <Loader2 className="h-4 w-4 animate-spin text-brand" />}
        </div>
        {backendPalettes.length > 0 ? (
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            {backendPalettes.map((p) => (
              <div key={p.title} className="card overflow-hidden">
                <div className="flex h-20">
                  <div className="flex-1" style={{ backgroundColor: p.hex1 }} />
                  <div className="flex-1" style={{ backgroundColor: p.hex2 }} />
                </div>
                <div className="p-4 flex items-center justify-between gap-2">
                  <div>
                    <h3 className="text-sm font-bold text-slate-900 dark:text-white">{p.title}</h3>
                    <p className="text-xs text-slate-500">{p.colors} ({p.hex1} / {p.hex2})</p>
                  </div>
                  <button
                    onClick={() => navigate(`/ai/wall-visualizer?color=${encodeURIComponent(p.hex1)}`)}
                    className="btn-secondary text-xs py-1.5 px-3"
                  >
                    <Paintbrush className="h-3.5 w-3.5" />
                    Try on Wall
                  </button>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <p className="text-sm text-slate-400">No backend room palettes returned (verify XAMPP is running).</p>
        )}
      </div>

      {/* HSV Harmony Engine Results */}
      <div>
        <h2 className="mb-3 text-base font-semibold text-slate-900 dark:text-white">
          HSV Color Harmonies for {room} ({lighting} Light)
        </h2>
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          {harmonies.map((r) => (
            <div key={r.title} className="card overflow-hidden flex flex-col">
              <div className="flex h-24">
                <div className="flex-1" style={{ backgroundColor: r.hex1 }} />
                <div className="flex-1" style={{ backgroundColor: r.hex2 }} />
              </div>
              <div className="p-4 flex-1 flex flex-col justify-between gap-3">
                <div>
                  <h3 className="text-sm font-bold text-slate-900 dark:text-white">
                    {r.title} <span className="font-normal text-slate-400">• {r.harmonyType}</span>
                  </h3>
                  <p className="mt-1 text-xs font-medium text-slate-700 dark:text-slate-300">{r.colorNames}</p>
                  <p className="mt-1.5 text-xs text-slate-500 dark:text-slate-400">{r.reasoning}</p>
                  {r.inventoryMatch && (
                    <p className="mt-2 text-xs font-semibold text-emerald-600 dark:text-emerald-400">{r.inventoryMatch}</p>
                  )}
                </div>
                <div className="flex justify-end">
                  <button
                    onClick={() => navigate(`/ai/wall-visualizer?color=${encodeURIComponent(r.hex1)}`)}
                    className="btn-secondary text-xs py-1.5 px-3"
                  >
                    <Paintbrush className="h-3.5 w-3.5" />
                    Try on Wall
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
