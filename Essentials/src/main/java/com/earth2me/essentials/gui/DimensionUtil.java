package com.earth2me.essentials.gui;

import org.bukkit.ChatColor;
import org.bukkit.World;

public final class DimensionUtil {
    private DimensionUtil() {
    }

    public static String getDimensionName(final World world, final String lang) {
        final boolean zh = GuiLang.LANG_ZH_CN.equals(GuiLang.normalizeLanguage(lang));
        if (world == null) {
            return zh ? "未知" : "Unknown";
        }
        switch (world.getEnvironment()) {
            case NORMAL:
                return zh ? "主世界" : "Overworld";
            case NETHER:
                return zh ? "下界" : "Nether";
            case THE_END:
                return zh ? "末地" : "The End";
            default:
                return world.getName();
        }
    }

    public static String getDimensionColor(final World world) {
        if (world == null) {
            return "&7";
        }
        switch (world.getEnvironment()) {
            case NORMAL:
                return "&a";
            case NETHER:
                return "&c";
            case THE_END:
                return "&d";
            default:
                return "&b";
        }
    }

    public static String getFormattedDimensionTag(final World world, final String lang) {
        return ChatColor.translateAlternateColorCodes('&', getDimensionColor(world) + "[" + getDimensionName(world, lang) + "]");
    }

    public static String getColoredDimensionName(final World world, final String lang) {
        return ChatColor.translateAlternateColorCodes('&', getDimensionColor(world) + getDimensionName(world, lang));
    }
}
