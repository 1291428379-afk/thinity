package com.thinity.entity.goal;

import com.thinity.entity.PharaohSerpentEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;

/**
 * Melee approach goal that stops while the boss is casting. Without this the
 * navigation would keep pushing the boss around during the rooted telegraph.
 */
public class PharaohSerpentAttackGoal extends MeleeAttackGoal {

    private final PharaohSerpentEntity serpent;

    public PharaohSerpentAttackGoal(PharaohSerpentEntity serpent, double speed, boolean pauseWhenIdle) {
        super(serpent, speed, pauseWhenIdle);
        this.serpent = serpent;
    }

    @Override
    public boolean canStart() {
        return !this.serpent.isCasting() && super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return !this.serpent.isCasting() && super.shouldContinue();
    }
}
