package com.thinity.entity.client;

import com.thinity.Thinity;
import com.thinity.entity.BlazeSerpentKingEntity;
import com.thinity.network.BlazeHitboxPayload;
import com.thinity.network.BoneBox;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.util.RenderUtil;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BlazeSerpentKingRenderer extends GeoEntityRenderer<BlazeSerpentKingEntity> {

    private final List<BoneBox> boneBoxes = new ArrayList<>();

    private final Set<String> collectedBones = new HashSet<>();

    private static final int HITBOX_SYNC_INTERVAL = 2;

    private boolean collectHitboxes = false;

    public BlazeSerpentKingRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new BlazeSerpentKingModel());
    }

    @Override
    public void renderRecursively(MatrixStack poseStack, BlazeSerpentKingEntity animatable, GeoBone bone,
                                  RenderLayer renderType, VertexConsumerProvider bufferSource, VertexConsumer buffer,
                                  boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        if (!isReRender) {
            poseStack.push();
            RenderUtil.translateMatrixToBone(poseStack, bone);
            RenderUtil.translateToPivotPoint(poseStack, bone);
            RenderUtil.rotateMatrixAroundBone(poseStack, bone);
            RenderUtil.scaleMatrixForBone(poseStack, bone);

            Vector4f pivot = new Matrix4f(poseStack.peek().getPositionMatrix())
                    .transform(new Vector4f(0.0F, 0.0F, 0.0F, 1.0F));

            Vec3d camera = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();

            if ("tou".equals(bone.getName())) {
                animatable.touBoneWorldPos = new Vec3d(
                        pivot.x() + camera.x, pivot.y() + camera.y, pivot.z() + camera.z);
            }

            if (this.collectHitboxes && !bone.isHidden() && !bone.getCubes().isEmpty()
                    && this.collectedBones.add(bone.getName())) {
                RenderUtil.translateAwayFromPivotPoint(poseStack, bone);
                this.collectBoneBox(poseStack, bone, camera);
            }

            poseStack.pop();
        }

        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer,
                isReRender, partialTick, packedLight, packedOverlay, colour);
    }

    private void collectBoneBox(MatrixStack poseStack, GeoBone bone, Vec3d camera) {
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY, minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY, maxZ = Double.NEGATIVE_INFINITY;
        boolean hasVertex = false;

        for (GeoCube cube : bone.getCubes()) {
            poseStack.push();
            RenderUtil.translateToPivotPoint(poseStack, cube);
            RenderUtil.rotateMatrixAroundCube(poseStack, cube);
            RenderUtil.translateAwayFromPivotPoint(poseStack, cube);

            Matrix4f cubeMatrix = new Matrix4f(poseStack.peek().getPositionMatrix());
            for (GeoQuad quad : cube.quads()) {
                for (GeoVertex vertex : quad.vertices()) {
                    Vector3f p = vertex.position();
                    Vector4f v = cubeMatrix.transform(new Vector4f(p.x(), p.y(), p.z(), 1.0F));
                    minX = Math.min(minX, v.x);
                    minY = Math.min(minY, v.y);
                    minZ = Math.min(minZ, v.z);
                    maxX = Math.max(maxX, v.x);
                    maxY = Math.max(maxY, v.y);
                    maxZ = Math.max(maxZ, v.z);
                    hasVertex = true;
                }
            }

            poseStack.pop();
        }

        if (!hasVertex || !(minX < maxX && minY < maxY && minZ < maxZ)) {
            return;
        }

        this.boneBoxes.add(new BoneBox(bone.getName(),
                minX + camera.x, minY + camera.y, minZ + camera.z,
                maxX + camera.x, maxY + camera.y, maxZ + camera.z));
    }

    @Override
    public void render(BlazeSerpentKingEntity entity, float entityYaw, float partialTick,
                       MatrixStack poseStack, VertexConsumerProvider bufferSource,
                       int packedLight) {
        this.boneBoxes.clear();
        this.collectedBones.clear();
        this.collectHitboxes = BlazeSerpentKingEntity.ENABLE_BONE_HITBOXES
                && entity.age % HITBOX_SYNC_INTERVAL == 0;

        poseStack.push();
        poseStack.scale(3.0f, 3.0f, 3.0f);

        poseStack.translate(0.0D, 0.18D, 0.0D);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pop();

        if (this.collectHitboxes && !this.boneBoxes.isEmpty()
                && entity.lastHitboxSyncAge != entity.age) {
            entity.lastHitboxSyncAge = entity.age;
            ClientPlayNetworking.send(new BlazeHitboxPayload(entity.getId(), List.copyOf(this.boneBoxes)));
        }
    }

    @Override
    public Identifier getTextureLocation(BlazeSerpentKingEntity entity) {
        return Identifier.of(Thinity.MOD_ID, "textures/entity/blaze_serpent_king.png");
    }
}
