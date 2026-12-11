package com.thinity.block;

import com.thinity.registry.ModBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.UUID;

/** Stores the player who consumed a Dragon Egg so the egg can be returned after the fight. */
public class JormungandrAltarBlockEntity extends BlockEntity {

    private String activator = "";

    public JormungandrAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.JORMUNGANDR_ALTAR, pos, state);
    }

    public void setActivator(UUID uuid) {
        this.activator = uuid == null ? "" : uuid.toString();
        this.markDirty();
    }

    public UUID getActivator() {
        if (this.activator.isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(this.activator);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    // Called by the boss on death. The egg goes back to the activator, or to the
    // altar if they are offline / have no inventory space.
    public void onBossDefeated(ServerWorld world) {
        UUID activatorId = this.getActivator();
        this.activator = "";
        this.markDirty();

        BlockState state = world.getBlockState(this.pos);
        if (state.getBlock() instanceof JormungandrAltarBlock) {
            world.setBlockState(this.pos, state.with(JormungandrAltarBlock.ACTIVE, false));
        }

        ItemStack egg = new ItemStack(Items.DRAGON_EGG);
        ServerPlayerEntity player = activatorId == null
                ? null
                : world.getServer().getPlayerManager().getPlayer(activatorId);

        if (player != null && player.getInventory().insertStack(egg)) {
            player.sendMessage(Text.translatable("message.thinity.jormungandr.egg_returned"), false);
        } else {
            ItemEntity item = new ItemEntity(world,
                    this.pos.getX() + 0.5D, this.pos.getY() + 1.0D, this.pos.getZ() + 0.5D, egg);
            item.setNeverDespawn();
            world.spawnEntity(item);
            if (player != null) {
                player.sendMessage(Text.translatable("message.thinity.jormungandr.egg_dropped"), false);
            }
        }

        world.playSound(null, this.pos, SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                SoundCategory.HOSTILE, 2.0F, 0.6F);
        world.spawnParticles(ParticleTypes.PORTAL,
                this.pos.getX() + 0.5D, this.pos.getY() + 1.0D, this.pos.getZ() + 0.5D,
                40, 1.0D, 1.0D, 1.0D, 0.08D);
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        nbt.putString("Activator", this.activator);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        this.activator = nbt.getString("Activator");
    }
}
