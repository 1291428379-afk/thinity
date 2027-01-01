package com.thinity.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * Blightcap Slime: a fungal slime of the Venom-Fungus Wilds. Every few
 * seconds it releases a spore cloud that poisons and darkens nearby players.
 * It drops Sculk Berries and glow berries.
 */
public class BlightcapSlimeEntity extends SlimeEntity {

    private int sporeCooldown;

    public BlightcapSlimeEntity(EntityType<? extends SlimeEntity> entityType, World world) {
        super(entityType, world);
        this.sporeCooldown = 40 + this.random.nextInt(40);
    }

    public static DefaultAttributeContainer.Builder createBlightcapSlimeAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 16.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            return;
        }
        if (this.sporeCooldown > 0) {
            this.sporeCooldown--;
            return;
        }
        if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }

        boolean pulsed = false;
        for (PlayerEntity player : serverWorld.getEntitiesByClass(PlayerEntity.class,
                this.getBoundingBox().expand(4.0D),
                player -> player.isAlive() && !player.isCreative() && !player.isSpectator())) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0));
            pulsed = true;
        }

        if (pulsed) {
            serverWorld.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ENTITY_SLIME_JUMP, SoundCategory.HOSTILE, 0.9F, 0.65F);
            serverWorld.spawnParticles(ParticleTypes.SCULK_SOUL,
                    this.getX(), this.getBodyY(0.5D), this.getZ(), 20, 1.3D, 0.5D, 1.3D, 0.02D);
            this.sporeCooldown = 120;
        } else {
            this.sporeCooldown = 20;
        }
    }
}
