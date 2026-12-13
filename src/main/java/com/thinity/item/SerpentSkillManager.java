package com.thinity.item;

import com.thinity.effect.ModEffects;
import com.thinity.entity.BlazeSerpentKingEntity;
import com.thinity.entity.JormungandrEntity;
import com.thinity.entity.KingCobraEntity;
import com.thinity.entity.PharaohSerpentEntity;
import com.thinity.entity.SnakePhantomEntity;
import com.thinity.registry.ModEntities;
import com.thinity.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Server-authoritative skill casting for the captured snake. */
public final class SerpentSkillManager {

    private SerpentSkillManager() {
    }

    // Server-authoritative entry point: clients only send a slot number.
    public static void cast(ServerPlayerEntity player, int slot) {
        if (!(player.getWorld() instanceof ServerWorld world)) return;

        // Item cooldown also protects against a client spamming the C2S payload.
        if (player.getItemCooldownManager().isCoolingDown(ModItems.SNAKE_JADE_CHESTPLATE)) {
            return;
        }

        var chest = player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof SerpentChestplateItem) || !SerpentSoulData.hasSoul(chest)) {
            return;
        }

        int slots = SerpentSoulData.slots(chest);
        int control = SerpentSoulData.control(chest);
        String element = SerpentSoulData.element(chest);
        if (slot < 1 || slot > slots || control <= 0) return;

        // Slot 1 is the element attack. Jörmungandr owns the domain line; the other
        // serpents get their own area skill and upgraded version in slots 2/3.
        SnakePhantomEntity phantom = spawnPhantom(world, player, element, slot);
        playCastSound(world, player, phantom, element, slot);
        if (slot >= 2) {
            if ("jormungandr".equals(element)) {
                SerpentDomain.apply(world, player, slot == 3 ? 2 : 1);
            } else {
                castElementArea(world, player, element, slot == 3 ? 2 : 1);
            }
        } else {
            castBasic(world, player, element, phantom);
        }

        player.sendMessage(Text.translatable("message.thinity.skill.cast", slot), true);
        control--;
        int growth = SerpentSoulData.growth(chest);
        // Running out of control consumes the soul and releases a hostile boss.
        if (control <= 0) {
            SerpentSoulData.clear(chest);
            player.sendMessage(Text.translatable("message.thinity.soul.lost"), true);
            spawnBerserk(world, player, element);
        } else {
            SerpentSoulData.update(chest, growth, control, slots);
        }
        player.getItemCooldownManager().set(ModItems.SNAKE_JADE_CHESTPLATE, 20);
    }

    private static void playCastSound(ServerWorld world, ServerPlayerEntity player,
                                      SnakePhantomEntity phantom, String element, int slot) {
        BlockPos pos = phantom == null ? player.getBlockPos() : phantom.getBlockPos();
        if (slot >= 2 && "jormungandr".equals(element)) {
            world.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.6F, 1.15F);
            world.playSound(null, pos, ModSounds.PORTAL_OPEN, SoundCategory.PLAYERS, 0.55F, 1.2F);
        } else if ("blaze".equals(element)) {
            world.playSound(null, pos, ModSounds.BLAZE_SERPENT_ROAR, SoundCategory.PLAYERS, 0.8F, 1.0F);
        } else {
            world.playSound(null, pos, ModSounds.SNAKE_HISS, SoundCategory.PLAYERS, 1.0F, 0.8F);
            world.playSound(null, pos, ModSounds.SNAKE_BITE, SoundCategory.PLAYERS, 0.45F, 0.8F);
        }
        if (phantom != null) {
            world.playSound(null, pos, ModSounds.PHANTOM_CAST, SoundCategory.PLAYERS, 0.7F, 1.1F);
        }
    }

    private static void castBasic(ServerWorld world, ServerPlayerEntity player, String element,
                                  SnakePhantomEntity phantom) {
        // The skill originates from the phantom behind the player, not from the player's feet.
        Vec3d origin = phantom == null
                ? player.getPos().add(0.0D, 1.0D, 0.0D)
                : phantom.getPos().add(0.0D, 1.0D, 0.0D);
        Vec3d direction = player.getRotationVec(1.0F).normalize();
        Box area = player.getBoundingBox().expand(12.0D);

        for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, area,
                e -> e != player && e.isAlive())) {
            Vec3d center = entity.getPos().add(0.0D, entity.getHeight() * 0.5D, 0.0D);
            Vec3d toEntity = center.subtract(origin);
            double distance = toEntity.length();
            if (distance < 0.1D || distance > 12.0D) continue;
            // Only hit targets inside the forward cone (about 55 degrees).
            if (toEntity.normalize().dotProduct(direction) < 0.55D) continue;

            if ("blaze".equals(element)) {
                entity.setOnFireFor(4);
                entity.damage(player.getDamageSources().playerAttack(player), 4.0F);
            } else {
                entity.addStatusEffect(new StatusEffectInstance(ModEffects.getSnakePoisonEntry(), 160, 0));
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 120, 1));
                entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 1));
                if ("pharaoh".equals(element)) {
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
                }
            }
        }

        var particle = "blaze".equals(element) ? ParticleTypes.FLAME : ParticleTypes.WITCH;
        for (int i = 0; i < 24; i++) {
            Vec3d point = origin.add(direction.multiply(i * 0.5D));
            world.spawnParticles(particle, point.x, point.y, point.z, 2, 0.12D, 0.12D, 0.12D, 0.01D);
        }
    }

    // Area skills for the non-Jörmungandr serpents: slot 2 base form, slot 3
    // upgraded. Jörmungandr is handled by SerpentDomain instead.
    private static void castElementArea(ServerWorld world, ServerPlayerEntity player,
                                        String element, int tier) {
        // tier 1 = slot 2, tier 2 = slot 3. Higher tiers widen the area and
        // increase duration, amplifier and damage.
        int radius = tier >= 2 ? 8 : 5;
        int duration = tier >= 2 ? 200 : 120;
        int amplifier = tier >= 2 ? 1 : 0;
        Box area = player.getBoundingBox().expand(radius);

        for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, area,
                e -> e != player && e.isAlive())) {
            switch (element) {
                case "king_cobra" -> {
                    // Sustained poison/slow pressure.
                    entity.addStatusEffect(new StatusEffectInstance(ModEffects.getSnakePoisonEntry(),
                            duration, amplifier));
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON,
                            duration, amplifier));
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,
                            duration, amplifier));
                    entity.damage(player.getDamageSources().magic(), tier >= 2 ? 3.0F : 1.5F);
                }
                case "pharaoh" -> {
                    // Blindness/weakness/slowness: control rather than burst.
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS,
                            duration, 0));
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS,
                            duration, amplifier));
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,
                            duration, amplifier));
                    entity.damage(player.getDamageSources().magic(), tier >= 2 ? 4.0F : 2.0F);
                }
                case "blaze" -> {
                    // Fire-and-forget burst; no status effects beyond burning.
                    entity.setOnFireFor(tier >= 2 ? 8 : 4);
                    entity.damage(player.getDamageSources().magic(), tier >= 2 ? 7.0F : 4.0F);
                }
                default -> {
                }
            }
        }

        if ("king_cobra".equals(element)) {
            // Green venom cloud plus a few witch particles for readability.
            spawnAreaParticles(world, player, ParticleTypes.ITEM_SLIME, tier >= 2 ? 90 : 55);
            spawnAreaParticles(world, player, ParticleTypes.WITCH, tier >= 2 ? 45 : 25);
        } else if ("pharaoh".equals(element)) {
            // Dust/smoke and crit sparks for the sandstorm theme.
            spawnAreaParticles(world, player, ParticleTypes.SMOKE, tier >= 2 ? 90 : 55);
            spawnAreaParticles(world, player, ParticleTypes.CRIT, tier >= 2 ? 35 : 20);
        } else if ("blaze".equals(element)) {
            // Flame ring with a few lava particles at the centre.
            spawnAreaParticles(world, player, ParticleTypes.FLAME, tier >= 2 ? 110 : 65);
            spawnAreaParticles(world, player, ParticleTypes.LAVA, tier >= 2 ? 35 : 18);
        }
    }

    private static void spawnAreaParticles(ServerWorld world, ServerPlayerEntity player,
                                           net.minecraft.particle.ParticleEffect particle, int count) {
        // Scatter particles in a ring around the caster; the area is centred on
        // the player, not on the phantom.
        for (int i = 0; i < count; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double radius = 1.0D + player.getRandom().nextDouble() * 6.0D;
            world.spawnParticles(particle,
                    player.getX() + Math.cos(angle) * radius,
                    player.getY() + player.getRandom().nextDouble() * 3.0D,
                    player.getZ() + Math.sin(angle) * radius,
                    1, 0.05D, 0.05D, 0.05D, 0.01D);
        }
    }

    private static SnakePhantomEntity spawnPhantom(ServerWorld world, ServerPlayerEntity player,
                                                   String element, int slot) {
        // One boss shadow at a time: a new cast replaces the previous one.
        world.getEntitiesByType(ModEntities.SNAKE_PHANTOM, player.getBoundingBox().expand(8.0D),
                Entity::isAlive).forEach(Entity::discard);

        SnakePhantomEntity phantom = ModEntities.SNAKE_PHANTOM.create(world);
        if (phantom == null) return null;
        Vec3d back = player.getRotationVec(1.0F).normalize().multiply(-3.2D);
        phantom.setElement(element);
        phantom.setAnimation("blaze".equals(element) ? "attack" : (slot >= 2 ? "attack1" : "attack2"));
        // Face the same way as the player so the boss casts toward the aim direction.
        phantom.refreshPositionAndAngles(player.getX() + back.x, player.getY() + 2.0D, player.getZ() + back.z,
                player.getYaw(), 0.0F);
        phantom.setLifetime("blaze".equals(element) ? 40 : (slot >= 2 ? 25 : 30));
        world.spawnEntity(phantom);
        return phantom;
    }

    private static void spawnBerserk(ServerWorld world, ServerPlayerEntity player, String element) {
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                SoundCategory.HOSTILE, 1.0F, 0.7F);
        if ("blaze".equals(element)) {
            BlazeSerpentKingEntity boss = ModEntities.BLAZE_SERPENT_KING.create(world);
            if (boss != null) {
                boss.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), 0.0F);
                boss.setTarget(player);
                world.spawnEntity(boss);
            }
        } else if ("pharaoh".equals(element)) {
            PharaohSerpentEntity boss = ModEntities.PHARAOH_SERPENT.create(world);
            if (boss != null) {
                boss.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), 0.0F);
                boss.setTarget(player);
                world.spawnEntity(boss);
            }
        } else if ("jormungandr".equals(element)) {
            JormungandrEntity boss = ModEntities.JORMUNGANDR.create(world);
            if (boss != null) {
                boss.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), 0.0F);
                boss.setTarget(player);
                world.spawnEntity(boss);
            }
        } else {
            KingCobraEntity boss = ModEntities.KING_COBRA.create(world);
            if (boss != null) {
                boss.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), 0.0F);
                boss.setTarget(player);
                world.spawnEntity(boss);
            }
        }
    }
}
