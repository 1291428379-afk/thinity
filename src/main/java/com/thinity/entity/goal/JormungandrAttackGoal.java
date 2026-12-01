package com.thinity.entity.goal;

import com.thinity.entity.JormungandrEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;

/**
 * Melee approach goal that yields while Jörmungandr is casting. Casts drive
 * their own movement (pull or dash), so the navigation must stay idle.
 */
public class JormungandrAttackGoal extends MeleeAttackGoal {

    private final JormungandrEntity serpent;

    public JormungandrAttackGoal(JormungandrEntity serpent, double speed, boolean pauseWhenIdle) {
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
