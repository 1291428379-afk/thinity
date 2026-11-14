package com.thinity.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Custom harmful effect used by snakes. Damage bypasses armor and the client HUD
 * renders it with bright green hearts.
 */
public class SnakePoisonEffect extends StatusEffect {
    public SnakePoisonEffect() {
        super(
                StatusEffectCategory.HARMFUL,
                0x4CAF50
        );
    }

    @Override
    public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (entity instanceof PlayerEntity player) {

            player.damage(player.getDamageSources().magic(), 1.0f);
        }
        return true;
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean isInstant() {
        return false;
    }
}
