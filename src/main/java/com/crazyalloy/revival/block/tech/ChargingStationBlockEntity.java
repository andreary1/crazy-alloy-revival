package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Stored energy of a {@link ChargingStationBlock}: limited, regenerating slowly, shown as 0 to 4 bars. */
public class ChargingStationBlockEntity extends BlockEntity {
    private int energy = -1;
    private int regen;
    /** Ticks a docked robot keeps the station pulsing. */
    private int pulse;

    public ChargingStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHARGING_STATION.get(), pos, state);
    }

    public int capacity() {
        return RevivalConfig.CHARGING_STATION_CAPACITY.get();
    }

    public int energy() {
        if (this.energy < 0) {
            // New stations (placed or generated) start full.
            this.energy = this.capacity();
        }
        return Math.min(this.energy, this.capacity());
    }

    public boolean broken() {
        return this.getBlockState().getValue(ChargingStationBlock.BROKEN);
    }

    /** Takes {@code units} if the station is working and has them. */
    public boolean draw(int units) {
        if (this.broken() || this.energy() < units) {
            return false;
        }
        this.energy = this.energy() - units;
        this.changed();
        return true;
    }

    public void add(int units) {
        this.energy = Math.min(this.capacity(), this.energy() + units);
        this.changed();
    }

    /** A robot docked here: one unit, and the station pulses for a while. False if it is empty or broken. */
    public boolean dockRobot(int ticks) {
        if (!this.draw(1)) {
            return false;
        }
        this.pulse = ticks;
        return true;
    }

    public void repair() {
        if (this.level instanceof ServerLevel server) {
            BlockState state = this.getBlockState().setValue(ChargingStationBlock.BROKEN, false);
            server.setBlock(this.worldPosition, state, Block.UPDATE_ALL);
            this.changed();
        }
    }

    private void changed() {
        this.setChanged();
        if (this.level instanceof ServerLevel server) {
            BlockState state = this.getBlockState();
            int bars = bars();
            if (state.getValue(ChargingStationBlock.CHARGE) != bars) {
                server.setBlock(this.worldPosition, state.setValue(ChargingStationBlock.CHARGE, bars), Block.UPDATE_ALL);
            }
        }
    }

    public int bars() {
        int cap = Math.max(1, this.capacity());
        int e = this.energy();
        return e <= 0 ? 0 : Mth.clamp(Mth.ceil(e * 4.0F / cap), 1, 4);
    }

    public Component describe() {
        if (this.broken()) {
            return Component.translatable("message.crazyalloy_revival.charging_station.broken");
        }
        return Component.translatable("message.crazyalloy_revival.charging_station.status", this.energy(), this.capacity());
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, ChargingStationBlockEntity be) {
        if (be.broken()) {
            return;
        }
        if (be.energy() < be.capacity() && ++be.regen >= RevivalConfig.CHARGING_STATION_REGEN_TICKS.get()) {
            be.regen = 0;
            be.add(1);
        }
        if (be.pulse > 0) {
            be.pulse--;
            if (be.pulse % 10 == 0) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 3, 0.2, 0.2, 0.2, 0.02);
            }
        }
    }

    public boolean pulsing() {
        return this.pulse > 0;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Energy", this.energy());
        output.putInt("Regen", this.regen);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.energy = input.getIntOr("Energy", -1);
        this.regen = input.getIntOr("Regen", 0);
    }
}
