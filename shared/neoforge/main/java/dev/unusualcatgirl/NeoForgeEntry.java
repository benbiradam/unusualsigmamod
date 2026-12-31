package dev.unusualcatgirl;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(UnusualCatgirlMod.ID)
public final class NeoForgeEntry {
    public NeoForgeEntry(IEventBus modEvents) {
        UnusualCatgirlMod.init();
        modEvents.addListener(Net::register);

        IEventBus events = NeoForge.EVENT_BUS;
        events.addListener((ServerTickEvent.Post event) -> CatServer.tick(event.getServer()));
        events.addListener((PlayerEvent.PlayerRespawnEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) CatServer.refresh(player);
        });
        events.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) CatServer.forget(player);
        });
        events.addListener((ServerStoppedEvent event) -> CatServer.clear());
        // The last tick of eating comes right before the food takes effect.
        events.addListener((LivingEntityUseItemEvent.Tick event) -> {
            if (event.getDuration() <= 1 && event.getEntity() instanceof ServerPlayer player) CatServer.beforeMeal(player, event.getItem());
        });
        events.addListener((LivingEntityUseItemEvent.Finish event) -> CatServer.afterMeal(event.getEntity()));
    }
}
