package dev.unusualsigma;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public final class Platform {
    private Platform() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(UnusualSigmaMod.ID, path);
    }

    static double reach(Player player) {
        return player.entityInteractionRange();
    }
}
