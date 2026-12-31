package dev.unusualcatgirl;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class FabricEntry implements ModInitializer {
    @Override
    public void onInitialize() {
        UnusualCatgirlMod.init();
        Net.init();
        ServerTickEvents.END_SERVER_TICK.register(CatServer::tick);
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, player, alive) -> CatServer.refresh(player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> CatServer.forget(handler.player));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> CatServer.clear());
    }
}
