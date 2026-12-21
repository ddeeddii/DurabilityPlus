package com.d3d1.durabilityplus.client;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ClothConfigScreenFactory {
    private ClothConfigScreenFactory() {}

    public static Screen create(Screen parent) {
        ModConfig config = ModConfig.get();

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("Durability Plus"))
                .setSavingRunnable(config::save);

        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));

        general.addEntry(entries.startBooleanToggle(Component.literal("Extract Resource Pack Icons"), config.extractPackIcons)
                .setDefaultValue(true)
                .setTooltip(Component.literal("Prepend icons from resource packs (such as Icons) to the tooltip"))
                .setSaveConsumer(v -> config.extractPackIcons = v)
                .build());

        general.addEntry(entries.startBooleanToggle(Component.literal("Hide When Full Durability"), config.hideWhenFull)
                .setDefaultValue(false)
                .setTooltip(Component.literal("Only show durability once an item has taken damage"))
                .setSaveConsumer(v -> config.hideWhenFull = v)
                .build());

        general.addEntry(entries.startBooleanToggle(Component.literal("Use Vanilla Spacing"), config.useVanillaSpacing)
                .setDefaultValue(false)
                .setTooltip(Component.literal("Omit the blank spacer lines around the durability tooltip"))
                .setSaveConsumer(v -> config.useVanillaSpacing = v)
                .build());

        general.addEntry(entries.startBooleanToggle(Component.literal("Use Vanilla Spacing (Unbreakable)"), config.useVanillaSpacingUnbreakable)
                .setDefaultValue(false)
                .setTooltip(Component.literal("Same as above but for the 'Unbreakable' text"))
                .setSaveConsumer(v -> config.useVanillaSpacingUnbreakable = v)
                .build());

        general.addEntry(entries.startBooleanToggle(Component.literal("Hide Vanilla Tooltip on Blacklisted Items"), config.suppressVanillaOnBlacklisted)
                .setDefaultValue(true)
                .setTooltip(Component.literal("Hide vanilla durability tooltip (F3+H) on blacklisted items"))
                .setSaveConsumer(v -> config.suppressVanillaOnBlacklisted = v)
                .build());

        general.addEntry(entries.startStrList(Component.literal("Item Blacklist"), config.itemBlacklist)
                .setDefaultValue(List.of())
                .setTooltip(Component.literal("Item IDs to ignore (e.g. minecraft:elytra or modid:item_name)"))
                .setCellErrorSupplier(value -> {
                    if (ModConfig.parseItemId(value) == null) {
                        return Optional.of(Component.literal("Invalid item ID (expected format: namespace:item_name)"));
                    }
                    return Optional.empty();
                })
                .setSaveConsumer(v -> config.itemBlacklist = new ArrayList<>(v))
                .build());

        ConfigCategory appearance = builder.getOrCreateCategory(Component.literal("Colors & Thresholds"));

        appearance.addEntry(entries.startIntSlider(
                        Component.literal("Yellow Threshold"),
                        Math.clamp(Math.round(config.yellowThreshold * 100), 0, 100),
                        0,
                        100)
                .setDefaultValue(66)
                .setTextGetter(v -> Component.literal(v + "%"))
                .setTooltip(Component.literal("Below this percentage durability switches from green to yellow (High -> Medium)"))
                .setSaveConsumer(v -> config.yellowThreshold = v / 100.0f)
                .build());

        appearance.addEntry(entries.startIntSlider(
                        Component.literal("Red Threshold"),
                        Math.clamp(Math.round(config.redThreshold * 100), 0, 100),
                        0,
                        100)
                .setDefaultValue(33)
                .setTextGetter(v -> Component.literal(v + "%"))
                .setTooltip(Component.literal("Below this percentage durability switches from yellow to red (Medium -> Low)"))
                .setSaveConsumer(v -> config.redThreshold = v / 100.0f)
                .build());

        appearance.addEntry(entries.startColorField(Component.literal("High Durability Color"), config.greenColor)
                .setDefaultValue(0x55FF55)
                .setSaveConsumer(v -> config.greenColor = v)
                .build());

        appearance.addEntry(entries.startColorField(Component.literal("Medium Durability Color"), config.yellowColor)
                .setDefaultValue(0xFFFF55)
                .setSaveConsumer(v -> config.yellowColor = v)
                .build());

        appearance.addEntry(entries.startColorField(Component.literal("Low Durability Color"), config.redColor)
                .setDefaultValue(0xFF5555)
                .setSaveConsumer(v -> config.redColor = v)
                .build());

        appearance.addEntry(entries.startColorField(Component.literal("Max Durability & Separator Color"), config.grayColor)
                .setDefaultValue(0xAAAAAA)
                .setTooltip(Component.literal("Color of the '/ 999' text of the tooltip"))
                .setSaveConsumer(v -> config.grayColor = v)
                .build());

        appearance.addEntry(entries.startColorField(Component.literal("Icon Color"), config.whiteColor)
                .setDefaultValue(0xFFFFFF)
                .setTooltip(Component.literal("Leave at #FFFFFF to keep resource pack icons untinted"))
                .setSaveConsumer(v -> config.whiteColor = v)
                .build());

        return builder.build();
    }
}
