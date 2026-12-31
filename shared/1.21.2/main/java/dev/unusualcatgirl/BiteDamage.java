package dev.unusualcatgirl;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

final class BiteDamage {
    private static final ResourceKey<DamageType> BITE = ResourceKey.create(Registries.DAMAGE_TYPE, Platform.id("bite"));

    private BiteDamage() {}

    static boolean hurt(ServerLevel level, ServerPlayer biter, LivingEntity target, float amount) {
        var type = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BITE);
        return target.hurtServer(level, new DamageSource(type, biter), amount);
    }
}
