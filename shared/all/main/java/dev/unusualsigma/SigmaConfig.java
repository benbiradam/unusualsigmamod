package dev.unusualsigma;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved as {@code config/unusualsigmamod.json}. */
public final class SigmaConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(UnusualSigmaMod.ID + ".json");

    private static SigmaConfig instance = new SigmaConfig();

    private transient CatState state; // rebuilt after every change

    // Your own cat. Used by the client.
    public boolean catgirl = true;
    public boolean nightVision = true;
    /** "auto" copies the hair colour of your skin. Anything else is a hex colour such as "#ff88cc". */
    public String furColor = "auto";
    /** 0 = stiff, 1 = normal, 3 = silly. */
    public float jiggle = 1.0F;

    // Rules. Used by the server (or by your world in singleplayer).
    /** 0.2 = catgirls are 20% faster. */
    public float speedBonus = 0.2F;
    /** The price for being fast: how many of the 10 hearts a catgirl gives up. */
    public int heartsLost = 2;
    public float biteDamage = 4.0F;
    public int biteCooldownTicks = 12;
    public int biteHungerRestored = 1;
    public int rawFoodBonusHunger = 4;

    public static SigmaConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(FILE)) {
            try {
                SigmaConfig loaded = GSON.fromJson(Files.readString(FILE), SigmaConfig.class);
                if (loaded != null) instance = loaded;
            } catch (IOException | JsonParseException e) {
                // Keep the broken file so nobody loses their settings to a missing comma.
                UnusualSigmaMod.LOGGER.warn("Could not read {}, using the defaults", FILE, e);
                return;
            }
        }
        save();
    }

    public static void save() {
        instance.state = null;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            UnusualSigmaMod.LOGGER.warn("Could not save {}", FILE, e);
        }
    }

    public CatState toState() {
        if (state == null) state = new CatState(catgirl, nightVision, parseColor(furColor), jiggle);
        return state;
    }

    /** Reads "#ff88cc" or "ff88cc". Anything else means automatic. */
    public static int parseColor(String text) {
        if (text == null) return CatState.AUTO_COLOR;
        String hex = text.startsWith("#") ? text.substring(1) : text;
        if (hex.length() != 6) return CatState.AUTO_COLOR;
        try {
            int color = Integer.parseInt(hex, 16);
            return color < 0 ? CatState.AUTO_COLOR : color;
        } catch (NumberFormatException e) {
            return CatState.AUTO_COLOR;
        }
    }
}
