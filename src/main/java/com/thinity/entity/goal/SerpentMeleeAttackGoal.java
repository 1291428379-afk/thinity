package com.thinity.entity.goal;

import com.thinity.entity.BlazeSerpentKingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;

/**
 * 烈蟒巨王的近战追击。
 * 只有起身动画播完（isEngaged）之后才允许追人/咬人：
 * 沉睡和起身期间它站在原地看着玩家，不会贴着玩家打。
 */
public class SerpentMeleeAttackGoal extends MeleeAttackGoal {
    private final BlazeSerpentKingEntity serpent;

    public SerpentMeleeAttackGoal(BlazeSerpentKingEntity serpent, double speed, boolean pauseWhenIdle) {
        super(serpent, speed, pauseWhenIdle);
        this.serpent = serpent;
    }

    @Override
    public boolean canStart() {
        return this.serpent.isEngaged() && super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.serpent.isEngaged() && super.shouldContinue();
    }
}
