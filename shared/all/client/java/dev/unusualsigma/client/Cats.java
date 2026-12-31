package dev.unusualsigma.client;

import dev.unusualsigma.CatState;
import dev.unusualsigma.SigmaConfig;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Every visible catgirl on this client. */
final class Cats {
    /** Players further away than this are simply drawn without cat parts and cost nothing. */
    private static final double RANGE = 64.0;

    private static final Map<UUID, CatState> STATES = new HashMap<>();
    private static final Int2ObjectMap<Cat> VISIBLE = new Int2ObjectOpenHashMap<>();
    private static final CatPhysics.Motion MOTION = new CatPhysics.Motion();
    private static ClientLevel lastLevel;

    private Cats() {}

    static final class Cat {
        final CatPhysics physics;
        int color;
        int whiskerColor;
        private int lastSeen;

        private Cat(int seed) {
            physics = new CatPhysics(seed);
        }
    }

    /** @return null if this player is not a catgirl or is too far away */
    static Cat get(int entityId) {
        return VISIBLE.get(entityId);
    }

    static void setState(UUID player, CatState state) {
        if (state.catgirl()) STATES.put(player, state);
        else STATES.remove(player);
    }

    static void clear() {
        STATES.clear();
        VISIBLE.clear();
        SkinColors.clear();
    }

    static void tick(Minecraft client) {
        ClientLevel level = client.level;
        if (level != lastLevel) {
            VISIBLE.clear();
            lastLevel = level;
        }
        if (level == null || client.player == null || client.isPaused()) return;

        int now = (int) level.getGameTime();
        for (AbstractClientPlayer player : level.players()) {
            CatState state = player == client.player ? SigmaConfig.get().toState() : STATES.get(player.getUUID());
            if (state == null || !state.catgirl() || player.distanceToSqr(client.player) > RANGE * RANGE) continue;

            Cat cat = VISIBLE.get(player.getId());
            if (cat == null) VISIBLE.put(player.getId(), cat = new Cat(player.getUUID().hashCode()));
            cat.lastSeen = now;
            SkinColors.Entry skin = SkinColors.get(ClientPlatform.skin(player));
            cat.color = state.color() != CatState.AUTO_COLOR ? state.color() : skin.hair;
            cat.whiskerColor = skin.whiskers;
            readMotion(player);
            cat.physics.tick(MOTION);
        }
        VISIBLE.values().removeIf(cat -> cat.lastSeen != now);
    }

    private static void readMotion(AbstractClientPlayer player) {
        CatPhysics.Motion m = MOTION;
        float dx = (float) (player.getX() - player.xo);
        float dz = (float) (player.getZ() - player.zo);
        float yaw = player.yBodyRot * Mth.DEG_TO_RAD;
        float sin = Mth.sin(yaw), cos = Mth.cos(yaw);
        m.forward = dz * cos - dx * sin;
        m.left = dx * cos + dz * sin;
        m.up = (float) (player.getY() - player.yo);
        m.bodyTurn = Mth.wrapDegrees(player.yBodyRot - player.yBodyRotO) * Mth.DEG_TO_RAD;
        m.headTurn = Mth.wrapDegrees(player.yHeadRot - player.yHeadRotO) * Mth.DEG_TO_RAD;
        m.headNod = (player.getXRot() - player.xRotO) * Mth.DEG_TO_RAD;
        m.stride = player.walkAnimation.position();
        m.strideAmount = Math.min(1.0F, player.walkAnimation.speed());
        m.hurt = player.hurtTime > 0;
        m.weak = player.getHealth() <= 6.0F;
        m.jiggle = Mth.clamp(SigmaConfig.get().jiggle, 0.0F, 3.0F);

        Pose pose = player.getPose();
        if (pose == Pose.SLEEPING) m.pose = CatPhysics.Pose.SLEEPING;
        else if (pose == Pose.SWIMMING || pose == Pose.FALL_FLYING || pose == Pose.SPIN_ATTACK) m.pose = CatPhysics.Pose.FLAT;
        else if (player.isPassenger()) m.pose = CatPhysics.Pose.SITTING;
        else if (pose == Pose.CROUCHING) m.pose = CatPhysics.Pose.SNEAKING;
        else m.pose = CatPhysics.Pose.STANDING;
    }
}
