package com.earth2me.essentials.gui;

import com.earth2me.essentials.User;
import net.ess3.api.IEssentials;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.logging.Level;

public class DailyCheckinManager {
    private final IEssentials ess;
    private final GuiConfig config;
    private final File dataFile;
    private YamlConfiguration data;

    public DailyCheckinManager(final IEssentials ess, final GuiConfig config) {
        this.ess = ess;
        this.config = config;
        this.dataFile = new File(ess.getDataFolder(), "daily_checkin.yml");
        load();
    }

    public synchronized void load() {
        if (!dataFile.exists()) {
            data = new YamlConfiguration();
            return;
        }
        data = YamlConfiguration.loadConfiguration(dataFile);
    }

    public synchronized void save() {
        try {
            if (!dataFile.getParentFile().exists()) {
                dataFile.getParentFile().mkdirs();
            }
            data.save(dataFile);
        } catch (final IOException e) {
            ess.getLogger().log(Level.WARNING, "Failed to save daily_checkin.yml", e);
        }
    }

    public synchronized boolean canClaim(final UUID uuid) {
        final String today = LocalDate.now().toString();
        final String lastDate = data.getString("players." + uuid + ".last-date", "");
        return !today.equals(lastDate);
    }

    public synchronized int getStreak(final UUID uuid) {
        final String lastDateStr = data.getString("players." + uuid + ".last-date", "");
        if (lastDateStr == null || lastDateStr.isEmpty()) {
            return 0;
        }
        try {
            final LocalDate last = LocalDate.parse(lastDateStr);
            final LocalDate today = LocalDate.now();
            if (last.equals(today) || last.equals(today.minusDays(1))) {
                return data.getInt("players." + uuid + ".streak", 0);
            }
        } catch (final Exception ignored) {
        }
        return 0;
    }

    public synchronized int getTotalDays(final UUID uuid) {
        return data.getInt("players." + uuid + ".total-days", 0);
    }

    public synchronized BigDecimal getNextReward(final UUID uuid) {
        final int nextStreak = canClaim(uuid) ? getStreak(uuid) + 1 : getStreak(uuid);
        final double bonus = Math.min(Math.max(0, nextStreak - 1) * config.getDailyStreakBonus(), config.getDailyMaxStreakBonus());
        return BigDecimal.valueOf(config.getDailyReward() + bonus);
    }

    public synchronized ClaimResult claim(final Player player) {
        final UUID uuid = player.getUniqueId();
        if (!config.isDailyCheckinEnabled()) {
            return new ClaimResult(false, BigDecimal.ZERO, getStreak(uuid), "disabled");
        }
        if (!canClaim(uuid)) {
            return new ClaimResult(false, BigDecimal.ZERO, getStreak(uuid), "already");
        }

        final int newStreak = getStreak(uuid) + 1;
        final double bonus = Math.min(Math.max(0, newStreak - 1) * config.getDailyStreakBonus(), config.getDailyMaxStreakBonus());
        final BigDecimal reward = BigDecimal.valueOf(config.getDailyReward() + bonus);

        try {
            final User user = ess.getUser(player);
            user.giveMoney(reward);
        } catch (final Exception e) {
            ess.getLogger().log(Level.WARNING, "Failed to give daily check-in reward to " + player.getName(), e);
            return new ClaimResult(false, BigDecimal.ZERO, getStreak(uuid), "error");
        }

        final int totalDays = getTotalDays(uuid) + 1;
        data.set("players." + uuid + ".last-date", LocalDate.now().toString());
        data.set("players." + uuid + ".streak", newStreak);
        data.set("players." + uuid + ".total-days", totalDays);
        save();

        return new ClaimResult(true, reward, newStreak, "ok");
    }

    public static final class ClaimResult {
        private final boolean success;
        private final BigDecimal reward;
        private final int streak;
        private final String reason;

        public ClaimResult(final boolean success, final BigDecimal reward, final int streak, final String reason) {
            this.success = success;
            this.reward = reward;
            this.streak = streak;
            this.reason = reason;
        }

        public boolean isSuccess() {
            return success;
        }

        public BigDecimal getReward() {
            return reward;
        }

        public int getStreak() {
            return streak;
        }

        public String getReason() {
            return reason;
        }
    }
}
