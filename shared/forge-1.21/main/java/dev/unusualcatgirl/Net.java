package dev.unusualcatgirl;

import dev.unusualcatgirl.client.CatClient;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import java.util.UUID;

public final class Net {
    // Optional: players without the mod may still join, and players with it may join servers that do not have it.
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(Platform.id("main"))
            .networkProtocolVersion(1).optional().simpleChannel()
            .play()
            .serverbound()
            .addMain(Packets.Settings.class, Packets.Settings.CODEC.cast(),
                    (packet, context) -> CatServer.update(context.getSender(), packet.state()))
            .addMain(Packets.Action.class, Packets.Action.CODEC.cast(),
                    (packet, context) -> CatServer.act(context.getSender(), packet.action(), packet.target()))
            .clientbound()
            .addMain(Packets.State.class, Packets.State.CODEC.cast(),
                    (packet, context) -> CatClient.receive(packet.player(), packet.state()))
            .build();

    private Net() {}

    static void init() {
        // Loading this class registers the channel.
    }

    static void sendState(ServerPlayer to, UUID who, CatState state) {
        if (CHANNEL.isRemotePresent(to.connection.getConnection())) {
            CHANNEL.send(new Packets.State(who, state), PacketDistributor.PLAYER.with(to));
        }
    }

    public static boolean canSend(Connection server) {
        return CHANNEL.isRemotePresent(server);
    }

    public static void sendToServer(Object packet) {
        CHANNEL.send(packet, PacketDistributor.SERVER.noArg());
    }
}
