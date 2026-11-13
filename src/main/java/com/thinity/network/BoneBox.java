package com.thinity.network;

import net.minecraft.util.math.Box;

/**
 * One synchronized bone hitbox: a world-space box plus the owning bone name.
 */
public record BoneBox(String bone,
                      double minX, double minY, double minZ,
                      double maxX, double maxY, double maxZ) {

    public Box toBox() {
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
