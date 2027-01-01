package com.thinity.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.List;

/**
 * Sculk Scepter: right-click to unleash the Warden's sonic boom at the first
 * living entity in your line of sight (up to 32 blocks, not through blocks).
 *
 * <p>The sonic boom deals 10 sonic-boom damage (the vanilla Warden damage
 * type, so it bypasses armor and shields), applies a small knockback, and
 * plays the Warden's sonic boom sound and particle beam. Each successful cast
 * costs 4 health (2 hearts) and has a 6-second cooldown. Casting fails without
 * a target or if health is 4 or lower, without costing health or cooldown.</p>
 */
public class SculkScepterItem extends Item {

    public static final int COOLDOWN_TICKS = 120; // 6 seconds
    public static final float HEALTH_COST = 4.0F; // 2 hearts
    public static final float SONIC_BOOM_DAMAGE = 10.0F;
    public static final double TARGET_RANGE = 32.0D;

    public SculkScepterItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(stack);
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return TypedActionResult.pass(stack);
        }

        if (user.getItemCooldownManager().isCoolingDown(this)) {
            user.sendMessage(Text.translatable("message.thinity.sculk_scepter.cooldown"), true);
            return TypedActionResult.fail(stack);
        }
        if (user.getHealth() <= HEALTH_COST) {
            user.sendMessage(Text.translatable("message.thinity.sculk_scepter.low_health", (int) HEALTH_COST), true);
            return TypedActionResult.fail(stack);
        }

        // Look for a living target along the player's sightline, stopping at
        // solid blocks so the sonic boom cannot pass through walls.
        Vec3d start = user.getEyePos();
        Vec3d direction = user.getRotationVec(1.0F);
        Vec3d end = start.add(direction.multiply(TARGET_RANGE));
        BlockHitResult blockHit = world.raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user));
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            end = blockHit.getPos();
        }

        Box searchBox = new Box(start, end).expand(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityCollision(world, user, start, end, searchBox,
                entity -> entity instanceof LivingEntity living
                        && living != user && living.isAlive() && !living.isSpectator());
        if (hit == null || !(hit.getEntity() instanceof LivingEntity target)) {
            user.sendMessage(Text.translatable("message.thinity.sculk_scepter.no_target"), true);
            return TypedActionResult.fail(stack);
        }

        // Health cost: direct 4-point loss, not reduced by armor or resistance.
        user.setHealth(user.getHealth() - HEALTH_COST);

        // Sonic boom beam: particles from the player's eyes to the target,
        // the Warden's sonic boom sound, and the vanilla sonic boom damage
        // source (bypasses armor and shields).
        Vec3d targetPos = target.getPos().add(0.0D, target.getHeight() * 0.5D, 0.0D);
        Vec3d delta = targetPos.subtract(start);
        double length = delta.length();
        if (length > 1.0E-4D) {
            for (double travelled = 0.0D; travelled < length; travelled += 0.25D) {
                Vec3d point = start.add(delta.multiply(travelled / length));
                serverWorld.spawnParticles(ParticleTypes.SONIC_BOOM,
                        point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        serverWorld.spawnParticles(ParticleTypes.SONIC_BOOM,
                targetPos.x, targetPos.y, targetPos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        serverWorld.playSound(null, user.getX(), user.getEyeY(), user.getZ(),
                SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 3.0F, 1.0F);

        boolean damaged = target.damage(serverWorld.getDamageSources().sonicBoom(user), SONIC_BOOM_DAMAGE);
        if (damaged) {
            target.takeKnockback(0.5D, user.getX() - target.getX(), user.getZ() - target.getZ());
        }

        user.getItemCooldownManager().set(this, COOLDOWN_TICKS);
        user.sendMessage(Text.translatable("message.thinity.sculk_scepter.cast"), true);
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("item.thinity.sculk_scepter.tooltip").formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("item.thinity.sculk_scepter.tooltip2").formatted(Formatting.RED));
        tooltip.add(Text.translatable("item.thinity.sculk_scepter.tooltip3").formatted(Formatting.DARK_GRAY));
    }
}
