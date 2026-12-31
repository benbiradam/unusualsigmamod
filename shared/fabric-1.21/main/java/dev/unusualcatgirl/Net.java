package dev.unusualcatgirl;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

final class Net {
    private Net() {}

    static void init() {
        PayloadTypeRegistry.playC2S().register(Packets.Settings.TYPE, Packets.Settings.CODEC);
        PayloadTypeRegistry.playC2S().register(Packets.Action.TYPE, Packets.Action.CODEC);
        PayloadTypeRegistry.playS2C().register(Packets.State.TYPE, Packets.State.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Packets.Settings.TYPE,
                (packet, context) -> CatServer.update(context.player(), packet.state()));
        ServerPlayNetworking.registerGlobalReceiver(Packets.Action.TYPE,
                (packet, context) -> CatServer.act(context.player(), packet.action(), packet.target()));
    }

    static void sendState(ServerPlayer to, UUID who, CatState state) {
        if (ServerPlayNetworking.canSend(to, Packets.State.TYPE)) ServerPlayNetworking.send(to, new Packets.State(who, state));
    }
}
