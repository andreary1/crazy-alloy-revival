package com.crazyalloy.revival.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cloud Cushion (0.9.0): a soft, padded block woven from Cloud Fiber. Landing on it takes 90% of the fall damage away
 * (a Cloud Block takes 80%); a clear, fixed limit, so a long enough fall still hurts.
 */
public class CloudCushionBlock extends Block {
    public static final float FALL_DAMAGE_FACTOR = 0.1F;

    public CloudCushionBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, FALL_DAMAGE_FACTOR, level.damageSources().fall());
    }
}
