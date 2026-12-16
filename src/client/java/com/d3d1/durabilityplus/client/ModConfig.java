package com.d3d1.durabilityplus.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static volatile ModConfig instance;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("durabilityplus.json");

    // config options & defaults
    public boolean extractPackIcons = true;
    public boolean useVanillaSpacing = false;
    public boolean useVanillaSpacingUnbreakable = false;
    public boolean hideWhenFull = false;

    public float yellowThreshold = 0.66f;
    public float redThreshold = 0.33f;

    // defaults to ChatFormatting colors
    public int whiteColor = 16777215;
    public int grayColor = 11184810;
    public int greenColor = 5635925;
    public int yellowColor = 16777045;
    public int redColor = 16733525;

    public static ModConfig get() {
        ModConfig current = instance;
        if (current == null) {
            synchronized (ModConfig.class) {
                current = instance;
                if (current == null) {
                    current = instance = load();
                }
            }
        }
        return current;
    }

    public static ModConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                ModConfig loaded = GSON.fromJson(Files.readString(CONFIG_PATH), ModConfig.class);
                if (loaded != null) {
                    loaded.whiteColor &= 0xFFFFFF;
                    loaded.grayColor &= 0xFFFFFF;
                    loaded.greenColor &= 0xFFFFFF;
                    loaded.yellowColor &= 0xFFFFFF;
                    loaded.redColor &= 0xFFFFFF;
                    return loaded;
                }
                ClientInitializer.LOGGER.warn("[DurabilityPlus:config] {} is empty, using defaults", CONFIG_PATH);
            } catch (Exception e) {
                ClientInitializer.LOGGER.warn("[DurabilityPlus:config] Failed to read {}, using defaults", CONFIG_PATH, e);
            }
            return new ModConfig();
        }
        ModConfig defaults = new ModConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException e) {
            ClientInitializer.LOGGER.warn("[DurabilityPlus:config] Failed to save {}", CONFIG_PATH, e);
        }
    }
}
