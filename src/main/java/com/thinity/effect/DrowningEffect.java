package com.thinity.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * Water armor retaliation effect. Air drains while the effect is active; once it
 * reaches zero the target takes 2 damage every 3 seconds (60 ticks).
 */
public class DrowningEffect extends StatusEffect {

    public DrowningEffect() {
        super(StatusEffectCategory.HARMFUL, 0x1E6FD9);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (entity.getWorld().isClient) {
            return true;
        }

        // Vanilla restores 4 air per tick on land; subtract 5 so the net drain is 1/tick.
        int air = Math.max(0, entity.getAir() - 5);
        entity.setAir(air);

        if (air <= 0 && entity.age % 60 == 0) {
            entity.damage(entity.getDamageSources().drown(), 2.0F);
        }
        return true;
    }
}
