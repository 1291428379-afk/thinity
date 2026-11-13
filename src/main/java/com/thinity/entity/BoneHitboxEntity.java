package com.thinity.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * 单个骨骼的碰撞实体。
 * <p>
 * 每个 {@link BlazeSerpentKingEntity} 的每根骨骼都会生成一个这种隐形实体，
 * 它自己的包围盒就是那根骨骼当前的世界包围盒；F3+B 会把它画出来，
 * 玩家/弹射物打到它时伤害转交给 Boss 本体。
 */
public class BoneHitboxEntity extends Entity {

    private static final TrackedData<Float> WIDTH =
            DataTracker.registerData(BoneHitboxEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> HEIGHT =
            DataTracker.registerData(BoneHitboxEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> DEPTH =
            DataTracker.registerData(BoneHitboxEntity.class, TrackedDataHandlerRegistry.FLOAT);

    private BlazeSerpentKingEntity owner;
    private String boneName = "";

    private float partWidth = 1.0F;
    private float partHeight = 1.0F;
    private float partDepth = 1.0F;

    private int lastUpdateAge = 0;

    public BoneHitboxEntity(EntityType<? extends BoneHitboxEntity> entityType, World world) {
        super(entityType, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.setSilent(true);
        this.setInvisible(true);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(WIDTH, 1.0F);
        builder.add(HEIGHT, 1.0F);
        builder.add(DEPTH, 1.0F);
    }

    public void setOwner(BlazeSerpentKingEntity owner) {
        this.owner = owner;
    }

    public BlazeSerpentKingEntity getOwner() {
        return this.owner;
    }

    public void setBoneName(String boneName) {
        this.boneName = boneName;
    }

    public String getBoneName() {
        return this.boneName;
    }

    public void markUpdated() {
        this.lastUpdateAge = this.age;
    }

    /** 服务端：把该骨骼当前的世界包围盒同步到这个实体上。 */
    public void setPartBox(Box box) {
        this.partWidth = (float) (box.maxX - box.minX);
        this.partHeight = (float) (box.maxY - box.minY);
        this.partDepth = (float) (box.maxZ - box.minZ);

        this.dataTracker.set(WIDTH, this.partWidth);
        this.dataTracker.set(HEIGHT, this.partHeight);
        this.dataTracker.set(DEPTH, this.partDepth);

        this.setPosition(
                (box.minX + box.maxX) * 0.5D,
                (box.minY + box.maxY) * 0.5D,
                (box.minZ + box.maxZ) * 0.5D);
        this.setBoundingBox(this.calculateBoundingBox());
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);

        if (WIDTH.equals(data) || HEIGHT.equals(data) || DEPTH.equals(data)) {
            this.partWidth = this.dataTracker.get(WIDTH);
            this.partHeight = this.dataTracker.get(HEIGHT);
            this.partDepth = this.dataTracker.get(DEPTH);
            this.setBoundingBox(this.calculateBoundingBox());
        }
    }

    @Override
    protected Box calculateBoundingBox() {
        double halfWidth = this.partWidth * 0.5D;
        double halfHeight = this.partHeight * 0.5D;
        double halfDepth = this.partDepth * 0.5D;

        return new Box(
                this.getX() - halfWidth, this.getY() - halfHeight, this.getZ() - halfDepth,
                this.getX() + halfWidth, this.getY() + halfHeight, this.getZ() + halfDepth);
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return EntityDimensions.changing(
                Math.max(this.partWidth, 0.01F),
                Math.max(this.partHeight, 0.01F));
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    @Override
    public boolean isPartOf(Entity entity) {
        return entity == this || entity == this.owner;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient) {
            return false;
        }
        BlazeSerpentKingEntity owner = this.owner;
        if (owner == null || !owner.isAlive()) {
            return false;
        }
        return owner.damage(source, amount);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.getWorld().isClient) {
            BlazeSerpentKingEntity owner = this.owner;
            if (owner == null || !owner.isAlive() || this.age - this.lastUpdateAge > 40) {
                this.discard();
            }
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
