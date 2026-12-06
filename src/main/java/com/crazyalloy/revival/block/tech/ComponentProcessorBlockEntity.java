package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.crazyalloy.revival.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** The Component Processor's coolant tank, the item being treated and its progress. */
public class ComponentProcessorBlockEntity extends BlockEntity {
    public static final int CAPACITY = 8;
    public static final int BUCKET_UNITS = 4;
    /** What it accepts, by index: 1 Damaged Component, 2 Raw Nexite (0 = empty). */
    private int input;
    private int progress;
    private int coolant;

    public ComponentProcessorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COMPONENT_PROCESSOR.get(), pos, state);
    }

    /** Index of the recipe for {@code stack}, or null if the processor does not take it. */
    public static @Nullable Integer recipe(ItemStack stack) {
        if (stack.is(ModItems.DAMAGED_COMPONENT.get())) {
            return 1;
        }
        if (stack.is(ModItems.RAW_NEXITE.get())) {
            return 2;
        }
        return null;
    }

    public static ItemStack result(int input) {
        return switch (input) {
            case 1 -> new ItemStack(ModItems.CIRCUIT_BOARD.get());
            case 2 -> new ItemStack(ModItems.NEXITE_CRYSTAL.get(), 2);
            default -> ItemStack.EMPTY;
        };
    }

    private static ItemStack inputStack(int input) {
        return switch (input) {
            case 1 -> new ItemStack(ModItems.DAMAGED_COMPONENT.get());
            case 2 -> new ItemStack(ModItems.RAW_NEXITE.get());
            default -> ItemStack.EMPTY;
        };
    }

    public int coolant() {
        return this.coolant;
    }

    public boolean busy() {
        return this.input != 0;
    }

    public void addCoolant(int units) {
        this.coolant = Math.min(CAPACITY, this.coolant + units);
        this.changed();
    }

    public void load(ItemStack one) {
        Integer r = recipe(one);
        if (r != null) {
            this.input = r;
            this.progress = 0;
            this.changed();
        }
    }

    private void changed() {
        this.setChanged();
        if (this.level != null) {
            BlockState state = this.getBlockState();
            ComponentProcessorBlock.Status status = this.input != 0 ? ComponentProcessorBlock.Status.WORKING
                    : this.coolant > 0 ? ComponentProcessorBlock.Status.IDLE : ComponentProcessorBlock.Status.DRY;
            if (state.hasProperty(ComponentProcessorBlock.STATUS) && state.getValue(ComponentProcessorBlock.STATUS) != status) {
                this.level.setBlock(this.worldPosition, state.setValue(ComponentProcessorBlock.STATUS, status), Block.UPDATE_ALL);
            }
        }
    }

    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        if (this.input == 0) {
            return;
        }
        if (++this.progress % 20 == 0) {
            level.playSound(null, pos, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.5F, 1.2F);
        }
        if (this.progress < RevivalConfig.COMPONENT_PROCESSOR_TICKS.get()) {
            return;
        }
        ItemStack out = result(this.input);
        Direction f = state.getValue(ComponentProcessorBlock.FACING);
        ItemEntity item = new ItemEntity(level, pos.getX() + 0.5 + f.getStepX() * 0.7, pos.getY() + 0.4, pos.getZ() + 0.5 + f.getStepZ() * 0.7, out);
        item.setDeltaMovement(f.getStepX() * 0.1, 0.1, f.getStepZ() * 0.1);
        level.addFreshEntity(item);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.6F);
        Player near = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8.0, false);
        if (near instanceof ServerPlayer sp) {
            com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, "refurbished");
        }
        this.input = 0;
        this.progress = 0;
        this.coolant = Math.max(0, this.coolant - 1);
        this.changed();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && this.input != 0) {
            Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), inputStack(this.input));
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Input", this.input);
        output.putInt("Progress", this.progress);
        output.putInt("Coolant", this.coolant);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.input = input.getIntOr("Input", 0);
        this.progress = input.getIntOr("Progress", 0);
        this.coolant = input.getIntOr("Coolant", 0);
    }
}
