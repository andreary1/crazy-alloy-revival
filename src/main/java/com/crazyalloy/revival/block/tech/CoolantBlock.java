package com.crazyalloy.revival.block.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * Coolant (1.0.0): blue-green industrial fluid from the broken cooling systems under Techville. It glows softly and
 * has fine particles over it, so it never passes for water.
 * <p>
 * Contact (revival proposal): standing in it slowly chills you; the frost builds up (vanilla frost overlay) and,
 * after a couple of seconds, you are slowed. It never freezes you to damage, and wears off once you are out. Its
 * concrete use is cooling: the Component Processor runs on it, and it primes the coolant valves of the company's
 * server rooms. Config {@code coolantChill} turns the chill off.
 */
public class CoolantBlock extends LiquidBlock {
    /** Frost added per tick inside (vanilla thaws 2 per tick outside powder snow, so the net build-up is slow). */
    public static final int FROST_PER_TICK = 4;
    /** Never chilled past this, so the frost never deals freezing damage (vanilla freezes at 140). */
    public static final int FROST_CAP = 130;
    public static final int SLOW_AFTER = 60;

    public CoolantBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
        if (!(level instanceof ServerLevel server) || !(entity instanceof LivingEntity living) || !RevivalConfig.COOLANT_CHILL.get()
                || !living.canFreeze()) {
            return;
        }
        int frost = Math.min(FROST_CAP, living.getTicksFrozen() + FROST_PER_TICK);
        living.setTicksFrozen(frost);
        if (frost >= SLOW_AFTER) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1, true, true));
        }
        if (living.tickCount % 5 == 0) {
            server.sendParticles(ParticleTypes.SNOWFLAKE, living.getX(), living.getY() + living.getBbHeight() * 0.6, living.getZ(), 2,
                    living.getBbWidth() * 0.5, living.getBbHeight() * 0.3, living.getBbWidth() * 0.5, 0.01);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(6) == 0 && level.getBlockState(pos.above()).isAir()) {
            level.addParticle(ParticleTypes.GLOW, pos.getX() + random.nextDouble(), pos.getY() + 0.95, pos.getZ() + random.nextDouble(), 0.0, 0.01, 0.0);
        }
    }
}
