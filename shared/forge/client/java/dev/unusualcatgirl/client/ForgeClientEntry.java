package dev.unusualcatgirl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class ForgeClientEntry {
    private ForgeClientEntry() {}

    public static void init(IEventBus modEvents) {
        modEvents.addListener((RegisterKeyMappingsEvent event) -> CatClient.KEYS.forEach(event::register));
        modEvents.addListener(PlayerLayers::add);

        IEventBus events = MinecraftForge.EVENT_BUS;
        events.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) CatClient.tick(Minecraft.getInstance());
        });
        events.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> CatClient.joined());
        events.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> CatClient.left());
        events.addListener((RegisterClientCommandsEvent event) -> event.getDispatcher().register(CatClient.command(
                (source, text) -> source.sendSuccess(() -> text, false), CommandSourceStack::sendFailure)));
    }
}
