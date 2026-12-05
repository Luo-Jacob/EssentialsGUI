package com.earth2me.essentials.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GuiHolder implements InventoryHolder {
    private final GuiType type;
    private final int page;
    private final String context;
    private final Inventory inventory;
    private final Map<Integer, Consumer<InventoryClickEvent>> actions = new HashMap<>();

    public GuiHolder(final GuiType type, final int size, final String title, final int page, final String context) {
        this.type = type;
        this.page = page;
        this.context = context;
        this.inventory = Bukkit.createInventory(this, size, title);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public GuiType getType() {
        return type;
    }

    public int getPage() {
        return page;
    }

    public String getContext() {
        return context;
    }

    public void setButton(final int slot, final ItemStack item, final Consumer<InventoryClickEvent> action) {
        if (slot < 0 || slot >= inventory.getSize()) {
            return;
        }
        inventory.setItem(slot, item);
        if (action != null) {
            actions.put(slot, action);
        } else {
            actions.remove(slot);
        }
    }

    public void setItem(final int slot, final ItemStack item) {
        setButton(slot, item, null);
    }

    public Consumer<InventoryClickEvent> getAction(final int slot) {
        return actions.get(slot);
    }

    public void fillBorder(final ItemStack filler) {
        final int size = inventory.getSize();
        final int rows = size / 9;
        for (int i = 0; i < size; i++) {
            final int row = i / 9;
            final int col = i % 9;
            if (row == 0 || row == rows - 1 || col == 0 || col == 8) {
                if (inventory.getItem(i) == null) {
                    inventory.setItem(i, filler);
                }
            }
        }
    }

    public void fillEmpty(final ItemStack filler) {
        final int size = inventory.getSize();
        for (int i = 0; i < size; i++) {
            if (inventory.getItem(i) == null) {
                inventory.setItem(i, filler);
            }
        }
    }

    public static ItemStack createItem(final Material material, final String name, final String... lore) {
        return createItem(material, name, lore == null ? null : Arrays.asList(lore), false);
    }

    public static ItemStack createItem(final Material material, final String name, final List<String> lore, final boolean glow) {
        final ItemStack stack = new ItemStack(material == null ? Material.PAPER : material);
        final ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (name != null) {
                meta.setDisplayName(name);
            }
            if (lore != null && !lore.isEmpty()) {
                meta.setLore(lore);
            }
            if (glow) {
                meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            }
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    public static ItemStack createPlayerHead(final OfflinePlayer owner, final String name, final List<String> lore) {
        final ItemStack stack = new ItemStack(Material.PLAYER_HEAD);
        final ItemMeta meta = stack.getItemMeta();
        if (meta instanceof SkullMeta) {
            final SkullMeta skullMeta = (SkullMeta) meta;
            if (owner != null) {
                skullMeta.setOwningPlayer(owner);
            }
            if (name != null) {
                skullMeta.setDisplayName(name);
            }
            if (lore != null && !lore.isEmpty()) {
                skullMeta.setLore(lore);
            }
            skullMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            stack.setItemMeta(skullMeta);
        }
        return stack;
    }

    public static ItemStack createFiller(final Material glassMaterial) {
        final ItemStack stack = new ItemStack(glassMaterial == null ? Material.GRAY_STAINED_GLASS_PANE : glassMaterial);
        final ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(" ");
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    public enum GuiType {
        MAIN,
        HOMES,
        WARPS,
        KITS,
        KIT_PREVIEW,
        PLAYERS,
        PLAYER_ACTIONS,
        PAY_MENU,
        MARKET_BUY,
        MARKET_SELL,
        AUCTION_BROWSE,
        AUCTION_MY,
        AUCTION_CLAIM,
        TITLES,
        ADMIN,
        ADMIN_PLAYER,
        HELP
    }
}
