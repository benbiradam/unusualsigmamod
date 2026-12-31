package dev.unusualcatgirl;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

import java.nio.file.Path;

/** The few things that Fabric, Forge and NeoForge do differently. */
final class Loader {
    private Loader() {}

    static Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    /** Asks the other mods first, so land claims and protected areas also stop bites. */
    static boolean mayAttack(ServerPlayer player, LivingEntity target) {
        return !NeoForge.EVENT_BUS.post(new AttackEntityEvent(player, target)).isCanceled();
    }
}
