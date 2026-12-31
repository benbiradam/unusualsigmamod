package dev.unusualcatgirl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Started by the entry point of each mod loader. */
public final class UnusualCatgirlMod {
    public static final String ID = "unusualcatgirlmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(ID);

    private UnusualCatgirlMod() {}

    static void init() {
        CatConfig.load();
        LOGGER.info("nya~ :3");
    }
}
