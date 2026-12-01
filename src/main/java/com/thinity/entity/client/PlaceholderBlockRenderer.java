package com.thinity.entity.client;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

/**
 * Temporary enemy visual: draws a scaled vanilla block (crying obsidian for the
 * Pharaoh, obsidian for its summons). Used only until the real geo/texture assets
 * are supplied; the rest of the boss code does not depend on it.
 */
public class PlaceholderBlockRenderer<T extends Entity> extends EntityRenderer<T> {

    private final BlockRenderManager blockRenderManager;
    private final BlockState state;
    private final float scale;

    public PlaceholderBlockRenderer(EntityRendererFactory.Context context, BlockState state, float scale) {
        super(context);
        this.blockRenderManager = context.getBlockRenderManager();
        this.state = state;
        this.scale = scale;
        this.shadowRadius = scale * 0.5F;
    }

    @Override
    public void render(T entity, float entityYaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        // Block models span 0..1, so translate by half a block before scaling up
        // to keep the placeholder centred on the entity position.
        matrices.translate(-this.scale * 0.5F, 0.0D, -this.scale * 0.5F);
        matrices.scale(this.scale, this.scale, this.scale);
        this.blockRenderManager.renderBlockAsEntity(
                this.state, matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();

        super.render(entity, entityYaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(T entity) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    }
}
