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

    /** 本帧每根骨骼的碰撞盒。 */
    private final List<BoneBox> boneBoxes = new ArrayList<>();

    /** 本帧已收集的骨骼，避免重复。 */
    private final Set<String> collectedBones = new HashSet<>();

    /** 逐骨骼判定盒同步间隔（tick），2 = 10 Hz。 */
    private static final int HITBOX_SYNC_INTERVAL = 2;

    /** 本帧是否收集逐骨骼盒子（只在同步 tick 收集）。 */
    private boolean collectHitboxes = false;

    public BlazeSerpentKingRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new BlazeSerpentKingModel());
    }

    /**
     * 渲染每根骨骼时，用它的完整渲染矩阵算出世界包围盒。
     * 有 cube 的骨骼按 cube 算；没有 cube 的根/关节骨骼也给一个小盒子，
     * 这样“每根骨骼一个碰撞箱”。
     */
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

            // poseStack 是相对摄像机的坐标，加上相机世界坐标才是真正的世界坐标
            Vec3d camera = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();

            // 头骨骼 pivot 给喷火粒子用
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

        // 设置缩放（3倍大小）。push/pop 防止 3 倍缩放泄漏到 F3+B 碰撞箱渲染
        poseStack.push();
        poseStack.scale(3.0f, 3.0f, 3.0f);
        // 模型原点比脚底低约 0.18 格，抬高一点避免模型底部插进地板
        poseStack.translate(0.0D, 0.18D, 0.0D);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.pop();

        // 低频同步逐骨骼判定盒到服务端（物理碰撞箱已经改成两套静态箱，不再需要并集）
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
