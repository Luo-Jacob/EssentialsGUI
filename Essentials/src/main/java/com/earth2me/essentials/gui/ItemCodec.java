package com.earth2me.essentials.gui;

import net.ess3.api.IEssentials;
import net.ess3.provider.SerializationProvider;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public final class ItemCodec {
    private static final String PAPER_PREFIX = "P:";
    private static final String BUKKIT_PREFIX = "B:";

    private ItemCodec() {
    }

    public static String encode(final IEssentials ess, final ItemStack item) {
        if (item == null) {
            return null;
        }
        try {
            final SerializationProvider provider = ess == null ? null : ess.provider(SerializationProvider.class);
            if (provider != null) {
                final byte[] bytes = provider.serializeItem(item);
                if (bytes != null && bytes.length > 0) {
                    return PAPER_PREFIX + Base64Coder.encodeLines(bytes).replace("\r", "").replace("\n", "");
                }
            }
        } catch (final Throwable ignored) {
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             BukkitObjectOutputStream oos = new BukkitObjectOutputStream(baos)) {
            oos.writeObject(item);
            return BUKKIT_PREFIX + Base64Coder.encodeLines(baos.toByteArray()).replace("\r", "").replace("\n", "");
        } catch (final Exception e) {
            return null;
        }
    }

    public static ItemStack decode(final IEssentials ess, final String encoded) {
        if (encoded == null || encoded.trim().isEmpty()) {
            return null;
        }
        final String trimmed = encoded.trim();
        if (trimmed.startsWith(PAPER_PREFIX)) {
            final String payload = trimmed.substring(PAPER_PREFIX.length());
            try {
                final SerializationProvider provider = ess == null ? null : ess.provider(SerializationProvider.class);
                if (provider != null) {
                    return provider.deserializeItem(Base64Coder.decodeLines(payload));
                }
            } catch (final Throwable ignored) {
            }
        }

        final String payload = trimmed.startsWith(BUKKIT_PREFIX) ? trimmed.substring(BUKKIT_PREFIX.length()) : trimmed;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(Base64Coder.decodeLines(payload));
             BukkitObjectInputStream ois = new BukkitObjectInputStream(bais)) {
            final Object obj = ois.readObject();
            if (obj instanceof ItemStack) {
                return (ItemStack) obj;
            }
        } catch (final Exception ignored) {
        }
        return null;
    }
}
