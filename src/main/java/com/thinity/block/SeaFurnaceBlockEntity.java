package com.thinity.block;

import com.thinity.item.ModItems;
import com.thinity.registry.ModBlockEntities;
import com.thinity.screen.SeaFurnaceScreenHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Three-slot furnace logic: Water Ore in, Water Bucket fuel, Water Ingot out.
 * The vanilla furnace screen is reused, so no custom GUI class is needed.
 */
public class SeaFurnaceBlockEntity extends BlockEntity implements Inventory, NamedScreenHandlerFactory {

    public static final int BURN_TIME = 200;
    public static final int COOK_TIME = 200;

    private static final int INPUT_SLOT = 0;
    private static final int FUEL_SLOT = 1;
    private static final int OUTPUT_SLOT = 2;

    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(3, ItemStack.EMPTY);

    private int burnTime;
    private int fuelTime;
    private int cookTime;

    private final PropertyDelegate propertyDelegate = new PropertyDelegate() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> burnTime;
                case 1 -> fuelTime;
                case 2 -> cookTime;
                case 3 -> COOK_TIME;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> burnTime = value;
                case 1 -> fuelTime = value;
                case 2 -> cookTime = value;
                default -> {
                }
            }
        }

        @Override
        public int size() {
            return 4;
        }
    };

    public SeaFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SEA_FURNACE, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, SeaFurnaceBlockEntity furnace) {
        if (world.isClient) {
            return;
        }

        boolean dirty = false;
        // Decrement first so the flame/progress properties settle on the same
        // tick the burn ends.
        if (furnace.burnTime > 0) {
            furnace.burnTime--;
            dirty = true;
        }

        ItemStack input = furnace.getStack(INPUT_SLOT);
        ItemStack fuel = furnace.getStack(FUEL_SLOT);
        ItemStack output = furnace.getStack(OUTPUT_SLOT);

        boolean canSmelt = input.isOf(ModBlocks.WATER_ORE.asItem())
                && (output.isEmpty()
                || (output.isOf(ModItems.WATER_INGOT) && output.getCount() < output.getMaxCount()));

        // Only a Water Bucket is valid fuel, and only while there is something
        // to smelt. The bucket leaves an empty bucket behind.
        if (furnace.burnTime == 0 && canSmelt && fuel.isOf(Items.WATER_BUCKET)) {
            furnace.burnTime = BURN_TIME;
            furnace.fuelTime = BURN_TIME;
            fuel.decrement(1);
            furnace.setStack(FUEL_SLOT, new ItemStack(Items.BUCKET));
            dirty = true;
        }

        // Cooking pauses when the input is removed or the output is full.
        if (furnace.burnTime > 0 && canSmelt) {
            furnace.cookTime++;
            if (furnace.cookTime >= COOK_TIME) {
                furnace.cookTime = 0;
                input.decrement(1);
                if (output.isEmpty()) {
                    furnace.setStack(OUTPUT_SLOT, new ItemStack(ModItems.WATER_INGOT));
                } else {
                    output.increment(1);
                }
                dirty = true;
            }
        } else if (furnace.cookTime > 0) {
            furnace.cookTime = 0;
            dirty = true;
        }

        // Keep the block's lit state in sync with the burn timer; the block
        // model switches to the glowing front texture and light level.
        boolean lit = furnace.burnTime > 0;
        if (state.get(SeaFurnaceBlock.LIT) != lit) {
            world.setBlockState(pos, state.with(SeaFurnaceBlock.LIT, lit), Block.NOTIFY_ALL);
        }

        if (dirty) {
            furnace.markDirty();
        }
    }

    @Override
    public int size() {
        return inventory.size();
    }

    @Override
    public boolean isEmpty() {
        return inventory.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getStack(int slot) {
        return inventory.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        return Inventories.splitStack(inventory, slot, amount);
    }

    @Override
    public ItemStack removeStack(int slot) {
        return Inventories.removeStack(inventory, slot);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        inventory.set(slot, stack);
        if (stack.getCount() > stack.getMaxCount()) {
            stack.setCount(stack.getMaxCount());
        }
        this.markDirty();
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        return switch (slot) {
            case INPUT_SLOT -> stack.isOf(ModBlocks.WATER_ORE.asItem());
            case FUEL_SLOT -> stack.isOf(Items.WATER_BUCKET);
            default -> false;
        };
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return this.world != null
                && this.world.getBlockEntity(this.pos) == this
                && player.squaredDistanceTo(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void clear() {
        inventory.clear();
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new SeaFurnaceScreenHandler(syncId, playerInventory, this, this.propertyDelegate);
    }

    @Override
    public Text getDisplayName() {
        return Text.translatable("container.thinity.sea_furnace");
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        Inventories.writeNbt(nbt, inventory, registries);
        nbt.putShort("BurnTime", (short) this.burnTime);
        nbt.putShort("FuelTime", (short) this.fuelTime);
        nbt.putShort("CookTime", (short) this.cookTime);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        inventory.clear();
        Inventories.readNbt(nbt, inventory, registries);
        this.burnTime = nbt.getShort("BurnTime");
        this.fuelTime = nbt.getShort("FuelTime");
        this.cookTime = nbt.getShort("CookTime");
    }
}
