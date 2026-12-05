package com.crazyalloy.revival.block;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.worldgen.CloudTeleports;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Cloud Teleport (0.9.0): the glowing, swirling pad on the white platform at the top of a Giant Beanstalk, and on the
 * arrival platform in the Cloud Dimension. Stand on it for a moment to travel: from the Overworld it leads to the
 * Cloud Dimension and from the Cloud Dimension it leads back to the beanstalk it belongs to (or, if that is gone, to the
 * ground below). It has no collision, like a carpet of light, and cannot be obtained in Survival.
 * <p>
 * Visual effect (revival proposal): an animated white and sky-blue spiral that glows in the dark, with sparks rising
 * from it and a soft chime now and then, so it never looks like an ordinary Cloud Block.
 */
public class CloudTeleportBlock extends Block implements Portal {
    public static final MapCodec<CloudTeleportBlock> CODEC = simpleCodec(CloudTeleportBlock::new);
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
    private static final VoxelShape INSIDE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
    private static final DustParticleOptions SKY = new DustParticleOptions(0x9FD8FF, 0.9F);
    private static final DustParticleOptions WHITE = new DustParticleOptions(0xFFFFFF, 1.0F);

    public CloudTeleportBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getEntityInsideCollisionShape(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return INSIDE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (RevivalConfig.CLOUD_TELEPORT_ENABLED.get() && entity.canUsePortal(false)) {
            entity.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public int getPortalTransitionTime(ServerLevel level, Entity entity) {
        if (entity instanceof Player player) {
            return player.getAbilities().invulnerable ? 1 : RevivalConfig.CLOUD_TELEPORT_DELAY.get();
        }
        return 0;
    }

    @Override
    public @Nullable TeleportTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
        return RevivalConfig.CLOUD_TELEPORT_ENABLED.get() ? CloudTeleports.destination(level, entity, pos) : null;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(60) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS,
                    0.6F, 1.4F + random.nextFloat() * 0.4F, false);
        }
        // A slow spiral of sky-blue and white specks rising over the pad, plus a spark now and then.
        float t = (level.getGameTime() % 80L) / 80.0F * Mth.TWO_PI;
        for (int i = 0; i < 2; i++) {
            float a = t + i * Mth.PI + random.nextFloat() * 0.4F;
            double r = 0.25 + random.nextDouble() * 0.2;
            level.addParticle(i == 0 ? SKY : WHITE, pos.getX() + 0.5 + Mth.cos(a) * r, pos.getY() + 0.1 + random.nextDouble() * 0.3,
                    pos.getZ() + 0.5 + Mth.sin(a) * r, 0.0, 0.04, 0.0);
        }
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.END_ROD, pos.getX() + random.nextDouble(), pos.getY() + 0.1, pos.getZ() + random.nextDouble(),
                    0.0, 0.03 + random.nextDouble() * 0.03, 0.0);
        }
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(this);
    }
}
