package dev.unusualcatgirl.client;

import dev.unusualcatgirl.CatState;
import dev.unusualcatgirl.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

final class ClientNet {
    private ClientNet() {}

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Net.State.TYPE,
                (packet, context) -> Cats.setState(packet.player(), packet.state()));
    }

    /** False on servers that do not have the mod. */
    static boolean canSend() {
        return ClientPlayNetworking.canSend(Net.Settings.TYPE);
    }

    static void sendSettings(CatState state) {
        ClientPlayNetworking.send(new Net.Settings(state));
    }

    static void sendAction(byte action, int target) {
        ClientPlayNetworking.send(new Net.Action(action, target));
    }
}
