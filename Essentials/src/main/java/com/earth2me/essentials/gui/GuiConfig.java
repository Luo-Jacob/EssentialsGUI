package com.earth2me.essentials.gui;

import com.earth2me.essentials.IConf;
import com.earth2me.essentials.config.EssentialsConfiguration;
import net.ess3.api.IEssentials;
import org.bukkit.entity.Player;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GuiConfig implements IConf {
    private final EssentialsConfiguration config;
    private final Map<UUID, String> playerLanguages = new ConcurrentHashMap<>();

    private boolean enabled = true;
    private String defaultLanguage = GuiLang.LANG_EN;
    private boolean autoDetectLanguage = false;
    private boolean playSounds = true;
    private boolean allowPlayerLanguageSwitch = true;
    private boolean shiftFOpenMenu = true;

    private String currencyName = "coin";

    private boolean dailyCheckinEnabled = true;
    private double dailyReward = 100.0;
    private double dailyStreakBonus = 20.0;
    private double dailyMaxStreakBonus = 200.0;

    private double payTaxRate = 0.05;
    private double payMinAmount = 1.0;

    private boolean allowNonOpFly = true;
    private boolean allowNonOpHealFeed = true;

    private boolean serverMarketEnabled = true;

    private boolean auctionEnabled = true;
    private int auctionDurationHours = 168;
    private int auctionMaxListings = 10;
    private double auctionMinBidIncrementPercent = 0.10;
    private double auctionMinBidIncrementFlat = 10.0;
    private double auctionTaxRate = 0.0;

    private boolean scoreboardEnabled = true;
    private String scoreboardTitle = "&f✦ &6EssentialsGUI &f✦";
    private int scoreboardUpdateTicks = 20;

    private boolean chatEnabled = true;
    private boolean chatShowDimension = true;
    private boolean chatShowTitle = true;

    public GuiConfig(final IEssentials ess) {
        this.config = new EssentialsConfiguration(new File(ess.getDataFolder(), "gui.yml"), "/gui.yml");
        reloadConfig();
    }

    @Override
    public void reloadConfig() {
        config.load();
        this.enabled = config.getBoolean("enabled", true);
        final String configuredLang = config.getString("language", GuiLang.LANG_EN);
        if (configuredLang != null && "auto".equalsIgnoreCase(configuredLang.trim())) {
            this.autoDetectLanguage = true;
            this.defaultLanguage = GuiLang.LANG_EN;
        } else {
            this.autoDetectLanguage = false;
            this.defaultLanguage = GuiLang.normalizeLanguage(configuredLang);
        }
        this.playSounds = config.getBoolean("play-sounds", true);
        this.allowPlayerLanguageSwitch = config.getBoolean("allow-player-language-switch", true);
        this.shiftFOpenMenu = config.getBoolean("shift-f-open-menu", true);

        final String cur = config.getString("currency.name", "coin");
        this.currencyName = (cur == null || cur.trim().isEmpty()) ? "coin" : cur.trim();

        this.dailyCheckinEnabled = config.getBoolean("daily-checkin.enabled", true);
        this.dailyReward = Math.max(0.0, config.getDouble("daily-checkin.reward", 100.0));
        this.dailyStreakBonus = Math.max(0.0, config.getDouble("daily-checkin.streak-bonus", 20.0));
        this.dailyMaxStreakBonus = Math.max(0.0, config.getDouble("daily-checkin.max-streak-bonus", 200.0));

        this.payTaxRate = clamp(config.getDouble("pay.tax-rate", 0.05), 0.0, 0.9);
        this.payMinAmount = Math.max(0.01, config.getDouble("pay.min-amount", 1.0));

        this.allowNonOpFly = config.getBoolean("free-utilities.allow-non-op-fly", true);
        this.allowNonOpHealFeed = config.getBoolean("free-utilities.allow-non-op-heal-feed", true);

        this.serverMarketEnabled = config.getBoolean("server-market.enabled", true);

        this.auctionEnabled = config.getBoolean("auction.enabled", true);
        this.auctionDurationHours = Math.max(1, config.getInt("auction.duration-hours", 168));
        this.auctionMaxListings = Math.max(1, config.getInt("auction.max-listings", 10));
        this.auctionMinBidIncrementPercent = clamp(config.getDouble("auction.min-bid-increment-percent", 0.10), 0.0, 5.0);
        this.auctionMinBidIncrementFlat = Math.max(1.0, config.getDouble("auction.min-bid-increment-flat", 10.0));
        this.auctionTaxRate = clamp(config.getDouble("auction.tax-rate", 0.0), 0.0, 0.9);

        this.scoreboardEnabled = config.getBoolean("scoreboard.enabled", true);
        this.scoreboardTitle = config.getString("scoreboard.title", "&f✦ &6EssentialsGUI &f✦");
        this.scoreboardUpdateTicks = Math.max(10, config.getInt("scoreboard.update-ticks", 20));

        this.chatEnabled = config.getBoolean("chat.enabled", true);
        this.chatShowDimension = config.getBoolean("chat.show-dimension", true);
        this.chatShowTitle = config.getBoolean("chat.show-title", true);
    }

    private static double clamp(final double value, final double min, final double max) {
        return Math.max(min, Math.min(max, value));
    }

    public String formatCoin(final BigDecimal amount) {
        if (amount == null) {
            return "0 " + currencyName;
        }
        final DecimalFormat df = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(amount.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()) + " " + currencyName;
    }

    public String formatCoin(final double amount) {
        return formatCoin(BigDecimal.valueOf(amount));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getDefaultLanguage() {
        return defaultLanguage;
    }

    public boolean isPlaySounds() {
        return playSounds;
    }

    public boolean isAllowPlayerLanguageSwitch() {
        return allowPlayerLanguageSwitch;
    }

    public boolean isShiftFOpenMenu() {
        return shiftFOpenMenu;
    }

    public String getCurrencyName() {
        return currencyName;
    }

    public boolean isDailyCheckinEnabled() {
        return dailyCheckinEnabled;
    }

    public double getDailyReward() {
        return dailyReward;
    }

    public void setDailyReward(final double reward) {
        this.dailyReward = Math.max(0.0, reward);
        config.setProperty("daily-checkin.reward", this.dailyReward);
        config.save();
    }

    public double getDailyStreakBonus() {
        return dailyStreakBonus;
    }

    public double getDailyMaxStreakBonus() {
        return dailyMaxStreakBonus;
    }

    public double getPayTaxRate() {
        return payTaxRate;
    }

    public void setPayTaxRate(final double rate) {
        this.payTaxRate = clamp(rate, 0.0, 0.9);
        config.setProperty("pay.tax-rate", this.payTaxRate);
        config.save();
    }

    public double getPayMinAmount() {
        return payMinAmount;
    }

    public boolean isAllowNonOpFly() {
        return allowNonOpFly;
    }

    public boolean isAllowNonOpHealFeed() {
        return allowNonOpHealFeed;
    }

    public boolean isServerMarketEnabled() {
        return serverMarketEnabled;
    }

    public boolean isAuctionEnabled() {
        return auctionEnabled;
    }

    public int getAuctionDurationHours() {
        return auctionDurationHours;
    }

    public void setAuctionDurationHours(final int hours) {
        this.auctionDurationHours = Math.max(1, hours);
        config.setProperty("auction.duration-hours", this.auctionDurationHours);
        config.save();
    }

    public int getAuctionMaxListings() {
        return auctionMaxListings;
    }

    public void setAuctionMaxListings(final int max) {
        this.auctionMaxListings = Math.max(1, max);
        config.setProperty("auction.max-listings", this.auctionMaxListings);
        config.save();
    }

    public double getAuctionMinBidIncrementPercent() {
        return auctionMinBidIncrementPercent;
    }

    public double getAuctionMinBidIncrementFlat() {
        return auctionMinBidIncrementFlat;
    }

    public double getAuctionTaxRate() {
        return auctionTaxRate;
    }

    public void setAuctionTaxRate(final double rate) {
        this.auctionTaxRate = clamp(rate, 0.0, 0.9);
        config.setProperty("auction.tax-rate", this.auctionTaxRate);
        config.save();
    }

    public boolean isScoreboardEnabled() {
        return scoreboardEnabled;
    }

    public String getScoreboardTitle() {
        return scoreboardTitle;
    }

    public int getScoreboardUpdateTicks() {
        return scoreboardUpdateTicks;
    }

    public boolean isChatEnabled() {
        return chatEnabled;
    }

    public boolean isChatShowDimension() {
        return chatShowDimension;
    }

    public boolean isChatShowTitle() {
        return chatShowTitle;
    }

    public String getLanguage(final Player player) {
        if (player == null) {
            return defaultLanguage;
        }
        final String override = playerLanguages.get(player.getUniqueId());
        if (override != null) {
            return override;
        }
        if (autoDetectLanguage) {
            try {
                final String clientLocale = player.getLocale();
                if (clientLocale != null && clientLocale.toLowerCase(Locale.ENGLISH).startsWith("zh")) {
                    return GuiLang.LANG_ZH_CN;
                }
            } catch (final Throwable ignored) {
            }
        }
        return defaultLanguage;
    }

    public void setPlayerLanguage(final Player player, final String lang) {
        if (player != null) {
            playerLanguages.put(player.getUniqueId(), GuiLang.normalizeLanguage(lang));
        }
    }

    public String togglePlayerLanguage(final Player player) {
        final String current = getLanguage(player);
        final String next = GuiLang.LANG_ZH_CN.equals(current) ? GuiLang.LANG_EN : GuiLang.LANG_ZH_CN;
        setPlayerLanguage(player, next);
        return next;
    }
}
