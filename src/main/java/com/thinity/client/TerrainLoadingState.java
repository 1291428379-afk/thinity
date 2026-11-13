package com.thinity.client;

import net.minecraft.client.MinecraftClient;

public final class TerrainLoadingState {

    private static final long MIN_LOAD_MS = 1000L;

    private static final long MAX_LOAD_MS = 10000L;

    private static long startTime = 0L;

    private TerrainLoadingState() {
    }

    public static void reset() {
        startTime = 0L;
    }

    // Wait at least one second, then require a 17x17 chunk area around the player.
    // The hard timeout prevents a broken server from trapping the player on the loading screen.
    public static boolean isTerrainReady() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return false;
        }

        long now = System.currentTimeMillis();
        if (startTime == 0L) {
            startTime = now;
        }

        long elapsed = now - startTime;
        if (elapsed < MIN_LOAD_MS) {
            return false;
        }
        if (elapsed > MAX_LOAD_MS) {
            return true;
        }

        int centerX = client.player.getBlockX() >> 4;
        int centerZ = client.player.getBlockZ() >> 4;

        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                if (!client.world.getChunkManager().isChunkLoaded(centerX + dx, centerZ + dz)) {
                    return false;
                }
            }
        }
        return true;
    }
}
