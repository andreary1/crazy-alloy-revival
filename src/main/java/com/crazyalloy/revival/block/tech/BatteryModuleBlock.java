package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Battery Module (1.0.0): one cell of an abandoned battery bank, found in technical rooms, dumps and the Scrap
 * Caverns. Its indicator shows what is left in it ({@link Charge}): green for a charged module, dark for a dead one.
 * <p>
 * Unstable modules (generated only; crafted ones are always stable) build up a discharge in a fixed, readable cycle
 * (revival proposal): {@link #WARNING} 1 to 3, one step per second, the glow grows and the crackling and sparks
 * get faster; at the end a short pulse hurts everything within {@link #PULSE_RADIUS} blocks, then it rests for three
 * seconds. Backing off or waiting out the rest is enough. A Circuit Breaker switched off within
 * {@link #BREAKER_RANGE} blocks disconnects the bank: its modules stop discharging and can be collected safely.
 * Breaking a live unstable module zaps whoever breaks it.
 * <p>
 * Drops (loot table): charged module an Energy Cell; unstable one an Energy Cell half the time, otherwise an empty
 * one; dead one an Empty Energy Cell or scrap.
 */
public class BatteryModuleBlock extends TechFacingBlock {
    public static final MapCodec<BatteryModuleBlock> CODEC = simpleCodec(BatteryModuleBlock::new);
    public static final EnumProperty<Charge> CHARGE = EnumProperty.create("charge", Charge.class);
    public static final IntegerProperty WARNING = IntegerProperty.create("warning", 0, 3);
    public static final double PULSE_RADIUS = 2.5;
    public static final int BREAKER_RANGE = 6;
    public static final int STEP_TICKS = 20;
    public static final int REST_TICKS = 60;
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        VoxelShape north = Block.box(1.0, 0.0, 3.0, 15.0, 14.0, 13.0);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            SHAPES.put(d, DecorFacingBlock.rotate(north, d));
        }
    }

    public enum Charge implements StringRepresentable {
        CHARGED("charged"), UNSTABLE("unstable"), DEPLETED("depleted");

        private final String name;

        Charge(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public BatteryModuleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.northState().setValue(CHARGE, Charge.CHARGED).setValue(WARNING, 0));
    }

    public static int light(BlockState state) {
        return switch (state.getValue(CHARGE)) {
            case CHARGED -> 3;
            case UNSTABLE -> 2 + state.getValue(WARNING) * 3;
            case DEPLETED -> 0;
        };
    }

    @Override
    protected void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE, WARNING);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean movedByPiston) {
        if (state.getValue(CHARGE) == Charge.UNSTABLE && !old.is(this)) {
            level.scheduleTick(pos, this, STEP_TICKS + level.getRandom().nextInt(REST_TICKS));
        }
    }

    /** True if a switched-off Circuit Breaker within {@link #BREAKER_RANGE} blocks disconnects this module. */
    public static boolean disconnected(Level level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-BREAKER_RANGE, -BREAKER_RANGE, -BREAKER_RANGE), pos.offset(BREAKER_RANGE, BREAKER_RANGE, BREAKER_RANGE))) {
            BlockState s = level.getBlockState(p);
            if (s.is(ModBlocks.CIRCUIT_BREAKER.get()) && !s.getValue(CircuitBreakerBlock.ON)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(CHARGE) != Charge.UNSTABLE) {
            return;
        }
        int warning = state.getValue(WARNING);
        if (disconnected(level, pos) || level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16.0, false) == null) {
            if (warning != 0) {
                level.setBlock(pos, state.setValue(WARNING, 0), Block.UPDATE_ALL);
            }
            level.scheduleTick(pos, this, REST_TICKS);
            return;
        }
        if (warning < 3) {
            level.setBlock(pos, state.setValue(WARNING, warning + 1), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 0.4F + warning * 0.2F, 1.2F + warning * 0.25F);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 2 + warning * 4, 0.3, 0.3, 0.3, 0.05);
            level.scheduleTick(pos, this, STEP_TICKS);
            return;
        }
        discharge(level, pos);
        level.setBlock(pos, state.setValue(WARNING, 0), Block.UPDATE_ALL);
        level.scheduleTick(pos, this, REST_TICKS);
    }

    /** The pulse: hurts living things within {@link #PULSE_RADIUS} blocks. Returns how many were hit. */
    public static int discharge(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.BLOCKS, 0.35F, 1.9F);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 30, 1.2, 0.6, 1.2, 0.2);
        float damage = RevivalConfig.BATTERY_DISCHARGE_DAMAGE.get().floatValue();
        int hit = 0;
        AABB area = new AABB(pos).inflate(PULSE_RADIUS);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (e.isSpectator() || e instanceof Player p && p.isCreative()
                    || e.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > PULSE_RADIUS * PULSE_RADIUS + 1.0) {
                continue;
            }
            if (damage > 0.0F && e.hurtServer(level, level.damageSources().lightningBolt(), damage)) {
                hit++;
            }
        }
        return hit;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server && state.getValue(CHARGE) == Charge.UNSTABLE && !player.isCreative() && !disconnected(level, pos)) {
            discharge(server, pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CHARGE) == Charge.UNSTABLE) {
            int w = state.getValue(WARNING);
            if (random.nextInt(4 - w) == 0) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.9,
                        pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, 0.03, 0.0);
            }
        }
    }
}
