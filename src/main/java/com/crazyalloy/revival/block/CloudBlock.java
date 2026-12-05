package com.crazyalloy.revival.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cloud Block (0.9.0): the ground of the Cloud Dimension. A soft, solid white block.
 * <p>
 * Revival proposal: like a hay bale, it cushions falls (80 % less fall damage), so the long drops between the cloud
 * masses are less punishing.
 */
public class CloudBlock extends Block {
    public CloudBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.2F, level.damageSources().fall());
    }
}
