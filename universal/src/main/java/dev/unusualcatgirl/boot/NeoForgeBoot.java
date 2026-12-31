package dev.unusualcatgirl.boot;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;

/** NeoForge for Minecraft 1.21.1 and up. */
@Mod("unusualcatgirlmod")
public final class NeoForgeBoot {
    public NeoForgeBoot(IEventBus modEvents) {
        String minecraft = FMLLoader.versionInfo().mcVersion();
        Class<?>[] types = {IEventBus.class};
        Boot.start("neoforge", minecraft, "NeoForgeEntry", types, modEvents);
        if (FMLLoader.getDist() == Dist.CLIENT) {
            Boot.start("neoforge", minecraft, "client.NeoForgeClientEntry", types, modEvents);
        }
    }
}
