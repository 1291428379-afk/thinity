package com.thinity.client;

import net.minecraft.client.MinecraftClient;

/**
 * 控制“加载地形”界面在进入维度后多停留一会儿，
 * 直到玩家周围 5×5 区块都已经被客户端加载。
 */
public final class TerrainLoadingState {

    /** 最短停留 1 秒，避免一闪而过。 */
    private static final long MIN_LOAD_MS = 1000L;
    /** 最长 10 秒，防止网络/区块异常时永久卡在加载界面。 */
    private static final long MAX_LOAD_MS = 10000L;

    private static long startTime = 0L;

    private TerrainLoadingState() {
    }

    public static void reset() {
        startTime = 0L;
    }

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

        // 等待玩家周围 17×17 区块加载，覆盖浮岛维度的中央大岛和八座小岛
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
