package dev.unusualcatgirl;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/** Networking for 1.20.1, where packets are plain byte buffers. */
public final class Net {
    /** client to server: "this is my cat" */
    public static final ResourceLocation SETTINGS = Platform.id("settings");
    /** client to server: bite or meow */
    public static final ResourceLocation ACTION = Platform.id("action");
    /** server to client: "this is what another player looks like" */
    public static final ResourceLocation STATE = Platform.id("state");

    private Net() {}

    static void init() {
        ServerPlayNetworking.registerGlobalReceiver(SETTINGS, (server, player, handler, buf, sender) -> {
            CatState state = CatState.of(buf.readByte(), buf.readInt(), buf.readFloat());
            server.execute(() -> CatServer.update(player, state));
        });
        ServerPlayNetworking.registerGlobalReceiver(ACTION, (server, player, handler, buf, sender) -> {
            byte action = buf.readByte();
            int target = buf.readVarInt();
            server.execute(() -> CatServer.act(player, action, target));
        });
    }

    static void sendState(ServerPlayer to, UUID who, CatState state) {
        if (!ServerPlayNetworking.canSend(to, STATE)) return;
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUUID(who);
        buf.writeByte(state.flags());
        buf.writeInt(state.color());
        buf.writeFloat(state.jiggle());
        ServerPlayNetworking.send(to, STATE, buf);
    }
}
