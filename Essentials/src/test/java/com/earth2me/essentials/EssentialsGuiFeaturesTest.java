package com.earth2me.essentials;

import com.earth2me.essentials.gui.AuctionManager;
import com.earth2me.essentials.gui.DailyCheckinManager;
import com.earth2me.essentials.gui.GuiConfig;
import com.earth2me.essentials.gui.GuiManager;
import com.earth2me.essentials.gui.ServerMarketManager;
import com.earth2me.essentials.gui.TitleManager;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EssentialsGuiFeaturesTest {
    private ServerMock server;
    private Essentials ess;
    private GuiManager guiManager;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        Essentials.TESTING = true;
        ess = MockBukkit.load(Essentials.class);
        guiManager = ess.getGuiManager();
        assertNotNull(guiManager, "GuiManager should be initialized");
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    public void testDailyCheckinAndOpConfig() {
        final PlayerMock player = server.addPlayer("Alice");
        final GuiConfig cfg = guiManager.getConfig();
        cfg.setDailyReward(150.0);

        final DailyCheckinManager.ClaimResult first = guiManager.getDailyCheckin().claim(player);
        assertTrue(first.isSuccess(), "First daily check-in should succeed");
        assertEquals(0, BigDecimal.valueOf(150.0).compareTo(first.getReward()));
        assertEquals(0, BigDecimal.valueOf(150.0).compareTo(ess.getUser(player).getMoney()));

        final DailyCheckinManager.ClaimResult second = guiManager.getDailyCheckin().claim(player);
        assertFalse(second.isSuccess(), "Second check-in same day must be blocked");
        assertEquals("already", second.getReason());
    }

    @Test
    public void testNonOpFreeFlyAndHealFeed() {
        final PlayerMock player = server.addPlayer("Bob");
        player.setOp(false);
        player.setAllowFlight(false);
        player.setHealth(5.0);
        player.setFoodLevel(4);

        guiManager.handleFreeFlyToggle(player);
        assertTrue(player.getAllowFlight(), "Non-OP player should be able to enable fly");

        guiManager.handleFreeFlyToggle(player);
        assertFalse(player.getAllowFlight(), "Non-OP player should be able to disable fly");

        guiManager.handleFreeHealFeed(player);
        assertEquals(player.getMaxHealth(), player.getHealth(), 0.01);
        assertEquals(20, player.getFoodLevel());
    }

    @Test
    public void testTaxedPay() throws Exception {
        final PlayerMock sender = server.addPlayer("Sender");
        final PlayerMock receiver = server.addPlayer("Receiver");
        ess.getUser(sender).setMoney(BigDecimal.valueOf(1000.0));
        ess.getUser(receiver).setMoney(BigDecimal.ZERO);

        guiManager.getConfig().setPayTaxRate(0.05); // 5% tax
        guiManager.executeTaxedPay(sender, receiver, 200.0);

        assertEquals(0, BigDecimal.valueOf(800.0).compareTo(ess.getUser(sender).getMoney()));
        assertEquals(0, BigDecimal.valueOf(190.0).compareTo(ess.getUser(receiver).getMoney()));
    }

    @Test
    public void testServerMarketBuyAndSell() throws Exception {
        final PlayerMock player = server.addPlayer("Trader");
        ess.getUser(player).setMoney(BigDecimal.valueOf(500.0));

        // Buy 1 diamond (150 coin in default servermarket.yml)
        final ServerMarketManager.TradeResult buyRes = guiManager.getMarketManager().buyFromServer(player, "diamond", 1);
        assertTrue(buyRes.isSuccess(), "Buy diamond should succeed");
        assertEquals(0, BigDecimal.valueOf(350.0).compareTo(ess.getUser(player).getMoney()));
        assertTrue(player.getInventory().contains(Material.DIAMOND, 1));

        // Sell 1 diamond back (100 coin in default servermarket.yml)
        final ServerMarketManager.TradeResult sellRes = guiManager.getMarketManager().sellToServer(player, "diamond", false);
        assertTrue(sellRes.isSuccess(), "Sell diamond should succeed");
        assertEquals(0, BigDecimal.valueOf(450.0).compareTo(ess.getUser(player).getMoney()));
        assertFalse(player.getInventory().contains(Material.DIAMOND, 1));
    }

    @Test
    public void testAuctionBuyNowAndEscrowBiddingRefund() throws Exception {
        final PlayerMock seller = server.addPlayer("Seller");
        final PlayerMock bidder1 = server.addPlayer("Bidder1");
        final PlayerMock bidder2 = server.addPlayer("Bidder2");

        ess.getUser(seller).setMoney(BigDecimal.ZERO);
        ess.getUser(bidder1).setMoney(BigDecimal.valueOf(1000.0));
        ess.getUser(bidder2).setMoney(BigDecimal.valueOf(1000.0));

        final AuctionManager ah = guiManager.getAuctionManager();

        // 1. Create Buy-Now listing
        seller.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD, 1));
        final AuctionManager.ActionResult buyNowList = ah.createListingFromHand(seller, AuctionManager.ListingType.BUY_NOW, 300.0);
        assertTrue(buyNowList.isSuccess(), "Listing should succeed");
        assertEquals(Material.AIR, seller.getInventory().getItemInMainHand().getType());

        final AuctionManager.ActionResult buyRes = ah.buyNow(bidder1, buyNowList.getCode());
        assertTrue(buyRes.isSuccess(), "Buy-now should succeed");
        assertEquals(0, BigDecimal.valueOf(700.0).compareTo(ess.getUser(bidder1).getMoney()));
        assertEquals(0, BigDecimal.valueOf(300.0).compareTo(ess.getUser(seller).getMoney()));
        assertTrue(bidder1.getInventory().contains(Material.DIAMOND_SWORD, 1));

        // 2. Create Bid Auction + Escrow + Outbid Auto-Refund
        seller.getInventory().setItemInMainHand(new ItemStack(Material.NETHER_STAR, 1));
        final AuctionManager.ActionResult bidList = ah.createListingFromHand(seller, AuctionManager.ListingType.BID, 100.0);
        assertTrue(bidList.isSuccess());

        // Bidder1 bids 100 (prepaid)
        final AuctionManager.ActionResult bid1 = ah.placeBid(bidder1, bidList.getCode(), 100.0);
        assertTrue(bid1.isSuccess());
        assertEquals(0, BigDecimal.valueOf(600.0).compareTo(ess.getUser(bidder1).getMoney()));

        // Bidder2 outbids with 150 -> Bidder1 must be refunded 100 immediately!
        final AuctionManager.ActionResult bid2 = ah.placeBid(bidder2, bidList.getCode(), 150.0);
        assertTrue(bid2.isSuccess());
        assertEquals(0, BigDecimal.valueOf(700.0).compareTo(ess.getUser(bidder1).getMoney()), "Outbid bidder must be refunded immediately");
        assertEquals(0, BigDecimal.valueOf(850.0).compareTo(ess.getUser(bidder2).getMoney()));

        // Admin cancels listing -> Bidder2 refunded 150, Seller gets item in Claim Box
        final AuctionManager.ActionResult cancel = ah.cancelListing(seller, bidList.getCode(), true);
        assertTrue(cancel.isSuccess());
        assertEquals(0, BigDecimal.valueOf(1000.0).compareTo(ess.getUser(bidder2).getMoney()), "Admin cancel must refund active bidder");
        final List<AuctionManager.ClaimEntry> sellerClaims = ah.getClaimEntries(seller.getUniqueId());
        assertEquals(1, sellerClaims.size());
        assertTrue(ah.claimItem(seller, sellerClaims.get(0).getId()));
        assertTrue(seller.getInventory().contains(Material.NETHER_STAR, 1));
    }

    @Test
    public void testAuctionMaxListingsLimit() {
        final PlayerMock seller = server.addPlayer("BulkSeller");
        final AuctionManager ah = guiManager.getAuctionManager();
        guiManager.getConfig().setAuctionMaxListings(10);

        for (int i = 0; i < 10; i++) {
            seller.getInventory().setItemInMainHand(new ItemStack(Material.GOLD_INGOT, 1));
            assertTrue(ah.createListingFromHand(seller, AuctionManager.ListingType.BUY_NOW, 10.0).isSuccess());
        }
        seller.getInventory().setItemInMainHand(new ItemStack(Material.GOLD_INGOT, 1));
        final AuctionManager.ActionResult eleventh = ah.createListingFromHand(seller, AuctionManager.ListingType.BUY_NOW, 10.0);
        assertFalse(eleventh.isSuccess(), "11th listing must be rejected");
        assertEquals("max_listings", eleventh.getCode());
    }

    @Test
    public void testTitlesPurchaseAndEquip() throws Exception {
        final PlayerMock player = server.addPlayer("Hero");
        ess.getUser(player).setMoney(BigDecimal.valueOf(1000.0));
        final TitleManager tm = guiManager.getTitleManager();

        final TitleManager.PurchaseResult res = tm.buyTitle(player, "explorer");
        assertEquals(TitleManager.PurchaseResult.SUCCESS, res);
        assertTrue(tm.ownsTitle(player.getUniqueId(), "explorer"));
        assertEquals("explorer", tm.getEquippedTitleId(player.getUniqueId()));
        assertEquals(0, BigDecimal.valueOf(800.0).compareTo(ess.getUser(player).getMoney()));

        tm.unequipTitle(player.getUniqueId());
        assertEquals("", tm.getEquippedTitleDisplay(player.getUniqueId()));
    }
}
