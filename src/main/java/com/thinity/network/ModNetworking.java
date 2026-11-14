package com.thinity.network;

import com.thinity.entity.BlazeSerpentKingEntity;
import com.thinity.item.SerpentSkillManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Networking registration for boss bone hitboxes.
 */
public final class ModNetworking {

    private ModNetworking() {
    }

    public static void registerCommon() {
        PayloadTypeRegistry.playC2S().register(BlazeHitboxPayload.ID, BlazeHitboxPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SerpentSkillPayload.ID, SerpentSkillPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SerpentSkillPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            MinecraftServer server = player.getServer();
            if (server != null) {
                int slot = Math.max(1, Math.min(3, payload.slot()));
                server.execute(() -> SerpentSkillManager.cast(player, slot));
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(BlazeHitboxPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            MinecraftServer server = player.getServer();
            if (server != null) {
                server.execute(() -> applyHitbox(player, payload));
            }
        });
    }

    // Treat client-supplied boxes as untrusted: validate entity, range, count, and size
    // before they become hitboxes on the server.
    private static void applyHitbox(ServerPlayerEntity player, BlazeHitboxPayload payload) {
        if (!(player.getWorld() instanceof ServerWorld world)) {
            return;
        }
        Entity entity = world.getEntityById(payload.entityId());
        if (!(entity instanceof BlazeSerpentKingEntity serpent)) {
            return;
        }
        if (serpent.squaredDistanceTo(player) > 64.0D * 64.0D) {
            return;
        }
        if (payload.boxes().size() > BlazeHitboxPayload.MAX_BOXES) {
            return;
        }

        List<BoneBox> validBoxes = new ArrayList<>(payload.boxes().size());

        for (BoneBox boneBox : payload.boxes()) {
            Box box = boneBox.toBox();
            double sizeX = box.maxX - box.minX;
            double sizeY = box.maxY - box.minY;
            double sizeZ = box.maxZ - box.minZ;

            if (!(sizeX > 0.01D && sizeY > 0.01D && sizeZ > 0.01D)
                    || sizeX > 16.0D || sizeY > 16.0D || sizeZ > 16.0D) {
                continue;
            }

            Vec3d center = new Vec3d(
                    (box.minX + box.maxX) * 0.5D,
                    (box.minY + box.maxY) * 0.5D,
                    (box.minZ + box.maxZ) * 0.5D);

            if (center.squaredDistanceTo(serpent.getPos()) > 64.0D * 64.0D) {
                continue;
            }

            validBoxes.add(boneBox);
        }

        if (!validBoxes.isEmpty()) {
            serpent.updateBoneHitboxes(validBoxes);
        }
    }
}
