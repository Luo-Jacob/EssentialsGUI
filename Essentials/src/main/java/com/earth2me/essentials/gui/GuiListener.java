package com.earth2me.essentials.gui;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.function.Consumer;

public class GuiListener implements Listener {
    private final GuiManager guiManager;

    public GuiListener(final GuiManager guiManager) {
        this.guiManager = guiManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(final InventoryClickEvent event) {
        final Inventory topInventory = event.getView().getTopInventory();
        final InventoryHolder holder = topInventory.getHolder();
        if (!(holder instanceof GuiHolder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        if (event.getClickedInventory() == null || event.getClickedInventory() != topInventory) {
            return;
        }

        final GuiHolder guiHolder = (GuiHolder) holder;
        final Consumer<InventoryClickEvent> action = guiHolder.getAction(event.getRawSlot());
        if (action == null) {
            return;
        }

        final Player player = (Player) event.getWhoClicked();
        if (guiManager.getConfig().isPlaySounds()) {
            try {
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
            } catch (final Throwable ignored) {
            }
        }
        action.accept(event);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(final InventoryDragEvent event) {
        final InventoryHolder holder = event.getView().getTopInventory().getHolder();
        if (holder instanceof GuiHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwapHandItems(final PlayerSwapHandItemsEvent event) {
        final Player player = event.getPlayer();
        if (!player.isSneaking()) {
            return;
        }
        final GuiConfig config = guiManager.getConfig();
        if (!config.isShiftFOpenMenu()) {
            return;
        }
        if (!config.isEnabled() && !guiManager.hasAdminPermission(player)) {
            return;
        }
        if (!player.isOp() && !player.hasPermission("essentials.menu")) {
            return;
        }
        event.setCancelled(true);
        guiManager.openMainMenu(player);
    }
}
