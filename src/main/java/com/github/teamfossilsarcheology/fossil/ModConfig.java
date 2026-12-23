package com.github.teamfossilsarcheology.fossil;

import com.github.teamfossilsarcheology.fossil.config.ConfigEntry;
import com.github.teamfossilsarcheology.fossil.config.JsonConfig;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public final class ModConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("fossil");

    /** Tick interval between care checks for domesticated animals. */
    @ConfigEntry(min = 20, max = 24000) public static int careIntervalTicks = 1200;
    /** Tick duration before an incubated egg hatches. */
    @ConfigEntry(min = 20, max = 12000) public static int eggHatchTicks = 300;
    /**
     * Enables fantasy content: Anu Lair and The Room dimensions, Anu and hostile mobs,
     * Scarab and Ancient items, Anubite/Anu blocks, fantasy structures and their recipes and loot.
     * When false, all real prehistoric and archaeology content stays enabled.
     */
    @ConfigEntry public static boolean fantasyContentEnabled = true;

    public static void load() {
        JsonConfig config = new JsonConfig(FabricLoader.getInstance().getConfigDir().resolve("fossil.json"), ModConfig.class);
        try {
            config.load();
            config.save();
        } catch (IOException exception) {
            // Keep the original file untouched and start with built-in defaults instead of crashing.
            LOGGER.warn("Cannot load fossil.json; using default settings and preserving the original file", exception);
        }
    }
}
