package dev.unusualcatgirl;

import net.minecraftforge.fml.common.Mod;

/** Starts the mod when one version is run on its own. The universal jar uses the classes in universal/ instead. */
@Mod(UnusualCatgirlMod.ID)
public final class StandaloneForge {
    public StandaloneForge() {
        new ForgeEntry();
    }
}
