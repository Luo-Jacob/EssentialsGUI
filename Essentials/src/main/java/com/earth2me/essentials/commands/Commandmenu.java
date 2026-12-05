package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.gui.AuctionManager;
import com.earth2me.essentials.gui.GuiConfig;
import com.earth2me.essentials.gui.GuiLang;
import com.earth2me.essentials.gui.GuiManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class Commandmenu extends EssentialsCommand {
    private static final List<String> SUBCOMMANDS = Arrays.asList(
            "homes", "warps", "kits", "players", "daily", "pay",
            "servermarket", "auction", "titles", "admin", "help", "lang",
            "config", "marketadmin", "titleadmin", "reload"
    );
    private static final List<String> LANGUAGES = Arrays.asList("en", "zh_CN");
    private static final List<String> AUCTION_SUBS = Arrays.asList("sell", "bid", "offer", "my", "claim");
    private static final List<String> CONFIG_KEYS = Arrays.asList("daily", "tax", "auctiondays", "auctionmax", "auctiontax");
    private static final List<String> MARKET_ADMIN_SUBS = Arrays.asList("addbuy", "addsell", "delbuy", "delsell");
    private static final List<String> TITLE_ADMIN_SUBS = Arrays.asList("add", "del");

    public Commandmenu() {
        super("menu");
    }

    @Override
    protected void run(final Server server, final User user, final String commandLabel, final String[] args) throws Exception {
        final GuiManager guiManager = getGuiManager();
        if (guiManager == null) {
            return;
        }
        final Player player = user.getBase();
        final GuiConfig config = guiManager.getConfig();
        final String lang = config.getLanguage(player);

        if (!config.isEnabled() && !guiManager.hasAdminPermission(player)) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "gui.disabled"));
            return;
        }

        if (args.length == 0) {
            guiManager.openMainMenu(player);
            return;
        }

        final String sub = args[0].toLowerCase(Locale.ENGLISH);
        switch (sub) {
            case "homes":
            case "home":
                guiManager.openHomesMenu(player, 0);
                break;
            case "warps":
            case "warp":
                guiManager.openWarpsMenu(player, 0);
                break;
            case "kits":
            case "kit":
                guiManager.openKitsMenu(player, 0);
                break;
            case "players":
            case "player":
            case "tpa":
                guiManager.openPlayersMenu(player, 0, false);
                break;
            case "daily":
            case "signin":
            case "checkin":
                guiManager.handleDailyCheckin(player);
                break;
            case "pay":
                handlePay(player, guiManager, lang, args);
                break;
            case "servermarket":
            case "market":
            case "shop":
                guiManager.openServerMarketMenu(player, false, 0);
                break;
            case "auction":
            case "ah":
                handleAuction(player, guiManager, lang, args);
                break;
            case "titles":
            case "title":
                guiManager.openTitlesMenu(player, 0);
                break;
            case "admin":
                if (!guiManager.hasAdminPermission(player)) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "gui.no_permission"));
                    return;
                }
                guiManager.openAdminMenu(player);
                break;
            case "help":
                guiManager.openHelpMenu(player, 0);
                break;
            case "lang":
            case "language":
                if (!config.isAllowPlayerLanguageSwitch() && !guiManager.hasAdminPermission(player)) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "gui.lang_switch_disabled"));
                    return;
                }
                final String nextLang;
                if (args.length >= 2) {
                    nextLang = GuiLang.normalizeLanguage(args[1]);
                    config.setPlayerLanguage(player, nextLang);
                } else {
                    nextLang = config.togglePlayerLanguage(player);
                }
                final String langDisplay = GuiLang.get(nextLang, "gui.lang_name");
                player.sendMessage(GuiLang.get(nextLang, "prefix") + GuiLang.get(nextLang, "gui.lang_switched", langDisplay));
                if (guiManager.getScoreboardManager() != null) {
                    guiManager.getScoreboardManager().updatePlayer(player);
                }
                break;
            case "config":
                handleOpConfig(player, guiManager, lang, args);
                break;
            case "marketadmin":
                handleMarketAdmin(player, guiManager, lang, args);
                break;
            case "titleadmin":
                handleTitleAdmin(player, guiManager, lang, args);
                break;
            case "reload":
                if (!guiManager.hasAdminPermission(player) && !user.isAuthorized("essentials.essentials")) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "gui.no_permission"));
                    return;
                }
                reloadAllGuiConfigs(guiManager);
                final String reloadedLang = config.getLanguage(player);
                player.sendMessage(GuiLang.get(reloadedLang, "prefix") + GuiLang.get(reloadedLang, "gui.reloaded"));
                break;
            default:
                guiManager.openMainMenu(player);
                break;
        }
    }

    private void handlePay(final Player player, final GuiManager guiManager, final String lang, final String[] args) {
        if (args.length < 2) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "pay.usage"));
            return;
        }
        final Player target = Bukkit.getPlayer(args[1]);
        if (target == null || !target.isOnline()) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "paction.offline", args[1]));
            return;
        }
        if (args.length == 2) {
            guiManager.openPayMenu(player, target);
            return;
        }
        try {
            final double amount = Double.parseDouble(args[2]);
            guiManager.executeTaxedPay(player, target, amount);
        } catch (final NumberFormatException e) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "pay.invalid_amount",
                    guiManager.getConfig().formatCoin(guiManager.getConfig().getPayMinAmount())));
        }
    }

    private void handleAuction(final Player player, final GuiManager guiManager, final String lang, final String[] args) {
        if (args.length == 1) {
            guiManager.openAuctionMenu(player, 0, 0);
            return;
        }
        final String action = args[1].toLowerCase(Locale.ENGLISH);
        switch (action) {
            case "my":
                guiManager.openAuctionMenu(player, 1, 0);
                break;
            case "claim":
                guiManager.openAuctionMenu(player, 2, 0);
                break;
            case "sell":
            case "bid":
                if (args.length < 3) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "auction.how.lore2"));
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "auction.how.lore3"));
                    return;
                }
                final double price;
                try {
                    price = Double.parseDouble(args[2]);
                } catch (final NumberFormatException e) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "pay.invalid_amount", "1"));
                    return;
                }
                final AuctionManager.ListingType type = "bid".equals(action)
                        ? AuctionManager.ListingType.BID
                        : AuctionManager.ListingType.BUY_NOW;
                final AuctionManager.ActionResult res = guiManager.getAuctionManager().createListingFromHand(player, type, price);
                if (res.isSuccess()) {
                    player.sendMessage(GuiLang.get(lang, "prefix")
                            + GuiLang.get(lang, "auction.listed", res.getCode(), guiManager.getConfig().formatCoin(res.getValue())));
                } else if ("no_item".equals(res.getCode())) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "auction.err.no_item"));
                } else if ("max_listings".equals(res.getCode())) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "auction.err.max", (int) res.getValue()));
                } else {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "pay.invalid_amount", "1"));
                }
                break;
            case "offer":
                if (args.length < 4) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "auction.bid_hint", "<id>", "10"));
                    return;
                }
                final double offerAmt;
                try {
                    offerAmt = Double.parseDouble(args[3]);
                } catch (final NumberFormatException e) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "pay.invalid_amount", "1"));
                    return;
                }
                final AuctionManager.ActionResult bidRes = guiManager.getAuctionManager().placeBid(player, args[2], offerAmt);
                guiManager.notifyAuctionResult(player, bidRes, false);
                if (guiManager.getScoreboardManager() != null) {
                    guiManager.getScoreboardManager().updatePlayer(player);
                }
                break;
            default:
                guiManager.openAuctionMenu(player, 0, 0);
                break;
        }
    }

    private void handleOpConfig(final Player player, final GuiManager guiManager, final String lang, final String[] args) {
        if (!guiManager.hasAdminPermission(player)) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "gui.no_permission"));
            return;
        }
        if (args.length < 3) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "config.usage"));
            return;
        }
        final String key = args[1].toLowerCase(Locale.ENGLISH);
        final GuiConfig cfg = guiManager.getConfig();
        try {
            final double val = Double.parseDouble(args[2]);
            if (Double.isNaN(val) || Double.isInfinite(val) || val < 0.0) {
                player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "config.usage"));
                return;
            }
            switch (key) {
                case "daily":
                    cfg.setDailyReward(val);
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "config.updated", "daily-reward", cfg.formatCoin(cfg.getDailyReward())));
                    break;
                case "tax":
                    final double rate = val > 1.0 ? (val / 100.0) : val;
                    cfg.setPayTaxRate(rate);
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "config.updated", "pay-tax-rate", (cfg.getPayTaxRate() * 100.0) + "%"));
                    break;
                case "auctiondays":
                    cfg.setAuctionDurationHours((int) Math.max(1, Math.round(val * 24.0)));
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "config.updated", "auction-duration-hours", cfg.getAuctionDurationHours() + "h"));
                    break;
                case "auctionmax":
                    cfg.setAuctionMaxListings((int) Math.max(1, Math.round(val)));
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "config.updated", "auction-max-listings", cfg.getAuctionMaxListings()));
                    break;
                case "auctiontax":
                    final double aRate = val > 1.0 ? (val / 100.0) : val;
                    cfg.setAuctionTaxRate(aRate);
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "config.updated", "auction-tax-rate", (cfg.getAuctionTaxRate() * 100.0) + "%"));
                    break;
                default:
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "config.usage"));
                    break;
            }
        } catch (final NumberFormatException e) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "config.usage"));
        }
    }

    private void handleMarketAdmin(final Player player, final GuiManager guiManager, final String lang, final String[] args) {
        if (!guiManager.hasAdminPermission(player)) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "gui.no_permission"));
            return;
        }
        if (args.length < 3) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "market.admin.usage"));
            return;
        }
        final String action = args[1].toLowerCase(Locale.ENGLISH);
        final String id = args[2];
        if ("delbuy".equals(action)) {
            guiManager.getMarketManager().removeBuyEntry(id);
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "market.admin.updated", "delbuy " + id));
            return;
        }
        if ("delsell".equals(action)) {
            guiManager.getMarketManager().removeSellEntry(id);
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "market.admin.updated", "delsell " + id));
            return;
        }
        if (args.length < 4 || (!"addbuy".equals(action) && !"addsell".equals(action))) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "market.admin.usage"));
            return;
        }
        final ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType() == Material.AIR) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "auction.err.no_item"));
            return;
        }
        try {
            final double price = Double.parseDouble(args[3]);
            if (Double.isNaN(price) || Double.isInfinite(price) || price <= 0.0) {
                player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "market.admin.usage"));
                return;
            }
            if ("addbuy".equals(action)) {
                guiManager.getMarketManager().addBuyEntry(id, hand, price);
            } else {
                guiManager.getMarketManager().addSellEntry(id, hand, price);
            }
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "market.admin.updated", action + " " + id + " (" + guiManager.getConfig().formatCoin(price) + ")"));
        } catch (final NumberFormatException e) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "market.admin.usage"));
        }
    }

    private void handleTitleAdmin(final Player player, final GuiManager guiManager, final String lang, final String[] args) {
        if (!guiManager.hasAdminPermission(player)) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "gui.no_permission"));
            return;
        }
        if (args.length < 3) {
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "titles.admin.usage"));
            return;
        }
        final String action = args[1].toLowerCase(Locale.ENGLISH);
        final String id = args[2];
        if ("del".equals(action)) {
            guiManager.getTitleManager().removeTitle(id);
            player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "titles.admin.deleted", id));
            return;
        }
        if ("add".equals(action) && args.length >= 5) {
            try {
                final double price = Double.parseDouble(args[3]);
                if (Double.isNaN(price) || Double.isInfinite(price) || price < 0.0) {
                    player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "titles.admin.usage"));
                    return;
                }
                final String display = getFinalArg(args, 4);
                guiManager.getTitleManager().addOrUpdateTitle(id, display, price, "", Material.NAME_TAG);
                player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "titles.admin.updated", id));
            } catch (final NumberFormatException e) {
                player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "titles.admin.usage"));
            }
            return;
        }
        player.sendMessage(GuiLang.get(lang, "prefix") + GuiLang.get(lang, "titles.admin.usage"));
    }

    private void reloadAllGuiConfigs(final GuiManager guiManager) {
        guiManager.getConfig().reloadConfig();
        guiManager.getDailyCheckin().load();
        guiManager.getTitleManager().reloadConfig();
        guiManager.getMarketManager().reloadConfig();
        guiManager.getAuctionManager().load();
        if (guiManager.getScoreboardManager() != null) {
            guiManager.getScoreboardManager().updateAll();
        }
    }

    @Override
    protected void run(final Server server, final CommandSource sender, final String commandLabel, final String[] args) throws Exception {
        final GuiManager guiManager = getGuiManager();
        if (guiManager != null && args.length > 0 && "reload".equalsIgnoreCase(args[0])) {
            reloadAllGuiConfigs(guiManager);
            sender.sendMessage(GuiLang.get(guiManager.getConfig().getDefaultLanguage(), "gui.reloaded"));
            return;
        }
        throw new PlayerNotFoundException();
    }

    @Override
    protected List<String> getTabCompleteOptions(final Server server, final User user, final String commandLabel, final String[] args) {
        if (args.length == 1) {
            return SUBCOMMANDS;
        }
        final String sub = args[0].toLowerCase(Locale.ENGLISH);
        if (args.length == 2) {
            if ("lang".equals(sub) || "language".equals(sub)) {
                return LANGUAGES;
            }
            if ("pay".equals(sub)) {
                final List<String> names = new ArrayList<>();
                for (final Player p : Bukkit.getOnlinePlayers()) {
                    names.add(p.getName());
                }
                return names;
            }
            if ("auction".equals(sub) || "ah".equals(sub)) {
                return AUCTION_SUBS;
            }
            if ("config".equals(sub)) {
                return CONFIG_KEYS;
            }
            if ("marketadmin".equals(sub)) {
                return MARKET_ADMIN_SUBS;
            }
            if ("titleadmin".equals(sub)) {
                return TITLE_ADMIN_SUBS;
            }
        }
        return Collections.emptyList();
    }

    private GuiManager getGuiManager() {
        if (ess instanceof Essentials) {
            return ((Essentials) ess).getGuiManager();
        }
        return null;
    }
}
