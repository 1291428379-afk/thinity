package com.thinity.entity.client;

import com.thinity.item.SnakeJadeHelmetItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SnakeJadeHelmetRenderer extends GeoArmorRenderer<SnakeJadeHelmetItem> {

    public SnakeJadeHelmetRenderer() {
        super(new SnakeJadeHelmetModel());
    }
}
