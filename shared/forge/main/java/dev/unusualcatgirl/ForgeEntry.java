package dev.unusualcatgirl;

import dev.unusualcatgirl.client.ForgeClientEntry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;

@Mod(UnusualCatgirlMod.ID)
public final class ForgeEntry {
    @SuppressWarnings("removal") // the replacement does not exist in older Forge builds and in NeoForge 1.20.1
    public ForgeEntry() {
        UnusualCatgirlMod.init();
        Net.init();

        IEventBus events = MinecraftForge.EVENT_BUS;
        events.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) CatServer.tick(ServerLifecycleHooks.getCurrentServer());
        });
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

        if (FMLEnvironment.dist == Dist.CLIENT) ForgeClientEntry.init(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
