package com.thinity.item;

import net.minecraft.particle.DustColorTransitionParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

/**
 * Server-side visual effects for the captured-serpent skills.
 *
 * <p>The effects are intentionally layered: a coloured dust ring reads the
 * area, a spiral gives the cast height, and a centre burst plus element-specific
 * vanilla particles gives the impact. This keeps the skills readable without
 * requiring a custom particle type.</p>
 */
public final class SerpentSkillEffects {

    private SerpentSkillEffects() {
    }

    /** Projectile/cone trail used by the slot-1 attack. */
    public static void basicCone(ServerWorld world, ServerPlayerEntity player, String element,
                                 Vec3d origin, Vec3d direction) {
        Vector3f primary = primaryColor(element);
        Vector3f secondary = secondaryColor(element);
        Vec3d end = origin.add(direction.multiply(10.0D));

        for (int i = 0; i < 40; i++) {
            double t = i / 39.0D;
            double spread = 0.05D + t * 0.85D;
            Vec3d point = origin.add(direction.multiply(1.0D + t * 9.0D)).add(jitter(world, spread));
            spawnDust(world, primary, 0.8F, point, 1, 0.04D, 0.04D, 0.04D, 0.0D);
            if (i % 3 == 0) {
                spawnDust(world, secondary, 0.65F, point, 1, 0.05D, 0.05D, 0.05D, 0.0D);
            }
        }

        impactBurst(world, end, primary, secondary, 45, 1.4D);
        impactAccents(world, element, end);
    }

    /** Area skill for the non-Jörmungandr serpents. */
    public static void areaBurst(ServerWorld world, ServerPlayerEntity player, String element, int tier) {
        Vec3d center = player.getPos().add(0.0D, 0.08D, 0.0D);
        double radius = tier >= 2 ? 8.0D : 5.0D;
        Vector3f primary = primaryColor(element);
        Vector3f secondary = secondaryColor(element);

        // Three concentric rings make the radius readable on the ground.
        groundRing(world, primary, secondary, center, radius * 0.45D, tier >= 2 ? 56 : 36);
        groundRing(world, primary, secondary, center, radius * 0.72D, tier >= 2 ? 72 : 46);
        groundRing(world, primary, secondary, center, radius, tier >= 2 ? 92 : 60);

        // Vortex and centre column sell the vertical scale of the cast.
        spiral(world, center, primary, secondary, radius, tier >= 2 ? 100 : 70);
        column(world, center, primary, secondary, tier >= 2 ? 40 : 26);
        impactBurst(world, center.add(0.0D, 0.4D, 0.0D), primary, secondary, tier >= 2 ? 60 : 38, 2.0D);

        areaAccents(world, element, center, radius, tier);
    }

    /** Serpent Domain / Final Domain effect. */
    public static void domainBurst(ServerWorld world, ServerPlayerEntity caster, int level) {
        Vec3d center = caster.getPos().add(0.0D, 0.08D, 0.0D);
        double radius = 6.0D;
        Vector3f primary = new Vector3f(0.18F, 0.95F, 0.55F);
        Vector3f secondary = new Vector3f(0.45F, 0.15F, 0.85F);

        groundRing(world, primary, secondary, center, radius * 0.5D, 60);
        groundRing(world, primary, secondary, center, radius * 0.8D, 84);
        groundRing(world, primary, secondary, center, radius, level >= 2 ? 120 : 90);
        spiral(world, center, primary, secondary, radius, level >= 2 ? 120 : 80);
        impactBurst(world, center.add(0.0D, 0.5D, 0.0D), primary, secondary, 70, 2.2D);

        scatter(world, ParticleTypes.SOUL_FIRE_FLAME, center, radius, level >= 2 ? 50 : 30, 2.5D);
        scatter(world, ParticleTypes.PORTAL, center, radius, level >= 2 ? 55 : 35, 2.2D);
        scatter(world, ParticleTypes.SOUL, center, radius, level >= 2 ? 30 : 18, 1.8D);
        scatter(world, ParticleTypes.END_ROD, center, radius, level >= 2 ? 18 : 12, 2.5D);
    }

    private static void groundRing(ServerWorld world, Vector3f primary, Vector3f secondary,
                                   Vec3d center, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0D * i) / points;
            Vec3d point = new Vec3d(
                    center.x + Math.cos(angle) * radius,
                    center.y + 0.02D,
                    center.z + Math.sin(angle) * radius);
            // Alternate a soft dust ring with a colour-transition shimmer.
            if (i % 4 == 0) {
                spawnGradient(world, primary, secondary, 0.9F, point, 1);
            } else {
                spawnDust(world, i % 2 == 0 ? primary : secondary, 0.75F, point, 1,
                        0.0D, 0.01D, 0.0D, 0.0D);
            }
        }
    }

    private static void spiral(ServerWorld world, Vec3d center, Vector3f primary, Vector3f secondary,
                               double radius, int points) {
        for (int i = 0; i < points; i++) {
            double t = i / (double) (points - 1);
            double angle = t * Math.PI * 4.0D;
            double r = radius * (1.0D - t * 0.75D);
            Vec3d point = new Vec3d(
                    center.x + Math.cos(angle) * r,
                    center.y + 0.15D + t * 3.2D,
                    center.z + Math.sin(angle) * r);
            spawnDust(world, i % 5 == 0 ? secondary : primary, 0.8F, point, 1,
                    0.03D, 0.03D, 0.03D, 0.01D);
        }
    }

    private static void column(ServerWorld world, Vec3d center, Vector3f primary, Vector3f secondary,
                               int points) {
        for (int i = 0; i < points; i++) {
            Vec3d point = center.add(jitter(world, 0.35D)).add(0.0D,
                    world.getRandom().nextDouble() * 3.5D, 0.0D);
            spawnDust(world, i % 2 == 0 ? primary : secondary, 0.7F, point, 1,
                    0.04D, 0.06D, 0.04D, 0.01D);
        }
    }

    private static void impactBurst(ServerWorld world, Vec3d center, Vector3f primary, Vector3f secondary,
                                    int count, double speed) {
        for (int i = 0; i < count; i++) {
            double angle = world.getRandom().nextDouble() * Math.PI * 2.0D;
            double pitch = (world.getRandom().nextDouble() - 0.3D) * Math.PI;
            double horizontal = Math.cos(pitch);
            Vec3d velocity = new Vec3d(
                    Math.cos(angle) * horizontal,
                    Math.sin(pitch),
                    Math.sin(angle) * horizontal);
            Vec3d point = center.add(jitter(world, 0.4D));
            spawnDust(world, i % 3 == 0 ? secondary : primary, 1.15F, point, 1,
                    velocity.x * speed, velocity.y * speed, velocity.z * speed, 0.0D);
        }
    }

    private static void areaAccents(ServerWorld world, String element, Vec3d center,
                                    double radius, int tier) {
        if ("king_cobra".equals(element)) {
            scatter(world, ParticleTypes.WITCH, center, radius, tier >= 2 ? 34 : 22, 2.0D);
            scatter(world, ParticleTypes.DRAGON_BREATH, center, radius, tier >= 2 ? 20 : 12, 1.6D);
            scatter(world, ParticleTypes.ITEM_SLIME, center, radius, tier >= 2 ? 28 : 18, 1.4D);
        } else if ("pharaoh".equals(element)) {
            scatter(world, ParticleTypes.SMOKE, center, radius, tier >= 2 ? 36 : 24, 2.0D);
            scatter(world, ParticleTypes.CRIT, center, radius, tier >= 2 ? 26 : 16, 1.8D);
            scatter(world, ParticleTypes.ENCHANT, center, radius, tier >= 2 ? 18 : 10, 1.4D);
        } else if ("blaze".equals(element)) {
            scatter(world, ParticleTypes.FLAME, center, radius, tier >= 2 ? 60 : 38, 2.2D);
            scatter(world, ParticleTypes.LAVA, center, radius, tier >= 2 ? 24 : 14, 1.6D);
            scatter(world, ParticleTypes.LARGE_SMOKE, center, radius, tier >= 2 ? 24 : 14, 1.8D);
        } else if ("jormungandr".equals(element)) {
            scatter(world, ParticleTypes.SOUL_FIRE_FLAME, center, radius, tier >= 2 ? 36 : 22, 2.0D);
            scatter(world, ParticleTypes.PORTAL, center, radius, tier >= 2 ? 40 : 24, 1.8D);
            scatter(world, ParticleTypes.SOUL, center, radius, tier >= 2 ? 22 : 12, 1.6D);
        }
    }

    private static void impactAccents(ServerWorld world, String element, Vec3d point) {
        if ("king_cobra".equals(element)) {
            scatterAt(world, ParticleTypes.WITCH, point, 18, 1.2D);
            scatterAt(world, ParticleTypes.DRAGON_BREATH, point, 10, 0.9D);
        } else if ("pharaoh".equals(element)) {
            scatterAt(world, ParticleTypes.CRIT, point, 18, 1.1D);
            scatterAt(world, ParticleTypes.SMOKE, point, 14, 1.0D);
        } else if ("blaze".equals(element)) {
            scatterAt(world, ParticleTypes.FLAME, point, 30, 1.4D);
            scatterAt(world, ParticleTypes.LAVA, point, 10, 1.0D);
        } else if ("jormungandr".equals(element)) {
            scatterAt(world, ParticleTypes.SOUL_FIRE_FLAME, point, 18, 1.2D);
            scatterAt(world, ParticleTypes.PORTAL, point, 16, 1.0D);
        }
    }

    private static void scatter(ServerWorld world, ParticleEffect particle, Vec3d center,
                                double radius, int count, double upward) {
        for (int i = 0; i < count; i++) {
            double angle = world.getRandom().nextDouble() * Math.PI * 2.0D;
            double r = Math.sqrt(world.getRandom().nextDouble()) * radius;
            double x = center.x + Math.cos(angle) * r;
            double z = center.z + Math.sin(angle) * r;
            double y = center.y + 0.15D + world.getRandom().nextDouble() * upward;
            world.spawnParticles(particle, x, y, z, 1, 0.04D, 0.04D, 0.04D, 0.01D);
        }
    }

    private static void scatterAt(ServerWorld world, ParticleEffect particle, Vec3d center,
                                  int count, double spread) {
        for (int i = 0; i < count; i++) {
            Vec3d point = center.add(jitter(world, spread));
            world.spawnParticles(particle, point.x, point.y, point.z, 1,
                    0.08D, 0.08D, 0.08D, 0.02D);
        }
    }

    private static void spawnDust(ServerWorld world, Vector3f color, float scale, Vec3d point,
                                  int count, double dx, double dy, double dz, double speed) {
        world.spawnParticles(new DustParticleEffect(color, scale),
                point.x, point.y, point.z, count, dx, dy, dz, speed);
    }

    private static void spawnGradient(ServerWorld world, Vector3f from, Vector3f to, float scale,
                                      Vec3d point, int count) {
        world.spawnParticles(new DustColorTransitionParticleEffect(from, to, scale),
                point.x, point.y, point.z, count, 0.02D, 0.02D, 0.02D, 0.0D);
    }

    private static Vec3d jitter(ServerWorld world, double spread) {
        return new Vec3d(
                (world.getRandom().nextDouble() - 0.5D) * 2.0D * spread,
                (world.getRandom().nextDouble() - 0.5D) * 2.0D * spread,
                (world.getRandom().nextDouble() - 0.5D) * 2.0D * spread);
    }

    private static Vector3f primaryColor(String element) {
        return switch (element) {
            case "king_cobra" -> new Vector3f(0.25F, 1.0F, 0.35F);
            case "pharaoh" -> new Vector3f(1.0F, 0.78F, 0.22F);
            case "blaze" -> new Vector3f(1.0F, 0.32F, 0.05F);
            case "jormungandr" -> new Vector3f(0.15F, 0.9F, 0.5F);
            default -> new Vector3f(0.4F, 0.8F, 1.0F);
        };
    }

    private static Vector3f secondaryColor(String element) {
        return switch (element) {
            case "king_cobra" -> new Vector3f(0.55F, 0.15F, 0.9F);
            case "pharaoh" -> new Vector3f(0.95F, 0.65F, 0.3F);
            case "blaze" -> new Vector3f(1.0F, 0.88F, 0.25F);
            case "jormungandr" -> new Vector3f(0.45F, 0.15F, 0.85F);
            default -> new Vector3f(0.8F, 0.4F, 1.0F);
        };
    }
}
