package dev.unusualcatgirl.client;

import dev.unusualcatgirl.UnusualCatgirlMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = UnusualCatgirlMod.ID, dist = Dist.CLIENT)
public final class NeoForgeClientEntry {
    public NeoForgeClientEntry(IEventBus modEvents) {
        modEvents.addListener((RegisterKeyMappingsEvent event) -> CatClient.KEYS.forEach(event::register));
        modEvents.addListener((EntityRenderersEvent.AddLayers event) -> event.getSkins().forEach(skin -> {
            if ((Object) event.getSkin(skin) instanceof PlayerRenderer players) players.addLayer(new CatLayer(players));
        }));

        IEventBus events = NeoForge.EVENT_BUS;
        events.addListener((ClientTickEvent.Post event) -> CatClient.tick(Minecraft.getInstance()));
        events.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> CatClient.joined());
        events.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> CatClient.left());
        events.addListener((RegisterClientCommandsEvent event) -> event.getDispatcher().register(CatClient.command(
                (source, text) -> source.sendSuccess(() -> text, false), CommandSourceStack::sendFailure)));
    }
}
