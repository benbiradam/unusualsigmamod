package dev.unusualcatgirl.boot;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;

/** Forge, and NeoForge for Minecraft 1.20.1. */
@Mod("unusualcatgirlmod")
public final class ForgeBoot {
    public ForgeBoot() {
        Boot.start("forge", FMLLoader.versionInfo().mcVersion(), "ForgeEntry", new Class<?>[0]);
    }
}
