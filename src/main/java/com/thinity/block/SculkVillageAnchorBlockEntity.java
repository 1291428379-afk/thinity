package com.thinity.block;

import com.thinity.registry.ModBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Per-village state: the natural golem UUID/position and the respawn timer. */
public class SculkVillageAnchorBlockEntity extends BlockEntity {

    @Nullable
    private UUID golemUuid;
    @Nullable
    private BlockPos golemPos;
    private long missingSince;

    public SculkVillageAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SCULK_VILLAGE_ANCHOR, pos, state);
    }

    @Nullable
    public UUID getGolemUuid() {
        return golemUuid;
    }

    public void setGolemUuid(@Nullable UUID golemUuid) {
        this.golemUuid = golemUuid;
        this.markDirty();
    }

    @Nullable
    public BlockPos getGolemPos() {
        return golemPos;
    }

    public void setGolemPos(@Nullable BlockPos golemPos) {
        this.golemPos = golemPos;
        this.markDirty();
    }

    public long getMissingSince() {
        return missingSince;
    }

    public void setMissingSince(long missingSince) {
        this.missingSince = missingSince;
        this.markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        if (golemUuid != null) {
            nbt.putString("GolemUuid", golemUuid.toString());
        }
        if (golemPos != null) {
            nbt.putIntArray("GolemPos", new int[]{golemPos.getX(), golemPos.getY(), golemPos.getZ()});
        }
        nbt.putLong("MissingSince", missingSince);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        golemUuid = null;
        golemPos = null;
        missingSince = 0L;
        if (nbt.contains("GolemUuid")) {
            try {
                golemUuid = UUID.fromString(nbt.getString("GolemUuid"));
            } catch (IllegalArgumentException ignored) {
                golemUuid = null;
            }
        }
        int[] pos = nbt.getIntArray("GolemPos");
        if (pos.length == 3) {
            golemPos = new BlockPos(pos[0], pos[1], pos[2]);
        }
        missingSince = nbt.getLong("MissingSince");
    }
}
