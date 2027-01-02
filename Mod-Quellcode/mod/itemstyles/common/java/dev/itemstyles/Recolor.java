package dev.itemstyles;

import dev.itemstyles.Style;

public final class Recolor {
    private Recolor() {
    }

    /*
     * Enabled aggressive block sorting
     */
    public static int[] apply(int[] src, int w, int h, Style style) {
        int[] out = (int[])src.clone();
        if (style.kind == Style.Kind.NONE) {
            return out;
        }
        double sx = 0.0;
        double sy = 0.0;
        double satSum = 0.0;
        int count = 0;
        float[] hsv = new float[3];
        for (int c : src) {
            if (c >>> 24 < 16) continue;
            Recolor.toHsv(c, hsv);
            double weight = hsv[1] * hsv[2];
            double rad = Math.toRadians(hsv[0]);
            sx += Math.cos(rad) * weight;
            sy += Math.sin(rad) * weight;
            satSum += (double)hsv[1];
            ++count;
        }
        if (count == 0) {
            return out;
        }
        float baseHue = (float)Math.toDegrees(Math.atan2(sy, sx));
        boolean grayish = satSum / (double)count < 0.22;
        int i = 0;
        while (true) {
            block15: {
                int c;
                if (i >= out.length) {
                    return out;
                }
                c = src[i];
                int a = c >>> 24;
                if (a != 0) {
                    Recolor.toHsv(c, hsv);
                    float hh = hsv[0];
                    float s = hsv[1];
                    float v = hsv[2];
                    int x = i % w;
                    int y = i / w;
                    switch (style.kind) {
                        case HUE: {
                            if (s < 0.25f && v > 0.08f) {
                                hh = style.hue;
                                s = Recolor.clamp(0.42f + s * 0.5f - (v > 0.85f ? 0.15f : 0.0f));
                                v = Recolor.clamp(v * 1.3f + 0.06f);
                                break;
                            }
                            if (!(s >= 0.25f)) break;
                            hh = style.hue + Recolor.diff(hh, baseHue);
                            break;
                        }
                        case PASTEL: {
                            hh = style.hue + (grayish ? 0.0f : Recolor.diff(hh, baseHue) * 0.5f);
                            s = Recolor.clamp(Math.max(s, 0.25f) * 0.55f);
                            v = Recolor.clamp(0.35f + v * 0.7f);
                            break;
                        }
                        case ICE: {
                            hh = style.hue;
                            s = Recolor.clamp(s * 0.35f + 0.08f);
                            v = Recolor.clamp(0.5f + v * 0.55f);
                            break;
                        }
                        case SHADOW: {
                            s *= 0.6f;
                            v *= 0.42f;
                            break;
                        }
                        case RAINBOW: {
                            hh = (float)y / (float)h * 300.0f + (float)x / (float)w * 60.0f;
                            s = Recolor.clamp(Math.max(s, 0.55f));
                            v = Recolor.clamp(Math.max(v, 0.35f));
                            break;
                        }
                        case INVERT: {
                            out[i] = a << 24 | ~c & 0xFFFFFF;
                            break block15;
                        }
                    }
                    out[i] = a << 24 | Recolor.fromHsv(hh, s, v);
                }
            }
            ++i;
        }
    }

    private static float diff(float a, float b) {
        return ((a - b) % 360.0f + 540.0f) % 360.0f - 180.0f;
    }

    private static float clamp(float f) {
        return f < 0.0f ? 0.0f : (f > 1.0f ? 1.0f : f);
    }

    static void toHsv(int c, float[] out) {
        float min;
        float r = (float)(c >> 16 & 0xFF) / 255.0f;
        float g = (float)(c >> 8 & 0xFF) / 255.0f;
        float b = (float)(c & 0xFF) / 255.0f;
        float max = Math.max(r, Math.max(g, b));
        float d = max - (min = Math.min(r, Math.min(g, b)));
        float hh = d == 0.0f ? 0.0f : (max == r ? 60.0f * ((g - b) / d % 6.0f) : (max == g ? 60.0f * ((b - r) / d + 2.0f) : 60.0f * ((r - g) / d + 4.0f)));
        if (hh < 0.0f) {
            hh += 360.0f;
        }
        out[0] = hh;
        out[1] = max == 0.0f ? 0.0f : d / max;
        out[2] = max;
    }

    static int fromHsv(float hh, float s, float v) {
        float b;
        float g;
        float r;
        hh = (hh % 360.0f + 360.0f) % 360.0f;
        float c = v * s;
        float x = c * (1.0f - Math.abs(hh / 60.0f % 2.0f - 1.0f));
        float m = v - c;
        if (hh < 60.0f) {
            r = c;
            g = x;
            b = 0.0f;
        } else if (hh < 120.0f) {
            r = x;
            g = c;
            b = 0.0f;
        } else if (hh < 180.0f) {
            r = 0.0f;
            g = c;
            b = x;
        } else if (hh < 240.0f) {
            r = 0.0f;
            g = x;
            b = c;
        } else if (hh < 300.0f) {
            r = x;
            g = 0.0f;
            b = c;
        } else {
            r = c;
            g = 0.0f;
            b = x;
        }
        int ri = Math.round((r + m) * 255.0f);
        int gi = Math.round((g + m) * 255.0f);
        int bi = Math.round((b + m) * 255.0f);
        return ri << 16 | gi << 8 | bi;
    }
}

