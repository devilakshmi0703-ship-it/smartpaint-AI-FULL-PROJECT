package com.colourtrade.smartpaintai.ai;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import java.util.ArrayDeque;
import java.util.Arrays;

/**
 * On-device Computer Vision wall segmentation & realistic texture-preserving repaint engine.
 *
 * Pipeline:
 * 1. Precomputes grayscale luminance and Sobel edge magnitude map to detect furniture, door,
 *    window, ceiling, and baseboard boundaries.
 * 2. Performs edge-aware BFS region-growing from user tap point(s) in perceptual color space,
 *    refusing to cross strong edges or deviate beyond tolerance.
 * 3. Feathers mask edges (box blur) for natural transitions against trim and shadows.
 * 4. Applies luminance-preserving HSL color transfer so wall shadows, lighting gradients,
 *    and plaster textures are retained identically while furniture/objects stay untouched.
 */
public class WallPainterEngine {

    private final int width;
    private final int height;
    private final int[] originalPixels;
    private final float[] luminance;
    private final float[] edgeMag;
    private final float[] wallMask; // 0..255 soft mask

    public WallPainterEngine(Bitmap sourceBitmap) {
        this.width = sourceBitmap.getWidth();
        this.height = sourceBitmap.getHeight();
        this.originalPixels = new int[width * height];
        sourceBitmap.getPixels(originalPixels, 0, width, 0, 0, width, height);

        this.luminance = new float[width * height];
        for (int i = 0; i < originalPixels.length; i++) {
            int p = originalPixels[i];
            luminance[i] = 0.299f * Color.red(p) + 0.587f * Color.green(p) + 0.114f * Color.blue(p);
        }
        this.edgeMag = computeSobelEdges();
        this.wallMask = new float[width * height];
    }

    private float[] computeSobelEdges() {
        float[] mag = new float[width * height];
        for (int y = 1; y < height - 1; y++) {
            int row = y * width;
            for (int x = 1; x < width - 1; x++) {
                float tl = luminance[row - width + x - 1];
                float tc = luminance[row - width + x];
                float tr = luminance[row - width + x + 1];
                float ml = luminance[row + x - 1];
                float mr = luminance[row + x + 1];
                float bl = luminance[row + width + x - 1];
                float bc = luminance[row + width + x];
                float br = luminance[row + width + x + 1];

                float gx = -tl + tr - 2 * ml + 2 * mr - bl + br;
                float gy = -tl - 2 * tc - tr + bl + 2 * bc + br;
                mag[row + x] = (float) Math.sqrt(gx * gx + gy * gy) * 0.25f;
            }
        }
        return mag;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public boolean hasMask() {
        for (float v : wallMask) {
            if (v > 20f) return true;
        }
        return false;
    }

    public void clearMask() {
        Arrays.fill(wallMask, 0f);
    }

    /**
     * Adds a segmented wall region starting from (seedX, seedY) using edge-aware flood fill.
     *
     * @param tolerance 10..90 perceptual color tolerance (higher includes stronger shadows/gradients)
     * @return number of pixels added to the wall mask
     */
    public int segmentWallFromSeed(int seedX, int seedY, int tolerance) {
        if (seedX < 0 || seedY < 0 || seedX >= width || seedY >= height) return 0;

        int seedIdx = seedY * width + seedX;
        int seedColor = originalPixels[seedIdx];
        int sR = Color.red(seedColor);
        int sG = Color.green(seedColor);
        int sB = Color.blue(seedColor);

        double maxSeedDist = tolerance * 2.15;
        double maxNeighborDist = Math.max(18.0, tolerance * 0.95);
        float edgeBarrier = Math.max(14f, 18f + tolerance * 0.45f);

        boolean[] visited = new boolean[width * height];
        boolean[] added = new boolean[width * height];
        ArrayDeque<Integer> queue = new ArrayDeque<>();

        visited[seedIdx] = true;
        added[seedIdx] = true;
        queue.add(seedIdx);

        int count = 0;
        int[] dx = {-1, 1, 0, 0};
        int[] dy = {0, 0, -1, 1};

        while (!queue.isEmpty()) {
            int idx = queue.poll();
            int x = idx % width;
            int y = idx / width;
            int curPixel = originalPixels[idx];
            int cR = Color.red(curPixel);
            int cG = Color.green(curPixel);
            int cB = Color.blue(curPixel);

            count++;

            for (int k = 0; k < 4; k++) {
                int nx = x + dx[k];
                int ny = y + dy[k];
                if (nx < 0 || ny < 0 || nx >= width || ny >= height) continue;
                int nIdx = ny * width + nx;
                if (visited[nIdx]) continue;
                visited[nIdx] = true;

                // Stop at strong structural edges (furniture, doors, windows, frames)
                if (edgeMag[nIdx] > edgeBarrier) continue;

                int nPixel = originalPixels[nIdx];
                int nR = Color.red(nPixel);
                int nG = Color.green(nPixel);
                int nB = Color.blue(nPixel);

                // Neighbor step continuity check + global similarity to seed wall color
                double neighborDist = fastColorDist(cR, cG, cB, nR, nG, nB);
                if (neighborDist > maxNeighborDist) continue;

                double seedDist = fastColorDist(sR, sG, sB, nR, nG, nB);
                if (seedDist <= maxSeedDist) {
                    added[nIdx] = true;
                    queue.add(nIdx);
                }
            }
        }

        // Feather the newly added region with a soft 3x3 filter for realistic edges
        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                int idx = row + x;
                if (!added[idx]) continue;
                int neighbors = 0;
                for (int oy = -1; oy <= 1; oy++) {
                    int ny = y + oy;
                    if (ny < 0 || ny >= height) continue;
                    for (int ox = -1; ox <= 1; ox++) {
                        int nx = x + ox;
                        if (nx < 0 || nx >= width) continue;
                        if (added[ny * width + nx]) neighbors++;
                    }
                }
                float softVal = (neighbors / 9f) * 255f;
                if (softVal > wallMask[idx]) {
                    wallMask[idx] = Math.min(255f, softVal * 1.15f);
                }
            }
        }

        return count;
    }

    /** Manual brush/eraser refinement on the mask. */
    public void paintMaskCircle(int cx, int cy, int radius, boolean erase) {
        int r2 = radius * radius;
        int minY = Math.max(0, cy - radius);
        int maxY = Math.min(height - 1, cy + radius);
        int minX = Math.max(0, cx - radius);
        int maxX = Math.min(width - 1, cx + radius);
        for (int y = minY; y <= maxY; y++) {
            int dy = y - cy;
            for (int x = minX; x <= maxX; x++) {
                int dx = x - cx;
                int d2 = dx * dx + dy * dy;
                if (d2 <= r2) {
                    float falloff = 1f - (float) Math.sqrt(d2) / radius;
                    int idx = y * width + x;
                    if (erase) {
                        wallMask[idx] = Math.max(0f, wallMask[idx] - falloff * 255f);
                    } else {
                        wallMask[idx] = Math.min(255f, Math.max(wallMask[idx], falloff * 255f * 1.4f));
                    }
                }
            }
        }
    }

    /**
     * Renders a realistic repainted bitmap preserving lighting, shadows, and surface texture,
     * with an optional split-comparison position (0.0 = all repainted, 1.0 = all original).
     */
    public Bitmap render(int paintColor, float splitRatio, boolean showMaskOverlay) {
        int[] out = new int[width * height];
        float[] targetHsv = new float[3];
        Color.colorToHSV(paintColor, targetHsv);
        float targetLum = Math.max(18f, 0.299f * Color.red(paintColor)
                + 0.587f * Color.green(paintColor)
                + 0.114f * Color.blue(paintColor));

        // Estimate mean luminance of masked wall pixels so lighting stays natural
        double sumLum = 0;
        int lumCount = 0;
        for (int i = 0; i < wallMask.length; i++) {
            if (wallMask[i] > 120f) {
                sumLum += luminance[i];
                lumCount++;
            }
        }
        float wallMeanLum = lumCount > 0 ? Math.max(25f, (float) (sumLum / lumCount)) : 160f;

        int pR = Color.red(paintColor);
        int pG = Color.green(paintColor);
        int pB = Color.blue(paintColor);

        int splitX = (int) (Math.max(0f, Math.min(1f, splitRatio)) * width);

        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                int idx = row + x;
                int orig = originalPixels[idx];
                float alpha = wallMask[idx] / 255f;

                if (x < splitX || alpha <= 0.01f) {
                    out[idx] = orig;
                    continue;
                }

                if (showMaskOverlay) {
                    int r = (int) (Color.red(orig) * (1 - alpha * 0.45f) + 60 * alpha * 0.45f);
                    int g = (int) (Color.green(orig) * (1 - alpha * 0.45f) + 180 * alpha * 0.45f);
                    int b = (int) (Color.blue(orig) * (1 - alpha * 0.45f) + 255 * alpha * 0.45f);
                    out[idx] = Color.rgb(clamp255(r), clamp255(g), clamp255(b));
                    continue;
                }

                // Luminance-ratio shading preserves real wall shadows, highlights & plaster texture
                float ratio = luminance[idx] / wallMeanLum;
                // Softly compress extreme shadow/highlight ratios for realistic matte/satin paint
                ratio = Math.max(0.28f, Math.min(1.55f, ratio));

                // Blend paint RGB scaled by lighting ratio + subtle original specular highlight
                float blendStrength = Math.min(0.92f, alpha * 0.90f);
                float shadedR = pR * ratio;
                float shadedG = pG * ratio;
                float shadedB = pB * ratio;

                // Keep bright specular sheen natural for dark paints
                if (targetLum < 90f && ratio > 1.15f) {
                    float spec = (ratio - 1.15f) * 38f;
                    shadedR += spec;
                    shadedG += spec;
                    shadedB += spec;
                }

                int oR = Color.red(orig);
                int oG = Color.green(orig);
                int oB = Color.blue(orig);

                int fR = (int) (oR * (1f - blendStrength) + shadedR * blendStrength);
                int fG = (int) (oG * (1f - blendStrength) + shadedG * blendStrength);
                int fB = (int) (oB * (1f - blendStrength) + shadedB * blendStrength);

                out[idx] = Color.rgb(clamp255(fR), clamp255(fG), clamp255(fB));
            }
        }

        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bmp.setPixels(out, 0, width, 0, 0, width, height);

        // Draw crisp split comparison divider line if active
        if (splitX > 2 && splitX < width - 2 && hasMask()) {
            Canvas canvas = new Canvas(bmp);
            Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            linePaint.setColor(Color.WHITE);
            linePaint.setStrokeWidth(Math.max(3f, width * 0.004f));
            canvas.drawLine(splitX, 0, splitX, height, linePaint);
        }

        return bmp;
    }

    private static double fastColorDist(int r1, int g1, int b1, int r2, int g2, int b2) {
        double rMean = (r1 + r2) * 0.5;
        double dr = r1 - r2;
        double dg = g1 - g2;
        double db = b1 - b2;
        return Math.sqrt((2.0 + rMean / 256.0) * dr * dr + 4.0 * dg * dg + (2.0 + (255.0 - rMean) / 256.0) * db * db);
    }

    private static int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }

    public static Bitmap scaleDown(Bitmap src, int maxDim) {
        int w = src.getWidth();
        int h = src.getHeight();
        int largest = Math.max(w, h);
        if (largest <= maxDim) {
            return src.copy(Bitmap.Config.ARGB_8888, true);
        }
        float scale = (float) maxDim / largest;
        int nw = Math.max(1, Math.round(w * scale));
        int nh = Math.max(1, Math.round(h * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(src, nw, nh, true);
        if (scaled.getConfig() != Bitmap.Config.ARGB_8888) {
            Bitmap argb = scaled.copy(Bitmap.Config.ARGB_8888, true);
            scaled.recycle();
            return argb;
        }
        return scaled;
    }
}
