package com.thinity.block;

import com.thinity.item.ModItems;
import com.thinity.registry.ModBlockEntities;
import com.thinity.screen.SculkFurnaceScreenHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.AbstractCookingRecipe;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Enhanced general furnace:
 * <ul>
 *   <li>smelts every vanilla furnace recipe at double speed;</li>
 *   <li>also has the exclusive recipe Sculk block -> Echo Shard;</li>
 *   <li>fuel is Sculk (1600 ticks) or Echo Shard (2400 ticks);</li>
 *   <li>supports hoppers: top -> input, sides -> fuel, bottom -> output.</li>
 * </ul>
 */
public class SculkFurnaceBlockEntity extends BlockEntity implements SidedInventory, NamedScreenHandlerFactory {

    public static final int INPUT_SLOT = 0;
    public static final int FUEL_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;

    public static final int SCULK_FUEL_TIME = 1600;
    public static final int ECHO_SHARD_FUEL_TIME = 2400;

    /** Effective cooking time after the 2x speed bonus: 100 / 2 = 50 ticks. */
    public static final int SCULK_TO_ECHO_COOK_TIME = 50;
    /** Effective cooking time for Diamond Ingot -> Sculk Ingot at 2x speed. */
    public static final int DIAMOND_TO_SCULK_COOK_TIME = 100;

    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(3, ItemStack.EMPTY);

    private int burnTime;
    private int fuelTime;
    private int cookTime;
    private int cookTimeTotal;

    private final PropertyDelegate propertyDelegate = new PropertyDelegate() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> burnTime;
                case 1 -> fuelTime;
                case 2 -> cookTime;
                case 3 -> cookTimeTotal;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> burnTime = value;
                case 1 -> fuelTime = value;
                case 2 -> cookTime = value;
                case 3 -> cookTimeTotal = value;
                default -> {
                }
            }
        }

        @Override
        public int size() {
            return 4;
        }
    };

    public SculkFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SCULK_FURNACE, pos, state);
    }

    private record Smelt(ItemStack result, int cookTicks) {
    }

    @Nullable
    private static Smelt findSmelt(World world, ItemStack input) {
        if (input.isEmpty()) {
            return null;
        }
        // Exclusive special recipe: Sculk block -> Echo Shard.
        if (input.isOf(Items.SCULK)) {
            return new Smelt(new ItemStack(Items.ECHO_SHARD), SCULK_TO_ECHO_COOK_TIME);
        }
        // Exclusive advanced recipe: Diamond Ingot -> Sculk Ingot.
        if (input.isOf(ModItems.DIAMOND_INGOT)) {
            return new Smelt(new ItemStack(ModItems.SCULK_INGOT), DIAMOND_TO_SCULK_COOK_TIME);
        }
        var match = world.getRecipeManager().getFirstMatch(
                RecipeType.SMELTING, new SingleStackRecipeInput(input), world);
        if (match.isEmpty()) {
            return null;
        }
        AbstractCookingRecipe recipe = match.get().value();
        ItemStack result = recipe.getResult(world.getRegistryManager());
        if (result.isEmpty()) {
            return null;
        }
        // 2x speed: halve the recipe's cooking time.
        return new Smelt(result.copy(), Math.max(1, recipe.getCookingTime() / 2));
    }

    public static boolean isFuel(ItemStack stack) {
        return stack.isOf(Items.SCULK) || stack.isOf(Items.ECHO_SHARD);
    }

    public static int getFuelTime(ItemStack stack) {
        if (stack.isOf(Items.SCULK)) {
            return SCULK_FUEL_TIME;
        }
        if (stack.isOf(Items.ECHO_SHARD)) {
            return ECHO_SHARD_FUEL_TIME;
        }
        return 0;
    }

    private boolean isSmeltable(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.isOf(Items.SCULK) || stack.isOf(ModItems.DIAMOND_INGOT)) {
            return true;
        }
        return world != null && world.getRecipeManager()
                .getFirstMatch(RecipeType.SMELTING, new SingleStackRecipeInput(stack), world)
                .isPresent();
    }

    private static boolean canAcceptOutput(ItemStack output, ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }
        if (output.isEmpty()) {
            return true;
        }
        if (!ItemStack.areItemsAndComponentsEqual(output, result)) {
            return false;
        }
        return output.getCount() + result.getCount() <= output.getMaxCount();
    }

    public static void tick(World world, BlockPos pos, BlockState state, SculkFurnaceBlockEntity furnace) {
        if (world.isClient) {
            return;
        }
        boolean dirty = false;
        if (furnace.burnTime > 0) {
            furnace.burnTime--;
            dirty = true;
        }

        ItemStack input = furnace.getStack(INPUT_SLOT);
        ItemStack fuel = furnace.getStack(FUEL_SLOT);
        ItemStack output = furnace.getStack(OUTPUT_SLOT);

        Smelt smelt = findSmelt(world, input);
        boolean canSmelt = smelt != null && canAcceptOutput(output, smelt.result());

        if (smelt == null) {
            if (furnace.cookTime > 0) {
                furnace.cookTime = 0;
                dirty = true;
            }
            if (furnace.cookTimeTotal != 0) {
                furnace.cookTimeTotal = 0;
                dirty = true;
            }
        } else if (!canSmelt) {
            if (furnace.cookTime > 0) {
                furnace.cookTime = 0;
                dirty = true;
            }
            if (furnace.cookTimeTotal != smelt.cookTicks()) {
                furnace.cookTimeTotal = smelt.cookTicks();
                dirty = true;
            }
        }

        if (furnace.burnTime == 0 && canSmelt) {
            int fuelTicks = getFuelTime(fuel);
            if (fuelTicks > 0) {
                furnace.burnTime = fuelTicks;
                furnace.fuelTime = fuelTicks;
                fuel.decrement(1);
                if (fuel.isEmpty()) {
                    furnace.setStack(FUEL_SLOT, ItemStack.EMPTY);
                }
                dirty = true;
            }
        }

        if (canSmelt) {
            int total = smelt.cookTicks();
            if (furnace.cookTimeTotal != total) {
                furnace.cookTime = 0;
                furnace.cookTimeTotal = total;
                dirty = true;
            }
            if (furnace.burnTime > 0) {
                furnace.cookTime++;
                if (furnace.cookTime >= total) {
                    furnace.cookTime = 0;
                    input.decrement(1);
                    if (output.isEmpty()) {
                        furnace.setStack(OUTPUT_SLOT, smelt.result().copy());
                    } else {
                        output.increment(smelt.result().getCount());
                    }
                    dirty = true;
                }
            }
        }

        boolean lit = furnace.burnTime > 0;
        if (state.get(SculkFurnaceBlock.LIT) != lit) {
            world.setBlockState(pos, state.with(SculkFurnaceBlock.LIT, lit), Block.NOTIFY_ALL);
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
            case INPUT_SLOT -> isSmeltable(stack);
            case FUEL_SLOT -> isFuel(stack);
            default -> false;
        };
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return this.world != null
                && this.world.getBlockEntity(this.pos) == this
                && player.squaredDistanceTo(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D,
                this.pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void clear() {
        inventory.clear();
    }

    @Override
    public int[] getAvailableSlots(Direction side) {
        if (side == Direction.DOWN) {
            return new int[]{OUTPUT_SLOT};
        }
        if (side == Direction.UP) {
            return new int[]{INPUT_SLOT};
        }
        return new int[]{FUEL_SLOT};
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        return isValid(slot, stack);
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return slot == OUTPUT_SLOT;
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new SculkFurnaceScreenHandler(syncId, playerInventory, this, this.propertyDelegate);
    }

    @Override
    public Text getDisplayName() {
        return Text.translatable("container.thinity.sculk_furnace");
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        Inventories.writeNbt(nbt, inventory, registries);
        nbt.putInt("BurnTime", this.burnTime);
        nbt.putInt("FuelTime", this.fuelTime);
        nbt.putInt("CookTime", this.cookTime);
        nbt.putInt("CookTimeTotal", this.cookTimeTotal);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        inventory.clear();
        Inventories.readNbt(nbt, inventory, registries);
        this.burnTime = nbt.getInt("BurnTime");
        this.fuelTime = nbt.getInt("FuelTime");
        this.cookTime = nbt.getInt("CookTime");
        this.cookTimeTotal = nbt.getInt("CookTimeTotal");
    }
}
