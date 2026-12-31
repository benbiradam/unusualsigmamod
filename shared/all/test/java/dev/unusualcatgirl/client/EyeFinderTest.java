package dev.unusualcatgirl.client;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EyeFinderTest {
    private static final int SKIN = 0xFFE0AC88, HAIR = 0xFF2A1A12, WHITE = 0xFFFFFFFF, BLUE = 0xFF3050C0, DARK_BLUE = 0xFF20357F;

    /** Rows of the 8x8 face: s = skin, h = hair, w = white, b = blue, d = dark blue, . = nothing. */
    private static int[] skin(int scale, int faceX, String... rows) {
        int size = 64 * scale;
        int[] pixels = new int[size * size];
        if (faceX != 8) paint(pixels, scale, 8, "ssssssss", "ssssssss", "ssssssss", "ssssssss", "ssssssss", "ssssssss", "ssssssss", "ssssssss");
        paint(pixels, scale, faceX, rows);
        return pixels;
    }

    private static void paint(int[] pixels, int scale, int faceX, String... rows) {
        for (int y = 0; y < 8 * scale; y++) {
            for (int x = 0; x < 8 * scale; x++) {
                int color = switch (rows[y / scale].charAt(x / scale)) {
                    case 's' -> SKIN;
                    case 'h' -> HAIR;
                    case 'w' -> WHITE;
                    case 'b' -> BLUE;
                    case 'd' -> DARK_BLUE;
                    default -> 0;
                };
                pixels[(8 * scale + y) * 64 * scale + faceX * scale + x] = color;
            }
        }
    }

    private static long cells(int... xy) {
        long bits = 0;
        for (int i = 0; i < xy.length; i += 2) bits |= 1L << xy[i + 1] * 8 + xy[i];
        return bits;
    }

    private static final String[] CLASSIC = {"hhhhhhhh", "hhhhhhhh", "hssssssh", "ssssssss", "swbssbws", "ssssssss", "ssssssss", "ssssssss"};

    @Test
    void findsClassicEyes() {
        EyeFinder.Eyes eyes = EyeFinder.find(skin(1, 8, CLASSIC), 64, 64, HAIR);
        assertEquals(cells(2, 4, 5, 4), eyes.cells());
        assertFalse(eyes.raised());
        assertTrue((eyes.color() & 255) == 255 && (eyes.color() >> 16 & 255) < 100, "blue eyes glow blue");
    }

    @Test
    void findsTallEyesInHdSkins() {
        EyeFinder.Eyes eyes = EyeFinder.find(skin(4, 8, "hhhhhhhh", "hhhhhhhh", "hhsshhss", "ssssssss", "sbssssbs", "sbssssbs", "ssssssss", "ssssssss"), 256, 256, HAIR);
        assertEquals(cells(1, 4, 6, 4, 1, 5, 6, 5), eyes.cells());
    }

    @Test
    void shadedEyesGlowCompletely() {
        EyeFinder.Eyes eyes = EyeFinder.find(skin(1, 8, "hhhhhhhh", "hhhhhhhh", "hhsshhss", "ssssssss", "swdssdws", "swbssbws", "ssssssss", "ssssssss"), 64, 64, HAIR);
        assertEquals(cells(2, 4, 5, 4, 2, 5, 5, 5), eyes.cells());
    }

    @Test
    void findsEyesOnTheSecondLayer() {
        EyeFinder.Eyes eyes = EyeFinder.find(skin(1, 40, "........", "........", "........", "........", ".wb..bw.", "........", "........", "........"), 64, 64, HAIR);
        assertEquals(cells(2, 4, 5, 4), eyes.cells());
        assertTrue(eyes.raised());
    }

    @Test
    void doesNotMistakeAFringeForEyes() {
        EyeFinder.Eyes eyes = EyeFinder.find(skin(1, 8, "hhhhhhhh", "hhhhhhhh", "hhhhhhhh", "hhhsshhh", "ssssssss", "ssssssss", "ssssssss", "ssssssss"), 64, 64, HAIR);
        assertEquals(0L, eyes.cells());
    }

    @Test
    void emptySkinHasNoEyes() {
        assertEquals(0L, EyeFinder.find(new int[64 * 64], 64, 64, HAIR).cells());
        int[] blank = new int[64 * 64];
        Arrays.fill(blank, SKIN);
        assertEquals(0L, EyeFinder.find(blank, 64, 64, HAIR).cells());
    }
}
