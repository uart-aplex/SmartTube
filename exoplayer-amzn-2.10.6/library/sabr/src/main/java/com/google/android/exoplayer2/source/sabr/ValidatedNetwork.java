package com.google.android.exoplayer2.source.sabr;

import androidx.annotation.Nullable;

/**
 * Whether the device has a network that reaches the internet, as the app knows it (the library has no Context). With none, a
 * request that can't connect says nothing about its host: no other host is tried and none is marked failed, or one Wi-Fi drop
 * would keep the player off its media network for half an hour (see GoogleVideoHosts#markNetworkFailed).
 */
public final class ValidatedNetwork {
    public interface Supplier {
        boolean getAsBoolean();
    }

    private static volatile @Nullable Supplier sSupplier;

    private ValidatedNetwork() {
    }

    public static void setSupplier(@Nullable Supplier supplier) {
        sSupplier = supplier;
    }

    /**
     * True when the app didn't say (e.g. in tests): today's behaviour
     */
    public static boolean isAvailable() {
        Supplier supplier = sSupplier;

        return supplier == null || supplier.getAsBoolean();
    }
}
