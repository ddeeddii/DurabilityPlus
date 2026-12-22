package com.d3d1.durabilityplus.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.net.URI;
import java.nio.file.Path;

public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (FabricLoader.getInstance().isModLoaded("cloth-config")) {
            return parent -> ClothConfigScreenFactory.create(parent);
        }
        return parent -> new ConfirmScreen(
                confirmed -> {
                    if (confirmed) {
                        ModConfig.get();
                        openPath(ModConfig.CONFIG_PATH);
                    }
                    setScreen(parent);
                },
                Component.literal("Cloth Config API Not Installed!"),
                Component.literal("Install Cloth Config API for an in-game config screen, or edit config/durabilityplus.json manually (press F3+T in-game to reload after changes)."),
                Component.literal("Open Config File"),
                CommonComponents.GUI_BACK
        );
    }

    private static void setScreen(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        try {
            // 26.2+ moved from minecraft#setScreen to gui#setScreen
            mc.gui.getClass().getMethod("setScreen", Screen.class).invoke(mc.gui, screen);
        } catch (NoSuchMethodException e) {
            // minecraft 26.1 uses Minecraft#setScreen
            try {
                mc.getClass().getMethod("setScreen", Screen.class).invoke(mc, screen);
            } catch (ReflectiveOperationException ex) {
                ClientInitializer.LOGGER.error("[DurabilityPlus:config] Failed to return to parent screen", ex);
            }
        } catch (ReflectiveOperationException e) {
            ClientInitializer.LOGGER.error("[DurabilityPlus:config] Failed to return to parent screen", e);
        }
    }

    private static void openPath(Path path) {
        try {
            // minecraft 26.3+ moved from Util.getPlatform().openPath to Blaze3D.openUri (SDL3)
            Class.forName("com.mojang.blaze3d.Blaze3D")
                    .getMethod("openUri", URI.class)
                    .invoke(null, path.toUri());
        } catch (NoSuchMethodException e) {
            // minecraft 26.1 - 26.2: Util.getPlatform().openPath(Path)
            try {
                Object platform = Class.forName("net.minecraft.util.Util")
                        .getMethod("getPlatform")
                        .invoke(null);
                platform.getClass().getMethod("openPath", Path.class).invoke(platform, path);
            } catch (ReflectiveOperationException ex) {
                ClientInitializer.LOGGER.error("[DurabilityPlus:config] Failed to open config file {}", path, ex);
            }
        } catch (ReflectiveOperationException e) {
            ClientInitializer.LOGGER.error("[DurabilityPlus:config] Failed to open config file {}", path, e);
        }
    }
}