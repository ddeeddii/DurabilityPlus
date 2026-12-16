package com.d3d1.durabilityplus.client;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

public class TooltipHandler {
    public static final String DURABILITY_KEY = "item.durability";
    private record CachedIcon(Language language, String icon) {}
    private static volatile CachedIcon cachedIcon;

    private static String getDurabilityIcon() {
        Language currentLanguage = Language.getInstance();
        CachedIcon cached = cachedIcon;

        if (cached == null || cached.language() != currentLanguage) {
            cached = new CachedIcon(currentLanguage, extractPrivateUseIcons(currentLanguage.getOrDefault(DURABILITY_KEY)));
            cachedIcon = cached;
        }

        return cached.icon();
    }

    // icons-adjacent resource packs use PUA characters
    // to insert icons into the tooltips
    // in order to make this work with our new tooltips and preserve
    // the modified text display, we need to extract said icon and
    // prepend it to the new tooltip, disregarding translations
    private static String extractPrivateUseIcons(String template){
        int placeholderIdx = template.indexOf('%');
        String prefix = placeholderIdx >= 0 ? template.substring(0, placeholderIdx) : template;

        StringBuilder icons = new StringBuilder();
        prefix.codePoints()
                .filter(cp -> Character.getType(cp) == Character.PRIVATE_USE)
                .forEach(icons::appendCodePoint);
        return icons.toString();
    }

    private static int getColor(int max, int current) {
        ModConfig config = ModConfig.get();

        if (current >= max * config.yellowThreshold) {
            return config.greenColor;
        } else if (current >= max * config.redThreshold) {
            return config.yellowColor;
        }
        return config.redColor;
    }

    public static Component buildTooltip(ItemStack stack){
        int maxDurability = stack.getMaxDamage();
        int currentDurability = maxDurability - stack.getDamageValue();
        MutableComponent line = Component.empty();

        ModConfig config = ModConfig.get();

        if (config.extractPackIcons) {
            String iconPrefix = getDurabilityIcon();
            if (!iconPrefix.isEmpty()) {
                line.append(Component.literal(iconPrefix + " ").withColor(config.whiteColor));
            }
        }

        line.append(Component.literal(String.valueOf(currentDurability)).withColor(getColor(maxDurability, currentDurability)));
        line.append(Component.literal(" / " + maxDurability).withColor(config.grayColor));
        return line;
    }
}
