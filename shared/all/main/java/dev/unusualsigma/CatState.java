package dev.unusualsigma;

/**
 * What everyone needs to know about one player.
 *
 * @param color fur colour as 0xRRGGBB, or {@link #AUTO_COLOR} to match the hair on the player's skin
 */
public record CatState(boolean catgirl, boolean nightVision, int color) {
    public static final int AUTO_COLOR = -1;
    public static final CatState OFF = new CatState(false, false, AUTO_COLOR);

    public byte flags() {
        return (byte) ((catgirl ? 1 : 0) | (nightVision ? 2 : 0));
    }

    public static CatState of(byte flags, int color) {
        return new CatState((flags & 1) != 0, (flags & 2) != 0, color < 0 ? AUTO_COLOR : color & 0xFFFFFF);
    }
}
