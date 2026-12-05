package com.crazyalloy.revival.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Charged Cloud (0.9.0): dense storm cloud in grey, deep blue and a touch of violet, found in the small Charged Cloud
 * regions of the Cloud Dimension. Brief flashes light its inside now and then (sparks at its surface) and a distant
 * rumble can be heard near it. It still cushions falls like other cloud. Broken, it sometimes drops a Storm Shard.
 * The danger is the Storm Nodes set in it (see {@link StormNodeBlock}).
 */
public class ChargedCloudBlock extends CloudBlock {
    public ChargedCloudBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(12) == 0) {
            Direction side = Direction.getRandom(random);
            BlockPos out = pos.relative(side);
            if (level.getBlockState(out).isAir()) {
                double x = pos.getX() + 0.5 + side.getStepX() * 0.55 + (random.nextDouble() - 0.5) * 0.8;
                double y = pos.getY() + 0.5 + side.getStepY() * 0.55 + (random.nextDouble() - 0.5) * 0.8;
                double z = pos.getZ() + 0.5 + side.getStepZ() * 0.55 + (random.nextDouble() - 0.5) * 0.8;
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0.0, 0.0, 0.0);
            }
        }
        if (random.nextInt(900) == 0) {
            level.playLocalSound(pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 0.25F, 1.6F + random.nextFloat() * 0.3F, true);
        }
    }
}
