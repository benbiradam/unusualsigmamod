package dev.unusualcatgirl.client;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;

final class PlayerLayers {
    private PlayerLayers() {}

    static void add(EntityRenderersEvent.AddLayers event) {
        event.getSkins().forEach(skin -> {
            if ((Object) event.getPlayerSkin(skin) instanceof PlayerRenderer players) players.addLayer(new CatLayer(players));
        });
    }
}
