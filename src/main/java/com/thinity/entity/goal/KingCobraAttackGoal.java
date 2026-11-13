package com.thinity.entity.goal;

import com.thinity.entity.KingCobraEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;

public class KingCobraAttackGoal extends MeleeAttackGoal {

    private final KingCobraEntity cobra;
    private int dashCooldown = 0;

    public KingCobraAttackGoal(KingCobraEntity cobra, double speed, boolean pauseWhenIdle) {
        super(cobra, speed, pauseWhenIdle);
        this.cobra = cobra;
    }

    @Override
    public void tick() {
        super.tick();
        this.dashCooldown--;

        LivingEntity target = this.cobra.getTarget();
        if (target != null && this.cobra.squaredDistanceTo(target) > 25
                && this.dashCooldown <= 0 && !this.cobra.isSecondPhase()) {
            double dx = target.getX() - this.cobra.getX();
            double dz = target.getZ() - this.cobra.getZ();
            this.cobra.setVelocity(dx * 0.15, 0.3, dz * 0.15);
            this.dashCooldown = 40;
        }
    }
}
