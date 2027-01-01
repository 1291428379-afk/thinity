package com.thinity.block;

import com.thinity.entity.QuetzalcoatlEntity;
import com.thinity.item.ModItems;
import com.thinity.registry.ModBlockEntities;
import com.thinity.registry.ModEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Stores the four offered serpent trophies and runs the lightning ritual that
 * summons Quetzalcoatl. The trophies are returned when the boss dies, so the
 * ritual can be repeated without farming the four earlier bosses again.
 */
public class QuetzalcoatlAltarBlockEntity extends BlockEntity {

    public static final int RITUAL_TICKS = 60;

    /**
     * Trophy order matches the four bits of {@link #trophies}. Resolved lazily
     * because this class may be loaded before ModItems registers its items.
     */
    public static List<Item> trophies() {
        return List.of(
                ModItems.KING_COBRA_VENOM_SAC,
                ModItems.BLAZE_SERPENT_REVERSE_SCALE,
                ModItems.PHARAOH_GOLDEN_CROWN,
                ModItems.WORLD_SERPENT_SCALE
        );
    }

    public static int trophyCount() {
        return 4;
    }

    private int trophies = 0;
    private int ritualTicks = 0;
    private boolean bossSpawned = false;
    private String activator = "";

    public QuetzalcoatlAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.QUETZALCOATL_ALTAR, pos, state);
    }

    // ---------------------------------------------------------------- trophies

    public static int trophyBit(ItemStack stack) {
        List<Item> trophies = trophies();
        for (int i = 0; i < trophies.size(); i++) {
            if (stack.isOf(trophies.get(i))) {
                return i;
            }
        }
        return -1;
    }

    public static List<ItemStack> trophyStacks() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : trophies()) {
            stacks.add(new ItemStack(item));
        }
        return stacks;
    }

    /** Emergency path used when the boss dies but its altar block entity is gone. */
    public static void dropTrophies(ServerWorld world, Vec3d pos) {
        for (ItemStack trophy : trophyStacks()) {
            ItemEntity item = new ItemEntity(world, pos.x, pos.y + 0.5D, pos.z, trophy);
            item.setNeverDespawn();
            world.spawnEntity(item);
        }
    }

    public int getTrophies() {
        return this.trophies;
    }

    public boolean hasTrophy(int bit) {
        return (this.trophies & (1 << bit)) != 0;
    }

    public void addTrophy(int bit) {
        this.trophies |= 1 << bit;
        this.markDirty();
    }

    public int getOfferedCount() {
        return Integer.bitCount(this.trophies);
    }

    // ---------------------------------------------------------------- ritual

    public boolean isRitualRunning() {
        return this.ritualTicks > 0;
    }

    public boolean isBossSpawned() {
        return this.bossSpawned;
    }

    public void startRitual(UUID activatorId) {
        this.activator = activatorId == null ? "" : activatorId.toString();
        this.ritualTicks = RITUAL_TICKS;
        this.bossSpawned = false;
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

    /** Called every server tick while the altar block is loaded. */
    public void tick(ServerWorld world) {
        if (this.bossSpawned || this.ritualTicks <= 0) {
            return;
        }
        this.ritualTicks--;

        // The storm builds up: cosmetic bolts around the altar, thunder and sparks.
        if (this.ritualTicks % 10 == 0) {
            world.playSound(null, this.pos, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                    SoundCategory.HOSTILE, 0.85F, 0.9F + world.random.nextFloat() * 0.3F);
            for (int i = 0; i < 2; i++) {
                double angle = world.random.nextDouble() * Math.PI * 2.0D;
                double radius = 3.0D + world.random.nextDouble() * 5.0D;
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
                if (bolt != null) {
                    bolt.refreshPositionAndAngles(
                            this.pos.getX() + 0.5D + Math.cos(angle) * radius,
                            this.pos.getY() + 1.0D,
                            this.pos.getZ() + 0.5D + Math.sin(angle) * radius,
                            0.0F, 0.0F);
                    bolt.setCosmetic(true);
                    world.spawnEntity(bolt);
                }
            }
        }

        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                this.pos.getX() + 0.5D, this.pos.getY() + 1.2D, this.pos.getZ() + 0.5D,
                6, 1.5D, 0.6D, 1.5D, 0.05D);
        world.spawnParticles(ParticleTypes.END_ROD,
                this.pos.getX() + 0.5D, this.pos.getY() + 1.0D, this.pos.getZ() + 0.5D,
                4, 0.8D, 0.8D, 0.8D, 0.02D);

        if (this.ritualTicks <= 0) {
            this.spawnBoss(world);
        }
        this.markDirty();
    }

    private void spawnBoss(ServerWorld world) {
        if (this.bossSpawned) {
            return;
        }
        QuetzalcoatlEntity boss = ModEntities.QUETZALCOATL.create(world);
        if (boss == null) {
            this.ritualTicks = 20;
            return;
        }
        boss.refreshPositionAndAngles(
                this.pos.getX() + 0.5D, this.pos.getY() + 6.0D, this.pos.getZ() + 0.5D,
                world.random.nextFloat() * 360.0F, 0.0F);
        boss.setAnchor(this.pos);
        if (!world.spawnEntity(boss)) {
            this.ritualTicks = 20;
            return;
        }

        this.bossSpawned = true;
        this.ritualTicks = 0;
        this.markDirty();

        world.playSound(null, this.pos, SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                SoundCategory.HOSTILE, 2.5F, 0.6F);
        world.spawnParticles(ParticleTypes.PORTAL,
                this.pos.getX() + 0.5D, this.pos.getY() + 3.0D, this.pos.getZ() + 0.5D,
                80, 2.0D, 2.5D, 2.0D, 0.12D);
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                this.pos.getX() + 0.5D, this.pos.getY() + 5.0D, this.pos.getZ() + 0.5D,
                60, 2.5D, 2.0D, 2.5D, 0.15D);

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.squaredDistanceTo(this.pos.getX() + 0.5D, this.pos.getY() + 1.0D,
                    this.pos.getZ() + 0.5D) < 64.0D * 64.0D) {
                player.sendMessage(Text.translatable("message.thinity.quetzalcoatl.awakened"), true);
            }
        }
    }

    /** Called by the boss on death. Resets the altar and gives the trophies back. */
    public void onBossDefeated(ServerWorld world) {
        UUID activatorId = this.getActivator();
        this.activator = "";
        this.trophies = 0;
        this.ritualTicks = 0;
        this.bossSpawned = false;
        this.markDirty();

        BlockState state = world.getBlockState(this.pos);
        if (state.getBlock() instanceof QuetzalcoatlAltarBlock) {
            world.setBlockState(this.pos, state.with(QuetzalcoatlAltarBlock.ACTIVE, false));
        }

        ServerPlayerEntity player = activatorId == null
                ? null
                : world.getServer().getPlayerManager().getPlayer(activatorId);
        boolean dropped = false;
        for (ItemStack trophy : trophyStacks()) {
            boolean given = player != null && player.getInventory().insertStack(trophy);
            if (!given && !trophy.isEmpty()) {
                ItemEntity item = new ItemEntity(world,
                        this.pos.getX() + 0.5D, this.pos.getY() + 1.0D, this.pos.getZ() + 0.5D, trophy);
                item.setNeverDespawn();
                world.spawnEntity(item);
                dropped = true;
            }
        }

        if (player != null) {
            player.sendMessage(Text.translatable(dropped
                    ? "message.thinity.quetzalcoatl.trophies_dropped"
                    : "message.thinity.quetzalcoatl.trophies_returned"), false);
        }

        world.playSound(null, this.pos, SoundEvents.ENTITY_ENDER_DRAGON_GROWL,
                SoundCategory.HOSTILE, 2.0F, 0.6F);
        world.spawnParticles(ParticleTypes.END_ROD,
                this.pos.getX() + 0.5D, this.pos.getY() + 1.0D, this.pos.getZ() + 0.5D,
                40, 1.0D, 1.0D, 1.0D, 0.08D);
    }

    // ---------------------------------------------------------------- NBT

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        nbt.putInt("Trophies", this.trophies);
        nbt.putInt("RitualTicks", this.ritualTicks);
        nbt.putBoolean("BossSpawned", this.bossSpawned);
        nbt.putString("Activator", this.activator);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        this.trophies = nbt.getInt("Trophies");
        this.ritualTicks = nbt.getInt("RitualTicks");
        this.bossSpawned = nbt.getBoolean("BossSpawned");
        this.activator = nbt.getString("Activator");
    }
}
