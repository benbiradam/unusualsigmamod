package dev.unusualcatgirl.client;

import dev.unusualcatgirl.CatState;
import dev.unusualcatgirl.Packets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.neoforge.network.PacketDistributor;

final class ClientNet {
    private ClientNet() {}

    /** False on servers that do not have the mod. */
    static boolean canSend() {
        ClientPacketListener server = Minecraft.getInstance().getConnection();
        return server != null && server.hasChannel(Packets.Settings.TYPE);
    }

    static void sendSettings(CatState state) {
        PacketDistributor.sendToServer(new Packets.Settings(state));
    }

    static void sendAction(byte action, int target) {
        PacketDistributor.sendToServer(new Packets.Action(action, target));
    }
}
