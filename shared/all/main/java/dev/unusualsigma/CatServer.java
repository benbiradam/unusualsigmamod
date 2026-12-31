package dev.unusualsigma;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** The abilities. The server decides everything here, so clients cannot cheat with it. */
public final class CatServer {
    public static final TagKey<Item> RAW_FOOD = TagKey.create(Registries.ITEM, Platform.id("raw_food"));

    public static final byte BITE = 0;
    public static final byte MEOW = 1;

    // Night vision is a short vanilla effect that keeps being renewed. If the mod is removed it simply
    // runs out, and every shader or lighting mod that knows the vanilla effect works with it.
    private static final int VISION_TICKS = 600;
    private static final int VISION_RENEW_BELOW = 400; // the screen starts to flicker below 200
    private static final int MEOW_COOLDOWN_TICKS = 15;

    private static final Map<UUID, Cat> CATS = new HashMap<>();

    private CatServer() {}

    private static final class Cat {
        CatState state = CatState.OFF;
        int nextBite;
        int nextMeow;
    }

    public static boolean isCatgirl(Player player) {
        Cat cat = CATS.get(player.getUUID());
        return cat != null && cat.state.catgirl();
    }

    /** A player told us about their cat: remember it and tell the others. */
    public static void update(ServerPlayer player, CatState state) {
        UUID id = player.getUUID();
        Cat cat = CATS.get(id);
        if (cat == null) {
            CATS.put(id, cat = new Cat());
            CATS.forEach((other, c) -> {
                if (!other.equals(id)) Net.sendState(player, other, c.state);
            });
        }
        cat.state = state;
        broadcast(player.server, id, state);
        apply(player, state);
    }

    public static void forget(ServerPlayer player) {
        if (CATS.remove(player.getUUID()) == null) return;
        apply(player, CatState.OFF);
        broadcast(player.server, player.getUUID(), CatState.OFF);
    }

    public static void clear() {
        CATS.clear();
    }

    private static void broadcast(MinecraftServer server, UUID who, CatState state) {
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (!other.getUUID().equals(who)) Net.sendState(other, who, state);
        }
    }

    public static void tick(MinecraftServer server) {
        if (CATS.isEmpty() || server.getTickCount() % 20 != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            refresh(player);
        }
    }

    /** Makes sure a catgirl still has her abilities, for example after respawning or drinking milk. */
    public static void refresh(ServerPlayer player) {
        Cat cat = CATS.get(player.getUUID());
        if (cat != null) apply(player, cat.state);
    }

    private static void apply(ServerPlayer player, CatState state) {
        updateBody(player, state.catgirl());
        updateNightVision(player, state);
    }

    // --- fast but fragile ---------------------------------------------------------------------

    private static void updateBody(ServerPlayer player, boolean catgirl) {
        SigmaConfig config = SigmaConfig.get();
        // These modifiers are never saved with the player, so nothing is left behind without the mod.
        Platform.modify(player, Attributes.MOVEMENT_SPEED, catgirl ? config.speedBonus : 0.0, true);
        Platform.modify(player, Attributes.MAX_HEALTH, catgirl ? -2.0 * Math.min(config.heartsLost, 9) : 0.0, false);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    // --- night vision -------------------------------------------------------------------------

    private static void updateNightVision(ServerPlayer player, CatState state) {
        MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
        // Ours is ambient and has no icon. Potions and beacons are left alone.
        boolean ours = current != null && current.isAmbient() && !current.isVisible() && !current.showIcon();

        if (state.catgirl() && state.nightVision()) {
            if (current == null || ours && !current.isInfiniteDuration() && current.getDuration() < VISION_RENEW_BELOW) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, VISION_TICKS, 0, true, false, false));
            }
        } else if (ours) {
            player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    // --- biting and meowing -------------------------------------------------------------------

    public static void act(ServerPlayer player, byte action, int targetId) {
        Cat cat = CATS.get(player.getUUID());
        if (cat == null || !cat.state.catgirl() || !player.isAlive() || player.isSpectator()) return;

        int now = player.server.getTickCount();
        if (action == MEOW && now >= cat.nextMeow) {
            cat.nextMeow = now + MEOW_COOLDOWN_TICKS;
            play(player, SoundEvents.CAT_AMBIENT, 1.0F, 1.2F);
        } else if (action == BITE && now >= cat.nextBite) {
            Entity target = player.serverLevel().getEntity(targetId);
            if (target instanceof LivingEntity living && bite(player, living)) {
                cat.nextBite = now + SigmaConfig.get().biteCooldownTicks;
            }
        }
    }

    private static boolean bite(ServerPlayer player, LivingEntity target) {
        if (target == player || !target.isAlive() || !target.isAttackable()) return false;

        double reach = Platform.reach(player) + 1.0; // one block of leeway for lag, like vanilla
        if (target.getBoundingBox().distanceToSqr(player.getEyePosition()) > reach * reach) return false;
        if (!player.hasLineOfSight(target)) return false;
        if (target instanceof Player other && !player.canHarmPlayer(other)) return false;

        // Ask the other mods first, so land claims and protected areas also stop bites.
        ServerLevel level = player.serverLevel();
        InteractionResult answer = AttackEntityCallback.EVENT.invoker()
                .interact(player, level, InteractionHand.MAIN_HAND, target, null);
        if (answer != InteractionResult.PASS) return false;

        SigmaConfig config = SigmaConfig.get();
        if (!BiteDamage.hurt(level, player, target, config.biteDamage)) return false;

        play(player, SoundEvents.FOX_BITE, 1.0F, 1.1F + player.getRandom().nextFloat() * 0.2F);
        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.7), target.getZ(),
                3, 0.15, 0.1, 0.15, 0.1);
        if (config.biteHungerRestored > 0) player.getFoodData().eat(config.biteHungerRestored, 0.1F);
        return true;
    }

    private static void play(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.serverLevel().playSound(null, player.getX(), player.getEyeY(), player.getZ(), sound,
                SoundSource.PLAYERS, volume, pitch);
    }

    // --- raw food -----------------------------------------------------------------------------

    /** Called after a catgirl ate something in the raw_food tag. */
    public static void ateRawFood(ServerPlayer player, boolean wasHungerSick, boolean wasPoisoned) {
        player.getFoodData().eat(SigmaConfig.get().rawFoodBonusHunger, 0.6F);
        // Cats do not get sick from raw meat. Effects from before the meal stay.
        if (!wasHungerSick) player.removeEffect(MobEffects.HUNGER);
        if (!wasPoisoned) player.removeEffect(MobEffects.POISON);
        play(player, SoundEvents.CAT_PURREOW, 0.6F, 1.2F);
    }
}
