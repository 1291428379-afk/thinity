package com.thinity.entity.client;

import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

import com.thinity.Thinity;

public class ModModelLayers {

    public static final EntityModelLayer SNAKE = new EntityModelLayer(
            Identifier.of(Thinity.MOD_ID, "snake"), "main");
}
