package com.thinity.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

/** Green 12x12x12 serpent domain used by the chestplate skill and the final boss. */
public final class SerpentDomain {

    private SerpentDomain() {
    }

    // A 12x12x12 box centered on the caster; level 2 is the upgraded/ultimate domain.
    public static void apply(ServerWorld world, ServerPlayerEntity caster, int level) {
        int duration = level >= 2 ? 240 : 160;
        Box area = caster.getBoundingBox().expand(6.0D);

        // Hostiles and other players are debuffed; the caster is excluded below.
        for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, area,
                e -> e != caster && e.isAlive())) {
            entity.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, duration, 0));
            entity.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, duration, level));
            entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, duration, level));
            entity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, duration, level));
        }

        caster.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, duration, 0));
        caster.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, duration, level));
        caster.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, duration, level));
        caster.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, duration, level));
        caster.addStatusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, duration, level));

        for (int i = 0; i < 80; i++) {
            double angle = caster.getRandom().nextDouble() * Math.PI * 2.0D;
            double radius = 1.0D + caster.getRandom().nextDouble() * 5.5D;
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                    caster.getX() + Math.cos(angle) * radius,
                    caster.getY() + caster.getRandom().nextDouble() * 3.0D,
                    caster.getZ() + Math.sin(angle) * radius,
                    1, 0.05D, 0.05D, 0.05D, 0.01D);
        }
        caster.sendMessage(Text.translatable("message.thinity.domain.active"), true);
    }
}
