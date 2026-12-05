package com.earth2me.essentials.gui;

import com.earth2me.essentials.IConf;
import com.earth2me.essentials.User;
import net.ess3.api.IEssentials;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;

public class ServerMarketManager implements IConf {
    private final IEssentials ess;
    private final File marketFile;

    private final Map<String, MarketEntry> buyEntries = new LinkedHashMap<>();
    private final Map<String, MarketEntry> sellEntries = new LinkedHashMap<>();
    private YamlConfiguration marketConfig;

    public ServerMarketManager(final IEssentials ess) {
        this.ess = ess;
        this.marketFile = new File(ess.getDataFolder(), "servermarket.yml");
        reloadConfig();
    }

    @Override
    public synchronized void reloadConfig() {
        ensureDefaultFile();
        marketConfig = YamlConfiguration.loadConfiguration(marketFile);
        buyEntries.clear();
        sellEntries.clear();
        loadSection("buy", buyEntries);
        loadSection("sell", sellEntries);
    }

    private void ensureDefaultFile() {
        if (marketFile.exists()) {
            return;
        }
        try {
            if (!marketFile.getParentFile().exists()) {
                marketFile.getParentFile().mkdirs();
            }
            try (InputStream in = ess.getResource("servermarket.yml")) {
                if (in != null) {
                    Files.copy(in, marketFile.toPath());
                }
            }
        } catch (final IOException e) {
            ess.getLogger().log(Level.WARNING, "Failed to create default servermarket.yml", e);
        }
    }

    private void loadSection(final String path, final Map<String, MarketEntry> target) {
        final ConfigurationSection sec = marketConfig.getConfigurationSection(path);
        if (sec == null) {
            return;
        }
        for (final String key : sec.getKeys(false)) {
            final ConfigurationSection node = sec.getConfigurationSection(key);
            if (node == null) {
                continue;
            }
            final String id = key.toLowerCase(Locale.ENGLISH);
            final double price = Math.max(0.01, node.getDouble("price", 10.0));
            final int amount = Math.max(1, Math.min(64, node.getInt("amount", 1)));
            final String encoded = node.getString("item-base64", "");
            ItemStack sample = null;
            boolean customItem = false;
            if (encoded != null && !encoded.isEmpty()) {
                sample = ItemCodec.decode(ess, encoded);
                if (sample != null) {
                    sample.setAmount(amount);
                    customItem = true;
                }
            }
            if (sample == null) {
                final Material mat = Material.matchMaterial(node.getString("material", "STONE"));
                if (mat == null || mat == Material.AIR) {
                    continue;
                }
                sample = new ItemStack(mat, amount);
            }
            target.put(id, new MarketEntry(id, sample, amount, price, customItem));
        }
    }

    private synchronized void saveConfig() {
        try {
            marketConfig.save(marketFile);
        } catch (final IOException e) {
            ess.getLogger().log(Level.WARNING, "Failed to save servermarket.yml", e);
        }
    }

    public synchronized List<MarketEntry> getBuyEntries() {
        return new ArrayList<>(buyEntries.values());
    }

    public synchronized List<MarketEntry> getSellEntries() {
        return new ArrayList<>(sellEntries.values());
    }

    public synchronized TradeResult buyFromServer(final Player player, final String id, final int batches) {
        final MarketEntry entry = buyEntries.get(id.toLowerCase(Locale.ENGLISH));
        if (entry == null) {
            return new TradeResult(false, 0, BigDecimal.ZERO, "not_found");
        }
        final int safeBatches = Math.max(1, batches);
        final int totalItems = entry.getAmount() * safeBatches;
        final BigDecimal totalCost = BigDecimal.valueOf(entry.getPrice()).multiply(BigDecimal.valueOf(safeBatches));

        final User user = ess.getUser(player);
        if (!user.canAfford(totalCost)) {
            return new TradeResult(false, 0, totalCost, "no_money");
        }
        if (player.getInventory().firstEmpty() == -1) {
            return new TradeResult(false, 0, totalCost, "inv_full");
        }

        try {
            user.takeMoney(totalCost);
        } catch (final Exception e) {
            return new TradeResult(false, 0, totalCost, "error");
        }

        int remaining = totalItems;
        final int maxStack = Math.max(1, entry.getItemTemplate().getMaxStackSize());
        while (remaining > 0) {
            final int giveAmt = Math.min(remaining, maxStack);
            final ItemStack toGive = entry.getItemTemplate().clone();
            toGive.setAmount(giveAmt);
            final Map<Integer, ItemStack> overflow = player.getInventory().addItem(toGive);
            for (final ItemStack drop : overflow.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            remaining -= giveAmt;
        }

        return new TradeResult(true, totalItems, totalCost, "ok");
    }

    public synchronized TradeResult sellToServer(final Player player, final String id, final boolean sellAll) {
        final MarketEntry entry = sellEntries.get(id.toLowerCase(Locale.ENGLISH));
        if (entry == null) {
            return new TradeResult(false, 0, BigDecimal.ZERO, "not_found");
        }

        final int available = countMatchingItems(player.getInventory(), entry);
        if (available < entry.getAmount()) {
            return new TradeResult(false, 0, BigDecimal.ZERO, "no_items");
        }

        final int batches = sellAll ? (available / entry.getAmount()) : 1;
        final int toRemove = batches * entry.getAmount();
        final int removed = removeMatchingItems(player.getInventory(), entry, toRemove);
        if (removed < entry.getAmount()) {
            return new TradeResult(false, 0, BigDecimal.ZERO, "no_items");
        }

        final int actualBatches = removed / entry.getAmount();
        final BigDecimal payout = BigDecimal.valueOf(entry.getPrice()).multiply(BigDecimal.valueOf(actualBatches));
        try {
            ess.getUser(player).giveMoney(payout);
        } catch (final Exception e) {
            ess.getLogger().log(Level.WARNING, "Failed to pay market sell reward to " + player.getName(), e);
            return new TradeResult(false, 0, BigDecimal.ZERO, "error");
        }

        return new TradeResult(true, actualBatches * entry.getAmount(), payout, "ok");
    }

    private int countMatchingItems(final PlayerInventory inv, final MarketEntry entry) {
        int count = 0;
        for (final ItemStack stack : inv.getStorageContents()) {
            if (matchesEntry(stack, entry)) {
                count += stack.getAmount();
            }
        }
        return count;
    }

    private int removeMatchingItems(final PlayerInventory inv, final MarketEntry entry, final int amountToRemove) {
        int remaining = amountToRemove;
        final ItemStack[] contents = inv.getStorageContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            final ItemStack stack = contents[i];
            if (!matchesEntry(stack, entry)) {
                continue;
            }
            if (stack.getAmount() <= remaining) {
                remaining -= stack.getAmount();
                contents[i] = null;
            } else {
                stack.setAmount(stack.getAmount() - remaining);
                remaining = 0;
            }
        }
        inv.setStorageContents(contents);
        return amountToRemove - remaining;
    }

    private boolean matchesEntry(final ItemStack stack, final MarketEntry entry) {
        if (stack == null || stack.getType() == Material.AIR) {
            return false;
        }
        if (entry.isCustomItem()) {
            return stack.isSimilar(entry.getItemTemplate());
        }
        return stack.getType() == entry.getItemTemplate().getType();
    }

    public synchronized void addBuyEntry(final String id, final ItemStack sample, final double price) {
        saveEntry("buy", buyEntries, id, sample, price);
    }

    public synchronized void addSellEntry(final String id, final ItemStack sample, final double price) {
        saveEntry("sell", sellEntries, id, sample, price);
    }

    private void saveEntry(final String section, final Map<String, MarketEntry> map, final String id, final ItemStack sample, final double price) {
        final String key = id.toLowerCase(Locale.ENGLISH);
        final ItemStack clone = sample.clone();
        final int amount = Math.max(1, Math.min(64, clone.getAmount()));
        final double safePrice = Math.max(0.01, price);
        final boolean hasMeta = clone.hasItemMeta();

        final String base = section + "." + key;
        marketConfig.set(base + ".material", clone.getType().name());
        marketConfig.set(base + ".amount", amount);
        marketConfig.set(base + ".price", safePrice);
        if (hasMeta) {
            final String encoded = ItemCodec.encode(ess, clone);
            if (encoded != null) {
                marketConfig.set(base + ".item-base64", encoded);
            }
        } else {
            marketConfig.set(base + ".item-base64", null);
        }
        saveConfig();
        map.put(key, new MarketEntry(key, clone, amount, safePrice, hasMeta));
    }

    public synchronized boolean removeBuyEntry(final String id) {
        return removeEntry("buy", buyEntries, id);
    }

    public synchronized boolean removeSellEntry(final String id) {
        return removeEntry("sell", sellEntries, id);
    }

    private boolean removeEntry(final String section, final Map<String, MarketEntry> map, final String id) {
        final String key = id.toLowerCase(Locale.ENGLISH);
        if (!map.containsKey(key)) {
            return false;
        }
        map.remove(key);
        marketConfig.set(section + "." + key, null);
        saveConfig();
        return true;
    }

    public static final class MarketEntry {
        private final String id;
        private final ItemStack itemTemplate;
        private final int amount;
        private final double price;
        private final boolean customItem;

        public MarketEntry(final String id, final ItemStack itemTemplate, final int amount, final double price, final boolean customItem) {
            this.id = id;
            this.itemTemplate = itemTemplate;
            this.amount = amount;
            this.price = price;
            this.customItem = customItem;
        }

        public String getId() {
            return id;
        }

        public ItemStack getItemTemplate() {
            return itemTemplate;
        }

        public int getAmount() {
            return amount;
        }

        public double getPrice() {
            return price;
        }

        public boolean isCustomItem() {
            return customItem;
        }
    }

    public static final class TradeResult {
        private final boolean success;
        private final int itemCount;
        private final BigDecimal totalCoins;
        private final String reason;

        public TradeResult(final boolean success, final int itemCount, final BigDecimal totalCoins, final String reason) {
            this.success = success;
            this.itemCount = itemCount;
            this.totalCoins = totalCoins;
            this.reason = reason;
        }

        public boolean isSuccess() {
            return success;
        }

        public int getItemCount() {
            return itemCount;
        }

        public BigDecimal getTotalCoins() {
            return totalCoins;
        }

        public String getReason() {
            return reason;
        }
    }
}
