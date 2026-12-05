package com.earth2me.essentials.gui;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatFormatListener implements Listener {
    private final GuiConfig config;
    private final TitleManager titleManager;

    public ChatFormatListener(final GuiConfig config, final TitleManager titleManager) {
        this.config = config;
        this.titleManager = titleManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerChat(final AsyncPlayerChatEvent event) {
        if (!config.isChatEnabled()) {
            return;
        }
        final Player player = event.getPlayer();
        final String lang = config.getLanguage(player);

        final StringBuilder prefix = new StringBuilder();
        if (config.isChatShowDimension()) {
            prefix.append(DimensionUtil.getFormattedDimensionTag(player.getWorld(), lang)).append(" ");
        }
        if (config.isChatShowTitle()) {
            final String title = titleManager.getEquippedTitleDisplay(player.getUniqueId());
            if (title != null && !title.isEmpty()) {
                prefix.append(title).append(" ");
            }
        }

        // Escape '%' in prefix so String.format inside Bukkit never throws UnknownFormatConversionException
        final String safePrefix = prefix.toString().replace("%", "%%");
        final String formatted = safePrefix + ChatColor.WHITE + "%1$s" + ChatColor.DARK_GRAY + " » " + ChatColor.WHITE + "%2$s";
        event.setFormat(formatted);
    }
}
