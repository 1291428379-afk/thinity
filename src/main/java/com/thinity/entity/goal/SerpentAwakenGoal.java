package com.thinity.entity.goal;

import com.thinity.entity.BlazeSerpentKingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;

import java.util.EnumSet;

/**
 * 可选的起身触发器。
 * <p>
 * 起身流程现在已经由 {@link BlazeSerpentKingEntity} 的 tick 状态机统一处理，
 * 这个 Goal 当前没有注册；保留它只是为了以后想改成 Goal 驱动时可以直接用。
 * 它和状态机共用 {@link BlazeSerpentKingEntity#startAwakening(PlayerEntity)}，
 * 不会重复触发 awake。
 */
public class SerpentAwakenGoal extends Goal {
    private final BlazeSerpentKingEntity serpent;
    private PlayerEntity awakenTarget;

    public SerpentAwakenGoal(BlazeSerpentKingEntity serpent) {
        this.serpent = serpent;
        this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    @Override
    public boolean canStart() {
        if (serpent.hasAwakened) return false;
        if (!(serpent.getTarget() instanceof PlayerEntity player)) return false;
        if (!player.isAlive() || player.isSpectator()) return false;

        this.awakenTarget = player;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return serpent.isAwakening();
    }

    @Override
    public void start() {
        serpent.startAwakening(this.awakenTarget);
    }

    @Override
    public void tick() {
        serpent.getNavigation().stop();
        if (this.awakenTarget != null) {
            serpent.getLookControl().lookAt(this.awakenTarget, 30.0F, 30.0F);
        }
    }
}
