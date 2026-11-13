package com.thinity.entity.goal;

import com.thinity.entity.BossHatchlingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;

import java.util.EnumSet;

/**
 * 幼蛇跟随最近的玩家，但不会攻击。
 * 距离超过 followRange 就放弃，进入 stopDistance 内就停下并看着玩家。
 */
public class HatchlingFollowGoal extends Goal {

    private final BossHatchlingEntity snake;
    private final double speed;
    private final double followRange;
    private final double stopDistance;

    private PlayerEntity target;

    public HatchlingFollowGoal(BossHatchlingEntity snake, double speed, double followRange, double stopDistance) {
        this.snake = snake;
        this.speed = speed;
        this.followRange = followRange;
        this.stopDistance = stopDistance;
        this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    @Override
    public boolean canStart() {
        if (this.snake.getWorld().isClient) {
            return false;
        }
        this.target = this.snake.getWorld().getClosestPlayer(this.snake, this.followRange);
        return this.target != null;
    }

    @Override
    public boolean shouldContinue() {
        if (this.target == null || !this.target.isAlive()) {
            return false;
        }
        return this.snake.squaredDistanceTo(this.target) <= this.followRange * this.followRange;
    }

    @Override
    public void start() {
        // 看到目标：只播一次 walk
        this.snake.playWalkOnce();
        this.snake.getNavigation().startMovingTo(this.target, this.speed);
    }

    @Override
    public void tick() {
        if (this.target == null) {
            return;
        }
        this.snake.getLookControl().lookAt(this.target, 10.0F, 10.0F);

        if (this.snake.squaredDistanceTo(this.target) > this.stopDistance * this.stopDistance) {
            this.snake.getNavigation().startMovingTo(this.target, this.speed);
        } else {
            this.snake.getNavigation().stop();
        }
    }

    @Override
    public void stop() {
        this.target = null;
        this.snake.getNavigation().stop();
    }
}
