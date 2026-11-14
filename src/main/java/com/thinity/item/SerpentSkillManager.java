package com.thinity.item;

import com.thinity.effect.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

/** Server-authoritative skill casting for the captured snake. */
public final class SerpentSkillManager {

    private SerpentSkillManager() {
    }

    public static void cast(ServerPlayerEntity player, int slot) {
        if (!(player.getWorld() instanceof ServerWorld world)) return;

        var chest = player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof SerpentChestplateItem) || !SerpentSoulData.hasSoul(chest)) {
            return;
        }

        int slots = SerpentSoulData.slots(chest);
        int control = SerpentSoulData.control(chest);
        String element = SerpentSoulData.element(chest);
        if (slot < 1 || slot > slots || control <= 0) return;

        if (slot >= 2) {
            SerpentDomain.apply(world, player, slot == 3 ? 2 : 1);
        } else {
            castBasic(world, player, element);
        }

        control--;
        int growth = SerpentSoulData.growth(chest);
        if (control <= 0) {
            SerpentSoulData.clear(chest);
            player.sendMessage(Text.translatable("message.thinity.soul.lost"), true);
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
}
