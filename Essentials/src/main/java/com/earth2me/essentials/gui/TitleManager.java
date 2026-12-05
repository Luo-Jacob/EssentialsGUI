package com.earth2me.essentials.gui;

import com.earth2me.essentials.IConf;
import com.earth2me.essentials.User;
import net.ess3.api.IEssentials;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public class TitleManager implements IConf {
    private final IEssentials ess;
    private final File titlesFile;
    private final File playerDataFile;

    private final Map<String, TitleDefinition> definitions = new LinkedHashMap<>();
    private YamlConfiguration titlesConfig;
    private YamlConfiguration playerData;

    public TitleManager(final IEssentials ess) {
        this.ess = ess;
        this.titlesFile = new File(ess.getDataFolder(), "titles.yml");
        this.playerDataFile = new File(ess.getDataFolder(), "player_titles.yml");
        reloadConfig();
    }

    @Override
    public synchronized void reloadConfig() {
        ensureDefaultTitlesFile();
        titlesConfig = YamlConfiguration.loadConfiguration(titlesFile);
        definitions.clear();
        final ConfigurationSection section = titlesConfig.getConfigurationSection("titles");
        if (section != null) {
            for (final String key : section.getKeys(false)) {
                final ConfigurationSection item = section.getConfigurationSection(key);
                if (item == null) {
                    continue;
                }
                final String id = key.toLowerCase(Locale.ENGLISH);
                final String display = item.getString("display", "&7[" + key + "]");
                final double price = Math.max(0.0, item.getDouble("price", 100.0));
                final String description = item.getString("description", "");
                final Material icon = parseMaterial(item.getString("icon", "NAME_TAG"), Material.NAME_TAG);
                definitions.put(id, new TitleDefinition(id, display, price, description, icon));
            }
        }
        playerData = playerDataFile.exists() ? YamlConfiguration.loadConfiguration(playerDataFile) : new YamlConfiguration();
    }

    private void ensureDefaultTitlesFile() {
        if (titlesFile.exists()) {
            return;
        }
        try {
            if (!titlesFile.getParentFile().exists()) {
                titlesFile.getParentFile().mkdirs();
            }
            try (InputStream in = ess.getResource("titles.yml")) {
                if (in != null) {
                    Files.copy(in, titlesFile.toPath());
                }
            }
        } catch (final IOException e) {
            ess.getLogger().log(Level.WARNING, "Failed to create default titles.yml", e);
        }
    }

    private synchronized void saveTitlesConfig() {
        try {
            titlesConfig.save(titlesFile);
        } catch (final IOException e) {
            ess.getLogger().log(Level.WARNING, "Failed to save titles.yml", e);
        }
    }

    private synchronized void savePlayerData() {
        try {
            if (!playerDataFile.getParentFile().exists()) {
                playerDataFile.getParentFile().mkdirs();
            }
            playerData.save(playerDataFile);
        } catch (final IOException e) {
            ess.getLogger().log(Level.WARNING, "Failed to save player_titles.yml", e);
        }
    }

    public synchronized List<TitleDefinition> getAllTitles() {
        return new ArrayList<>(definitions.values());
    }

    public synchronized TitleDefinition getTitle(final String id) {
        if (id == null) {
            return null;
        }
        return definitions.get(id.toLowerCase(Locale.ENGLISH));
    }

    public synchronized Set<String> getOwnedTitleIds(final UUID uuid) {
        final List<String> list = playerData.getStringList("players." + uuid + ".owned");
        final Set<String> set = new LinkedHashSet<>();
        for (final String s : list) {
            set.add(s.toLowerCase(Locale.ENGLISH));
        }
        return set;
    }

    public synchronized boolean ownsTitle(final UUID uuid, final String id) {
        if (id == null) {
            return false;
        }
        return getOwnedTitleIds(uuid).contains(id.toLowerCase(Locale.ENGLISH));
    }

    public synchronized String getEquippedTitleId(final UUID uuid) {
        final String id = playerData.getString("players." + uuid + ".equipped", "");
        if (id == null || id.isEmpty()) {
            return null;
        }
        final String normalized = id.toLowerCase(Locale.ENGLISH);
        if (!definitions.containsKey(normalized)) {
            return null;
        }
        return normalized;
    }

    public synchronized String getEquippedTitleDisplay(final UUID uuid) {
        final String id = getEquippedTitleId(uuid);
        if (id == null) {
            return "";
        }
        final TitleDefinition def = definitions.get(id);
        return def == null ? "" : ChatColor.translateAlternateColorCodes('&', def.getDisplay());
    }

    public synchronized PurchaseResult buyTitle(final Player player, final String id) {
        final TitleDefinition def = getTitle(id);
        if (def == null) {
            return PurchaseResult.NOT_FOUND;
        }
        final UUID uuid = player.getUniqueId();
        if (ownsTitle(uuid, def.getId())) {
            return PurchaseResult.ALREADY_OWNED;
        }
        final User user = ess.getUser(player);
        final BigDecimal price = BigDecimal.valueOf(def.getPrice());
        if (!user.canAfford(price)) {
            return PurchaseResult.INSUFFICIENT_FUNDS;
        }
        try {
            user.takeMoney(price);
        } catch (final Exception e) {
            return PurchaseResult.ERROR;
        }

        final Set<String> owned = getOwnedTitleIds(uuid);
        owned.add(def.getId());
        playerData.set("players." + uuid + ".owned", new ArrayList<>(owned));
        playerData.set("players." + uuid + ".equipped", def.getId());
        savePlayerData();
        return PurchaseResult.SUCCESS;
    }

    public synchronized boolean equipTitle(final UUID uuid, final String id) {
        final TitleDefinition def = getTitle(id);
        if (def == null || !ownsTitle(uuid, def.getId())) {
            return false;
        }
        playerData.set("players." + uuid + ".equipped", def.getId());
        savePlayerData();
        return true;
    }

    public synchronized void unequipTitle(final UUID uuid) {
        playerData.set("players." + uuid + ".equipped", "");
        savePlayerData();
    }

    public synchronized void addOrUpdateTitle(final String id, final String display, final double price, final String description, final Material icon) {
        final String key = id.toLowerCase(Locale.ENGLISH);
        final double safePrice = Math.max(0.0, price);
        final Material safeIcon = icon == null ? Material.NAME_TAG : icon;
        final String safeDesc = description == null ? "" : description;

        titlesConfig.set("titles." + key + ".display", display);
        titlesConfig.set("titles." + key + ".price", safePrice);
        titlesConfig.set("titles." + key + ".description", safeDesc);
        titlesConfig.set("titles." + key + ".icon", safeIcon.name());
        saveTitlesConfig();

        definitions.put(key, new TitleDefinition(key, display, safePrice, safeDesc, safeIcon));
    }

    public synchronized boolean removeTitle(final String id) {
        final String key = id.toLowerCase(Locale.ENGLISH);
        if (!definitions.containsKey(key)) {
            return false;
        }
        definitions.remove(key);
        titlesConfig.set("titles." + key, null);
        saveTitlesConfig();
        return true;
    }

    private static Material parseMaterial(final String name, final Material fallback) {
        if (name == null || name.trim().isEmpty()) {
            return fallback;
        }
        final Material mat = Material.matchMaterial(name.trim());
        return mat == null ? fallback : mat;
    }

    public enum PurchaseResult {
        SUCCESS,
        ALREADY_OWNED,
        INSUFFICIENT_FUNDS,
        NOT_FOUND,
        ERROR
    }

    public static final class TitleDefinition {
        private final String id;
        private final String display;
        private final double price;
        private final String description;
        private final Material icon;

        public TitleDefinition(final String id, final String display, final double price, final String description, final Material icon) {
            this.id = id;
            this.display = display;
            this.price = price;
            this.description = description;
            this.icon = icon;
        }

        public String getId() {
            return id;
        }

        public String getDisplay() {
            return display;
        }

        public String getColoredDisplay() {
            return ChatColor.translateAlternateColorCodes('&', display);
        }

        public double getPrice() {
            return price;
        }

        public String getDescription() {
            return description;
        }

        public Material getIcon() {
            return icon;
        }
    }
}
