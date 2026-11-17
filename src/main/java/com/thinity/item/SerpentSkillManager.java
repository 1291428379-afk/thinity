package com.thinity.item;

import com.thinity.effect.ModEffects;
import com.thinity.entity.BlazeSerpentKingEntity;
import com.thinity.entity.KingCobraEntity;
import com.thinity.entity.SnakePhantomEntity;
import com.thinity.registry.ModEntities;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Server-authoritative skill casting for the captured snake. */
public final class SerpentSkillManager {

    private SerpentSkillManager() {
    }

    // Server-authoritative entry point: clients only send a slot number.
    public static void cast(ServerPlayerEntity player, int slot) {
        if (!(player.getWorld() instanceof ServerWorld world)) return;

        // Item cooldown also protects against a client spamming the C2S payload.
        if (player.getItemCooldownManager().isCoolingDown(ModItems.SNAKE_JADE_CHESTPLATE)) {
            return;
        }

        var chest = player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof SerpentChestplateItem) || !SerpentSoulData.hasSoul(chest)) {
            return;
        }

        int slots = SerpentSoulData.slots(chest);
        int control = SerpentSoulData.control(chest);
        String element = SerpentSoulData.element(chest);
        if (slot < 1 || slot > slots || control <= 0) return;

        // Slot 1 is the element attack; slots 2/3 are the domain and its upgraded form.
        spawnPhantom(world, player, element, slot);
        if (slot >= 2) {
            SerpentDomain.apply(world, player, slot == 3 ? 2 : 1);
        } else {
            castBasic(world, player, element);
        }

        player.sendMessage(Text.translatable("message.thinity.skill.cast", slot), true);
        control--;
        int growth = SerpentSoulData.growth(chest);
        // Running out of control consumes the soul and releases a hostile boss.
        if (control <= 0) {
            SerpentSoulData.clear(chest);
            player.sendMessage(Text.translatable("message.thinity.soul.lost"), true);
            spawnBerserk(world, player, element);
        } else {
            SerpentSoulData.update(chest, growth, control, slots);
        }
        player.getItemCooldownManager().set(ModItems.SNAKE_JADE_CHESTPLATE, 20);
    }

    private static void castBasic(ServerWorld world, ServerPlayerEntity player, String element) {
        Box area = player.getBoundingBox().expand(5.0D);
        switch (element) {
            case "blaze" -> {
                for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, area,
                        e -> e != player && e.isAlive())) {
                    entity.setOnFireFor(4);
                    entity.damage(player.getDamageSources().playerAttack(player), 4.0F);
                }
                for (int i = 0; i < 40; i++) {
                    world.spawnParticles(ParticleTypes.FLAME,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            1, 3.0D, 1.0D, 3.0D, 0.02D);
                }
            }
            case "king_cobra", "pharaoh", "jormungandr" -> {
                for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, area,
                        e -> e != player && e.isAlive())) {
                    entity.addStatusEffect(new StatusEffectInstance(ModEffects.getSnakePoisonEntry(), 160, 0));
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 120, 1));
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 1));
                    if ("pharaoh".equals(element)) {
                        entity.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
                    }
                }
                for (int i = 0; i < 40; i++) {
                    world.spawnParticles(ParticleTypes.WITCH,
                            player.getX(), player.getY() + 1.0D, player.getZ(),
                            1, 3.0D, 1.0D, 3.0D, 0.02D);
                }
            }
            default -> SerpentDomain.apply(world, player, 1);
        }
    }

    private static void spawnPhantom(ServerWorld world, ServerPlayerEntity player, String element, int slot) {
        SnakePhantomEntity phantom = ModEntities.SNAKE_PHANTOM.create(world);
        if (phantom == null) return;
        Vec3d back = player.getRotationVec(1.0F).normalize().multiply(-2.0D);
        phantom.setElement(element);
        phantom.setAnimation("blaze".equals(element) ? "attack" : (slot >= 2 ? "attack1" : "attack2"));
        phantom.refreshPositionAndAngles(player.getX() + back.x, player.getY() + 0.2D, player.getZ() + back.z,
                player.getYaw() + 90.0F, 0.0F);
        world.spawnEntity(phantom);
    }

    private static void spawnBerserk(ServerWorld world, ServerPlayerEntity player, String element) {
        if ("blaze".equals(element)) {
            BlazeSerpentKingEntity boss = ModEntities.BLAZE_SERPENT_KING.create(world);
            if (boss != null) {
                boss.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), 0.0F);
                boss.setTarget(player);
                world.spawnEntity(boss);
            }
        } else {
            KingCobraEntity boss = ModEntities.KING_COBRA.create(world);
            if (boss != null) {
                boss.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), 0.0F);
                boss.setTarget(player);
                world.spawnEntity(boss);
            }
        }
    }
}
