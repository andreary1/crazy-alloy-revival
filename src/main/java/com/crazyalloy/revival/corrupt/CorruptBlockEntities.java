package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.registry.ModBlockEntities;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Block entities of the Corrupted Sector (1.0.0 part 6). */
public final class CorruptBlockEntities {
    private CorruptBlockEntities() {}

    public static void init() {
    }

    public static final Supplier<BlockEntityType<FaultPlatformBlock.Ticker>> FAULT_PLATFORM = ModBlockEntities.BLOCK_ENTITIES.register("fault_platform",
            () -> new BlockEntityType<>(FaultPlatformBlock.Ticker::new, CorruptBlocks.FAULT_PLATFORM.get()));
}
