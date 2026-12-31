package dev.unusualcatgirl.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.unusualcatgirl.CatServer;
import dev.unusualcatgirl.CatState;
import dev.unusualcatgirl.CatConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class UnusualCatgirlModClient implements ClientModInitializer {
    private static final KeyMapping BITE = key("bite", GLFW.GLFW_KEY_G);
    private static final KeyMapping NIGHT_VISION = key("night_vision", GLFW.GLFW_KEY_Y);
    private static final KeyMapping MEOW = key("meow", GLFW.GLFW_KEY_H);

    /** True while the server does not know our current settings. */
    private static boolean unsent = true;

    @Override
    public void onInitializeClient() {
        ClientNet.init();
        KeyBindingHelper.registerKeyBinding(BITE);
        KeyBindingHelper.registerKeyBinding(NIGHT_VISION);
        KeyBindingHelper.registerKeyBinding(MEOW);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, layers, context) -> {
            if (renderer instanceof PlayerRenderer players) layers.register(new CatLayer(players));
        });
        ClientTickEvents.END_CLIENT_TICK.register(UnusualCatgirlModClient::tick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> unsent = true);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(Cats::clear));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> dispatcher.register(literal("catgirl")
                .executes(c -> toggleCatgirl(c.getSource()))
                .then(literal("eyes").executes(c -> {
                    c.getSource().sendFeedback(toggleNightVision());
                    return 1;
                }))
                .then(literal("jiggle").then(argument("amount", FloatArgumentType.floatArg(0.0F, CatState.MAX_JIGGLE))
                        .executes(c -> setJiggle(c.getSource(), FloatArgumentType.getFloat(c, "amount")))))
                .then(literal("color").then(argument("color", StringArgumentType.greedyString())
                        .suggests((c, suggestions) -> suggestions.suggest("auto").suggest("#ff88cc").buildFuture())
                        .executes(c -> setColor(c.getSource(), StringArgumentType.getString(c, "color")))))));
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.unusualcatgirlmod." + name, InputConstants.Type.KEYSYM, code, "key.categories.unusualcatgirlmod");
    }

    private static void tick(Minecraft client) {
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

    private static int toggleCatgirl(FabricClientCommandSource source) {
        CatConfig config = CatConfig.get();
        config.catgirl = !config.catgirl;
        changed();
        source.sendFeedback(Component.translatable("message.unusualcatgirlmod.catgirl." + (config.catgirl ? "on" : "off")));
        return 1;
    }

    private static int setColor(FabricClientCommandSource source, String text) {
        boolean auto = text.equals("auto");
        if (!auto && CatConfig.parseColor(text) == CatState.AUTO_COLOR) {
            source.sendError(Component.translatable("message.unusualcatgirlmod.bad_color"));
            return 0;
        }
        CatConfig.get().furColor = text;
        changed();
        source.sendFeedback(Component.translatable("message.unusualcatgirlmod.color." + (auto ? "auto" : "set"), text));
        return 1;
    }

    private static int setJiggle(FabricClientCommandSource source, float amount) {
        CatConfig.get().jiggle = amount;
        changed();
        source.sendFeedback(Component.translatable("message.unusualcatgirlmod.jiggle", amount));
        return 1;
    }

    private static void changed() {
        CatConfig.save();
        unsent = true;
    }
}
