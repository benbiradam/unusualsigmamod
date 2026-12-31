package dev.unusualcatgirl.client;

import dev.unusualcatgirl.CatState;
import dev.unusualcatgirl.Net;
import dev.unusualcatgirl.Packets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

final class ClientNet {
    private ClientNet() {}

    /** False on servers that do not have the mod. */
    static boolean canSend() {
        ClientPacketListener server = Minecraft.getInstance().getConnection();
        return server != null && Net.canSend(server.getConnection());
    }

    static void sendSettings(CatState state) {
        Net.sendToServer(new Packets.Settings(state));
    }

    static void sendAction(byte action, int target) {
        Net.sendToServer(new Packets.Action(action, target));
    }
}
