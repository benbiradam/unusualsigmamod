package dev.unusualcatgirl.client;

import dev.unusualcatgirl.CatState;
import dev.unusualcatgirl.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;

import java.util.UUID;

final class ClientNet {
    private ClientNet() {}

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Net.STATE, (client, handler, buf, sender) -> {
            UUID player = buf.readUUID();
            CatState state = CatState.of(buf.readByte(), buf.readInt(), buf.readFloat());
            client.execute(() -> CatClient.receive(player, state));
        });
    }

    /** False on servers that do not have the mod. */
    static boolean canSend() {
        return ClientPlayNetworking.canSend(Net.SETTINGS);
    }

    static void sendSettings(CatState state) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeByte(state.flags());
        buf.writeInt(state.color());
        buf.writeFloat(state.jiggle());
        ClientPlayNetworking.send(Net.SETTINGS, buf);
    }

    static void sendAction(byte action, int target) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeByte(action);
        buf.writeVarInt(target);
        ClientPlayNetworking.send(Net.ACTION, buf);
    }
}
