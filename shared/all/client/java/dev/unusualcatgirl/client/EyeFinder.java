package dev.unusualcatgirl.client;

/** Finds the eyes on a player skin, so that the right pixels can glow. Plain Java, tested without the game. */
final class EyeFinder {
    /** The classic yellow-green shine, for eyes without a strong colour of their own. */
    static final int EYESHINE = 0xC2FF52;

    private static final int DIFFERENT = 70;

    private EyeFinder() {}

    /**
     * @param cells one bit per pixel of the 8x8 face, bit = y * 8 + x, x = 0 is the player's right side
     * @param color 0xRRGGBB
     * @param raised true if the eyes are painted on the second skin layer
     */
    record Eyes(long cells, int color, boolean raised) {
        static final Eyes NONE = new Eyes(0L, EYESHINE, false);
    }

    /**
     * Eyes are a mirrored pair of pixels in the middle rows that stand out from the skin and are not hair.
     * White next to a colour is the best sign of all.
     *
     * @param argb pixels of the skin, row by row
     * @param hair the hair colour, 0xRRGGBB
     */
    static Eyes find(int[] argb, int width, int height, int hair) {
        int scale = width / 64;
        if (scale < 1 || height < 16 * scale) return Eyes.NONE;
        int[] face = face(argb, width, scale);
        int skin = mostTypical(face);

        int bestRow = -1, bestColumn = -1, bestScore = 0;
        for (int row = 3; row <= 5; row++) {
            for (int x = 1; x <= 3; x++) {
                int right = face[row * 8 + x], left = face[row * 8 + 7 - x];
                if (isWhite(right) || isWhite(left)) continue;
                if (distance(right, left) > DIFFERENT) continue;
                int contrast = Math.min(distance(right, skin), distance(left, skin));
                if (contrast < DIFFERENT) continue;
                boolean white = whiteNeighbour(face, row, x) && whiteNeighbour(face, row, 7 - x);
                if (!white && distance(right, hair) < DIFFERENT) continue;
                int score = contrast + (white ? 600 : 0) + (row == 4 ? 60 : 0) + (x == 2 ? 30 : 0);
                if (score > bestScore) {
                    bestScore = score;
                    bestRow = row;
                    bestColumn = x;
                }
            }
        }
        if (bestRow < 0) return Eyes.NONE;

        int iris = face[bestRow * 8 + bestColumn];
        long cells = 0L;
        for (int row = Math.max(3, bestRow - 1); row <= Math.min(5, bestRow + 1); row++) { // tall eyes
            int right = face[row * 8 + bestColumn], left = face[row * 8 + 7 - bestColumn];
            boolean same = sameHue(right, iris) && sameHue(left, iris)
                    && distance(right, skin) >= DIFFERENT && distance(right, hair) >= DIFFERENT;
            if (row == bestRow || same) cells |= 1L << row * 8 + bestColumn | 1L << row * 8 + 7 - bestColumn;
        }
        int middle = ((8 + bestRow) * scale + scale / 2) * width + (40 + bestColumn) * scale + scale / 2;
        return new Eyes(cells, glow(iris), argb[middle] >>> 24 >= 128);
    }

    /** The front of the head as 8x8 pixels, with the second layer on top. HD skins are averaged down. */
    private static int[] face(int[] argb, int width, int scale) {
        int[] face = new int[64];
        for (int cell = 0; cell < 64; cell++) {
            int r = 0, g = 0, b = 0;
            for (int i = 0; i < scale * scale; i++) {
                int at = ((8 + cell / 8) * scale + i / scale) * width + (8 + cell % 8) * scale + i % scale;
                int pixel = argb[at + 32 * scale];
                if (pixel >>> 24 < 128) pixel = argb[at];
                r += pixel >> 16 & 255;
                g += pixel >> 8 & 255;
                b += pixel & 255;
            }
            int n = scale * scale;
            face[cell] = r / n << 16 | g / n << 8 | b / n;
        }
        return face;
    }

    private static int mostTypical(int[] face) {
        int best = 0, bestSum = Integer.MAX_VALUE;
        for (int i = 24; i < 56; i++) {
            int sum = 0;
            for (int j = 24; j < 56; j++) sum += Math.min(200, distance(face[i], face[j]));
            if (sum < bestSum) {
                bestSum = sum;
                best = face[i];
            }
        }
        return best;
    }

    private static boolean whiteNeighbour(int[] face, int row, int x) {
        return isWhite(face[row * 8 + Math.max(0, x - 1)]) || isWhite(face[row * 8 + Math.min(7, x + 1)]);
    }

    private static boolean isWhite(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
        int min = Math.min(r, Math.min(g, b)), max = Math.max(r, Math.max(g, b));
        return min > 150 && max - min < 40;
    }

    private static int distance(int a, int b) {
        return Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255))
                + Math.abs((a & 255) - (b & 255));
    }

    /** Many skins shade the eyes, so a lighter or darker tone of the same colour still counts. */
    private static boolean sameHue(int a, int b) {
        int maxA = Math.max(a >> 16 & 255, Math.max(a >> 8 & 255, a & 255));
        int maxB = Math.max(b >> 16 & 255, Math.max(b >> 8 & 255, b & 255));
        if (maxA < 50 || maxB < 50) return distance(a, b) < DIFFERENT;
        return distance(a, b) < 3 * DIFFERENT && distance(brighten(a, maxA), brighten(b, maxB)) < DIFFERENT;
    }

    private static int brighten(int c, int max) {
        return (c >> 16 & 255) * 255 / max << 16 | (c >> 8 & 255) * 255 / max << 8 | (c & 255) * 255 / max;
    }

    /** The same colour as bright as possible. Black, grey and brown eyes shine like a real cat's. */
    private static int glow(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
        int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        if (max < 60 || max - min < max / 4 || r == max && b == min && r < 170) return EYESHINE;
        return brighten(c, max);
    }
}
