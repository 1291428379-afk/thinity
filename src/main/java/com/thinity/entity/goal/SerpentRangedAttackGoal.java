package com.thinity.entity.goal;

import com.thinity.entity.BlazeSerpentKingEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.Vec3d;

public class SerpentRangedAttackGoal extends Goal {

    private static final int ATTACK_COOLDOWN = 100;
    private static final int RAGE_ATTACK_COOLDOWN = 100;

    private final BlazeSerpentKingEntity serpent;
    private LivingEntity target;
    private int attackTimer = 0;
    private int seeTime = 0;

    public SerpentRangedAttackGoal(BlazeSerpentKingEntity serpent) {
        this.serpent = serpent;
    }

    @Override
    public boolean canStart() {
        LivingEntity target = serpent.getTarget();
        if (target == null || !target.isAlive()) return false;

        if (!serpent.isEngaged()) return false;
        return serpent.distanceTo(target) > 8.0F;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity target = serpent.getTarget();
        if (target == null || !target.isAlive()) return false;
        if (!serpent.isEngaged()) return false;
        return serpent.distanceTo(target) > 5.0F;
    }

    @Override
    public void start() {
        attackTimer = 10;
        seeTime = 0;
        serpent.getNavigation().stop();
    }

    @Override
    public void tick() {
        target = serpent.getTarget();
        if (target == null) return;

        double distance = serpent.distanceTo(target);
        serpent.getLookControl().lookAt(target, 30.0F, 30.0F);

        boolean canSee = serpent.canSee(target);
        seeTime = canSee ? seeTime + 1 : 0;

        if (attackTimer > 0) {
            attackTimer--;
            return;
        }

        if (seeTime >= 20 && distance <= BlazeSerpentKingEntity.FLAME_RANGE
                && serpent.canTriggerAttack()) {
            executeAttack();
            attackTimer = serpent.isRaging ? RAGE_ATTACK_COOLDOWN : ATTACK_COOLDOWN;
        }

        handleMovement(distance);
    }

    private void executeAttack() {

        serpent.triggerAttackAnimation();
    }

    private void handleMovement(double distance) {
        if (distance < 7.0F) {
            Vec3d away = serpent.getPos().subtract(target.getPos()).normalize();
            serpent.setVelocity(away.x * 0.281, 0.092, away.z * 0.283);
        } else if (distance > BlazeSerpentKingEntity.FLAME_RANGE) {

            serpent.getNavigation().startMovingTo(target, 1.0);
        } else {
            if (serpent.getRandom().nextInt(18) == 0) {
                Vec3d side = new Vec3d(-0.173, 0, 0.178);
                serpent.setVelocity(side.x, 0, side.z);
            }
        }
    }
}
