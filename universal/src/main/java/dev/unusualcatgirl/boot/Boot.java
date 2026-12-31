package dev.unusualcatgirl.boot;

import java.lang.reflect.InvocationTargetException;

/**
 * The universal jar holds one copy of the mod for every loader and Minecraft version, each in a package of its own,
 * such as dev.unusualcatgirl.forge_1_20_1. This starts the copy that fits. The others are never loaded.
 *
 * <p>Fabric needs none of this: it picks the right one of the nested jars by itself.
 */
final class Boot {
    private Boot() {}

    static void start(String loader, String minecraft, String entry, Class<?>[] types, Object... arguments) {
        String name = "dev.unusualcatgirl." + loader + "_" + minecraft.replace('.', '_') + "." + entry;
        try {
            Class.forName(name).getConstructor(types).newInstance(arguments);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Unusual Catgirl Mod could not start", e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unusual Catgirl Mod does not support Minecraft " + minecraft + " on " + loader, e);
        }
    }
}
