package dev.unusualcatgirl;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

public final class Platform {
    private static final ResourceLocation MODIFIER = id("catgirl");

    private Platform() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(UnusualCatgirlMod.ID, path);
    }

    static double reach(Player player) {
        return player.entityInteractionRange();
    }

    /** Sets our one modifier on an attribute, or removes it when the amount is 0. */
    static void modify(LivingEntity entity, Holder<Attribute> attribute, double amount, boolean multiply) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(MODIFIER);
        if (current == null ? amount == 0.0 : current.amount() == amount) return;
        instance.removeModifier(MODIFIER);
        if (amount != 0.0) {
            instance.addTransientModifier(new AttributeModifier(MODIFIER, amount,
                    multiply ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE : AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
