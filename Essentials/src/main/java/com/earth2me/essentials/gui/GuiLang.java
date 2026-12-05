package com.earth2me.essentials.gui;

import org.bukkit.ChatColor;

import java.text.MessageFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class GuiLang {
    public static final String LANG_EN = "en";
    public static final String LANG_ZH_CN = "zh_CN";

    private static final Map<String, String> EN = new HashMap<>();
    private static final Map<String, String> ZH_CN = new HashMap<>();

    static {
        // Common
        put("prefix", "&8[&6EssentialsGUI&8] &r", "&8[&6EssentialsGUI&8] &r");
        put("gui.disabled", "&cEssentialsGUI is currently disabled in gui.yml.", "&cEssentialsGUI 当前已在 gui.yml 中禁用。");
        put("gui.no_permission", "&cYou do not have permission to use this feature.", "&c你没有权限使用此功能。");
        put("gui.reloaded", "&aEssentialsGUI configs reloaded!", "&aEssentialsGUI 所有配置已重新加载！");
        put("gui.lang_switched", "&aLanguage switched to &e{0}&a.", "&a语言已切换为 &e{0}&a。");
        put("gui.lang_switch_disabled", "&cPer-player language switching is disabled.", "&c服务器已禁止玩家单独切换语言。");
        put("gui.lang_name", "English", "简体中文");
        put("gui.btn.back", "&7« &fMain Menu", "&7« &f返回主菜单");
        put("gui.btn.back_prev", "&7« &fBack", "&7« &f返回上一页");
        put("gui.btn.close", "&c✕ &7Close", "&c✕ &7关闭");
        put("gui.btn.prev_page", "&e◀ &7Previous", "&e◀ &7上一页");
        put("gui.btn.next_page", "&7Next &e▶", "&7下一页 &e▶");
        put("gui.btn.page_info", "&7Page &f{0}&8/&f{1}", "&7第 &f{0}&8/&f{1} &7页");
        put("gui.status.on", "&aON", "&a开启");
        put("gui.status.off", "&7OFF", "&7关闭");

        // Scoreboard
        put("sb.player", "&7Player: &f{0}", "&7玩家: &f{0}");
        put("sb.coins", "&7Coins: &6{0}", "&7金币: &6{0}");
        put("sb.ping", "&7Ping: {0}", "&7延迟: {0}");
        put("sb.dimension", "&7World: {0}", "&7维度: {0}");

        // Main Menu (Minimalist)
        put("main.title", "&8✦ &6EssentialsGUI &8✦", "&8✦ &6EssentialsGUI 主菜单 &8✦");
        put("main.profile.name", "&f&l{0}", "&f&l{0}");
        put("main.profile.balance", "&7Coins: &6{0}", "&7金币: &6{0}");
        put("main.profile.title", "&7Title: {0}", "&7称号: {0}");
        put("main.profile.title_none", "&8None", "&8未佩戴");
        put("main.profile.world", "&7Dimension: {0}", "&7维度: {0}");
        put("main.profile.homes", "&7Homes: &f{0}", "&7家数量: &f{0}");
        put("main.profile.fly", "&7Fly: {0}  &8|  &7God: {1}", "&7飞行: {0}  &8|  &7无敌: {1}");

        put("main.homes.name", "&bHomes", "&b我的家");
        put("main.homes.lore1", "&7Teleport & manage homes.", "&7查看、传送与管理你的家。");
        put("main.homes.lore2", "&8Click to open", "&8点击打开");

        put("main.warps.name", "&dWarps", "&d服务器地标");
        put("main.warps.lore1", "&7Browse server warps.", "&7浏览并传送至公共地标。");
        put("main.warps.lore2", "&8Click to open", "&8点击打开");

        put("main.market.name", "&aServer Market", "&a服务器商店");
        put("main.market.lore1", "&7Buy items & sell goods to server.", "&7向服务器购买物品或出售收购品。");
        put("main.market.lore2", "&8/essgui servermarket", "&8/essgui servermarket");

        put("main.auction.name", "&6Auction House", "&6玩家拍卖行");
        put("main.auction.lore1", "&7Buy-now & bid on player items.", "&7浏览竞拍或一口价购买玩家物品。");
        put("main.auction.lore2", "&8/essgui auction", "&8/essgui auction");

        put("main.titles.name", "&eTitles", "&e称号商店");
        put("main.titles.lore1", "&7Purchase & equip chat titles.", "&7使用 coin 购买并佩戴个性称号。");
        put("main.titles.lore2", "&8/essgui titles", "&8/essgui titles");

        put("main.daily.name", "&aDaily Check-in", "&a每日签到");
        put("main.daily.ready", "&a✔ Ready! Reward: &6{0}", "&a✔ 可签到！今日奖励: &6{0}");
        put("main.daily.claimed", "&7Already claimed today.", "&7今日已完成签到。");
        put("main.daily.streak", "&7Streak: &f{0} days", "&7连续签到: &f{0} 天");

        put("main.kits.name", "&6Kits", "&6礼包中心");
        put("main.kits.lore1", "&7Claim & preview kits.", "&7领取礼包并预览内容。");

        put("main.players.name", "&aPlayers & Pay", "&a在线玩家与转账");
        put("main.players.lore1", "&7TPA, message & pay ({0} online).", "&7传送、私聊与转账（在线 {0} 人）。");

        put("main.spawn.name", "&fSpawn", "&f出生点");
        put("main.spawn.lore", "&7Teleport to spawn.", "&7传送回出生点。");
        put("main.back.name", "&fBack", "&f返回");
        put("main.back.lore", "&7Return to last location.", "&7返回上次位置。");
        put("main.tpr.name", "&fRandom TP", "&f随机传送");
        put("main.tpr.lore", "&7Explore the wild.", "&7随机传送到野外。");
        put("main.enderchest.name", "&fEnder Chest", "&f末影箱");
        put("main.enderchest.lore", "&7Open portable ender chest.", "&7随身打开末影箱。");
        put("main.workbench.name", "&fWorkbench", "&f工作台");
        put("main.workbench.lore", "&7Open portable crafting table.", "&7随身打开工作台。");
        put("main.heal.name", "&cHeal & Feed", "&c回血回饱食");
        put("main.heal.lore", "&7Free full health & hunger.", "&7免费恢复满血与满饱食度。");
        put("main.fly.name", "&bToggle Fly", "&b自由飞行");
        put("main.fly.lore", "&7Status: {0}", "&7当前状态: {0}");
        put("main.god.name", "&eGod Mode", "&e无敌模式");
        put("main.god.lore", "&7Status: {0}", "&7当前状态: {0}");
        put("main.admin.name", "&cAdmin Panel", "&c管理员面板");
        put("main.admin.lore1", "&7World, players & economy config.", "&7世界控制、玩家管理与经济配置。");
        put("main.help.name", "&eHelp", "&e帮助中心");
        put("main.help.lore1", "&7Command list & usage guide.", "&7查看全部指令分类与用法。");
        put("main.lang.name", "&3Language / 语言", "&3语言 / Language");
        put("main.lang.lore1", "&7Current: &f{0}", "&7当前: &f{0}");
        put("main.lang.lore2", "&8Click to switch", "&8点击切换中英文");

        // Free Utilities feedback
        put("util.fly_on", "&aFlight mode enabled.", "&a已开启飞行模式。");
        put("util.fly_off", "&7Flight mode disabled.", "&7已关闭飞行模式。");
        put("util.healed", "&aHealth and hunger fully restored!", "&a生命值与饱食度已完全恢复！");

        // Daily Check-in
        put("daily.claimed_ok", "&aDaily check-in complete! You received &6{0} &7(Streak: &f{1}d&7).", "&a每日签到成功！获得 &6{0} &7（已连续签到 &f{1} &7天）。");
        put("daily.already", "&eYou have already claimed today's check-in reward!", "&e你今天已经签到过了，明天再来吧！");
        put("daily.disabled", "&cDaily check-in is currently disabled.", "&c每日签到功能当前已关闭。");

        // Taxed Pay
        put("pay.title", "&8✦ &6Pay: &f{0}", "&8✦ &6转账给: &f{0}");
        put("pay.tax_info", "&7Transfer Tax: &e{0}%", "&7当前转账税率: &e{0}%");
        put("pay.btn.name", "&6Send {0}", "&6转账 {0}");
        put("pay.btn.lore", "&7Recipient gets: &a{0} &8(Tax: {1})", "&7对方实收: &a{0} &8（税费: {1}）");
        put("pay.usage", "&eUsage: &f/essgui pay <player> [amount]", "&e用法：&f/essgui pay <玩家名> [金额]");
        put("pay.self", "&cYou cannot pay yourself.", "&c不能给自己转账。");
        put("pay.invalid_amount", "&cInvalid amount. Minimum is &6{0}&c.", "&c金额无效，最低转账额度为 &6{0}&c。");
        put("pay.no_money", "&cInsufficient coins! You need &6{0}&c.", "&c金币不足！你需要 &6{0}&c。");
        put("pay.sent", "&aPaid &f{0} &6{1} &7(Tax: &e{2}&7, Net: &a{3}&7).", "&a已向 &f{0} &a转账 &6{1} &7（扣税: &e{2}&7，对方实收: &a{3}&7）。");
        put("pay.received", "&aYou received &6{0} &afrom &f{1}&a!", "&a你收到了来自 &f{1} &a的转账 &6{0}&a！");

        // Server Market
        put("market.buy.title", "&8✦ &aServer Market &8| &fBuy", "&8✦ &a服务器商店 &8| &f购买");
        put("market.sell.title", "&8✦ &6Server Market &8| &fSell", "&8✦ &6服务器商店 &8| &f收购");
        put("market.tab.buy", "&aBuy from Server", "&a服务器出售（购买）");
        put("market.tab.sell", "&6Sell to Server", "&6服务器收购（出售）");
        put("market.tab.active", "&a● Active", "&a● 当前页面");
        put("market.tab.click", "&7Click to switch", "&7点击切换");
        put("market.balance", "&6Your Coins: &f{0}", "&6当前金币: &f{0}");
        put("market.buy.price", "&7Price: &6{0} &8(x{1})", "&7价格: &6{0} &8（数量 x{1}）");
        put("market.buy.left", "&aLeft-Click: &7Buy x{0}", "&a左键: &7购买 x{0}");
        put("market.buy.shift", "&bShift-Click: &7Buy x{0} &8({1})", "&bShift+左键: &7购买 x{0} &8（{1}）");
        put("market.sell.price", "&7Payout: &6{0} &8(per {1})", "&7收购价: &6{0} &8（每 {1} 个）");
        put("market.sell.left", "&aLeft-Click: &7Sell x{0}", "&a左键: &7出售 x{0}");
        put("market.sell.shift", "&bShift-Click: &7Sell ALL matching", "&bShift+左键: &7出售背包中全部同类物品");
        put("market.bought", "&aPurchased &fx{0} &afor &6{1}&a.", "&a成功购买 &fx{0} &a件物品，花费 &6{1}&a。");
        put("market.sold", "&aSold &fx{0} &aitems for &6{1}&a!", "&a成功出售 &fx{0} &a件物品，获得 &6{1}&a！");
        put("market.no_money", "&cNot enough coins! Need &6{0}&c.", "&c金币不足！需要 &6{0}&c。");
        put("market.no_items", "&cYou don't have enough matching items to sell.", "&c你背包里没有足够数量的对应物品。");
        put("market.inv_full", "&cYour inventory is full!", "&c你的背包已满！");
        put("market.empty", "&7No items configured yet.", "&7暂未配置商品。");
        put("market.admin.updated", "&aServer Market updated: &f{0}", "&a服务器商店已更新：&f{0}");
        put("market.admin.usage", "&eUsage: &f/essgui marketadmin <addbuy|addsell|delbuy|delsell> <id> [price]", "&e用法：&f/essgui marketadmin <addbuy|addsell|delbuy|delsell> <ID> [价格]");

        // Auction House
        put("auction.browse.title", "&8✦ &6Auction House &7({0})", "&8✦ &6玩家拍卖行 &7({0})");
        put("auction.my.title", "&8✦ &eMy Listings &7({0}/{1})", "&8✦ &e我的上架 &7({0}/{1})");
        put("auction.claim.title", "&8✦ &bClaim Box &7({0})", "&8✦ &b待领取仓库 &7({0})");
        put("auction.tab.browse", "&6Browse All", "&6浏览拍卖行");
        put("auction.tab.my", "&eMy Listings &7({0}/{1})", "&e我的上架 &7({0}/{1})");
        put("auction.tab.claim", "&bClaim Box &7({0})", "&b待领取仓库 &7({0})");
        put("auction.how.name", "&fHow to List", "&f如何上架物品");
        put("auction.how.lore1", "&7Hold any item in your hand:", "&7手持任意物品输入指令：");
        put("auction.how.lore2", "&a/essgui auction sell <price> &8(Buy-Now)", "&a/essgui auction sell <价格> &8（一口价）");
        put("auction.how.lore3", "&6/essgui auction bid <price> &8(Auction)", "&6/essgui auction bid <起拍价> &8（竞拍）");
        put("auction.how.lore4", "&7Max: &f{0} items &8| &7Duration: &f{1}h", "&7上限: &f{0} 件 &8| &7时长: &f{1} 小时");
        put("auction.mode.buynow", "&a[Buy-Now]", "&a[一口价]");
        put("auction.mode.bid", "&6[Auction]", "&6[竞拍]");
        put("auction.lore.seller", "&7Seller: &f{0}", "&7卖家: &f{0}");
        put("auction.lore.price", "&7Price: &6{0}", "&7一口价: &6{0}");
        put("auction.lore.start_price", "&7Start Price: &6{0}", "&7起拍价: &6{0}");
        put("auction.lore.current_bid", "&7Current Bid: &6{0} &8by &f{1}", "&7当前最高价: &6{0} &8（出价人: &f{1}&8）");
        put("auction.lore.no_bids", "&7Current Bid: &8No bids yet", "&7当前出价: &8暂无出价");
        put("auction.lore.next_bid", "&7Next Min Bid: &e{0}", "&7最低加价至: &e{0}");
        put("auction.lore.expires", "&7Time Left: &f{0}", "&7剩余时间: &f{0}");
        put("auction.lore.click_buy", "&aLeft-Click: &7Buy Now", "&a左键: &7立即购买");
        put("auction.lore.click_bid", "&6Left-Click: &7Bid &e{0} &8(Prepaid)", "&6左键: &7预付出价 &e{0}");
        put("auction.lore.right_bid", "&bRight-Click: &7Custom bid command", "&b右键: &7获取自定义出价指令");
        put("auction.lore.cancel", "&cShift + Right-Click: &7Cancel listing", "&cShift+右键: &7下架并退回仓库");
        put("auction.lore.admin_cancel", "&cShift + Right-Click: &7[Admin] Force cancel", "&cShift+右键: &7[管理员] 强制下架并退款");
        put("auction.claim.lore1", "&7Reason: &f{0}", "&7来源: &f{0}");
        put("auction.claim.lore2", "&aClick to claim into inventory", "&a点击领取到背包");
        put("auction.empty", "&7No items here right now.", "&7当前列表为空。");
        put("auction.listed", "&aListed item (&f#{0}&a) for &6{1}&a!", "&a物品上架成功（编号 &f#{0}&a），价格 &6{1}&a！");
        put("auction.bought", "&aPurchase successful! Paid &6{0}&a.", "&a购买成功！花费 &6{0}&a。");
        put("auction.bid_ok", "&aBid placed for &6{0}&a! Coins held in escrow.", "&a出价成功！已预付托管 &6{0}&a。");
        put("auction.bid_hint", "&eCustom bid: &f/essgui auction offer {0} <amount> &7(Min: &6{1}&7)", "&e自定义出价：&f/essgui auction offer {0} <金额> &7（最低: &6{1}&7）");
        put("auction.outbid_refund", "&eYou were outbid by &f{0}&e! Refunded &6{1}&e.", "&e你的竞拍被 &f{0} &e顶掉了，已自动退还 &6{1}&e！");
        put("auction.cancelled_refund", "&eAn auction you bid on was cancelled. Refunded &6{0}&e.", "&e你竞拍的物品已被管理员下架，已退还 &6{0}&e。");
        put("auction.sold_notify", "&aYour auction item was bought by &f{0} &afor &6{1}&a!", "&a你的拍卖物品已被 &f{0} &a拍得，到账 &6{1}&a！");
        put("auction.won_notify", "&aYou won an auction (&6{0}&a)! Claim your item in &f/essgui auction claim&a.", "&a恭喜竞拍成功（&6{0}&a）！请打开 &f/essgui auction claim &a领取物品。");
        put("auction.expired_notify", "&eOne of your auction listings expired. Reclaim it in &f/essgui auction claim&e.", "&e你有拍卖物品已到期流拍，请在 &f/essgui auction claim &e领回。");
        put("auction.claimed", "&aItem claimed from your Claim Box!", "&a已从待领取仓库取出物品！");
        put("auction.cancelled_ok", "&aListing cancelled! Item returned to Claim Box.", "&a已下架！物品已退回至待领取仓库。");
        put("auction.err.no_item", "&cHold the item you want to list in your main hand.", "&c请先将要上架的物品拿在主手上。");
        put("auction.err.max", "&cYou reached the maximum of &f{0} &cactive listings.", "&c你已达到同时上架上限（最多 &f{0} &c件）。");
        put("auction.err.own", "&cYou cannot buy or bid on your own listing.", "&c不能购买或竞拍自己上架的物品。");
        put("auction.err.already_highest", "&eYou are already the highest bidder!", "&e你当前已经是最高出价者了！");
        put("auction.err.bid_low", "&cBid too low! Minimum bid is &6{0}&c.", "&c出价过低！最低出价为 &6{0}&c。");
        put("auction.err.has_bids", "&cCannot cancel an auction that already has bids.", "&c已有玩家出价的拍卖无法自行下架。");
        put("auction.err.not_found", "&cThis listing is no longer available.", "&c该商品已售出或下架。");

        // Titles
        put("titles.title", "&8✦ &eTitles Shop &7({0})", "&8✦ &e称号商店 &7({0})");
        put("titles.equipped", "&a✔ Equipped", "&a✔ 当前佩戴中");
        put("titles.owned", "&bOwned &8- &7Click to equip", "&b已拥有 &8- &7点击佩戴");
        put("titles.unowned", "&7Price: &6{0} &8- &aClick to buy", "&7价格: &6{0} &8- &a点击购买");
        put("titles.click_unequip", "&7Click to unequip", "&7点击卸下称号");
        put("titles.unequip_btn", "&7Unequip Current Title", "&7卸下当前称号");
        put("titles.bought", "&aPurchased and equipped title {0}&a!", "&a成功购买并佩戴称号 {0}&a！");
        put("titles.equipped_msg", "&aEquipped title {0}&a!", "&a已佩戴称号 {0}&a！");
        put("titles.unequipped_msg", "&7Title unequipped.", "&7已卸下当前称号。");
        put("titles.admin.usage", "&eUsage: &f/essgui titleadmin <add|del> <id> [price] [display...]", "&e用法：&f/essgui titleadmin <add|del> <ID> [价格] [显示文本...]");
        put("titles.admin.updated", "&aTitle &f{0} &asaved!", "&a称号 &f{0} &a已保存！");
        put("titles.admin.deleted", "&aTitle &f{0} &adeleted!", "&a称号 &f{0} &a已删除！");

        // OP Config
        put("config.usage", "&eUsage: &f/essgui config <daily|tax|auctiondays|auctionmax|auctiontax> <value>", "&e用法：&f/essgui config <daily|tax|auctiondays|auctionmax|auctiontax> <数值>");
        put("config.updated", "&aUpdated &f{0} &ato &e{1}&a!", "&a已将 &f{0} &a设置为 &e{1}&a！");

        // Homes GUI
        put("homes.title", "&8✦ &bHomes &7({0})", "&8✦ &b我的家 &7({0})");
        put("homes.empty.name", "&7No Homes", "&7暂无家");
        put("homes.empty.lore", "&7Use /sethome <name> or click below.", "&7使用 /sethome <名称> 或点击下方按钮。");
        put("homes.item.name", "&b{0}", "&b{0}");
        put("homes.item.world", "&7World: &f{0}", "&7世界: &f{0}");
        put("homes.item.coords", "&7Coords: &f{0}, {1}, {2}", "&7坐标: &f{0}, {1}, {2}");
        put("homes.item.left", "&aLeft-Click: &7Teleport", "&a左键: &7传送");
        put("homes.item.right", "&cShift + Right-Click: &7Delete", "&cShift+右键: &7删除");
        put("homes.sethome.name", "&a+ Set Home Here", "&a+ 在此设置新家");
        put("homes.sethome.lore1", "&7Saves at your current location (&f{0}&7).", "&7在当前位置保存为 &f{0}&7。");

        // Warps GUI
        put("warps.title", "&8✦ &dWarps &7({0})", "&8✦ &d服务器地标 &7({0})");
        put("warps.empty.name", "&7No Warps", "&7暂无地标");
        put("warps.empty.lore", "&7No accessible warps set.", "&7暂无你有权限访问的地标。");
        put("warps.item.name", "&d{0}", "&d{0}");
        put("warps.item.world", "&7World: &f{0}", "&7世界: &f{0}");
        put("warps.item.coords", "&7Coords: &f{0}, {1}, {2}", "&7坐标: &f{0}, {1}, {2}");
        put("warps.item.left", "&aLeft-Click: &7Teleport", "&a左键: &7传送");
        put("warps.item.admin_del", "&cShift + Right-Click: &7Delete", "&cShift+右键: &7删除");

        // Kits GUI
        put("kits.title", "&8✦ &6Kits &7({0})", "&8✦ &6礼包中心 &7({0})");
        put("kits.empty.name", "&7No Kits", "&7暂无礼包");
        put("kits.empty.lore", "&7No accessible kits.", "&7当前没有可领取的礼包。");
        put("kits.item.name", "&6{0}", "&6{0}");
        put("kits.status.ready", "&a✔ Ready to claim", "&a✔ 可领取");
        put("kits.status.once", "&cAlready claimed (One-time)", "&c已领取（限领一次）");
        put("kits.status.cooldown", "&7Cooldown: &e{0}", "&7冷却: &e{0}");
        put("kits.item.left", "&aLeft-Click: &7Claim", "&a左键: &7领取");
        put("kits.item.right", "&bRight-Click: &7Preview", "&b右键: &7预览");
        put("kits.preview.title", "&8✦ &6Kit Preview: &f{0}", "&8✦ &6礼包预览: &f{0}");
        put("kits.preview.claim", "&aClaim Kit: {0}", "&a领取礼包: {0}");
        put("kits.preview.claim_lore", "&7Click to claim now.", "&7点击立即领取。");
        put("kits.preview.command", "&dCommand Reward", "&d指令奖励");
        put("kits.preview.money", "&6Coin Reward: {0}", "&6金币奖励: {0}");

        // Players & Player Actions
        put("players.title", "&8✦ &aOnline Players &7({0})", "&8✦ &a在线玩家 &7({0})");
        put("players.admin_title", "&8✦ &cManage Players &7({0})", "&8✦ &c管理玩家 &7({0})");
        put("players.item.name", "&f{0}", "&f{0}");
        put("players.item.world", "&7Dimension: {0}", "&7维度: {0}");
        put("players.item.health", "&7Health: &c{0}&7/&c{1}", "&7生命: &c{0}&7/&c{1}");
        put("players.item.click", "&8Click for actions", "&8点击互动");
        put("players.item.admin_click", "&cClick to manage", "&c点击管理");

        put("paction.title", "&8✦ &aPlayer: &f{0}", "&8✦ &a玩家: &f{0}");
        put("paction.tpa.name", "&bTPA", "&b请求传送 (TPA)");
        put("paction.tpa.lore", "&7Request to teleport to {0}.", "&7请求传送到 {0} 身边。");
        put("paction.tpahere.name", "&dTPAHere", "&d邀请传送 (TPAHere)");
        put("paction.tpahere.lore", "&7Invite {0} to your location.", "&7邀请 {0} 传送过来。");
        put("paction.msg.name", "&ePrivate Message", "&e私聊");
        put("paction.msg.lore", "&7Show /msg hint in chat.", "&7在聊天框提示私聊指令。");
        put("paction.msg.chat_hint", "&eType: &f/msg {0} <message>", "&e输入：&f/msg {0} <消息>");
        put("paction.pay_menu.name", "&6Pay Coins", "&6转账金币");
        put("paction.pay_menu.lore", "&7Open taxed transfer menu.", "&7打开转账界面（含税率显示）。");
        put("paction.admin.name", "&cAdmin Manage", "&c管理员管理");
        put("paction.admin.lore", "&7Open admin player panel.", "&7打开玩家管理面板。");
        put("paction.offline", "&cPlayer {0} is offline.", "&c玩家 {0} 已离线。");

        // Admin Panel
        put("admin.title", "&8✦ &cAdmin Panel &8✦", "&8✦ &c管理员控制面板 &8✦");
        put("admin.time.day", "&eTime: Day", "&e时间: 白天");
        put("admin.time.noon", "&6Time: Noon", "&6时间: 正午");
        put("admin.time.sunset", "&cTime: Sunset", "&c时间: 黄昏");
        put("admin.time.night", "&9Time: Night", "&9时间: 夜晚");
        put("admin.weather.clear", "&bWeather: Clear", "&b天气: 晴天");
        put("admin.weather.rain", "&3Weather: Rain", "&3天气: 下雨");
        put("admin.weather.storm", "&8Weather: Thunder", "&8天气: 雷暴");
        put("admin.players.name", "&cManage Players", "&c管理在线玩家");
        put("admin.players.lore", "&7Invsee, gamemode, mute, kick & ban.", "&7背包、模式、禁言、踢出与封禁。");
        put("admin.vanish.name", "&7Vanish", "&7隐身模式");
        put("admin.vanish.lore", "&7Status: {0}", "&7状态: {0}");
        put("admin.reload.name", "&aReload Configs", "&a重载全部配置");
        put("admin.reload.lore", "&7Reloads EssentialsGUI, market & titles.", "&7重载 gui.yml、商店与称号配置。");
        put("admin.gm.survival", "&aSurvival", "&a生存模式");
        put("admin.gm.creative", "&bCreative", "&b创造模式");
        put("admin.gm.spectator", "&7Spectator", "&7旁观模式");
        put("admin.econ.name", "&6Economy & Auction Settings", "&6经济与拍卖行配置");
        put("admin.econ.lore1", "&7Daily Reward: &6{0}", "&7每日签到: &6{0}");
        put("admin.econ.lore2", "&7Pay Tax: &e{0}%  &8|  &7Auction Max: &f{1}", "&7转账税率: &e{0}%  &8|  &7拍卖上限: &f{1}");
        put("admin.econ.lore3", "&7Auction Duration: &f{0}h", "&7拍卖时长: &f{0} 小时");
        put("admin.econ.lore4", "&8Click for /essgui config commands", "&8点击查看 OP 配置指令");

        // Admin Player Management
        put("aplayer.title", "&8✦ &cManage: &f{0}", "&8✦ &c管理: &f{0}");
        put("aplayer.invsee.name", "&6Inspect Inventory", "&6查看背包");
        put("aplayer.invsee.lore", "&7Open {0}'s inventory.", "&7打开 {0} 的背包。");
        put("aplayer.echest.name", "&5Inspect Ender Chest", "&5查看末影箱");
        put("aplayer.echest.lore", "&7Open {0}'s ender chest.", "&7打开 {0} 的末影箱。");
        put("aplayer.tp.name", "&bTP to Player", "&b传送过去");
        put("aplayer.tp.lore", "&7/tp {0}", "&7/tp {0}");
        put("aplayer.tphere.name", "&dTP Here", "&d传送过来");
        put("aplayer.tphere.lore", "&7/tphere {0}", "&7/tphere {0}");
        put("aplayer.heal.name", "&cHeal & Feed", "&c回血回饱食");
        put("aplayer.heal.lore", "&7Restore {0}.", "&7恢复 {0} 的状态。");
        put("aplayer.fly.name", "&fToggle Fly", "&f切换飞行");
        put("aplayer.fly.lore", "&7/fly {0}", "&7/fly {0}");
        put("aplayer.god.name", "&eToggle God", "&e切换无敌");
        put("aplayer.god.lore", "&7/god {0}", "&7/god {0}");
        put("aplayer.gm.survival", "&aSurvival", "&a设为生存");
        put("aplayer.gm.creative", "&bCreative", "&b设为创造");
        put("aplayer.gm.spectator", "&7Spectator", "&7设为旁观");
        put("aplayer.mute.name", "&6Toggle Mute", "&6禁言/解禁");
        put("aplayer.mute.lore", "&7/mute {0}", "&7/mute {0}");
        put("aplayer.kick.name", "&cKick", "&c踢出玩家");
        put("aplayer.kick.lore", "&7Shift + Click to kick {0}.", "&7Shift+点击 踢出 {0}。");
        put("aplayer.ban.name", "&4Ban", "&4封禁玩家");
        put("aplayer.ban.lore", "&7Shift + Click to ban {0}.", "&7Shift+点击 封禁 {0}。");
        put("aplayer.shift_required", "&eHold Shift + Click to confirm.", "&e请按住 Shift 点击以确认。");

        // Help GUI
        put("help.title", "&8✦ &eHelp & Commands &8✦", "&8✦ &e帮助与指令 &8✦");
        put("help.cat.basics", "&bBasics & TP", "&b基础与传送");
        put("help.cat.economy", "&6Coin, Market & Auction", "&6货币/商店/拍卖行");
        put("help.cat.social", "&dTitles & Social", "&d称号与社交");
        put("help.cat.admin", "&cAdmin & OP Config", "&c管理员与配置");
        put("help.cat.active", "&a● Viewing", "&a● 当前分类");
        put("help.cat.click", "&7Click to view", "&7点击查看");
        put("help.cmd.click_hint", "&8Click to print in chat", "&8点击在聊天框显示");
        put("help.cmd.chat", "&6{0} &8- &f{1}", "&6{0} &8- &f{1}");

        put("help.desc.essgui", "Open the EssentialsGUI main menu (/essgui or /menu)", "打开 EssentialsGUI 主菜单（/essgui 或 /menu）");
        put("help.desc.sethome", "Save current location as a home (/sethome [name])", "保存当前位置为家（/sethome [名称]）");
        put("help.desc.home", "Teleport to a saved home (/home [name])", "传送到已保存的家（/home [名称]）");
        put("help.desc.warp", "Teleport to a server warp (/warp [name])", "传送到服务器地标（/warp [名称]）");
        put("help.desc.spawn", "Teleport to server spawn (/spawn)", "传送回出生点（/spawn）");
        put("help.desc.back", "Return to previous location (/back)", "返回上次位置（/back）");
        put("help.desc.tpa", "Request teleport to another player (/tpa <player>)", "请求传送到玩家身边（/tpa <玩家>）");
        put("help.desc.fly", "Free flight toggle for all players (/fly)", "所有玩家可自由开关飞行（/fly）");
        put("help.desc.heal", "Free health & hunger restore (/heal, /feed)", "免费恢复生命与饱食度（/heal, /feed）");

        put("help.desc.daily", "Claim daily coin reward (/essgui daily)", "每日签到领取 coin 奖励（/essgui daily）");
        put("help.desc.pay", "Send coins with tax (/essgui pay <player> [amount])", "向玩家转账 coin（含税率：/essgui pay <玩家> [金额]）");
        put("help.desc.market", "Open Server Market buy/sell GUI (/essgui servermarket)", "打开服务器购买/收购商店（/essgui servermarket）");
        put("help.desc.auction", "Open Auction House (/essgui auction)", "打开玩家拍卖行（/essgui auction）");
        put("help.desc.auction_sell", "List held item as Buy-Now (/essgui auction sell <price>)", "将手中物品一口价上架（/essgui auction sell <价格>）");
        put("help.desc.auction_bid", "List held item as Auction (/essgui auction bid <startPrice>)", "将手中物品竞拍上架（/essgui auction bid <起拍价>）");
        put("help.desc.balance", "Check your coin balance (/bal, /baltop)", "查询 coin 余额与财富榜（/bal, /baltop）");
        put("help.desc.kit", "Claim or preview kits (/essgui kits)", "领取或预览礼包（/essgui kits）");

        put("help.desc.titles", "Buy & equip chat titles (/essgui titles)", "用 coin 购买并佩戴称号（/essgui titles）");
        put("help.desc.msg", "Send private message (/msg <player> <msg>)", "私聊玩家（/msg <玩家> <消息>）");
        put("help.desc.reply", "Reply to last message (/r <msg>)", "回复私聊（/r <消息>）");
        put("help.desc.workbench", "Open portable workbench (/wb) or enderchest (/ec)", "随身工作台（/wb）与末影箱（/ec）");
        put("help.desc.lang", "Switch GUI language EN/中文 (/essgui lang)", "切换中英文界面（/essgui lang）");

        put("help.desc.admin", "Open Admin Panel GUI (/essgui admin)", "打开管理员控制面板（/essgui admin）");
        put("help.desc.config", "OP economy/auction config (/essgui config <key> <val>)", "OP 设置签到/税率/拍卖配置（/essgui config）");
        put("help.desc.marketadmin", "OP manage market (/essgui marketadmin <addbuy|addsell|delbuy|delsell>)", "OP 管理服务器商店商品与价格（/essgui marketadmin）");
        put("help.desc.titleadmin", "OP manage titles (/essgui titleadmin <add|del> <id> [price] [display])", "OP 管理可购买称号（/essgui titleadmin）");
        put("help.desc.essreload", "Reload all configs (/essgui reload or /ess reload)", "重载全部配置文件（/essgui reload）");
    }

    private GuiLang() {
    }

    private static void put(final String key, final String en, final String zhCn) {
        EN.put(key, en);
        ZH_CN.put(key, zhCn);
    }

    public static String normalizeLanguage(final String raw) {
        if (raw == null) {
            return LANG_EN;
        }
        final String lower = raw.trim().toLowerCase(Locale.ENGLISH).replace('-', '_');
        if (lower.startsWith("zh")) {
            return LANG_ZH_CN;
        }
        return LANG_EN;
    }

    public static String get(final String lang, final String key, final Object... args) {
        final Map<String, String> bundle = LANG_ZH_CN.equals(normalizeLanguage(lang)) ? ZH_CN : EN;
        String template = bundle.get(key);
        if (template == null) {
            template = EN.getOrDefault(key, key);
        }
        if (args != null && args.length > 0) {
            template = MessageFormat.format(template.replace("'", "''"), args);
        }
        return ChatColor.translateAlternateColorCodes('&', template);
    }

    public static Map<String, String> getSupportedLanguages() {
        final Map<String, String> map = new HashMap<>();
        map.put(LANG_EN, "English");
        map.put(LANG_ZH_CN, "简体中文");
        return Collections.unmodifiableMap(map);
    }
}
