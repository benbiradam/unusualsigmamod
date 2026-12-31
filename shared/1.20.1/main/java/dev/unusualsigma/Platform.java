package dev.unusualsigma;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public final class Platform {
    private Platform() {}

    public static ResourceLocation id(String path) {
        return new ResourceLocation(UnusualSigmaMod.ID, path);
    }

    static double reach(Player player) {
        return player.isCreative() ? 5.0 : 3.0;
    }
}
