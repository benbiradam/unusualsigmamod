package dev.unusualcatgirl;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

import java.nio.file.Path;

/** The few things that Fabric, Forge and NeoForge do differently. */
final class Loader {
    private Loader() {}

    static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    /** Asks the other mods first, so land claims and protected areas also stop bites. */
    static boolean mayAttack(ServerPlayer player, LivingEntity target) {
        return AttackEntityCallback.EVENT.invoker()
                .interact(player, player.serverLevel(), InteractionHand.MAIN_HAND, target, null) == InteractionResult.PASS;
    }
}
