package dev.unusualcatgirl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.HashMap;
import java.util.Map;

/**
 * Remembers the colours of every skin that was seen. It reads the texture that is really on the graphics
 * card, so HD skins and mods that replace skins work too. Each skin is read twice in total, never per frame.
 */
final class SkinColors {
    private static final int SECOND_LOOK_TICKS = 40; // a downloading skin can still show its placeholder

    private static final Map<ResourceLocation, Entry> CACHE = new HashMap<>();

    private SkinColors() {}

    static final class Entry {
        int hair = HairColor.FALLBACK;
        int whiskers = HairColor.LIGHT_WHISKERS;
        EyeFinder.Eyes eyes = EyeFinder.Eyes.NONE;
        private int age = -1;
    }

    /** Call once per tick on the render thread. */
    static Entry get(ResourceLocation skin) {
        Entry entry = CACHE.computeIfAbsent(skin, s -> new Entry());
        if (entry.age < SECOND_LOOK_TICKS) {
            entry.age++;
            if (entry.age == 0 || entry.age == SECOND_LOOK_TICKS) read(skin, entry);
        }
        return entry;
    }

    static void clear() {
        CACHE.clear();
    }

    private static void read(ResourceLocation skin, Entry entry) {
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(skin);
        texture.bind();
        int width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        if (width < 64 || height < 32 || width > 4096 || height > 4096) return;

        int[] pixels = new int[width * height];
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 4);
        GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH, 0);
        GL11.glPixelStorei(GL11.GL_PACK_SKIP_PIXELS, 0);
        GL11.glPixelStorei(GL11.GL_PACK_SKIP_ROWS, 0);
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixels);
        entry.hair = HairColor.find(pixels, width, height);
        entry.whiskers = HairColor.whiskers(pixels, width, height);
        entry.eyes = EyeFinder.find(pixels, width, height, entry.hair);
    }
}
