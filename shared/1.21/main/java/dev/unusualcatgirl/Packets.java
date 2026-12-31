package dev.unusualcatgirl;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

/** Everything that is sent over the network in 1.21 and up. */
public final class Packets {
    private static final StreamCodec<FriendlyByteBuf, CatState> CAT_STATE = StreamCodec.composite(
            ByteBufCodecs.BYTE, CatState::flags,
            ByteBufCodecs.INT, CatState::color,
            ByteBufCodecs.FLOAT, CatState::jiggle,
            CatState::of);

    /** client to server: "this is my cat" */
    public record Settings(CatState state) implements CustomPacketPayload {
        public static final Type<Settings> TYPE = new Type<>(Platform.id("settings"));
        public static final StreamCodec<FriendlyByteBuf, Settings> CODEC = CAT_STATE.map(Settings::new, Settings::state);

        @Override
        public Type<Settings> type() {
            return TYPE;
        }
    }

    /** client to server: bite or meow */
    public record Action(byte action, int target) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(Platform.id("action"));
        public static final StreamCodec<FriendlyByteBuf, Action> CODEC = StreamCodec.composite(
                ByteBufCodecs.BYTE, Action::action,
                ByteBufCodecs.VAR_INT, Action::target,
                Action::new);

        @Override
        public Type<Action> type() {
            return TYPE;
        }
    }

    /** server to client: "this is what another player looks like" */
    public record State(UUID player, CatState state) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(Platform.id("state"));
        public static final StreamCodec<FriendlyByteBuf, State> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, State::player,
                CAT_STATE, State::state,
                State::new);

        @Override
        public Type<State> type() {
            return TYPE;
        }
    }

    private Packets() {}
}
