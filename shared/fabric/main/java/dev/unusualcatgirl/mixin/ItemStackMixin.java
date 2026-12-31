package dev.unusualcatgirl.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.unusualcatgirl.CatServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

/** The only mixin in the mod. It wraps instead of replacing, so other food mods keep working. */
@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    @WrapMethod(method = "finishUsingItem")
    private ItemStack unusualcatgirlmod$enjoyRawFood(Level level, LivingEntity eater, Operation<ItemStack> original) {
        if (!(eater instanceof ServerPlayer)) return original.call(level, eater);
        CatServer.beforeMeal(eater, (ItemStack) (Object) this);
        ItemStack result = original.call(level, eater);
        CatServer.afterMeal(eater);
        return result;
    }
}
