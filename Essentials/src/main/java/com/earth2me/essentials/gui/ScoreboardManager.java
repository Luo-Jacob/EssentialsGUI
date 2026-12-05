package com.earth2me.essentials.gui;

import com.earth2me.essentials.User;
import net.ess3.api.IEssentials;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ScoreboardManager implements Listener {
    private static final String OBJECTIVE_NAME = "essgui_sb";
    private static final String[] ENTRIES = {
            ChatColor.BLACK.toString() + ChatColor.RESET,
            ChatColor.DARK_BLUE.toString() + ChatColor.RESET,
            ChatColor.DARK_GREEN.toString() + ChatColor.RESET,
            ChatColor.DARK_AQUA.toString() + ChatColor.RESET,
            ChatColor.DARK_RED.toString() + ChatColor.RESET,
            ChatColor.DARK_PURPLE.toString() + ChatColor.RESET,
            ChatColor.GOLD.toString() + ChatColor.RESET
    };

    private final IEssentials ess;
    private final GuiConfig config;
    private final Map<UUID, Scoreboard> playerBoards = new ConcurrentHashMap<>();

    public ScoreboardManager(final IEssentials ess, final GuiConfig config) {
        this.ess = ess;
        this.config = config;
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        if (config.isScoreboardEnabled()) {
            updatePlayer(event.getPlayer());
        }
    }

    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        playerBoards.remove(event.getPlayer().getUniqueId());
    }

    public void updateAll() {
        if (!config.isScoreboardEnabled()) {
            if (!playerBoards.isEmpty()) {
                clearAll();
            }
            return;
        }
        for (final Player player : Bukkit.getOnlinePlayers()) {
            updatePlayer(player);
        }
    }

    public void clearAll() {
        final org.bukkit.scoreboard.ScoreboardManager bukkitMgr = Bukkit.getScoreboardManager();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (playerBoards.remove(player.getUniqueId()) != null && bukkitMgr != null) {
                try {
                    player.setScoreboard(bukkitMgr.getMainScoreboard());
                } catch (final Throwable ignored) {
                }
            }
        }
        playerBoards.clear();
    }

    public void updatePlayer(final Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        final org.bukkit.scoreboard.ScoreboardManager bukkitMgr = Bukkit.getScoreboardManager();
        if (bukkitMgr == null) {
            return;
        }
        try {
            Scoreboard board = playerBoards.get(player.getUniqueId());
            if (board == null) {
                board = bukkitMgr.getNewScoreboard();
                final Objective obj = board.registerNewObjective(
                        OBJECTIVE_NAME,
                        "dummy",
                        ChatColor.translateAlternateColorCodes('&', config.getScoreboardTitle())
                );
                obj.setDisplaySlot(DisplaySlot.SIDEBAR);
                for (int i = 0; i < ENTRIES.length; i++) {
                    final Team team = board.registerNewTeam("line_" + i);
                    team.addEntry(ENTRIES[i]);
                    obj.getScore(ENTRIES[i]).setScore(ENTRIES.length - i);
                }
                playerBoards.put(player.getUniqueId(), board);
                player.setScoreboard(board);
            }

            final Objective obj = board.getObjective(OBJECTIVE_NAME);
            if (obj != null) {
                obj.setDisplayName(ChatColor.translateAlternateColorCodes('&', config.getScoreboardTitle()));
            }

            final String lang = config.getLanguage(player);
            final User user = ess.getUser(player);
            final String coins = config.formatCoin(user.getMoney());
            final int ping = safeGetPing(player);
            final String pingColor = ping < 80 ? "&a" : (ping < 160 ? "&e" : "&c");
            final String dim = DimensionUtil.getColoredDimensionName(player.getWorld(), lang);

            setLine(board, 0, "&8&m------------------");
            setLine(board, 1, GuiLang.get(lang, "sb.player", player.getName()));
            setLine(board, 2, GuiLang.get(lang, "sb.coins", coins));
            setLine(board, 3, GuiLang.get(lang, "sb.ping", ChatColor.translateAlternateColorCodes('&', pingColor + ping + " ms")));
            setLine(board, 4, GuiLang.get(lang, "sb.dimension", dim));
            setLine(board, 5, "&8&m------------------ ");
            setLine(board, 6, "&7/menu  &8|  &7/essgui");
        } catch (final Throwable ignored) {
        }
    }

    private void setLine(final Scoreboard board, final int index, final String rawText) {
        final Team team = board.getTeam("line_" + index);
        if (team == null) {
            return;
        }
        final String colored = ChatColor.translateAlternateColorCodes('&', rawText);
        team.setPrefix(colored);
    }

    private int safeGetPing(final Player player) {
        try {
            return Math.max(0, player.getPing());
        } catch (final Throwable ignored) {
            return 0;
        }
    }
}
