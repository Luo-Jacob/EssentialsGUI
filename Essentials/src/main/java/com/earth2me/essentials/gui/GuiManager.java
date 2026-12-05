package com.earth2me.essentials.gui;

import com.earth2me.essentials.Kit;
import com.earth2me.essentials.MetaItemStack;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.DateUtil;
import net.ess3.api.IEssentials;
import net.ess3.provider.SerializationProvider;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class GuiManager {
    private static final int[] CONTENT_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private static final Material MINIMAL_BORDER = Material.LIGHT_GRAY_STAINED_GLASS_PANE;

    private final IEssentials ess;
    private final GuiConfig config;
    private final DailyCheckinManager dailyCheckin;
    private final TitleManager titleManager;
    private final ServerMarketManager marketManager;
    private final AuctionManager auctionManager;
    private final ScoreboardManager scoreboardManager;

    public GuiManager(final IEssentials ess, final GuiConfig config,
                      final DailyCheckinManager dailyCheckin, final TitleManager titleManager,
                      final ServerMarketManager marketManager, final AuctionManager auctionManager,
                      final ScoreboardManager scoreboardManager) {
        this.ess = ess;
        this.config = config;
        this.dailyCheckin = dailyCheckin;
        this.titleManager = titleManager;
        this.marketManager = marketManager;
        this.auctionManager = auctionManager;
        this.scoreboardManager = scoreboardManager;
    }

    public GuiConfig getConfig() {
        return config;
    }

    public DailyCheckinManager getDailyCheckin() {
        return dailyCheckin;
    }

    public TitleManager getTitleManager() {
        return titleManager;
    }

    public ServerMarketManager getMarketManager() {
        return marketManager;
    }

    public AuctionManager getAuctionManager() {
        return auctionManager;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public boolean hasAdminPermission(final Player player) {
        return player.isOp() || player.hasPermission("essentials.gui.admin");
    }

    private String t(final Player player, final String key, final Object... args) {
        return GuiLang.get(config.getLanguage(player), key, args);
    }

    private void runCmd(final Player player, final String command, final boolean closeFirst) {
        if (closeFirst) {
            player.closeInventory();
        }
        ess.scheduleSyncDelayedTask(() -> {
            if (player.isOnline()) {
                player.performCommand(command);
            }
        });
    }

    private void refreshScoreboard(final Player player) {
        if (scoreboardManager != null && config.isScoreboardEnabled()) {
            scoreboardManager.updatePlayer(player);
        }
    }

    // =========================================================================
    // 1. MINIMALIST MAIN MENU
    // =========================================================================
    public void openMainMenu(final Player player) {
        final User user = ess.getUser(player);
        final String lang = config.getLanguage(player);
        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.MAIN, 54, t(player, "main.title"), 0, null);
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        final String balanceStr = config.formatCoin(user.getMoney());
        final String flyStatus = t(player, player.getAllowFlight() ? "gui.status.on" : "gui.status.off");
        final String godStatus = t(player, user.isGodModeEnabled() ? "gui.status.on" : "gui.status.off");
        final String equippedTitle = titleManager.getEquippedTitleDisplay(player.getUniqueId());
        final String titleDisplay = equippedTitle.isEmpty() ? t(player, "main.profile.title_none") : equippedTitle;
        final String dimDisplay = DimensionUtil.getColoredDimensionName(player.getWorld(), lang);

        // Top Center: Player Profile
        gui.setItem(4, GuiHolder.createPlayerHead(
                player,
                t(player, "main.profile.name", player.getName()),
                Arrays.asList(
                        t(player, "main.profile.balance", balanceStr),
                        t(player, "main.profile.title", titleDisplay),
                        t(player, "main.profile.world", dimDisplay),
                        t(player, "main.profile.homes", user.getHomes().size()),
                        t(player, "main.profile.fly", flyStatus, godStatus)
                )
        ));

        // Row 2: 5 Core Pillars (Homes, Warps, Server Market, Auction House, Titles)
        gui.setButton(11, GuiHolder.createItem(
                Material.WHITE_BED,
                t(player, "main.homes.name"),
                Arrays.asList(t(player, "main.homes.lore1"), "", t(player, "main.homes.lore2")),
                false
        ), e -> openHomesMenu(player, 0));

        gui.setButton(12, GuiHolder.createItem(
                Material.ENDER_PEARL,
                t(player, "main.warps.name"),
                Arrays.asList(t(player, "main.warps.lore1"), "", t(player, "main.warps.lore2")),
                false
        ), e -> openWarpsMenu(player, 0));

        gui.setButton(13, GuiHolder.createItem(
                Material.EMERALD,
                t(player, "main.market.name"),
                Arrays.asList(t(player, "main.market.lore1"), "", t(player, "main.market.lore2")),
                false
        ), e -> openServerMarketMenu(player, false, 0));

        gui.setButton(14, GuiHolder.createItem(
                Material.GOLD_INGOT,
                t(player, "main.auction.name"),
                Arrays.asList(t(player, "main.auction.lore1"), "", t(player, "main.auction.lore2")),
                false
        ), e -> openAuctionMenu(player, 0, 0));

        gui.setButton(15, GuiHolder.createItem(
                Material.NAME_TAG,
                t(player, "main.titles.name"),
                Arrays.asList(t(player, "main.titles.lore1"), "", t(player, "main.titles.lore2")),
                false
        ), e -> openTitlesMenu(player, 0));

        // Row 3: Daily Check-in, Kits, Players & Pay, Help
        final boolean canClaimDaily = dailyCheckin.canClaim(player.getUniqueId());
        final int streak = dailyCheckin.getStreak(player.getUniqueId());
        final String nextReward = config.formatCoin(dailyCheckin.getNextReward(player.getUniqueId()));
        gui.setButton(20, GuiHolder.createItem(
                canClaimDaily ? Material.SUNFLOWER : Material.CLOCK,
                t(player, "main.daily.name"),
                Arrays.asList(
                        canClaimDaily ? t(player, "main.daily.ready", nextReward) : t(player, "main.daily.claimed"),
                        t(player, "main.daily.streak", streak)
                ),
                canClaimDaily
        ), e -> {
            handleDailyCheckin(player);
            openMainMenu(player);
        });

        gui.setButton(21, GuiHolder.createItem(
                Material.CHEST,
                t(player, "main.kits.name"),
                Collections.singletonList(t(player, "main.kits.lore1")),
                false
        ), e -> openKitsMenu(player, 0));

        final int visiblePlayers = getVisibleOnlinePlayers(player).size();
        gui.setButton(23, GuiHolder.createItem(
                Material.PLAYER_HEAD,
                t(player, "main.players.name"),
                Collections.singletonList(t(player, "main.players.lore1", visiblePlayers)),
                false
        ), e -> openPlayersMenu(player, 0, false));

        gui.setButton(24, GuiHolder.createItem(
                Material.BOOK,
                t(player, "main.help.name"),
                Collections.singletonList(t(player, "main.help.lore1")),
                false
        ), e -> openHelpMenu(player, 0));

        // Row 4: Minimalist Quick Utilities (Free Fly & Heal/Feed for non-OP!)
        gui.setButton(28, GuiHolder.createItem(Material.COMPASS, t(player, "main.spawn.name"), t(player, "main.spawn.lore")),
                e -> runCmd(player, "spawn", true));
        gui.setButton(29, GuiHolder.createItem(Material.RECOVERY_COMPASS, t(player, "main.back.name"), t(player, "main.back.lore")),
                e -> runCmd(player, "back", true));
        gui.setButton(30, GuiHolder.createItem(Material.OAK_SAPLING, t(player, "main.tpr.name"), t(player, "main.tpr.lore")),
                e -> runCmd(player, "tpr", true));
        gui.setButton(31, GuiHolder.createItem(Material.ENDER_CHEST, t(player, "main.enderchest.name"), t(player, "main.enderchest.lore")),
                e -> runCmd(player, "enderchest", true));
        gui.setButton(32, GuiHolder.createItem(Material.CRAFTING_TABLE, t(player, "main.workbench.name"), t(player, "main.workbench.lore")),
                e -> runCmd(player, "workbench", true));

        gui.setButton(33, GuiHolder.createItem(Material.GOLDEN_APPLE, t(player, "main.heal.name"), t(player, "main.heal.lore")),
                e -> handleFreeHealFeed(player));

        gui.setButton(34, GuiHolder.createItem(
                Material.FEATHER,
                t(player, "main.fly.name"),
                Collections.singletonList(t(player, "main.fly.lore", flyStatus)),
                player.getAllowFlight()
        ), e -> {
            handleFreeFlyToggle(player);
            openMainMenu(player);
        });

        // Bottom Bar
        if (player.isOp() || player.hasPermission("essentials.god")) {
            gui.setButton(45, GuiHolder.createItem(
                    Material.TOTEM_OF_UNDYING,
                    t(player, "main.god.name"),
                    Collections.singletonList(t(player, "main.god.lore", godStatus)),
                    user.isGodModeEnabled()
            ), e -> {
                player.performCommand("god");
                ess.scheduleSyncDelayedTask(() -> openMainMenu(player), 2L);
            });
        }

        gui.setButton(49, GuiHolder.createItem(Material.BARRIER, t(player, "gui.btn.close")),
                e -> player.closeInventory());

        if (config.isAllowPlayerLanguageSwitch() || hasAdminPermission(player)) {
            final String curLangName = t(player, "gui.lang_name");
            gui.setButton(51, GuiHolder.createItem(
                    Material.WRITABLE_BOOK,
                    t(player, "main.lang.name"),
                    Arrays.asList(t(player, "main.lang.lore1", curLangName), t(player, "main.lang.lore2")),
                    false
            ), e -> {
                final String next = config.togglePlayerLanguage(player);
                player.sendMessage(GuiLang.get(next, "prefix") + GuiLang.get(next, "gui.lang_switched", GuiLang.get(next, "gui.lang_name")));
                refreshScoreboard(player);
                openMainMenu(player);
            });
        }

        if (hasAdminPermission(player)) {
            gui.setButton(53, GuiHolder.createItem(
                    Material.COMMAND_BLOCK,
                    t(player, "main.admin.name"),
                    Collections.singletonList(t(player, "main.admin.lore1")),
                    true
            ), e -> openAdminMenu(player));
        }

        player.openInventory(gui.getInventory());
    }

    public void handleFreeFlyToggle(final Player player) {
        if (config.isAllowNonOpFly() || player.hasPermission("essentials.fly") || player.isOp()) {
            final boolean next = !player.getAllowFlight();
            player.setAllowFlight(next);
            if (!next && player.isFlying()) {
                player.setFlying(false);
            }
            player.sendMessage(t(player, "prefix") + t(player, next ? "util.fly_on" : "util.fly_off"));
        } else {
            player.sendMessage(t(player, "prefix") + t(player, "gui.no_permission"));
        }
    }

    public void handleFreeHealFeed(final Player player) {
        if (config.isAllowNonOpHealFeed() || (player.hasPermission("essentials.heal") && player.hasPermission("essentials.feed")) || player.isOp()) {
            player.setHealth(player.getMaxHealth());
            player.setFoodLevel(20);
            player.setSaturation(20.0f);
            player.setFireTicks(0);
            player.sendMessage(t(player, "prefix") + t(player, "util.healed"));
        } else {
            player.sendMessage(t(player, "prefix") + t(player, "gui.no_permission"));
        }
    }

    public void handleDailyCheckin(final Player player) {
        final DailyCheckinManager.ClaimResult result = dailyCheckin.claim(player);
        if (result.isSuccess()) {
            player.sendMessage(t(player, "prefix") + t(player, "daily.claimed_ok",
                    config.formatCoin(result.getReward()), result.getStreak()));
            refreshScoreboard(player);
        } else if ("already".equals(result.getReason())) {
            player.sendMessage(t(player, "prefix") + t(player, "daily.already"));
        } else {
            player.sendMessage(t(player, "prefix") + t(player, "daily.disabled"));
        }
    }

    // =========================================================================
    // 2. TAXED PAY SYSTEM (/essgui pay <player> [amount])
    // =========================================================================
    public void executeTaxedPay(final Player sender, final Player target, final double rawAmount) {
        if (target == null || !target.isOnline()) {
            sender.sendMessage(t(sender, "prefix") + t(sender, "paction.offline", target == null ? "?" : target.getName()));
            return;
        }
        if (sender.getUniqueId().equals(target.getUniqueId())) {
            sender.sendMessage(t(sender, "prefix") + t(sender, "pay.self"));
            return;
        }
        if (Double.isNaN(rawAmount) || Double.isInfinite(rawAmount) || rawAmount < config.getPayMinAmount()) {
            sender.sendMessage(t(sender, "prefix") + t(sender, "pay.invalid_amount", config.formatCoin(config.getPayMinAmount())));
            return;
        }

        final BigDecimal gross = BigDecimal.valueOf(rawAmount).setScale(2, RoundingMode.HALF_UP);
        final User senderUser = ess.getUser(sender);
        if (!senderUser.canAfford(gross)) {
            sender.sendMessage(t(sender, "prefix") + t(sender, "pay.no_money", config.formatCoin(gross)));
            return;
        }

        final BigDecimal taxRate = BigDecimal.valueOf(config.getPayTaxRate());
        final BigDecimal tax = gross.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        final BigDecimal net = gross.subtract(tax).max(BigDecimal.ZERO);

        try {
            senderUser.takeMoney(gross);
            ess.getUser(target).giveMoney(net);
        } catch (final Exception e) {
            sender.sendMessage(t(sender, "prefix") + t(sender, "pay.no_money", config.formatCoin(gross)));
            return;
        }

        sender.sendMessage(t(sender, "prefix") + t(sender, "pay.sent",
                target.getName(), config.formatCoin(gross), config.formatCoin(tax), config.formatCoin(net)));
        target.sendMessage(GuiLang.get(config.getLanguage(target), "prefix")
                + GuiLang.get(config.getLanguage(target), "pay.received", config.formatCoin(net), sender.getName()));

        refreshScoreboard(sender);
        refreshScoreboard(target);
    }

    public void openPayMenu(final Player player, final Player target) {
        if (target == null || !target.isOnline()) {
            player.sendMessage(t(player, "prefix") + t(player, "paction.offline", target == null ? "?" : target.getName()));
            return;
        }
        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.PAY_MENU, 36, t(player, "pay.title", target.getName()), 0, target.getName());
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        final double taxPct = BigDecimal.valueOf(config.getPayTaxRate() * 100.0).setScale(1, RoundingMode.HALF_UP).doubleValue();
        gui.setItem(4, GuiHolder.createPlayerHead(target, t(player, "players.item.name", target.getName()),
                Arrays.asList(
                        t(player, "market.balance", config.formatCoin(ess.getUser(player).getMoney())),
                        t(player, "pay.tax_info", taxPct)
                )));

        final double[] presets = {50, 100, 500, 1000, 5000};
        final Material[] icons = {Material.GOLD_NUGGET, Material.GOLD_INGOT, Material.GOLD_BLOCK, Material.EMERALD, Material.DIAMOND};
        final int[] slots = {11, 12, 13, 14, 15};

        for (int i = 0; i < presets.length; i++) {
            final double amt = presets[i];
            final double tax = BigDecimal.valueOf(amt * config.getPayTaxRate()).setScale(2, RoundingMode.HALF_UP).doubleValue();
            final double net = Math.max(0.0, amt - tax);
            gui.setButton(slots[i], GuiHolder.createItem(
                    icons[i],
                    t(player, "pay.btn.name", config.formatCoin(amt)),
                    Collections.singletonList(t(player, "pay.btn.lore", config.formatCoin(net), config.formatCoin(tax))),
                    false
            ), e -> {
                executeTaxedPay(player, target, amt);
                openPayMenu(player, target);
            });
        }

        gui.setButton(27, GuiHolder.createItem(Material.ARROW, t(player, "gui.btn.back_prev")),
                e -> openPlayerActionsMenu(player, target));
        gui.setButton(31, GuiHolder.createItem(Material.BARRIER, t(player, "gui.btn.close")),
                e -> player.closeInventory());

        player.openInventory(gui.getInventory());
    }

    // =========================================================================
    // 3. SERVER MARKET GUI (/essgui servermarket)
    // =========================================================================
    public void openServerMarketMenu(final Player player, final boolean sellTab, final int requestedPage) {
        if (!config.isServerMarketEnabled() && !hasAdminPermission(player)) {
            player.sendMessage(t(player, "prefix") + t(player, "gui.disabled"));
            return;
        }
        final List<ServerMarketManager.MarketEntry> entries = sellTab ? marketManager.getSellEntries() : marketManager.getBuyEntries();
        final int totalPages = Math.max(1, (int) Math.ceil((double) entries.size() / CONTENT_SLOTS.length));
        final int page = Math.max(0, Math.min(requestedPage, totalPages - 1));

        final String title = t(player, sellTab ? "market.sell.title" : "market.buy.title");
        final GuiHolder gui = new GuiHolder(sellTab ? GuiHolder.GuiType.MARKET_SELL : GuiHolder.GuiType.MARKET_BUY, 54, title, page, null);
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        // Top Tabs
        gui.setButton(2, GuiHolder.createItem(
                Material.EMERALD,
                t(player, "market.tab.buy"),
                Collections.singletonList(t(player, !sellTab ? "market.tab.active" : "market.tab.click")),
                !sellTab
        ), e -> openServerMarketMenu(player, false, 0));

        gui.setItem(4, GuiHolder.createItem(
                Material.GOLD_INGOT,
                t(player, "market.balance", config.formatCoin(ess.getUser(player).getMoney()))
        ));

        gui.setButton(6, GuiHolder.createItem(
                Material.HOPPER,
                t(player, "market.tab.sell"),
                Collections.singletonList(t(player, sellTab ? "market.tab.active" : "market.tab.click")),
                sellTab
        ), e -> openServerMarketMenu(player, true, 0));

        if (entries.isEmpty()) {
            gui.setItem(22, GuiHolder.createItem(Material.BARRIER, t(player, "market.empty")));
        } else {
            final int start = page * CONTENT_SLOTS.length;
            final int end = Math.min(start + CONTENT_SLOTS.length, entries.size());
            for (int i = start; i < end; i++) {
                final ServerMarketManager.MarketEntry entry = entries.get(i);
                final int slot = CONTENT_SLOTS[i - start];
                final ItemStack display = entry.getItemTemplate().clone();
                final List<String> lore = new ArrayList<>();
                if (display.hasItemMeta() && display.getItemMeta().hasLore()) {
                    lore.addAll(display.getItemMeta().getLore());
                    lore.add("");
                }
                if (!sellTab) {
                    lore.add(t(player, "market.buy.price", config.formatCoin(entry.getPrice()), entry.getAmount()));
                    lore.add("");
                    lore.add(t(player, "market.buy.left", entry.getAmount()));
                    lore.add(t(player, "market.buy.shift", entry.getAmount() * 16, config.formatCoin(entry.getPrice() * 16)));
                } else {
                    lore.add(t(player, "market.sell.price", config.formatCoin(entry.getPrice()), entry.getAmount()));
                    lore.add("");
                    lore.add(t(player, "market.sell.left", entry.getAmount()));
                    lore.add(t(player, "market.sell.shift"));
                }
                appendLore(display, lore);

                gui.setButton(slot, display, e -> {
                    if (!sellTab) {
                        final int batches = e.isShiftClick() ? 16 : 1;
                        final ServerMarketManager.TradeResult res = marketManager.buyFromServer(player, entry.getId(), batches);
                        if (res.isSuccess()) {
                            player.sendMessage(t(player, "prefix") + t(player, "market.bought", res.getItemCount(), config.formatCoin(res.getTotalCoins())));
                        } else if ("no_money".equals(res.getReason())) {
                            player.sendMessage(t(player, "prefix") + t(player, "market.no_money", config.formatCoin(res.getTotalCoins())));
                        } else if ("inv_full".equals(res.getReason())) {
                            player.sendMessage(t(player, "prefix") + t(player, "market.inv_full"));
                        }
                    } else {
                        final ServerMarketManager.TradeResult res = marketManager.sellToServer(player, entry.getId(), e.isShiftClick());
                        if (res.isSuccess()) {
                            player.sendMessage(t(player, "prefix") + t(player, "market.sold", res.getItemCount(), config.formatCoin(res.getTotalCoins())));
                        } else if ("no_items".equals(res.getReason())) {
                            player.sendMessage(t(player, "prefix") + t(player, "market.no_items"));
                        }
                    }
                    refreshScoreboard(player);
                    openServerMarketMenu(player, sellTab, page);
                });
            }
        }

        addPaginationControls(gui, player, page, totalPages,
                () -> openServerMarketMenu(player, sellTab, page - 1),
                () -> openServerMarketMenu(player, sellTab, page + 1),
                () -> openMainMenu(player));

        player.openInventory(gui.getInventory());
    }

    // =========================================================================
    // 4. AUCTION HOUSE GUI (/essgui auction)
    // tab: 0 = Browse, 1 = My Listings, 2 = Claim Box
    // =========================================================================
    public void openAuctionMenu(final Player player, final int tab, final int requestedPage) {
        if (!config.isAuctionEnabled() && !hasAdminPermission(player)) {
            player.sendMessage(t(player, "prefix") + t(player, "gui.disabled"));
            return;
        }
        auctionManager.processExpiredListings();

        final int safeTab = Math.max(0, Math.min(tab, 2));
        final List<AuctionManager.AuctionListing> allListings = auctionManager.getActiveListings();
        final List<AuctionManager.AuctionListing> myListings = auctionManager.getPlayerListings(player.getUniqueId());
        final List<AuctionManager.ClaimEntry> claims = auctionManager.getClaimEntries(player.getUniqueId());

        final int itemCount = safeTab == 0 ? allListings.size() : (safeTab == 1 ? myListings.size() : claims.size());
        final int totalPages = Math.max(1, (int) Math.ceil((double) itemCount / CONTENT_SLOTS.length));
        final int page = Math.max(0, Math.min(requestedPage, totalPages - 1));

        final String title;
        final GuiHolder.GuiType guiType;
        if (safeTab == 1) {
            title = t(player, "auction.my.title", myListings.size(), config.getAuctionMaxListings());
            guiType = GuiHolder.GuiType.AUCTION_MY;
        } else if (safeTab == 2) {
            title = t(player, "auction.claim.title", claims.size());
            guiType = GuiHolder.GuiType.AUCTION_CLAIM;
        } else {
            title = t(player, "auction.browse.title", allListings.size());
            guiType = GuiHolder.GuiType.AUCTION_BROWSE;
        }

        final GuiHolder gui = new GuiHolder(guiType, 54, title, page, String.valueOf(safeTab));
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        // Top Navigation Tabs
        gui.setButton(1, GuiHolder.createItem(
                Material.GOLD_INGOT,
                t(player, "auction.tab.browse"),
                Collections.singletonList(t(player, safeTab == 0 ? "market.tab.active" : "market.tab.click")),
                safeTab == 0
        ), e -> openAuctionMenu(player, 0, 0));

        gui.setButton(3, GuiHolder.createItem(
                Material.CHEST,
                t(player, "auction.tab.my", myListings.size(), config.getAuctionMaxListings()),
                Collections.singletonList(t(player, safeTab == 1 ? "market.tab.active" : "market.tab.click")),
                safeTab == 1
        ), e -> openAuctionMenu(player, 1, 0));

        gui.setButton(5, GuiHolder.createItem(
                Material.ENDER_CHEST,
                t(player, "auction.tab.claim", claims.size()),
                Collections.singletonList(t(player, safeTab == 2 ? "market.tab.active" : "market.tab.click")),
                safeTab == 2 || !claims.isEmpty()
        ), e -> openAuctionMenu(player, 2, 0));

        gui.setItem(7, GuiHolder.createItem(
                Material.PAPER,
                t(player, "auction.how.name"),
                Arrays.asList(
                        t(player, "auction.how.lore1"),
                        t(player, "auction.how.lore2"),
                        t(player, "auction.how.lore3"),
                        "",
                        t(player, "auction.how.lore4", config.getAuctionMaxListings(), config.getAuctionDurationHours())
                ),
                false
        ));

        if (itemCount == 0) {
            gui.setItem(22, GuiHolder.createItem(Material.BARRIER, t(player, "auction.empty")));
        } else if (safeTab == 2) {
            // Claim Box
            final int start = page * CONTENT_SLOTS.length;
            final int end = Math.min(start + CONTENT_SLOTS.length, claims.size());
            for (int i = start; i < end; i++) {
                final AuctionManager.ClaimEntry claim = claims.get(i);
                final ItemStack display = claim.getItem().clone();
                appendLore(display, Arrays.asList(
                        "",
                        t(player, "auction.claim.lore1", claim.getReason()),
                        t(player, "auction.claim.lore2")
                ));
                gui.setButton(CONTENT_SLOTS[i - start], display, e -> {
                    if (auctionManager.claimItem(player, claim.getId())) {
                        player.sendMessage(t(player, "prefix") + t(player, "auction.claimed"));
                    } else {
                        player.sendMessage(t(player, "prefix") + t(player, "market.inv_full"));
                    }
                    openAuctionMenu(player, 2, page);
                });
            }
        } else {
            // Browse or My Listings
            final List<AuctionManager.AuctionListing> source = safeTab == 0 ? allListings : myListings;
            final boolean isAdmin = hasAdminPermission(player);
            final int start = page * CONTENT_SLOTS.length;
            final int end = Math.min(start + CONTENT_SLOTS.length, source.size());
            for (int i = start; i < end; i++) {
                final AuctionManager.AuctionListing listing = source.get(i);
                final boolean isOwner = listing.getSellerUuid().equals(player.getUniqueId());
                final ItemStack display = listing.getItem().clone();
                final List<String> lore = new ArrayList<>();
                lore.add("");
                lore.add(t(player, listing.getType() == AuctionManager.ListingType.BUY_NOW ? "auction.mode.buynow" : "auction.mode.bid")
                        + ChatColor.DARK_GRAY + " #" + listing.getId());
                lore.add(t(player, "auction.lore.seller", listing.getSellerName()));
                if (listing.getType() == AuctionManager.ListingType.BUY_NOW) {
                    lore.add(t(player, "auction.lore.price", config.formatCoin(listing.getPrice())));
                } else {
                    lore.add(t(player, "auction.lore.start_price", config.formatCoin(listing.getPrice())));
                    if (listing.getHighestBidderUuid() != null) {
                        lore.add(t(player, "auction.lore.current_bid", config.formatCoin(listing.getCurrentBid()), listing.getHighestBidderName()));
                    } else {
                        lore.add(t(player, "auction.lore.no_bids"));
                    }
                    lore.add(t(player, "auction.lore.next_bid", config.formatCoin(auctionManager.getMinimumNextBid(listing))));
                }
                lore.add(t(player, "auction.lore.expires", formatTimeLeft(listing.getExpiresAt())));
                lore.add("");

                if (!isOwner) {
                    if (listing.getType() == AuctionManager.ListingType.BUY_NOW) {
                        lore.add(t(player, "auction.lore.click_buy"));
                    } else {
                        lore.add(t(player, "auction.lore.click_bid", config.formatCoin(auctionManager.getMinimumNextBid(listing))));
                        lore.add(t(player, "auction.lore.right_bid"));
                    }
                }
                if (isOwner) {
                    lore.add(t(player, "auction.lore.cancel"));
                } else if (isAdmin) {
                    lore.add(t(player, "auction.lore.admin_cancel"));
                }
                appendLore(display, lore);

                gui.setButton(CONTENT_SLOTS[i - start], display, e -> {
                    if (e.isShiftClick() && e.isRightClick() && (isOwner || isAdmin)) {
                        final AuctionManager.ActionResult res = auctionManager.cancelListing(player, listing.getId(), isAdmin);
                        if (res.isSuccess()) {
                            player.sendMessage(t(player, "prefix") + t(player, "auction.cancelled_ok"));
                        } else if ("has_bids".equals(res.getCode())) {
                            player.sendMessage(t(player, "prefix") + t(player, "auction.err.has_bids"));
                        } else {
                            player.sendMessage(t(player, "prefix") + t(player, "auction.err.not_found"));
                        }
                        openAuctionMenu(player, safeTab, page);
                        return;
                    }

                    if (listing.getType() == AuctionManager.ListingType.BUY_NOW) {
                        final AuctionManager.ActionResult res = auctionManager.buyNow(player, listing.getId());
                        notifyAuctionResult(player, res, true);
                        refreshScoreboard(player);
                        openAuctionMenu(player, safeTab, page);
                    } else {
                        final double minBid = auctionManager.getMinimumNextBid(listing);
                        if (e.isRightClick()) {
                            player.closeInventory();
                            player.sendMessage(t(player, "prefix") + t(player, "auction.bid_hint", listing.getId(), config.formatCoin(minBid)));
                            return;
                        }
                        final AuctionManager.ActionResult res = auctionManager.placeBid(player, listing.getId(), minBid);
                        notifyAuctionResult(player, res, false);
                        refreshScoreboard(player);
                        openAuctionMenu(player, safeTab, page);
                    }
                });
            }
        }

        addPaginationControls(gui, player, page, totalPages,
                () -> openAuctionMenu(player, safeTab, page - 1),
                () -> openAuctionMenu(player, safeTab, page + 1),
                () -> openMainMenu(player));

        player.openInventory(gui.getInventory());
    }

    public void notifyAuctionResult(final Player player, final AuctionManager.ActionResult res, final boolean isBuyNow) {
        if (res.isSuccess()) {
            player.sendMessage(t(player, "prefix") + t(player, isBuyNow ? "auction.bought" : "auction.bid_ok", config.formatCoin(res.getValue())));
            return;
        }
        switch (res.getCode()) {
            case "own_listing":
                player.sendMessage(t(player, "prefix") + t(player, "auction.err.own"));
                break;
            case "no_money":
                player.sendMessage(t(player, "prefix") + t(player, "market.no_money", config.formatCoin(res.getValue())));
                break;
            case "already_highest":
                player.sendMessage(t(player, "prefix") + t(player, "auction.err.already_highest"));
                break;
            case "bid_too_low":
                player.sendMessage(t(player, "prefix") + t(player, "auction.err.bid_low", config.formatCoin(res.getValue())));
                break;
            default:
                player.sendMessage(t(player, "prefix") + t(player, "auction.err.not_found"));
                break;
        }
    }

    private String formatTimeLeft(final long expiresAt) {
        final long diff = Math.max(0L, expiresAt - System.currentTimeMillis());
        final long totalMinutes = diff / 60_000L;
        final long days = totalMinutes / (60 * 24);
        final long hours = (totalMinutes % (60 * 24)) / 60;
        final long mins = totalMinutes % 60;
        if (days > 0) {
            return days + "d " + hours + "h";
        }
        if (hours > 0) {
            return hours + "h " + mins + "m";
        }
        return mins + "m";
    }

    // =========================================================================
    // 5. TITLES SHOP GUI (/essgui titles)
    // =========================================================================
    public void openTitlesMenu(final Player player, final int requestedPage) {
        final List<TitleManager.TitleDefinition> titles = titleManager.getAllTitles();
        final int totalPages = Math.max(1, (int) Math.ceil((double) titles.size() / CONTENT_SLOTS.length));
        final int page = Math.max(0, Math.min(requestedPage, totalPages - 1));
        final String equippedId = titleManager.getEquippedTitleId(player.getUniqueId());

        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.TITLES, 54, t(player, "titles.title", titles.size()), page, null);
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        gui.setItem(4, GuiHolder.createItem(Material.GOLD_INGOT,
                t(player, "market.balance", config.formatCoin(ess.getUser(player).getMoney()))));

        final int start = page * CONTENT_SLOTS.length;
        final int end = Math.min(start + CONTENT_SLOTS.length, titles.size());
        for (int i = start; i < end; i++) {
            final TitleManager.TitleDefinition def = titles.get(i);
            final boolean owned = titleManager.ownsTitle(player.getUniqueId(), def.getId());
            final boolean equipped = def.getId().equals(equippedId);

            final List<String> lore = new ArrayList<>();
            if (def.getDescription() != null && !def.getDescription().isEmpty()) {
                lore.add(ChatColor.GRAY + def.getDescription());
                lore.add("");
            }
            if (equipped) {
                lore.add(t(player, "titles.equipped"));
                lore.add(t(player, "titles.click_unequip"));
            } else if (owned) {
                lore.add(t(player, "titles.owned"));
            } else {
                lore.add(t(player, "titles.unowned", config.formatCoin(def.getPrice())));
            }

            gui.setButton(CONTENT_SLOTS[i - start], GuiHolder.createItem(def.getIcon(), def.getColoredDisplay(), lore, equipped), e -> {
                if (equipped) {
                    titleManager.unequipTitle(player.getUniqueId());
                    player.sendMessage(t(player, "prefix") + t(player, "titles.unequipped_msg"));
                } else if (owned) {
                    titleManager.equipTitle(player.getUniqueId(), def.getId());
                    player.sendMessage(t(player, "prefix") + t(player, "titles.equipped_msg", def.getColoredDisplay()));
                } else {
                    final TitleManager.PurchaseResult res = titleManager.buyTitle(player, def.getId());
                    if (res == TitleManager.PurchaseResult.SUCCESS) {
                        player.sendMessage(t(player, "prefix") + t(player, "titles.bought", def.getColoredDisplay()));
                        refreshScoreboard(player);
                    } else if (res == TitleManager.PurchaseResult.INSUFFICIENT_FUNDS) {
                        player.sendMessage(t(player, "prefix") + t(player, "market.no_money", config.formatCoin(def.getPrice())));
                    }
                }
                openTitlesMenu(player, page);
            });
        }

        gui.setButton(49, GuiHolder.createItem(Material.MILK_BUCKET, t(player, "titles.unequip_btn")), e -> {
            titleManager.unequipTitle(player.getUniqueId());
            player.sendMessage(t(player, "prefix") + t(player, "titles.unequipped_msg"));
            openTitlesMenu(player, page);
        });

        addPaginationControls(gui, player, page, totalPages,
                () -> openTitlesMenu(player, page - 1),
                () -> openTitlesMenu(player, page + 1),
                () -> openMainMenu(player));

        player.openInventory(gui.getInventory());
    }

    // =========================================================================
    // 6. HOMES, WARPS, KITS, PLAYERS, ADMIN, HELP (MINIMALIST STYLE)
    // =========================================================================
    public void openHomesMenu(final Player player, final int requestedPage) {
        final User user = ess.getUser(player);
        final List<String> homes = new ArrayList<>(user.getHomes());
        homes.sort(String.CASE_INSENSITIVE_ORDER);

        final int totalPages = Math.max(1, (int) Math.ceil((double) homes.size() / CONTENT_SLOTS.length));
        final int page = Math.max(0, Math.min(requestedPage, totalPages - 1));

        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.HOMES, 54, t(player, "homes.title", homes.size()), page, null);
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        if (homes.isEmpty()) {
            gui.setItem(22, GuiHolder.createItem(Material.BARRIER, t(player, "homes.empty.name"), t(player, "homes.empty.lore")));
        } else {
            final int start = page * CONTENT_SLOTS.length;
            final int end = Math.min(start + CONTENT_SLOTS.length, homes.size());
            for (int i = start; i < end; i++) {
                final String homeName = homes.get(i);
                final List<String> lore = new ArrayList<>();
                try {
                    final Location loc = user.getHome(homeName);
                    if (loc != null && loc.getWorld() != null) {
                        lore.add(t(player, "homes.item.world", loc.getWorld().getName()));
                        lore.add(t(player, "homes.item.coords", loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()));
                    }
                } catch (final Exception ignored) {
                }
                lore.add("");
                lore.add(t(player, "homes.item.left"));
                lore.add(t(player, "homes.item.right"));

                gui.setButton(CONTENT_SLOTS[i - start], GuiHolder.createItem(Material.WHITE_BED, t(player, "homes.item.name", homeName), lore, false), e -> {
                    if (e.isShiftClick() && e.isRightClick()) {
                        player.performCommand("delhome " + homeName);
                        ess.scheduleSyncDelayedTask(() -> openHomesMenu(player, page), 2L);
                    } else {
                        runCmd(player, "home " + homeName, true);
                    }
                });
            }
        }

        final String suggestedHomeName = findNextHomeName(homes);
        gui.setButton(49, GuiHolder.createItem(
                Material.EMERALD,
                t(player, "homes.sethome.name"),
                Collections.singletonList(t(player, "homes.sethome.lore1", suggestedHomeName)),
                false
        ), e -> {
            player.performCommand("sethome " + suggestedHomeName);
            ess.scheduleSyncDelayedTask(() -> openHomesMenu(player, page), 2L);
        });

        addPaginationControls(gui, player, page, totalPages,
                () -> openHomesMenu(player, page - 1),
                () -> openHomesMenu(player, page + 1),
                () -> openMainMenu(player));

        player.openInventory(gui.getInventory());
    }

    private String findNextHomeName(final List<String> existing) {
        if (!containsIgnoreCase(existing, "home")) {
            return "home";
        }
        int idx = 2;
        while (containsIgnoreCase(existing, "home" + idx)) {
            idx++;
        }
        return "home" + idx;
    }

    private boolean containsIgnoreCase(final List<String> list, final String value) {
        for (final String item : list) {
            if (item.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    public void openWarpsMenu(final Player player, final int requestedPage) {
        final User user = ess.getUser(player);
        final boolean perWarpPerm = ess.getSettings().getPerWarpPermission();
        final List<String> warps = new ArrayList<>();
        for (final String warp : ess.getWarps().getList()) {
            if (!perWarpPerm || user.isAuthorized("essentials.warps." + warp.toLowerCase(Locale.ENGLISH))) {
                warps.add(warp);
            }
        }

        final int totalPages = Math.max(1, (int) Math.ceil((double) warps.size() / CONTENT_SLOTS.length));
        final int page = Math.max(0, Math.min(requestedPage, totalPages - 1));
        final boolean canDelWarp = user.isAuthorized("essentials.delwarp");

        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.WARPS, 54, t(player, "warps.title", warps.size()), page, null);
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        if (warps.isEmpty()) {
            gui.setItem(22, GuiHolder.createItem(Material.BARRIER, t(player, "warps.empty.name"), t(player, "warps.empty.lore")));
        } else {
            final int start = page * CONTENT_SLOTS.length;
            final int end = Math.min(start + CONTENT_SLOTS.length, warps.size());
            for (int i = start; i < end; i++) {
                final String warpName = warps.get(i);
                final List<String> lore = new ArrayList<>();
                try {
                    final Location loc = ess.getWarps().getWarp(warpName);
                    if (loc != null && loc.getWorld() != null) {
                        lore.add(t(player, "warps.item.world", loc.getWorld().getName()));
                        lore.add(t(player, "warps.item.coords", loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()));
                    }
                } catch (final Exception ignored) {
                }
                lore.add("");
                lore.add(t(player, "warps.item.left"));
                if (canDelWarp) {
                    lore.add(t(player, "warps.item.admin_del"));
                }

                gui.setButton(CONTENT_SLOTS[i - start], GuiHolder.createItem(Material.ENDER_PEARL, t(player, "warps.item.name", warpName), lore, false), e -> {
                    if (canDelWarp && e.isShiftClick() && e.isRightClick()) {
                        player.performCommand("delwarp " + warpName);
                        ess.scheduleSyncDelayedTask(() -> openWarpsMenu(player, page), 2L);
                    } else {
                        runCmd(player, "warp " + warpName, true);
                    }
                });
            }
        }

        addPaginationControls(gui, player, page, totalPages,
                () -> openWarpsMenu(player, page - 1),
                () -> openWarpsMenu(player, page + 1),
                () -> openMainMenu(player));

        player.openInventory(gui.getInventory());
    }

    public void openKitsMenu(final Player player, final int requestedPage) {
        final User user = ess.getUser(player);
        final List<String> kits = new ArrayList<>();
        for (final String kitName : ess.getKits().getKitKeys()) {
            if (user.isAuthorized("essentials.kits." + kitName.toLowerCase(Locale.ENGLISH))) {
                kits.add(kitName);
            }
        }
        kits.sort(String.CASE_INSENSITIVE_ORDER);

        final int totalPages = Math.max(1, (int) Math.ceil((double) kits.size() / CONTENT_SLOTS.length));
        final int page = Math.max(0, Math.min(requestedPage, totalPages - 1));

        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.KITS, 54, t(player, "kits.title", kits.size()), page, null);
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        if (kits.isEmpty()) {
            gui.setItem(22, GuiHolder.createItem(Material.BARRIER, t(player, "kits.empty.name"), t(player, "kits.empty.lore")));
        } else {
            final int start = page * CONTENT_SLOTS.length;
            final int end = Math.min(start + CONTENT_SLOTS.length, kits.size());
            for (int i = start; i < end; i++) {
                final String kitName = kits.get(i);
                Material icon = Material.CHEST;
                boolean glow = false;
                final List<String> lore = new ArrayList<>();
                try {
                    final Kit kit = new Kit(kitName, ess);
                    final long nextUse = kit.getNextUse(user);
                    if (nextUse == 0L) {
                        lore.add(t(player, "kits.status.ready"));
                        glow = true;
                    } else if (nextUse < 0L) {
                        lore.add(t(player, "kits.status.once"));
                        icon = Material.GRAY_DYE;
                    } else {
                        lore.add(t(player, "kits.status.cooldown", DateUtil.formatDateDiff(nextUse)));
                        icon = Material.CLOCK;
                    }
                } catch (final Exception ignored) {
                }
                lore.add("");
                lore.add(t(player, "kits.item.left"));
                lore.add(t(player, "kits.item.right"));

                gui.setButton(CONTENT_SLOTS[i - start], GuiHolder.createItem(icon, t(player, "kits.item.name", kitName), lore, glow), e -> {
                    if (e.isRightClick()) {
                        openKitPreview(player, kitName);
                    } else {
                        runCmd(player, "kit " + kitName, true);
                    }
                });
            }
        }

        addPaginationControls(gui, player, page, totalPages,
                () -> openKitsMenu(player, page - 1),
                () -> openKitsMenu(player, page + 1),
                () -> openMainMenu(player));

        player.openInventory(gui.getInventory());
    }

    public void openKitPreview(final Player player, final String kitName) {
        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.KIT_PREVIEW, 54, t(player, "kits.preview.title", kitName), 0, kitName);
        final ItemStack border = GuiHolder.createFiller(MINIMAL_BORDER);
        for (int i = 45; i < 54; i++) {
            gui.setItem(i, border);
        }

        try {
            final Kit kit = new Kit(kitName, ess);
            final List<String> rawItems = kit.getItems();
            final boolean allowUnsafe = ess.getSettings().allowUnsafeEnchantments();
            final String currencySymbol = ess.getSettings().getCurrencySymbol().isEmpty() ? "$" : ess.getSettings().getCurrencySymbol();
            int slot = 0;
            for (final String line : rawItems) {
                if (slot >= 45) {
                    break;
                }
                if (line == null || line.trim().isEmpty()) {
                    continue;
                }
                final String trimmed = line.trim();
                if (trimmed.startsWith("/")) {
                    gui.setItem(slot++, GuiHolder.createItem(Material.COMMAND_BLOCK, t(player, "kits.preview.command"), "&7" + trimmed));
                    continue;
                }
                if (trimmed.startsWith(currencySymbol)) {
                    gui.setItem(slot++, GuiHolder.createItem(Material.GOLD_INGOT, t(player, "kits.preview.money", trimmed)));
                    continue;
                }
                final ItemStack parsed = parseKitPreviewItem(trimmed, allowUnsafe);
                if (parsed != null && parsed.getType() != Material.AIR) {
                    gui.setItem(slot++, parsed);
                }
            }
        } catch (final Exception ignored) {
        }

        gui.setButton(45, GuiHolder.createItem(Material.ARROW, t(player, "gui.btn.back_prev")), e -> openKitsMenu(player, 0));
        gui.setButton(49, GuiHolder.createItem(Material.EMERALD_BLOCK, t(player, "kits.preview.claim", kitName),
                Collections.singletonList(t(player, "kits.preview.claim_lore")), true),
                e -> runCmd(player, "kit " + kitName, true));
        gui.setButton(53, GuiHolder.createItem(Material.BARRIER, t(player, "gui.btn.close")), e -> player.closeInventory());

        player.openInventory(gui.getInventory());
    }

    private ItemStack parseKitPreviewItem(final String kitItem, final boolean allowUnsafe) {
        try {
            if (kitItem.startsWith("@")) {
                final SerializationProvider provider = ess.provider(SerializationProvider.class);
                if (provider != null) {
                    return provider.deserializeItem(Base64Coder.decodeLines(kitItem.substring(1)));
                }
                return null;
            }
            final String[] parts = kitItem.split(" +");
            final ItemStack parseStack = ess.getItemDb().get(parts[0], parts.length > 1 ? Integer.parseInt(parts[1]) : 1);
            if (parseStack.getType() == Material.AIR) {
                return null;
            }
            final MetaItemStack metaStack = new MetaItemStack(parseStack);
            if (parts.length > 2) {
                metaStack.parseStringMeta(null, allowUnsafe, parts, 2, ess);
            }
            return metaStack.getItemStack();
        } catch (final Exception e) {
            return GuiHolder.createItem(Material.PAPER, "&7" + kitItem);
        }
    }

    public void openPlayersMenu(final Player player, final int requestedPage, final boolean adminMode) {
        final List<Player> players = getVisibleOnlinePlayers(player);
        final int totalPages = Math.max(1, (int) Math.ceil((double) players.size() / CONTENT_SLOTS.length));
        final int page = Math.max(0, Math.min(requestedPage, totalPages - 1));
        final String lang = config.getLanguage(player);

        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.PLAYERS, 54,
                t(player, adminMode ? "players.admin_title" : "players.title", players.size()), page, adminMode ? "admin" : "normal");
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        final int start = page * CONTENT_SLOTS.length;
        final int end = Math.min(start + CONTENT_SLOTS.length, players.size());
        for (int i = start; i < end; i++) {
            final Player target = players.get(i);
            final int health = (int) Math.ceil(target.getHealth());
            final int maxHealth = (int) Math.ceil(target.getMaxHealth());
            final List<String> lore = Arrays.asList(
                    t(player, "players.item.world", DimensionUtil.getColoredDimensionName(target.getWorld(), lang)),
                    t(player, "players.item.health", health, maxHealth),
                    "",
                    t(player, adminMode ? "players.item.admin_click" : "players.item.click")
            );
            gui.setButton(CONTENT_SLOTS[i - start], GuiHolder.createPlayerHead(target, t(player, "players.item.name", target.getName()), lore), e -> {
                if (!target.isOnline()) {
                    player.sendMessage(t(player, "prefix") + t(player, "paction.offline", target.getName()));
                    openPlayersMenu(player, page, adminMode);
                    return;
                }
                if (adminMode && hasAdminPermission(player)) {
                    openAdminPlayerMenu(player, target);
                } else {
                    openPlayerActionsMenu(player, target);
                }
            });
        }

        addPaginationControls(gui, player, page, totalPages,
                () -> openPlayersMenu(player, page - 1, adminMode),
                () -> openPlayersMenu(player, page + 1, adminMode),
                adminMode ? () -> openAdminMenu(player) : () -> openMainMenu(player));

        player.openInventory(gui.getInventory());
    }

    public void openPlayerActionsMenu(final Player player, final Player target) {
        final String lang = config.getLanguage(player);
        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.PLAYER_ACTIONS, 36, t(player, "paction.title", target.getName()), 0, target.getName());
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        gui.setItem(4, GuiHolder.createPlayerHead(target, t(player, "players.item.name", target.getName()),
                Collections.singletonList(t(player, "players.item.world", DimensionUtil.getColoredDimensionName(target.getWorld(), lang)))));

        gui.setButton(11, GuiHolder.createItem(Material.ENDER_PEARL, t(player, "paction.tpa.name"), t(player, "paction.tpa.lore", target.getName())),
                e -> runCmd(player, "tpa " + target.getName(), true));
        gui.setButton(12, GuiHolder.createItem(Material.ENDER_EYE, t(player, "paction.tpahere.name"), t(player, "paction.tpahere.lore", target.getName())),
                e -> runCmd(player, "tpahere " + target.getName(), true));
        gui.setButton(14, GuiHolder.createItem(Material.WRITABLE_BOOK, t(player, "paction.msg.name"), t(player, "paction.msg.lore")),
                e -> {
                    player.closeInventory();
                    player.sendMessage(t(player, "prefix") + t(player, "paction.msg.chat_hint", target.getName()));
                });
        gui.setButton(15, GuiHolder.createItem(Material.GOLD_INGOT, t(player, "paction.pay_menu.name"), t(player, "paction.pay_menu.lore")),
                e -> openPayMenu(player, target));

        if (hasAdminPermission(player)) {
            gui.setButton(35, GuiHolder.createItem(Material.COMMAND_BLOCK, t(player, "paction.admin.name"), t(player, "paction.admin.lore")),
                    e -> openAdminPlayerMenu(player, target));
        }

        gui.setButton(27, GuiHolder.createItem(Material.ARROW, t(player, "gui.btn.back_prev")), e -> openPlayersMenu(player, 0, false));
        gui.setButton(31, GuiHolder.createItem(Material.BARRIER, t(player, "gui.btn.close")), e -> player.closeInventory());

        player.openInventory(gui.getInventory());
    }

    private List<Player> getVisibleOnlinePlayers(final Player viewer) {
        final User viewerUser = ess.getUser(viewer);
        final boolean canSeeVanished = viewerUser.canInteractVanished();
        final List<Player> result = new ArrayList<>();
        for (final Player online : Bukkit.getOnlinePlayers()) {
            final User onlineUser = ess.getUser(online);
            if (!onlineUser.isVanished() || canSeeVanished || online.getUniqueId().equals(viewer.getUniqueId())) {
                result.add(online);
            }
        }
        result.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return result;
    }

    public void openAdminMenu(final Player player) {
        if (!hasAdminPermission(player)) {
            player.sendMessage(t(player, "prefix") + t(player, "gui.no_permission"));
            return;
        }
        final User user = ess.getUser(player);
        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.ADMIN, 54, t(player, "admin.title"), 0, null);
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        // Time & Weather
        gui.setButton(10, GuiHolder.createItem(Material.SUNFLOWER, t(player, "admin.time.day")), e -> runCmd(player, "day", false));
        gui.setButton(11, GuiHolder.createItem(Material.GLOWSTONE, t(player, "admin.time.noon")), e -> runCmd(player, "time set noon", false));
        gui.setButton(12, GuiHolder.createItem(Material.ORANGE_DYE, t(player, "admin.time.sunset")), e -> runCmd(player, "time set sunset", false));
        gui.setButton(13, GuiHolder.createItem(Material.COAL_BLOCK, t(player, "admin.time.night")), e -> runCmd(player, "night", false));
        gui.setButton(14, GuiHolder.createItem(Material.WATER_BUCKET, t(player, "admin.weather.clear")), e -> runCmd(player, "sun", false));
        gui.setButton(15, GuiHolder.createItem(Material.LIGHT_BLUE_DYE, t(player, "admin.weather.rain")), e -> runCmd(player, "rain", false));
        gui.setButton(16, GuiHolder.createItem(Material.LIGHTNING_ROD, t(player, "admin.weather.storm")), e -> runCmd(player, "storm", false));

        // Tools & Economy Settings
        gui.setButton(28, GuiHolder.createItem(Material.PLAYER_HEAD, t(player, "admin.players.name"),
                Collections.singletonList(t(player, "admin.players.lore")), true),
                e -> openPlayersMenu(player, 0, true));

        final String vanishStatus = t(player, user.isVanished() ? "gui.status.on" : "gui.status.off");
        gui.setButton(29, GuiHolder.createItem(Material.POTION, t(player, "admin.vanish.name"),
                Collections.singletonList(t(player, "admin.vanish.lore", vanishStatus)), user.isVanished()),
                e -> {
                    player.performCommand("vanish");
                    ess.scheduleSyncDelayedTask(() -> openAdminMenu(player), 2L);
                });

        gui.setButton(30, GuiHolder.createItem(Material.GRASS_BLOCK, t(player, "admin.gm.survival")), e -> runCmd(player, "gamemode survival", false));
        gui.setButton(31, GuiHolder.createItem(Material.DIAMOND_BLOCK, t(player, "admin.gm.creative")), e -> runCmd(player, "gamemode creative", false));
        gui.setButton(32, GuiHolder.createItem(Material.GLASS, t(player, "admin.gm.spectator")), e -> runCmd(player, "gamemode spectator", false));

        final double taxPct = BigDecimal.valueOf(config.getPayTaxRate() * 100.0).setScale(1, RoundingMode.HALF_UP).doubleValue();
        gui.setButton(33, GuiHolder.createItem(
                Material.GOLD_BLOCK,
                t(player, "admin.econ.name"),
                Arrays.asList(
                        t(player, "admin.econ.lore1", config.formatCoin(config.getDailyReward())),
                        t(player, "admin.econ.lore2", taxPct, config.getAuctionMaxListings()),
                        t(player, "admin.econ.lore3", config.getAuctionDurationHours()),
                        "",
                        t(player, "admin.econ.lore4")
                ),
                false
        ), e -> {
            player.closeInventory();
            player.sendMessage(t(player, "prefix") + t(player, "config.usage"));
            player.sendMessage(t(player, "prefix") + t(player, "market.admin.usage"));
            player.sendMessage(t(player, "prefix") + t(player, "titles.admin.usage"));
        });

        gui.setButton(34, GuiHolder.createItem(Material.EMERALD_BLOCK, t(player, "admin.reload.name"), t(player, "admin.reload.lore")),
                e -> runCmd(player, "essgui reload", true));

        gui.setButton(45, GuiHolder.createItem(Material.ARROW, t(player, "gui.btn.back")), e -> openMainMenu(player));
        gui.setButton(49, GuiHolder.createItem(Material.BARRIER, t(player, "gui.btn.close")), e -> player.closeInventory());

        player.openInventory(gui.getInventory());
    }

    public void openAdminPlayerMenu(final Player player, final Player target) {
        if (!hasAdminPermission(player)) {
            player.sendMessage(t(player, "prefix") + t(player, "gui.no_permission"));
            return;
        }
        final String lang = config.getLanguage(player);
        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.ADMIN_PLAYER, 54, t(player, "aplayer.title", target.getName()), 0, target.getName());
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        gui.setItem(4, GuiHolder.createPlayerHead(target, t(player, "players.item.name", target.getName()),
                Collections.singletonList(t(player, "players.item.world", DimensionUtil.getColoredDimensionName(target.getWorld(), lang)))));

        gui.setButton(10, GuiHolder.createItem(Material.CHEST, t(player, "aplayer.invsee.name"), t(player, "aplayer.invsee.lore", target.getName())),
                e -> runCmd(player, "invsee " + target.getName(), true));
        gui.setButton(11, GuiHolder.createItem(Material.ENDER_CHEST, t(player, "aplayer.echest.name"), t(player, "aplayer.echest.lore", target.getName())),
                e -> runCmd(player, "enderchest " + target.getName(), true));
        gui.setButton(12, GuiHolder.createItem(Material.ENDER_PEARL, t(player, "aplayer.tp.name"), t(player, "aplayer.tp.lore", target.getName())),
                e -> runCmd(player, "tp " + target.getName(), true));
        gui.setButton(13, GuiHolder.createItem(Material.ENDER_EYE, t(player, "aplayer.tphere.name"), t(player, "aplayer.tphere.lore", target.getName())),
                e -> runCmd(player, "tphere " + target.getName(), true));
        gui.setButton(14, GuiHolder.createItem(Material.GOLDEN_APPLE, t(player, "aplayer.heal.name"), t(player, "aplayer.heal.lore", target.getName())),
                e -> {
                    runCmd(player, "heal " + target.getName(), false);
                    runCmd(player, "feed " + target.getName(), false);
                });
        gui.setButton(15, GuiHolder.createItem(Material.FEATHER, t(player, "aplayer.fly.name"), t(player, "aplayer.fly.lore", target.getName())),
                e -> runCmd(player, "fly " + target.getName(), false));
        gui.setButton(16, GuiHolder.createItem(Material.TOTEM_OF_UNDYING, t(player, "aplayer.god.name"), t(player, "aplayer.god.lore", target.getName())),
                e -> runCmd(player, "god " + target.getName(), false));

        gui.setButton(28, GuiHolder.createItem(Material.GRASS_BLOCK, t(player, "aplayer.gm.survival")), e -> runCmd(player, "gamemode survival " + target.getName(), false));
        gui.setButton(29, GuiHolder.createItem(Material.DIAMOND_BLOCK, t(player, "aplayer.gm.creative")), e -> runCmd(player, "gamemode creative " + target.getName(), false));
        gui.setButton(30, GuiHolder.createItem(Material.GLASS, t(player, "aplayer.gm.spectator")), e -> runCmd(player, "gamemode spectator " + target.getName(), false));
        gui.setButton(32, GuiHolder.createItem(Material.PAPER, t(player, "aplayer.mute.name"), t(player, "aplayer.mute.lore", target.getName())),
                e -> runCmd(player, "mute " + target.getName(), false));

        gui.setButton(33, GuiHolder.createItem(Material.IRON_BOOTS, t(player, "aplayer.kick.name"), t(player, "aplayer.kick.lore", target.getName())), e -> {
            if (!e.isShiftClick()) {
                player.sendMessage(t(player, "prefix") + t(player, "aplayer.shift_required"));
                return;
            }
            runCmd(player, "kick " + target.getName(), true);
        });
        gui.setButton(34, GuiHolder.createItem(Material.TNT, t(player, "aplayer.ban.name"), t(player, "aplayer.ban.lore", target.getName())), e -> {
            if (!e.isShiftClick()) {
                player.sendMessage(t(player, "prefix") + t(player, "aplayer.shift_required"));
                return;
            }
            runCmd(player, "ban " + target.getName(), true);
        });

        gui.setButton(45, GuiHolder.createItem(Material.ARROW, t(player, "gui.btn.back_prev")), e -> openPlayersMenu(player, 0, true));
        gui.setButton(49, GuiHolder.createItem(Material.BARRIER, t(player, "gui.btn.close")), e -> player.closeInventory());

        player.openInventory(gui.getInventory());
    }

    public void openHelpMenu(final Player player, final int categoryIndex) {
        final int cat = Math.max(0, Math.min(categoryIndex, 3));
        final GuiHolder gui = new GuiHolder(GuiHolder.GuiType.HELP, 54, t(player, "help.title"), cat, null);
        gui.fillBorder(GuiHolder.createFiller(MINIMAL_BORDER));

        addHelpTab(gui, player, 1, 0, cat, Material.COMPASS, "help.cat.basics");
        addHelpTab(gui, player, 3, 1, cat, Material.GOLD_INGOT, "help.cat.economy");
        addHelpTab(gui, player, 5, 2, cat, Material.NAME_TAG, "help.cat.social");
        addHelpTab(gui, player, 7, 3, cat, Material.COMMAND_BLOCK, "help.cat.admin");

        final List<HelpEntry> entries = getHelpEntries(cat);
        for (int i = 0; i < entries.size() && i < CONTENT_SLOTS.length; i++) {
            final HelpEntry entry = entries.get(i);
            final String desc = t(player, entry.descKey);
            gui.setButton(CONTENT_SLOTS[i], GuiHolder.createItem(
                    entry.icon,
                    ChatColor.YELLOW + entry.command,
                    Arrays.asList(ChatColor.WHITE + desc, "", t(player, "help.cmd.click_hint")),
                    false
            ), e -> {
                player.closeInventory();
                player.sendMessage(t(player, "prefix") + t(player, "help.cmd.chat", entry.command, desc));
            });
        }

        gui.setButton(45, GuiHolder.createItem(Material.ARROW, t(player, "gui.btn.back")), e -> openMainMenu(player));
        gui.setButton(49, GuiHolder.createItem(Material.BARRIER, t(player, "gui.btn.close")), e -> player.closeInventory());

        player.openInventory(gui.getInventory());
    }

    private void addHelpTab(final GuiHolder gui, final Player player, final int slot, final int tabIndex, final int activeIndex, final Material icon, final String titleKey) {
        final boolean active = tabIndex == activeIndex;
        gui.setButton(slot, GuiHolder.createItem(
                icon,
                t(player, titleKey),
                Collections.singletonList(t(player, active ? "help.cat.active" : "help.cat.click")),
                active
        ), e -> openHelpMenu(player, tabIndex));
    }

    private List<HelpEntry> getHelpEntries(final int cat) {
        switch (cat) {
            case 0:
                return Arrays.asList(
                        new HelpEntry(Material.NETHER_STAR, "/essgui (/menu)", "help.desc.essgui"),
                        new HelpEntry(Material.WHITE_BED, "/sethome [name]", "help.desc.sethome"),
                        new HelpEntry(Material.OAK_DOOR, "/home [name]", "help.desc.home"),
                        new HelpEntry(Material.ENDER_PEARL, "/warp [name]", "help.desc.warp"),
                        new HelpEntry(Material.COMPASS, "/spawn", "help.desc.spawn"),
                        new HelpEntry(Material.RECOVERY_COMPASS, "/back", "help.desc.back"),
                        new HelpEntry(Material.ENDER_EYE, "/tpa <player>", "help.desc.tpa"),
                        new HelpEntry(Material.FEATHER, "/fly", "help.desc.fly"),
                        new HelpEntry(Material.GOLDEN_APPLE, "/heal & /feed", "help.desc.heal")
                );
            case 1:
                return Arrays.asList(
                        new HelpEntry(Material.SUNFLOWER, "/essgui daily", "help.desc.daily"),
                        new HelpEntry(Material.GOLD_INGOT, "/essgui pay <player> [amount]", "help.desc.pay"),
                        new HelpEntry(Material.EMERALD, "/essgui servermarket", "help.desc.market"),
                        new HelpEntry(Material.GOLD_BLOCK, "/essgui auction", "help.desc.auction"),
                        new HelpEntry(Material.DIAMOND, "/essgui auction sell <price>", "help.desc.auction_sell"),
                        new HelpEntry(Material.CLOCK, "/essgui auction bid <price>", "help.desc.auction_bid"),
                        new HelpEntry(Material.PAPER, "/bal & /baltop", "help.desc.balance"),
                        new HelpEntry(Material.CHEST, "/essgui kits", "help.desc.kit")
                );
            case 2:
                return Arrays.asList(
                        new HelpEntry(Material.NAME_TAG, "/essgui titles", "help.desc.titles"),
                        new HelpEntry(Material.WRITABLE_BOOK, "/msg <player> <msg>", "help.desc.msg"),
                        new HelpEntry(Material.FEATHER, "/r <msg>", "help.desc.reply"),
                        new HelpEntry(Material.CRAFTING_TABLE, "/wb & /ec", "help.desc.workbench"),
                        new HelpEntry(Material.BOOK, "/essgui lang [en|zh_CN]", "help.desc.lang")
                );
            case 3:
            default:
                return Arrays.asList(
                        new HelpEntry(Material.COMMAND_BLOCK, "/essgui admin", "help.desc.admin"),
                        new HelpEntry(Material.REDSTONE, "/essgui config <key> <value>", "help.desc.config"),
                        new HelpEntry(Material.EMERALD_BLOCK, "/essgui marketadmin ...", "help.desc.marketadmin"),
                        new HelpEntry(Material.NAME_TAG, "/essgui titleadmin ...", "help.desc.titleadmin"),
                        new HelpEntry(Material.REPEATER, "/essgui reload", "help.desc.essreload")
                );
        }
    }

    private void appendLore(final ItemStack item, final List<String> extraLines) {
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        final List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.addAll(extraLines);
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    private void addPaginationControls(final GuiHolder gui, final Player player, final int page, final int totalPages,
                                       final Runnable onPrev, final Runnable onNext, final Runnable onBack) {
        gui.setButton(45, GuiHolder.createItem(Material.ARROW, t(player, "gui.btn.back")), e -> onBack.run());
        if (page > 0) {
            gui.setButton(48, GuiHolder.createItem(Material.SPECTRAL_ARROW, t(player, "gui.btn.prev_page")), e -> onPrev.run());
        }
        if (gui.getInventory().getItem(49) == null || gui.getInventory().getItem(49).getType().name().endsWith("STAINED_GLASS_PANE")) {
            gui.setItem(49, GuiHolder.createItem(Material.PAPER, t(player, "gui.btn.page_info", page + 1, totalPages)));
        }
        if (page + 1 < totalPages) {
            gui.setButton(50, GuiHolder.createItem(Material.SPECTRAL_ARROW, t(player, "gui.btn.next_page")), e -> onNext.run());
        }
        gui.setButton(53, GuiHolder.createItem(Material.BARRIER, t(player, "gui.btn.close")), e -> player.closeInventory());
    }

    private static final class HelpEntry {
        final Material icon;
        final String command;
        final String descKey;

        HelpEntry(final Material icon, final String command, final String descKey) {
            this.icon = icon;
            this.command = command;
            this.descKey = descKey;
        }
    }
}
