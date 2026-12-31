package dev.unusualcatgirl;

import dev.unusualcatgirl.client.NeoForgeClientEntry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

/** Starts the mod when one version is run on its own. The universal jar uses the classes in universal/ instead. */
@Mod(UnusualCatgirlMod.ID)
public final class StandaloneNeoForge {
    public StandaloneNeoForge(IEventBus modEvents) {
        new NeoForgeEntry(modEvents);
        if (FMLEnvironment.dist == Dist.CLIENT) new NeoForgeClientEntry(modEvents);
    }
}
