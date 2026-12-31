package dev.unusualcatgirl.client;

/** Finds the hair colour in a player skin. Plain Java on purpose, so it can be tested without the game. */
final class HairColor {
    /** Used until the skin is loaded, or when it has nothing that looks like a head. */
    static final int FALLBACK = 0x6B4A32;

    static final int LIGHT_WHISKERS = 0xFFFFFFFF;
    static final int DARK_WHISKERS = 0xFF3B2A2E;

    private static final int BITS = 3; // 8 levels per channel
    private static final int LEVELS = 1 << BITS;

    private HairColor() {}

    /**
     * Looks at the places where hair usually is (top and back of the head, sides, fringe), including the
     * second skin layer, and returns the average of the most common group of similar colours. A plain average
     * would mix hair, hair clips and skin into mud.
     *
     * @param argb pixels of the skin, row by row
     * @return 0xRRGGBB
     */
    static int find(int[] argb, int width, int height) {
        int scale = width / 64;
        if (scale < 1 || height < 16 * scale) return FALLBACK;

        long[] bins = new long[LEVELS * LEVELS * LEVELS * 4]; // weight, r, g, b
        collect(bins, argb, width, scale, 8, 0, 8, 8, 3);  // top of the head
        collect(bins, argb, width, scale, 24, 8, 8, 6, 2); // back
        collect(bins, argb, width, scale, 0, 8, 8, 3, 2);  // right side
        collect(bins, argb, width, scale, 16, 8, 8, 3, 2); // left side
        collect(bins, argb, width, scale, 8, 8, 8, 2, 1);  // fringe

        long bestWeight = 0, r = 0, g = 0, b = 0;
        for (int br = 0; br < LEVELS; br++) {
            for (int bg = 0; bg < LEVELS; bg++) {
                for (int bb = 0; bb < LEVELS; bb++) {
                    if (bins[index(br, bg, bb)] == 0) continue;
                    long w = 0, sr = 0, sg = 0, sb = 0;
                    // Neighbouring bins are lighter and darker strands of the same hair.
                    for (int x = Math.max(0, br - 1); x <= Math.min(LEVELS - 1, br + 1); x++) {
                        for (int y = Math.max(0, bg - 1); y <= Math.min(LEVELS - 1, bg + 1); y++) {
                            for (int z = Math.max(0, bb - 1); z <= Math.min(LEVELS - 1, bb + 1); z++) {
                                int i = index(x, y, z);
                                w += bins[i];
                                sr += bins[i + 1];
                                sg += bins[i + 2];
                                sb += bins[i + 3];
                            }
                        }
                    }
                    if (w > bestWeight) {
                        bestWeight = w;
                        r = sr / w;
                        g = sg / w;
                        b = sb / w;
                    }
                }
            }
        }
        return bestWeight == 0 ? FALLBACK : (int) (r << 16 | g << 8 | b);
    }

    /** White whiskers disappear on a pale face, so those get dark ones. */
    static int whiskers(int[] argb, int width, int height) {
        int scale = width / 64;
        if (scale < 1 || height < 16 * scale) return LIGHT_WHISKERS;
        long brightness = 0;
        for (int py = 13 * scale; py < 15 * scale; py++) {
            for (int px = 8 * scale; px < 16 * scale; px++) {
                int pixel = argb[py * width + px];
                brightness += (pixel >> 16 & 255) * 3 + (pixel >> 8 & 255) * 6 + (pixel & 255);
            }
        }
        return brightness / (10L * 16 * scale * scale) > 135 ? DARK_WHISKERS : LIGHT_WHISKERS;
    }

    private static void collect(long[] bins, int[] argb, int width, int scale, int x, int y, int w, int h, int weight) {
        for (int py = y * scale; py < (y + h) * scale; py++) {
            for (int px = x * scale; px < (x + w) * scale; px++) {
                int pixel = argb[py * width + px + 32 * scale]; // second layer: hats, hoods and fluffy hair
                if (pixel >>> 24 < 128) pixel = argb[py * width + px];
                if (pixel >>> 24 < 128) continue;
                int r = pixel >> 16 & 255, g = pixel >> 8 & 255, b = pixel & 255;
                int i = index(r >> 8 - BITS, g >> 8 - BITS, b >> 8 - BITS);
                bins[i] += weight;
                bins[i + 1] += (long) r * weight;
                bins[i + 2] += (long) g * weight;
                bins[i + 3] += (long) b * weight;
            }
        }
    }

    private static int index(int r, int g, int b) {
        return (r * LEVELS * LEVELS + g * LEVELS + b) * 4;
    }
}
