package dev.unusualcatgirl.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import dev.unusualcatgirl.CatConfig;
import dev.unusualcatgirl.CatServer;
import dev.unusualcatgirl.CatState;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

/** Keys, the /catgirl command and everything else on the client that does not depend on the mod loader. */
public final class CatClient {
    private static final KeyMapping BITE = key("bite", GLFW.GLFW_KEY_G);
    private static final KeyMapping NIGHT_VISION = key("night_vision", GLFW.GLFW_KEY_Y);
    private static final KeyMapping MEOW = key("meow", GLFW.GLFW_KEY_H);
    static final List<KeyMapping> KEYS = List.of(BITE, NIGHT_VISION, MEOW);

    /** True while the server does not know our current settings. */
    private static boolean unsent = true;

    private CatClient() {}

    static void joined() {
        unsent = true;
    }

    static void left() {
        Cats.clear();
        unsent = true;
    }

    /** The server told us about another player's cat. */
    public static void receive(UUID player, CatState state) {
        Cats.setState(player, state);
    }

    /** Every loader has its own kind of command source, so the ways to answer are passed in. */
    static <S> LiteralArgumentBuilder<S> command(BiConsumer<S, Component> say, BiConsumer<S, Component> complain) {
        return LiteralArgumentBuilder.<S>literal("catgirl")
                .executes(c -> {
                    say.accept(c.getSource(), toggleCatgirl());
                    return 1;
                })
                .then(LiteralArgumentBuilder.<S>literal("eyes").executes(c -> {
                    say.accept(c.getSource(), toggleNightVision());
                    return 1;
                }))
                .then(LiteralArgumentBuilder.<S>literal("jiggle").then(RequiredArgumentBuilder
                        .<S, Float>argument("amount", FloatArgumentType.floatArg(0.0F, CatState.MAX_JIGGLE))
                        .executes(c -> {
                            say.accept(c.getSource(), setJiggle(FloatArgumentType.getFloat(c, "amount")));
                            return 1;
                        })))
                .then(LiteralArgumentBuilder.<S>literal("color").then(RequiredArgumentBuilder
                        .<S, String>argument("color", StringArgumentType.greedyString())
                        .suggests((c, suggestions) -> suggestions.suggest("auto").suggest("#ff88cc").buildFuture())
                        .executes(c -> {
                            String color = StringArgumentType.getString(c, "color");
                            if (!color.equals("auto") && CatConfig.parseColor(color) == CatState.AUTO_COLOR) {
                                complain.accept(c.getSource(), Component.translatable("message.unusualcatgirlmod.bad_color"));
                                return 0;
                            }
                            say.accept(c.getSource(), setColor(color));
                            return 1;
                        })));
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.unusualcatgirlmod." + name, InputConstants.Type.KEYSYM, code, "key.categories.unusualcatgirlmod");
    }

    static void tick(Minecraft client) {
        if (client.player != null) {
            if (unsent && ClientNet.canSend()) {
                ClientNet.sendSettings(CatConfig.get().toState());
                unsent = false;
            }
            while (NIGHT_VISION.consumeClick()) client.player.displayClientMessage(toggleNightVision(), true);
            while (MEOW.consumeClick()) act(client, CatServer.MEOW, 0);
            while (BITE.consumeClick()) bite(client);
        }
        Cats.tick(client);
    }

    private static void bite(Minecraft client) {
        Entity target = client.crosshairPickEntity;
        if (target instanceof LivingEntity && act(client, CatServer.BITE, target.getId())) {
            client.player.swing(InteractionHand.MAIN_HAND);
        }
    }

    private static boolean act(Minecraft client, byte action, int target) {
        if (!CatConfig.get().catgirl) return false;
        if (!ClientNet.canSend()) {
            client.player.displayClientMessage(Component.translatable("message.unusualcatgirlmod.no_server"), true);
            return false;
        }
        ClientNet.sendAction(action, target);
        return true;
    }

    private static Component toggleNightVision() {
        CatConfig config = CatConfig.get();
        config.nightVision = !config.nightVision;
        changed();
        return Component.translatable("message.unusualcatgirlmod.night_vision." + (config.nightVision ? "on" : "off"));
    }

    private static Component toggleCatgirl() {
        CatConfig config = CatConfig.get();
        config.catgirl = !config.catgirl;
        changed();
        return Component.translatable("message.unusualcatgirlmod.catgirl." + (config.catgirl ? "on" : "off"));
    }

    private static Component setColor(String color) {
        CatConfig.get().furColor = color;
        changed();
        return Component.translatable("message.unusualcatgirlmod.color." + (color.equals("auto") ? "auto" : "set"), color);
    }

    private static Component setJiggle(float amount) {
        CatConfig.get().jiggle = amount;
        changed();
        return Component.translatable("message.unusualcatgirlmod.jiggle", amount);
    }

    private static void changed() {
        CatConfig.save();
        unsent = true;
    }
}
