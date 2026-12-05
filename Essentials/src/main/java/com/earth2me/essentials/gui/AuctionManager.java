package com.earth2me.essentials.gui;

import com.earth2me.essentials.User;
import net.ess3.api.IEssentials;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class AuctionManager {
    private final IEssentials ess;
    private final GuiConfig config;
    private final File dataFile;

    private final Map<String, AuctionListing> activeListings = new LinkedHashMap<>();
    private final Map<UUID, List<ClaimEntry>> claimBoxes = new LinkedHashMap<>();
    private YamlConfiguration data;

    public AuctionManager(final IEssentials ess, final GuiConfig config) {
        this.ess = ess;
        this.config = config;
        this.dataFile = new File(ess.getDataFolder(), "auctions.yml");
        load();
    }

    public synchronized void load() {
        activeListings.clear();
        claimBoxes.clear();
        if (!dataFile.exists()) {
            data = new YamlConfiguration();
            return;
        }
        data = YamlConfiguration.loadConfiguration(dataFile);

        final ConfigurationSection listSec = data.getConfigurationSection("listings");
        if (listSec != null) {
            for (final String id : listSec.getKeys(false)) {
                final ConfigurationSection node = listSec.getConfigurationSection(id);
                if (node == null) {
                    continue;
                }
                try {
                    final UUID sellerUuid = UUID.fromString(node.getString("seller-uuid", ""));
                    final String sellerName = node.getString("seller-name", "Unknown");
                    final ListingType type = ListingType.valueOf(node.getString("type", "BUY_NOW"));
                    final double price = node.getDouble("price", 1.0);
                    final double currentBid = node.getDouble("current-bid", 0.0);
                    final String bidderUuidStr = node.getString("bidder-uuid", "");
                    final UUID bidderUuid = (bidderUuidStr == null || bidderUuidStr.isEmpty()) ? null : UUID.fromString(bidderUuidStr);
                    final String bidderName = node.getString("bidder-name", "");
                    final long createdAt = node.getLong("created-at", System.currentTimeMillis());
                    final long expiresAt = node.getLong("expires-at", createdAt + config.getAuctionDurationHours() * 3600_000L);
                    final String encodedItem = node.getString("item", "");
                    final ItemStack item = ItemCodec.decode(ess, encodedItem);
                    if (item == null || item.getType() == Material.AIR) {
                        continue;
                    }
                    activeListings.put(id, new AuctionListing(
                            id, sellerUuid, sellerName, type, item, encodedItem,
                            price, currentBid, bidderUuid, bidderName, createdAt, expiresAt
                    ));
                } catch (final Exception e) {
                    ess.getLogger().log(Level.WARNING, "Skipping malformed auction listing " + id, e);
                }
            }
        }

        final ConfigurationSection claimsSec = data.getConfigurationSection("claims");
        if (claimsSec != null) {
            for (final String uuidStr : claimsSec.getKeys(false)) {
                try {
                    final UUID owner = UUID.fromString(uuidStr);
                    final ConfigurationSection ownerSec = claimsSec.getConfigurationSection(uuidStr);
                    if (ownerSec == null) {
                        continue;
                    }
                    final List<ClaimEntry> entries = new ArrayList<>();
                    for (final String claimId : ownerSec.getKeys(false)) {
                        final ConfigurationSection cNode = ownerSec.getConfigurationSection(claimId);
                        if (cNode == null) {
                            continue;
                        }
                        final String encoded = cNode.getString("item", "");
                        final String reason = cNode.getString("reason", "expired");
                        final ItemStack item = ItemCodec.decode(ess, encoded);
                        if (item != null && item.getType() != Material.AIR) {
                            entries.add(new ClaimEntry(claimId, item, encoded, reason));
                        }
                    }
                    if (!entries.isEmpty()) {
                        claimBoxes.put(owner, entries);
                    }
                } catch (final Exception ignored) {
                }
            }
        }
    }

    public synchronized void save() {
        final YamlConfiguration out = new YamlConfiguration();
        for (final AuctionListing listing : activeListings.values()) {
            final String base = "listings." + listing.getId();
            out.set(base + ".seller-uuid", listing.getSellerUuid().toString());
            out.set(base + ".seller-name", listing.getSellerName());
            out.set(base + ".type", listing.getType().name());
            out.set(base + ".price", listing.getPrice());
            out.set(base + ".current-bid", listing.getCurrentBid());
            out.set(base + ".bidder-uuid", listing.getHighestBidderUuid() == null ? "" : listing.getHighestBidderUuid().toString());
            out.set(base + ".bidder-name", listing.getHighestBidderName() == null ? "" : listing.getHighestBidderName());
            out.set(base + ".created-at", listing.getCreatedAt());
            out.set(base + ".expires-at", listing.getExpiresAt());
            out.set(base + ".item", listing.getEncodedItem());
        }
        for (final Map.Entry<UUID, List<ClaimEntry>> entry : claimBoxes.entrySet()) {
            if (entry.getValue().isEmpty()) {
                continue;
            }
            for (final ClaimEntry claim : entry.getValue()) {
                final String base = "claims." + entry.getKey() + "." + claim.getId();
                out.set(base + ".item", claim.getEncodedItem());
                out.set(base + ".reason", claim.getReason());
            }
        }
        this.data = out;
        try {
            if (!dataFile.getParentFile().exists()) {
                dataFile.getParentFile().mkdirs();
            }
            out.save(dataFile);
        } catch (final IOException e) {
            ess.getLogger().log(Level.WARNING, "Failed to save auctions.yml", e);
        }
    }

    public synchronized List<AuctionListing> getActiveListings() {
        processExpiredListings();
        final List<AuctionListing> list = new ArrayList<>(activeListings.values());
        list.sort(Comparator.comparingLong(AuctionListing::getCreatedAt).reversed());
        return list;
    }

    public synchronized List<AuctionListing> getPlayerListings(final UUID sellerUuid) {
        processExpiredListings();
        final List<AuctionListing> result = new ArrayList<>();
        for (final AuctionListing listing : activeListings.values()) {
            if (listing.getSellerUuid().equals(sellerUuid)) {
                result.add(listing);
            }
        }
        result.sort(Comparator.comparingLong(AuctionListing::getCreatedAt).reversed());
        return result;
    }

    public synchronized int countPlayerListings(final UUID sellerUuid) {
        int count = 0;
        for (final AuctionListing listing : activeListings.values()) {
            if (listing.getSellerUuid().equals(sellerUuid)) {
                count++;
            }
        }
        return count;
    }

    public synchronized List<ClaimEntry> getClaimEntries(final UUID owner) {
        final List<ClaimEntry> list = claimBoxes.get(owner);
        if (list == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(list);
    }

    public synchronized AuctionListing getListing(final String id) {
        return activeListings.get(id);
    }

    public synchronized ActionResult createListingFromHand(final Player seller, final ListingType type, final double price) {
        if (!config.isAuctionEnabled()) {
            return new ActionResult(false, "disabled", 0);
        }
        processExpiredListings();
        if (price <= 0.0 || Double.isNaN(price) || Double.isInfinite(price)) {
            return new ActionResult(false, "invalid_price", 0);
        }
        if (countPlayerListings(seller.getUniqueId()) >= config.getAuctionMaxListings()) {
            return new ActionResult(false, "max_listings", config.getAuctionMaxListings());
        }
        final ItemStack hand = seller.getInventory().getItemInMainHand();
        if (hand == null || hand.getType() == Material.AIR || hand.getAmount() <= 0) {
            return new ActionResult(false, "no_item", 0);
        }

        final ItemStack clone = hand.clone();
        final String encoded = ItemCodec.encode(ess, clone);
        if (encoded == null) {
            return new ActionResult(false, "encode_error", 0);
        }

        // Remove from hand only after encoding succeeded
        seller.getInventory().setItemInMainHand(null);

        final long now = System.currentTimeMillis();
        final long expiresAt = now + (long) config.getAuctionDurationHours() * 3600_000L;
        final String id = UUID.randomUUID().toString().substring(0, 8);
        final double roundedPrice = round2(price);

        final AuctionListing listing = new AuctionListing(
                id, seller.getUniqueId(), seller.getName(), type, clone, encoded,
                roundedPrice, 0.0, null, "", now, expiresAt
        );
        activeListings.put(id, listing);
        save();
        return new ActionResult(true, id, roundedPrice);
    }

    public synchronized ActionResult buyNow(final Player buyer, final String listingId) {
        processExpiredListings();
        final AuctionListing listing = activeListings.get(listingId);
        if (listing == null || listing.getType() != ListingType.BUY_NOW) {
            return new ActionResult(false, "not_found", 0);
        }
        if (listing.getSellerUuid().equals(buyer.getUniqueId())) {
            return new ActionResult(false, "own_listing", 0);
        }

        final BigDecimal price = BigDecimal.valueOf(listing.getPrice());
        final User buyerUser = ess.getUser(buyer);
        if (!buyerUser.canAfford(price)) {
            return new ActionResult(false, "no_money", listing.getPrice());
        }

        try {
            buyerUser.takeMoney(price);
        } catch (final Exception e) {
            return new ActionResult(false, "error", 0);
        }

        // Remove listing before payout/delivery to guarantee atomicity
        activeListings.remove(listingId);

        final double netPayout = calculateNetPayout(listing.getPrice());
        creditPlayerMoney(listing.getSellerUuid(), BigDecimal.valueOf(netPayout));

        // Deliver item to buyer (or claim box if inventory full)
        if (!giveOrStoreClaim(buyer, listing.getItem().clone(), listing.getEncodedItem(), "bought")) {
            // Stored in claim box safely
        }
        save();

        // Notify online seller
        final Player onlineSeller = Bukkit.getPlayer(listing.getSellerUuid());
        if (onlineSeller != null && onlineSeller.isOnline()) {
            final String sLang = config.getLanguage(onlineSeller);
            onlineSeller.sendMessage(GuiLang.get(sLang, "prefix")
                    + GuiLang.get(sLang, "auction.sold_notify", buyer.getName(), config.formatCoin(netPayout)));
        }

        return new ActionResult(true, "ok", listing.getPrice());
    }

    public double getMinimumNextBid(final AuctionListing listing) {
        if (listing.getHighestBidderUuid() == null || listing.getCurrentBid() <= 0.0) {
            return round2(listing.getPrice());
        }
        final double pctInc = Math.ceil(listing.getCurrentBid() * config.getAuctionMinBidIncrementPercent());
        final double inc = Math.max(config.getAuctionMinBidIncrementFlat(), pctInc);
        return round2(listing.getCurrentBid() + inc);
    }

    public synchronized ActionResult placeBid(final Player bidder, final String listingId, final double bidAmount) {
        processExpiredListings();
        final AuctionListing listing = activeListings.get(listingId);
        if (listing == null || listing.getType() != ListingType.BID) {
            return new ActionResult(false, "not_found", 0);
        }
        if (listing.getSellerUuid().equals(bidder.getUniqueId())) {
            return new ActionResult(false, "own_listing", 0);
        }
        if (listing.getHighestBidderUuid() != null && listing.getHighestBidderUuid().equals(bidder.getUniqueId())) {
            return new ActionResult(false, "already_highest", listing.getCurrentBid());
        }

        final double minBid = getMinimumNextBid(listing);
        if (Double.isNaN(bidAmount) || Double.isInfinite(bidAmount) || bidAmount <= 0.0) {
            return new ActionResult(false, "bid_too_low", minBid);
        }
        final double roundedBid = round2(bidAmount);
        if (roundedBid < minBid) {
            return new ActionResult(false, "bid_too_low", minBid);
        }

        final User bidderUser = ess.getUser(bidder);
        final BigDecimal bidDecimal = BigDecimal.valueOf(roundedBid);
        if (!bidderUser.canAfford(bidDecimal)) {
            return new ActionResult(false, "no_money", roundedBid);
        }

        // Escrow: deduct coins upfront
        try {
            bidderUser.takeMoney(bidDecimal);
        } catch (final Exception e) {
            return new ActionResult(false, "error", 0);
        }

        // Refund previous highest bidder immediately!
        final UUID prevBidder = listing.getHighestBidderUuid();
        final double prevBid = listing.getCurrentBid();
        if (prevBidder != null && prevBid > 0.0) {
            creditPlayerMoney(prevBidder, BigDecimal.valueOf(prevBid));
            final Player onlinePrev = Bukkit.getPlayer(prevBidder);
            if (onlinePrev != null && onlinePrev.isOnline()) {
                final String pLang = config.getLanguage(onlinePrev);
                onlinePrev.sendMessage(GuiLang.get(pLang, "prefix")
                        + GuiLang.get(pLang, "auction.outbid_refund", bidder.getName(), config.formatCoin(prevBid)));
            }
        }

        listing.setHighestBid(roundedBid, bidder.getUniqueId(), bidder.getName());
        save();
        return new ActionResult(true, "ok", roundedBid);
    }

    public synchronized ActionResult cancelListing(final Player actor, final String listingId, final boolean isAdmin) {
        processExpiredListings();
        final AuctionListing listing = activeListings.get(listingId);
        if (listing == null) {
            return new ActionResult(false, "not_found", 0);
        }
        final boolean isOwner = listing.getSellerUuid().equals(actor.getUniqueId());
        if (!isOwner && !isAdmin) {
            return new ActionResult(false, "no_permission", 0);
        }
        if (listing.getType() == ListingType.BID && listing.getHighestBidderUuid() != null && !isAdmin) {
            return new ActionResult(false, "has_bids", 0);
        }

        activeListings.remove(listingId);

        // If an admin force-cancelled a listing with an active bid, refund the bidder
        if (listing.getHighestBidderUuid() != null && listing.getCurrentBid() > 0.0) {
            creditPlayerMoney(listing.getHighestBidderUuid(), BigDecimal.valueOf(listing.getCurrentBid()));
            final Player onlineBidder = Bukkit.getPlayer(listing.getHighestBidderUuid());
            if (onlineBidder != null && onlineBidder.isOnline()) {
                final String bLang = config.getLanguage(onlineBidder);
                onlineBidder.sendMessage(GuiLang.get(bLang, "prefix")
                        + GuiLang.get(bLang, "auction.cancelled_refund", config.formatCoin(listing.getCurrentBid())));
            }
        }

        addClaimEntry(listing.getSellerUuid(), listing.getItem().clone(), listing.getEncodedItem(), "cancelled");
        save();
        return new ActionResult(true, "ok", 0);
    }

    public synchronized void processExpiredListings() {
        final long now = System.currentTimeMillis();
        boolean changed = false;
        final Iterator<Map.Entry<String, AuctionListing>> it = activeListings.entrySet().iterator();
        while (it.hasNext()) {
            final AuctionListing listing = it.next().getValue();
            if (listing.getExpiresAt() > now) {
                continue;
            }
            it.remove();
            changed = true;

            if (listing.getType() == ListingType.BID && listing.getHighestBidderUuid() != null && listing.getCurrentBid() > 0.0) {
                // Auction won! Give item to winner's claim box and coins to seller
                addClaimEntry(listing.getHighestBidderUuid(), listing.getItem().clone(), listing.getEncodedItem(), "won");
                final double netPayout = calculateNetPayout(listing.getCurrentBid());
                creditPlayerMoney(listing.getSellerUuid(), BigDecimal.valueOf(netPayout));

                final Player onlineWinner = Bukkit.getPlayer(listing.getHighestBidderUuid());
                if (onlineWinner != null && onlineWinner.isOnline()) {
                    final String wLang = config.getLanguage(onlineWinner);
                    onlineWinner.sendMessage(GuiLang.get(wLang, "prefix")
                            + GuiLang.get(wLang, "auction.won_notify", config.formatCoin(listing.getCurrentBid())));
                }
                final Player onlineSeller = Bukkit.getPlayer(listing.getSellerUuid());
                if (onlineSeller != null && onlineSeller.isOnline()) {
                    final String sLang = config.getLanguage(onlineSeller);
                    onlineSeller.sendMessage(GuiLang.get(sLang, "prefix")
                            + GuiLang.get(sLang, "auction.sold_notify", listing.getHighestBidderName(), config.formatCoin(netPayout)));
                }
            } else {
                // Unsold / expired: return item safely to seller's claim box
                addClaimEntry(listing.getSellerUuid(), listing.getItem().clone(), listing.getEncodedItem(), "expired");
                final Player onlineSeller = Bukkit.getPlayer(listing.getSellerUuid());
                if (onlineSeller != null && onlineSeller.isOnline()) {
                    final String sLang = config.getLanguage(onlineSeller);
                    onlineSeller.sendMessage(GuiLang.get(sLang, "prefix")
                            + GuiLang.get(sLang, "auction.expired_notify"));
                }
            }
        }
        if (changed) {
            save();
        }
    }

    public synchronized boolean claimItem(final Player player, final String claimId) {
        final List<ClaimEntry> list = claimBoxes.get(player.getUniqueId());
        if (list == null || list.isEmpty()) {
            return false;
        }
        if (player.getInventory().firstEmpty() == -1) {
            return false;
        }
        final Iterator<ClaimEntry> it = list.iterator();
        while (it.hasNext()) {
            final ClaimEntry entry = it.next();
            if (entry.getId().equals(claimId)) {
                it.remove();
                final Map<Integer, ItemStack> overflow = player.getInventory().addItem(entry.getItem().clone());
                for (final ItemStack drop : overflow.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
                if (list.isEmpty()) {
                    claimBoxes.remove(player.getUniqueId());
                }
                save();
                return true;
            }
        }
        return false;
    }

    private boolean giveOrStoreClaim(final Player player, final ItemStack item, final String encoded, final String reason) {
        if (player != null && player.isOnline() && player.getInventory().firstEmpty() != -1) {
            final Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
            if (overflow.isEmpty()) {
                return true;
            }
            for (final ItemStack left : overflow.values()) {
                final String leftEnc = ItemCodec.encode(ess, left);
                addClaimEntry(player.getUniqueId(), left, leftEnc == null ? encoded : leftEnc, reason);
            }
            return false;
        }
        if (player != null) {
            addClaimEntry(player.getUniqueId(), item, encoded, reason);
        }
        return false;
    }

    private void addClaimEntry(final UUID owner, final ItemStack item, final String encoded, final String reason) {
        final List<ClaimEntry> list = claimBoxes.computeIfAbsent(owner, k -> new ArrayList<>());
        list.add(new ClaimEntry(UUID.randomUUID().toString().substring(0, 8), item, encoded, reason));
    }

    private double calculateNetPayout(final double gross) {
        final double taxRate = config.getAuctionTaxRate();
        return round2(gross * (1.0 - taxRate));
    }

    private void creditPlayerMoney(final UUID uuid, final BigDecimal amount) {
        if (uuid == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        try {
            final User user = ess.getUser(uuid);
            if (user != null) {
                user.giveMoney(amount);
                user.save();
            }
        } catch (final Exception e) {
            ess.getLogger().log(Level.WARNING, "Failed to credit " + amount + " coin to " + uuid, e);
        }
    }

    private static double round2(final double val) {
        return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public enum ListingType {
        BUY_NOW,
        BID
    }

    public static final class AuctionListing {
        private final String id;
        private final UUID sellerUuid;
        private final String sellerName;
        private final ListingType type;
        private final ItemStack item;
        private final String encodedItem;
        private final double price;
        private double currentBid;
        private UUID highestBidderUuid;
        private String highestBidderName;
        private final long createdAt;
        private final long expiresAt;

        public AuctionListing(final String id, final UUID sellerUuid, final String sellerName,
                              final ListingType type, final ItemStack item, final String encodedItem,
                              final double price, final double currentBid, final UUID highestBidderUuid,
                              final String highestBidderName, final long createdAt, final long expiresAt) {
            this.id = id;
            this.sellerUuid = sellerUuid;
            this.sellerName = sellerName;
            this.type = type;
            this.item = item;
            this.encodedItem = encodedItem;
            this.price = price;
            this.currentBid = currentBid;
            this.highestBidderUuid = highestBidderUuid;
            this.highestBidderName = highestBidderName;
            this.createdAt = createdAt;
            this.expiresAt = expiresAt;
        }

        public String getId() {
            return id;
        }

        public UUID getSellerUuid() {
            return sellerUuid;
        }

        public String getSellerName() {
            return sellerName;
        }

        public ListingType getType() {
            return type;
        }

        public ItemStack getItem() {
            return item;
        }

        public String getEncodedItem() {
            return encodedItem;
        }

        public double getPrice() {
            return price;
        }

        public double getCurrentBid() {
            return currentBid;
        }

        public UUID getHighestBidderUuid() {
            return highestBidderUuid;
        }

        public String getHighestBidderName() {
            return highestBidderName;
        }

        public long getCreatedAt() {
            return createdAt;
        }

        public long getExpiresAt() {
            return expiresAt;
        }

        public void setHighestBid(final double bid, final UUID bidderUuid, final String bidderName) {
            this.currentBid = bid;
            this.highestBidderUuid = bidderUuid;
            this.highestBidderName = bidderName;
        }
    }

    public static final class ClaimEntry {
        private final String id;
        private final ItemStack item;
        private final String encodedItem;
        private final String reason;

        public ClaimEntry(final String id, final ItemStack item, final String encodedItem, final String reason) {
            this.id = id;
            this.item = item;
            this.encodedItem = encodedItem;
            this.reason = reason;
        }

        public String getId() {
            return id;
        }

        public ItemStack getItem() {
            return item;
        }

        public String getEncodedItem() {
            return encodedItem;
        }

        public String getReason() {
            return reason;
        }
    }

    public static final class ActionResult {
        private final boolean success;
        private final String code;
        private final double value;

        public ActionResult(final boolean success, final String code, final double value) {
            this.success = success;
            this.code = code;
            this.value = value;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getCode() {
            return code;
        }

        public double getValue() {
            return value;
        }
    }
}
