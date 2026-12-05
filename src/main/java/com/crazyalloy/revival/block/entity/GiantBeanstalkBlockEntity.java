package com.crazyalloy.revival.block.entity;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.crazyalloy.revival.worldgen.GiantBeanstalk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Grows a Giant Beanstalk from its root one segment (one layer of blocks) at a time, every
 * {@code beanstalkGrowthTicks} ticks, with leaves rustling and green sparks at the growing tip. The progress is saved
 * with the chunk, so a beanstalk interrupted by a restart carries on growing. With the setting at 0 the whole
 * beanstalk appears at once.
 */
public class GiantBeanstalkBlockEntity extends BlockEntity {
    private int height;
    private int layer = -1;
    private int wait;

    public GiantBeanstalkBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GIANT_BEANSTALK.get(), pos, state);
    }

    /** Starts the growth (called right after the root replaces the bean). */
    public void start(int height) {
        this.height = height;
        this.layer = 0;
        this.wait = 0;
        this.setChanged();
    }

    public boolean isGrowing() {
        return this.layer >= 0 && this.layer < GiantBeanstalk.layerCount(this.height);
    }

    public int height() {
        return this.height;
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, GiantBeanstalkBlockEntity be) {
        if (!be.isGrowing()) {
            return;
        }
        int speed = RevivalConfig.BEANSTALK_GROWTH_TICKS.get();
        if (speed <= 0) {
            while (be.isGrowing()) {
                GiantBeanstalk.placeLayer(level, pos, be.height, be.layer++);
            }
            GiantBeanstalk.finished(level, pos, be.height);
            be.setChanged();
            return;
        }
        if (--be.wait > 0) {
            return;
        }
        be.wait = speed;
        GiantBeanstalk.placeLayer(level, pos, be.height, be.layer);
        BlockPos tip = GiantBeanstalk.centre(pos, be.layer);
        if (be.layer % 2 == 0) {
            level.playSound(null, tip, SoundEvents.BIG_DRIPLEAF_PLACE, SoundSource.BLOCKS, 1.0F, 0.6F + level.getRandom().nextFloat() * 0.3F);
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, tip.getX() + 0.5, tip.getY() + 0.5, tip.getZ() + 0.5, 6, 1.6, 0.4, 1.6, 0.0);
        be.layer++;
        if (!be.isGrowing()) {
            GiantBeanstalk.finished(level, pos, be.height);
        }
        be.setChanged();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.height = input.getIntOr("height", 0);
        this.layer = input.getIntOr("layer", -1);
        this.wait = input.getIntOr("wait", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("height", this.height);
        output.putInt("layer", this.layer);
        output.putInt("wait", this.wait);
    }
}
