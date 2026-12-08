package com.crazyalloy.revival.aero;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Suspended Current (1.0.0, Aero Gardens): a block of light blue, flowing water that hangs in the air and carries what
 * is inside it in its direction ({@link #FACING}: any of the six). It is not a fluid: it never spreads or drains, so
 * the arcs, shafts and channels keep exactly the shape they were built with (revival proposal for "the currents must
 * not depend on ordinary water flow").
 * <p>
 * Inside it creatures are held up (no falling, fall damage cleared) and pushed along the flow, faster the longer they
 * stay in (up to {@link #MAX_SPEED} blocks per tick). An up current lifts, a down current lowers gently. An Aero
 * Dolphin gets a speed boost and recovers its flight stamina (see {@link AeroDolphin#onCurrent}). It has no
 * collision and cannot be picked up; faces between two currents are hidden so a channel looks like one body of water.
 */
public class AeroCurrentBlock extends DirectionalBlock {
    public static final MapCodec<AeroCurrentBlock> CODEC = simpleCodec(AeroCurrentBlock::new);
    public static final double PUSH = 0.08;
    public static final double MAX_SPEED = 0.7;

    public AeroCurrentBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction d = context.getNearestLookingDirection();
        return this.defaultBlockState().setValue(FACING, context.getPlayer() != null && context.getPlayer().isShiftKeyDown() ? d.getOpposite() : d);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction direction) {
        return neighbor.is(this) || super.skipRendering(state, neighbor, direction);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        push(entity, state.getValue(FACING));
    }

    /** The velocity an entity has after one tick in a current flowing {@code flow}. */
    public static Vec3 pushed(Vec3 v, Direction flow) {
        Vec3 dir = new Vec3(flow.getStepX(), flow.getStepY(), flow.getStepZ());
        // Along the flow: accelerate toward MAX_SPEED. Across it: damp (so the current keeps riders in its middle).
        double along = v.dot(dir);
        Vec3 across = v.subtract(dir.scale(along));
        along = Math.min(MAX_SPEED, Math.max(along, 0.0) + PUSH);
        Vec3 out = dir.scale(along).add(across.scale(0.6));
        if (flow.getAxis() != Direction.Axis.Y) {
            // Horizontal currents hold creatures up: no falling, only a small bob.
            out = new Vec3(out.x, Math.max(-0.02, Math.min(out.y, 0.12)), out.z);
        } else if (flow == Direction.DOWN) {
            out = new Vec3(out.x, Math.max(out.y, -0.35), out.z);
        }
        return out;
    }

    public static void push(Entity entity, Direction flow) {
        if (entity.isSpectator() || entity instanceof Player p && p.getAbilities().flying) {
            return;
        }
        if (entity instanceof AeroDolphin dolphin) {
            dolphin.onCurrent(flow);
            return; // the dolphin applies its own boost
        }
        if (entity.isPassenger()) {
            return;
        }
        entity.setDeltaMovement(pushed(entity.getDeltaMovement(), flow));
        entity.resetFallDistance();
        entity.hurtMarked = true;
        if (entity instanceof LivingEntity living && !living.level().isClientSide() && living.tickCount % 20 == 0 && living instanceof Player player) {
            AeroGardens.award(player, "ride_the_current");
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            Direction f = state.getValue(FACING);
            level.addParticle(random.nextBoolean() ? ParticleTypes.BUBBLE_POP : ParticleTypes.SPLASH,
                    pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(),
                    f.getStepX() * 0.2, f.getStepY() * 0.2, f.getStepZ() * 0.2);
        }
    }
}
