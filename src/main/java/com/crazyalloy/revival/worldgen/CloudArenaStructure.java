package com.crazyalloy.revival.worldgen;

import com.crazyalloy.revival.registry.ModFeatures;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

/**
 * A Cloud Arena or the Champion's Arena (0.9.0): one template that brings its own wide platform (a thick cloud base
 * under a light stone floor), centred on the chunk. If the centre column has cloud terrain between {@code min_y} and
 * {@code max_y}, the floor is laid one block over its top; otherwise the arena floats at a random height in that range,
 * like the other floating platforms of the dimension. The template's own blocks and air are written; nothing else is
 * changed (no terrain adaptation).
 */
public class CloudArenaStructure extends Structure {
    public static final MapCodec<CloudArenaStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i),
            Identifier.CODEC.fieldOf("template").forGetter(s -> s.template),
            com.mojang.serialization.Codec.INT.optionalFieldOf("min_y", 90).forGetter(s -> s.minY),
            com.mojang.serialization.Codec.INT.optionalFieldOf("max_y", 190).forGetter(s -> s.maxY),
            com.mojang.serialization.Codec.INT.optionalFieldOf("floor", 2).forGetter(s -> s.floor)
    ).apply(i, CloudArenaStructure::new));

    private final Identifier template;
    private final int minY, maxY, floor;

    public CloudArenaStructure(Structure.StructureSettings settings, Identifier template, int minY, int maxY, int floor) {
        super(settings);
        this.template = template;
        this.minY = minY;
        this.maxY = maxY;
        this.floor = floor;
    }

    @Override
    protected Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
        int cx = context.chunkPos().getMiddleBlockX(), cz = context.chunkPos().getMiddleBlockZ();
        NoiseColumn column = context.chunkGenerator().getBaseColumn(cx, cz, context.heightAccessor(), context.randomState());
        int top = Integer.MIN_VALUE;
        for (int y = this.maxY; y >= this.minY; y--) {
            if (!column.getBlock(y).isAir()) {
                top = y;
                break;
            }
        }
        int floorY = top != Integer.MIN_VALUE ? top + 1 : this.minY + 20 + context.random().nextInt(Math.max(1, this.maxY - this.minY - 40));
        Rotation rotation = Rotation.getRandom(context.random());
        StructurePoolElement element = StructurePoolElement.single(this.template.toString()).apply(StructureTemplatePool.Projection.RIGID);
        var size = element.getSize(context.structureTemplateManager(), Rotation.NONE);
        BlockPos centreOffset = new BlockPos(size.getX() / 2, 0, size.getZ() / 2).rotate(rotation);
        BlockPos origin = new BlockPos(cx - centreOffset.getX(), floorY - this.floor, cz - centreOffset.getZ());
        BlockPos centre = new BlockPos(cx, floorY + 1, cz);
        return Optional.of(new Structure.GenerationStub(centre, builder -> {
            BoundingBox box = element.getBoundingBox(context.structureTemplateManager(), origin, rotation);
            builder.addPiece(new PoolElementStructurePiece(context.structureTemplateManager(), element, origin, 0, rotation, box,
                    LiquidSettings.IGNORE_WATERLOGGING));
        }));
    }

    @Override
    public StructureType<?> type() {
        return ModFeatures.CLOUD_ARENA.get();
    }
}
