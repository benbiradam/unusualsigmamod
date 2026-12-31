package dev.unusualcatgirl;

import dev.unusualcatgirl.client.CatClient;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.UUID;

final class Net {
    private Net() {}

    static void register(RegisterPayloadHandlersEvent event) {
        // Optional: players without the mod may still join, and players with it may join servers that do not have it.
        event.registrar("1").optional()
                .playToServer(Packets.Settings.TYPE, Packets.Settings.CODEC,
                        (packet, context) -> CatServer.update((ServerPlayer) context.player(), packet.state()))
                .playToServer(Packets.Action.TYPE, Packets.Action.CODEC,
                        (packet, context) -> CatServer.act((ServerPlayer) context.player(), packet.action(), packet.target()))
                .playToClient(Packets.State.TYPE, Packets.State.CODEC,
                        (packet, context) -> CatClient.receive(packet.player(), packet.state()));
    }

    static void sendState(ServerPlayer to, UUID who, CatState state) {
        if (to.connection.hasChannel(Packets.State.TYPE)) PacketDistributor.sendToPlayer(to, new Packets.State(who, state));
    }
}
