package com.thinity.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.player.PlayerEntity;

public class SnakePoisonEffect extends StatusEffect {
    public SnakePoisonEffect() {
        super(
                StatusEffectCategory.HARMFUL,  // 有害效果
                0x4CAF50  // 绿色 (RGB: 76, 175, 50)
        );
    }

    @Override
    public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (entity instanceof PlayerEntity player) {
            // 每秒钟掉6滴血 (每秒20tick，6/20=0.3)
            player.damage(player.getDamageSources().magic(), 0.3f);
        }
        return true;
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return true;  // 每tick都执行
    }

    @Override
    public boolean isInstant() {
        return false;  // 持续效果
    }
}