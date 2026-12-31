package dev.unusualcatgirl;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public final class Platform {
    private static final UUID MODIFIER = UUID.fromString("6e796121-3a33-4d65-8f77-63617467726c");

    private Platform() {}

    public static ResourceLocation id(String path) {
        return new ResourceLocation(UnusualCatgirlMod.ID, path);
    }

    static double reach(Player player) {
        return player.isCreative() ? 5.0 : 3.0;
    }

    /** Sets our one modifier on an attribute, or removes it when the amount is 0. */
    static void modify(LivingEntity entity, Attribute attribute, double amount, boolean multiply) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(MODIFIER);
        if (current == null ? amount == 0.0 : current.getAmount() == amount) return;
        instance.removeModifier(MODIFIER);
        if (amount != 0.0) {
            instance.addTransientModifier(new AttributeModifier(MODIFIER, UnusualCatgirlMod.ID, amount,
                    multiply ? AttributeModifier.Operation.MULTIPLY_BASE : AttributeModifier.Operation.ADDITION));
        }
    }
}
