package com.d3d1.durabilityplus.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ModConfig {
    private static volatile ModConfig instance;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("durabilityplus.json");

    // config options & defaults
    public boolean extractPackIcons = true;
    public boolean useVanillaSpacing = false;
    public boolean useVanillaSpacingUnbreakable = false;
    public boolean hideWhenFull = false;
    public boolean suppressVanillaOnBlacklisted = true;

    public float yellowThreshold = 0.66f;
    public float redThreshold = 0.33f;

    // defaults to ChatFormatting colors
    public int whiteColor = 16777215;
    public int grayColor = 11184810;
    public int greenColor = 5635925;
    public int yellowColor = 16777045;
    public int redColor = 16733525;

    public List<String> itemBlacklist = new ArrayList<>();
    private transient volatile Set<Identifier> blacklistedIds = Set.of();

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

    public static ModConfig reload() {
        synchronized (ModConfig.class) {
            ModConfig reloaded = load();
            instance = reloaded;
            ClientInitializer.LOGGER.info("[DurabilityPlus:config] Config reloaded.");
            return reloaded;
        }
    }

    public static ModConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String raw = Files.readString(CONFIG_PATH);
                ModConfig loaded = GSON.fromJson(raw, ModConfig.class);
                if (loaded != null) {
                    loaded.whiteColor &= 0xFFFFFF;
                    loaded.grayColor &= 0xFFFFFF;
                    loaded.greenColor &= 0xFFFFFF;
                    loaded.yellowColor &= 0xFFFFFF;
                    loaded.redColor &= 0xFFFFFF;
                    loaded.rebuildBlacklist();
                    if (!raw.equals(GSON.toJson(loaded))) {
                        loaded.save();
                    }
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

    // in-game ids don't need parsing
    // this is only used when loading config strings
    public static @Nullable Identifier parseItemId(@Nullable String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return null;
        }
        Identifier id = Identifier.tryParse(normalized);
        if (id == null || id.getNamespace().isEmpty() || id.getPath().isEmpty()) {
            return null;
        }
        return id;
    }

    public void rebuildBlacklist() {
        if (itemBlacklist == null) {
            itemBlacklist = new ArrayList<>();
        }

        Set<Identifier> parsed = new HashSet<>(itemBlacklist.size());
        for (String entry : itemBlacklist) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            Identifier id = parseItemId(entry);
            if (id != null) {
                parsed.add(id);
            } else {
                ClientInitializer.LOGGER.warn("[DurabilityPlus:config] Ignoring invalid item ID in blacklist: '{}'", entry);
            }
        }
        blacklistedIds = Set.copyOf(parsed);
        // a bit overengineered, maybe
        // but a hashset should be the fastest way to do it
    }

    public boolean isBlacklisted(ItemStack stack) {
        Set<Identifier> ids = blacklistedIds;
        return !ids.isEmpty() && ids.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public void save() {
        rebuildBlacklist();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException e) {
            ClientInitializer.LOGGER.warn("[DurabilityPlus:config] Failed to save {}", CONFIG_PATH, e);
        }
    }
}
