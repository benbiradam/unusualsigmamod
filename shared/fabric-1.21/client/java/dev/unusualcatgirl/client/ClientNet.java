package dev.unusualcatgirl.client;

import dev.unusualcatgirl.CatState;
import dev.unusualcatgirl.Packets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

final class ClientNet {
    private ClientNet() {}

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Packets.State.TYPE,
                (packet, context) -> CatClient.receive(packet.player(), packet.state()));
    }

    /** False on servers that do not have the mod. */
    static boolean canSend() {
        return ClientPlayNetworking.canSend(Packets.Settings.TYPE);
    }

    static void sendSettings(CatState state) {
        ClientPlayNetworking.send(new Packets.Settings(state));
    }

    static void sendAction(byte action, int target) {
        ClientPlayNetworking.send(new Packets.Action(action, target));
    }
}
