package dev.unusualcatgirl;

/**
 * What everyone needs to know about one player.
 *
 * @param color  fur colour as 0xRRGGBB, or {@link #AUTO_COLOR} to match the hair on the player's skin
 * @param jiggle bounciness, 0 to 3, where 1 is normal
 */
public record CatState(boolean catgirl, boolean nightVision, int color, float jiggle) {
    public static final int AUTO_COLOR = -1;
    public static final float MAX_JIGGLE = 3.0F;
    public static final CatState OFF = new CatState(false, false, AUTO_COLOR, 1.0F);

    public byte flags() {
        return (byte) ((catgirl ? 1 : 0) | (nightVision ? 2 : 0));
    }

    /** Used for everything that comes over the network, so it accepts only sane values. */
    public static CatState of(byte flags, int color, float jiggle) {
        return new CatState((flags & 1) != 0, (flags & 2) != 0, color < 0 ? AUTO_COLOR : color & 0xFFFFFF,
                jiggle >= 0.0F ? Math.min(jiggle, MAX_JIGGLE) : 1.0F);
    }
}
