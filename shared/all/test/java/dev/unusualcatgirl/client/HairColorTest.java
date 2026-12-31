package dev.unusualcatgirl.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HairColorTest {
    private static final int SKIN = 0xFFE0AC88;
    private static final int PINK = 0xFFE86CB0;
    private static final int BLACK = 0xFF101014;

    private static int[] skin(int scale, int hair) {
        int[] pixels = new int[64 * scale * 64 * scale];
        fill(pixels, scale, 0, 8, 32, 8, SKIN);
        fill(pixels, scale, 8, 0, 8, 8, hair);
        fill(pixels, scale, 0, 8, 8, 4, hair);
        fill(pixels, scale, 16, 8, 16, 6, hair);
        return pixels;
    }

    private static void fill(int[] pixels, int scale, int x, int y, int w, int h, int color) {
        for (int py = y * scale; py < (y + h) * scale; py++) {
            for (int px = x * scale; px < (x + w) * scale; px++) pixels[py * 64 * scale + px] = color;
        }
    }

    @Test
    void findsPlainHair() {
        assertEquals(PINK & 0xFFFFFF, HairColor.find(skin(1, PINK), 64, 64));
    }

    @Test
    void ignoresARibbon() {
        int[] pixels = skin(1, PINK);
        fill(pixels, 1, 10, 2, 4, 2, 0xFF20C040);
        assertEquals(PINK & 0xFFFFFF, HairColor.find(pixels, 64, 64));
    }

    @Test
    void secondLayerWins() {
        int[] pixels = skin(1, BLACK);
        fill(pixels, 1, 40, 0, 8, 8, PINK);
        fill(pixels, 1, 32, 8, 32, 8, PINK);
        assertEquals(PINK & 0xFFFFFF, HairColor.find(pixels, 64, 64));
    }

    @Test
    void readsHdSkins() {
        assertEquals(PINK & 0xFFFFFF, HairColor.find(skin(8, PINK), 512, 512));
    }

    @Test
    void whiskersContrastWithTheFace() {
        assertEquals(HairColor.DARK_WHISKERS, HairColor.whiskers(skin(1, PINK), 64, 64));
        int[] pixels = skin(2, PINK);
        fill(pixels, 2, 0, 8, 32, 8, 0xFF4A2E20);
        assertEquals(HairColor.LIGHT_WHISKERS, HairColor.whiskers(pixels, 128, 128));
    }

    @Test
    void emptySkinUsesFallback() {
        assertEquals(HairColor.FALLBACK, HairColor.find(new int[64 * 64], 64, 64));
        assertEquals(HairColor.FALLBACK, HairColor.find(new int[4], 2, 2));
    }
}
