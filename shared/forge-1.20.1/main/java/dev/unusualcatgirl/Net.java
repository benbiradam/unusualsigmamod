package dev.unusualcatgirl;

import dev.unusualcatgirl.client.CatClient;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.UUID;

public final class Net {
    private static final String VERSION = "1";
    // Players without the mod may still join, and players with it may join servers that do not have it.
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(Platform.id("main"), () -> VERSION,
            NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));

    private Net() {}

    /** client to server: "this is my cat" */
    public record Settings(CatState state) {}

    /** client to server: bite or meow */
    public record Action(byte action, int target) {}

    /** server to client: "this is what another player looks like" */
    public record State(UUID player, CatState state) {}

    static void init() {
        CHANNEL.registerMessage(0, Settings.class, (packet, buf) -> {
            buf.writeByte(packet.state.flags());
            buf.writeInt(packet.state.color());
            buf.writeFloat(packet.state.jiggle());
        }, buf -> new Settings(CatState.of(buf.readByte(), buf.readInt(), buf.readFloat())), (packet, context) -> {
            context.get().enqueueWork(() -> CatServer.update(context.get().getSender(), packet.state));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(1, Action.class, (packet, buf) -> {
            buf.writeByte(packet.action);
            buf.writeVarInt(packet.target);
        }, buf -> new Action(buf.readByte(), buf.readVarInt()), (packet, context) -> {
            context.get().enqueueWork(() -> CatServer.act(context.get().getSender(), packet.action, packet.target));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(2, State.class, (packet, buf) -> {
            buf.writeUUID(packet.player);
            buf.writeByte(packet.state.flags());
            buf.writeInt(packet.state.color());
            buf.writeFloat(packet.state.jiggle());
        }, buf -> new State(buf.readUUID(), CatState.of(buf.readByte(), buf.readInt(), buf.readFloat())), (packet, context) -> {
            context.get().enqueueWork(() -> CatClient.receive(packet.player, packet.state));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static void sendState(ServerPlayer to, UUID who, CatState state) {
        if (CHANNEL.isRemotePresent(to.connection.connection)) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> to), new State(who, state));
        }
    }

    public static boolean canSend(Connection server) {
        return CHANNEL.isRemotePresent(server);
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }
}
