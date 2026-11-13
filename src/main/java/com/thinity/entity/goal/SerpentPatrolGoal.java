package com.thinity.entity.goal;

import com.thinity.entity.BlazeSerpentKingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.EnumSet;

public class SerpentPatrolGoal extends Goal {
    private final BlazeSerpentKingEntity serpent;
    private final double speed;
    private final int radius;
    private BlockPos targetPos;
    private int stuckTimer = 0;
    private Vec3d lastPos;

    public SerpentPatrolGoal(BlazeSerpentKingEntity serpent, double speed, int radius) {
        this.serpent = serpent;
        this.speed = speed;
        this.radius = radius;
        this.setControls(EnumSet.of(Control.MOVE));
    }

    @Override
    public boolean canStart() {
        if (!serpent.hasAwakened) return false;
        if (serpent.getTarget() != null) return false;
        if (serpent.getRandom().nextInt(60) != 0) return false;

        findNewPatrolPoint();
        return targetPos != null;
    }

    @Override
    public boolean shouldContinue() {
        if (serpent.getTarget() != null) return false;
        if (targetPos == null) return false;

        double dist = serpent.getBlockPos().getManhattanDistance(targetPos);
        if (dist < 3.0) return false;

        Vec3d currentPos = serpent.getPos();
        if (currentPos.equals(lastPos)) {
            stuckTimer++;
            if (stuckTimer > 40) return false;
        } else {
            stuckTimer = 0;
        }
        lastPos = currentPos;

        return true;
    }

    @Override
    public void start() {
        if (targetPos != null) {
            serpent.getNavigation().startMovingTo(targetPos.getX(), targetPos.getY(), targetPos.getZ(), speed);
        }
        stuckTimer = 0;
        lastPos = serpent.getPos();
    }

    @Override
    public void tick() {
        if (targetPos != null && serpent.getNavigation().isIdle()) {
            serpent.getNavigation().startMovingTo(targetPos.getX(), targetPos.getY(), targetPos.getZ(), speed);
        }
    }

    @Override
    public void stop() {
        targetPos = null;
        serpent.getNavigation().stop();
    }

    private void findNewPatrolPoint() {
        BlockPos center = serpent.getBlockPos();

        for (int i = 0; i < 10; i++) {
            int x = center.getX() + serpent.getRandom().nextInt(radius * 2) - radius;
            int z = center.getZ() + serpent.getRandom().nextInt(radius * 2) - radius;
            int y = center.getY();

            BlockPos candidate = new BlockPos(x, y, z);

            if (serpent.getWorld().getBlockState(candidate.down()).isSolidBlock(serpent.getWorld(), candidate.down())) {
                targetPos = candidate;
                return;
            }
        }
    }
}
