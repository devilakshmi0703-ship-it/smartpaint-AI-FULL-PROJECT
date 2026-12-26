package com.colourtrade.smartpaintai.ai;

import android.graphics.Color;

import com.colourtrade.smartpaintai.model.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Real HSV/HSL color-theory harmony and perceptual matching engine.
 * Computes mathematically balanced palettes adjusted for room function and lighting temperature.
 */
public class ColorHarmonyEngine {

    public static class Recommendation {
        public final String title;
        public final String harmonyType;
        public final String hex1;
        public final String hex2;
        public final String colorNames;
        public final String reasoning;
        public final String inventoryMatch;

        public Recommendation(String title, String harmonyType, String hex1, String hex2,
                              String colorNames, String reasoning, String inventoryMatch) {
            this.title = title;
            this.harmonyType = harmonyType;
            this.hex1 = hex1;
            this.hex2 = hex2;
            this.colorNames = colorNames;
            this.reasoning = reasoning;
            this.inventoryMatch = inventoryMatch;
        }
    }

    private static final Object[][] NAMED_COLORS = {
            {"Ivory Whisper", "#FFFDF2"}, {"Pure White", "#FFFFFF"}, {"Warm Cream", "#FFF3D6"},
            {"Linen Beige", "#EDE3D2"}, {"Soft Dove Grey", "#D8DCE3"}, {"Slate Mist", "#9AA5B4"},
            {"Charcoal Matte", "#363C44"}, {"Midnight Navy", "#1A237E"}, {"Royal Indigo", "#3949AB"},
            {"Sky Breeze", "#8EC5FC"}, {"Ocean Teal", "#008080"}, {"Seafoam Calm", "#9FE2BF"},
            {"Sage Leaf", "#87A96B"}, {"Emerald Luxe", "#2E8B57"}, {"Olive Earth", "#6B7B3F"},
            {"Soft Lavender", "#D7C9F2"}, {"Dusty Plum", "#7D5A7E"}, {"Terracotta Clay", "#C86D51"},
            {"Warm Coral", "#F28B6B"}, {"Sunset Ochre", "#D49B35"}, {"Butter Lemon", "#F9E784"},
            {"Sandstone Tan", "#C9B193"}, {"Espresso Oak", "#5B4033"}, {"Blush Rose", "#E8B4B8"}
    };

    public static List<Recommendation> generatePalettes(int baseColor, String roomType, String lighting, List<Item> inventory) {
        float[] hsv = new float[3];
        Color.colorToHSV(baseColor, hsv);

        float satScale = 1.0f;
        float valShift = 0.0f;
        String roomHint;
        switch (roomType) {
            case "Bedroom":
                satScale = 0.65f;
                valShift = 0.10f;
                roomHint = "Softened saturation promotes restful calm.";
                break;
            case "Kitchen":
                satScale = 0.85f;
                valShift = 0.12f;
                roomHint = "Higher brightness enhances cleanliness and light reflection.";
                break;
            case "Office":
                satScale = 0.70f;
                valShift = 0.04f;
                roomHint = "Balanced low-glare contrast supports sustained focus.";
                break;
            case "Bathroom":
                satScale = 0.55f;
                valShift = 0.15f;
                roomHint = "Airy high-value tones make compact spaces feel larger.";
                break;
            case "Exterior":
                satScale = 0.80f;
                valShift = -0.08f;
                roomHint = "Slightly deeper values resist harsh sunlight glare and fading.";
                break;
            case "Kids Room":
                satScale = 0.95f;
                valShift = 0.10f;
                roomHint = "Playful balanced energy without overwhelming brightness.";
                break;
            default:
                satScale = 0.82f;
                valShift = 0.06f;
                roomHint = "Harmonized mid-tone balance suited for living spaces.";
                break;
        }

        if ("Warm".equalsIgnoreCase(lighting)) {
            hsv[0] = wrapHue(hsv[0] + 6f);
        } else if ("Cool".equalsIgnoreCase(lighting)) {
            hsv[0] = wrapHue(hsv[0] - 6f);
        }

        int tunedBase = hsvColor(hsv[0], clamp(hsv[1] * satScale, 0.08f, 0.95f), clamp(hsv[2] + valShift, 0.20f, 0.97f));
        int comp = hsvColor(wrapHue(hsv[0] + 180f), clamp(hsv[1] * satScale * 0.85f, 0.10f, 0.90f), clamp(hsv[2] + valShift, 0.22f, 0.96f));
        int analogA = hsvColor(wrapHue(hsv[0] + 30f), clamp(hsv[1] * satScale * 0.80f, 0.10f, 0.90f), clamp(hsv[2] + valShift + 0.04f, 0.25f, 0.97f));
        int triadA = hsvColor(wrapHue(hsv[0] + 120f), clamp(hsv[1] * satScale * 0.72f, 0.12f, 0.85f), clamp(hsv[2] + 0.05f, 0.28f, 0.95f));
        int splitA = hsvColor(wrapHue(hsv[0] + 150f), clamp(hsv[1] * satScale * 0.75f, 0.10f, 0.85f), clamp(hsv[2] + valShift, 0.25f, 0.95f));
        int lightTint = hsvColor(hsv[0], clamp(hsv[1] * 0.28f, 0.04f, 0.35f), 0.95f);
        int darkShade = hsvColor(hsv[0], clamp(hsv[1] * 0.95f, 0.25f, 0.95f), clamp(hsv[2] * 0.48f, 0.14f, 0.45f));

        List<Recommendation> list = new ArrayList<>();
        list.add(build("Signature Complementary", "Complementary (+180°)", tunedBase, comp,
                roomHint + " Opposite hues create vibrant focal accent contrast.", inventory));
        list.add(build("Seamless Analogous", "Analogous (+30°)", tunedBase, analogA,
                roomHint + " Adjacent hues deliver smooth, cohesive wall transitions.", inventory));
        list.add(build("Balanced Triadic", "Triadic (+120°)", tunedBase, triadA,
                roomHint + " High-harmony 120° spacing adds designer character.", inventory));
        list.add(build("Split-Complementary Accent", "Split-Comp (+150°)", tunedBase, splitA,
                roomHint + " Softer visual tension than pure complements.", inventory));
        list.add(build("Light & Dark Tonal Pair", "Monochromatic", lightTint, darkShade,
                "Pairs an expansive light main wall with a grounded dark trim/accent.", inventory));
        return list;
    }

    private static Recommendation build(String title, String type, int c1, int c2, String reason, List<Item> inventory) {
        String h1 = toHex(c1);
        String h2 = toHex(c2);
        String n1 = nearestColorName(c1);
        String n2 = nearestColorName(c2);
        String match = findInventoryMatch(c1, inventory);
        return new Recommendation(title, type, h1, h2, n1 + " (" + h1 + ")  &  " + n2 + " (" + h2 + ")", reason, match);
    }

    public static String nearestColorName(int color) {
        String best = "Custom Shade";
        double bestDist = Double.MAX_VALUE;
        for (Object[] row : NAMED_COLORS) {
            int ref = Color.parseColor((String) row[1]);
            double d = colorDistance(color, ref);
            if (d < bestDist) {
                bestDist = d;
                best = (String) row[0];
            }
        }
        return best;
    }

    private static String findInventoryMatch(int targetColor, List<Item> inventory) {
        if (inventory == null || inventory.isEmpty()) return "";
        Item best = null;
        double bestDist = Double.MAX_VALUE;
        for (Item item : inventory) {
            try {
                int c = Color.parseColor(item.getColorCode());
                double d = colorDistance(targetColor, c);
                if (d < bestDist) {
                    bestDist = d;
                    best = item;
                }
            } catch (Exception ignored) {
            }
        }
        if (best != null && bestDist < 190) {
            return String.format(Locale.getDefault(), "In-stock match: %s (%s) • %d left",
                    best.getName(), best.getColor(), best.getQuantity());
        }
        return "";
    }

    /** Weighted perceptual redmean RGB distance. */
    public static double colorDistance(int c1, int c2) {
        int r1 = Color.red(c1), g1 = Color.green(c1), b1 = Color.blue(c1);
        int r2 = Color.red(c2), g2 = Color.green(c2), b2 = Color.blue(c2);
        double rMean = (r1 + r2) / 2.0;
        double dr = r1 - r2, dg = g1 - g2, db = b1 - b2;
        return Math.sqrt((2 + rMean / 256.0) * dr * dr + 4 * dg * dg + (2 + (255 - rMean) / 256.0) * db * db);
    }

    public static String toHex(int color) {
        return String.format(Locale.US, "#%06X", (0xFFFFFF & color));
    }

    private static int hsvColor(float h, float s, float v) {
        return Color.HSVToColor(new float[]{h, s, v});
    }

    private static float wrapHue(float h) {
        float res = h % 360f;
        return res < 0 ? res + 360f : res;
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }
}
