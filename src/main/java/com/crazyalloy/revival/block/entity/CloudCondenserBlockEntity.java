package com.crazyalloy.revival.block.entity;

import com.crazyalloy.revival.block.CloudCondenserBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.crazyalloy.revival.worldgen.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Vapour in, water out; see {@link CloudCondenserBlock}. */
public class CloudCondenserBlockEntity extends BlockEntity {
    public static final int MAX_VAPOR = 4;
    /** Cloud Blocks' worth of vapour waiting (outside the Cloud Dimension). */
    private int vapor;
    private int progress;

    public CloudCondenserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CLOUD_CONDENSER.get(), pos, state);
    }

    public static boolean ambientVapor(Level level) {
        return level.dimension() == ModWorldgen.CLOUD_DIMENSION;
    }

    public int vapor() {
        return this.vapor;
    }

    public int progress() {
        return this.progress;
    }

    /** Adds one Cloud Block of vapour; false if it already holds as much as it can. */
    public boolean addVapor() {
        if (this.vapor >= MAX_VAPOR) {
            return false;
        }
        this.vapor++;
        this.setChanged();
        if (this.level instanceof ServerLevel server) {
            updateState(server, this.worldPosition, this.getBlockState(), this);
        }
        return true;
    }

    /** Takes one bucket of water out (the caller checked there is one). */
    public void takeWater() {
        BlockState state = this.getBlockState();
        int water = state.getValue(CloudCondenserBlock.WATER);
        if (water > 0 && this.level instanceof ServerLevel server) {
            BlockState next = state.setValue(CloudCondenserBlock.WATER, water - 1);
            server.setBlock(this.worldPosition, next, Block.UPDATE_ALL);
            updateState(server, this.worldPosition, next, this);
        }
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, CloudCondenserBlockEntity be) {
        int water = state.getValue(CloudCondenserBlock.WATER);
        boolean source = ambientVapor(level) || be.vapor > 0;
        if (water < CloudCondenserBlock.MAX_WATER && source) {
            if (++be.progress >= RevivalConfig.CONDENSER_TICKS_PER_BUCKET.get()) {
                be.progress = 0;
                if (!ambientVapor(level)) {
                    be.vapor--;
                }
                state = state.setValue(CloudCondenserBlock.WATER, water + 1);
                level.setBlock(pos, state, Block.UPDATE_ALL);
            }
            be.setChanged();
        }
        updateState(level, pos, state, be);
    }

    private static void updateState(ServerLevel level, BlockPos pos, BlockState state, CloudCondenserBlockEntity be) {
        int water = state.getValue(CloudCondenserBlock.WATER);
        CloudCondenserBlock.Status status = water >= CloudCondenserBlock.MAX_WATER ? CloudCondenserBlock.Status.FULL
                : ambientVapor(level) || be.vapor > 0 ? CloudCondenserBlock.Status.WORKING : CloudCondenserBlock.Status.IDLE;
        if (state.getValue(CloudCondenserBlock.STATUS) != status) {
            level.setBlock(pos, state.setValue(CloudCondenserBlock.STATUS, status), Block.UPDATE_ALL);
        }
    }

    public Component describe() {
        BlockState state = this.getBlockState();
        int water = state.getValue(CloudCondenserBlock.WATER);
        String status = state.getValue(CloudCondenserBlock.STATUS).getSerializedName();
        boolean ambient = this.level != null && ambientVapor(this.level);
        return Component.translatable("message.crazyalloy_revival.cloud_condenser." + status, water, CloudCondenserBlock.MAX_WATER,
                ambient ? Component.translatable("message.crazyalloy_revival.cloud_condenser.air") : Component.literal(String.valueOf(this.vapor)));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Vapor", this.vapor);
        output.putInt("Progress", this.progress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.vapor = input.getIntOr("Vapor", 0);
        this.progress = input.getIntOr("Progress", 0);
    }
}
