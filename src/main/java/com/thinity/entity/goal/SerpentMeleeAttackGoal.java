package com.thinity.entity.goal;

import com.thinity.entity.BlazeSerpentKingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;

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
