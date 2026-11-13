package com.thinity.network;

import net.minecraft.util.math.Box;

/**
 * 单个骨骼判定箱：骨骼名字 + 世界坐标包围盒。
 */
public record BoneBox(String bone,
                      double minX, double minY, double minZ,
                      double maxX, double maxY, double maxZ) {

    public Box toBox() {
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
