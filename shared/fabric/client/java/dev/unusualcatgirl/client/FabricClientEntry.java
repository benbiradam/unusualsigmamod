package dev.unusualcatgirl.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientNet.init();
        CatClient.KEYS.forEach(KeyBindingHelper::registerKeyBinding);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, layers, context) -> {
            if (renderer instanceof PlayerRenderer players) layers.register(new CatLayer(players));
        });
        ClientTickEvents.END_CLIENT_TICK.register(CatClient::tick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> CatClient.joined());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(CatClient::left));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> dispatcher.register(
                CatClient.command(FabricClientCommandSource::sendFeedback, FabricClientCommandSource::sendError)));
    }
}
