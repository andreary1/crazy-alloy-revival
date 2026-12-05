package com.crazyalloy.revival.block.entity;

import com.crazyalloy.revival.block.StormNodeBlock;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The storm cycle of a Storm Node:
 * <ol>
 *   <li>quiet for {@link #QUIET_MIN}–{@link #QUIET_MIN} + {@link #QUIET_SPREAD} ticks (only a few idle sparks);</li>
 *   <li>charging for {@link #CHARGE_TICKS} ticks in three steps (blockstate charge 1–3): brighter each step, sparks
 *   converge on it, a rising hum;</li>
 *   <li>the discharge: everything alive within {@link #RADIUS} blocks of the top of the node takes damage (config
 *   {@code stormNodeDamage}), with a crack of thunder and a burst of sparks; then quiet again.</li>
 * </ol>
 * The whole charge is the warning: stepping away before it ends is always enough.
 */
public class StormNodeBlockEntity extends BlockEntity {
    public static final int QUIET_MIN = 100, QUIET_SPREAD = 100, CHARGE_TICKS = 60;
    public static final double RADIUS = 3.0;
    private int timer = -1;
    private boolean charging;

    public StormNodeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STORM_NODE.get(), pos, state);
    }

    public boolean isCharging() {
        return this.charging;
    }

    /** Skips straight to the start of a charge (tests). */
    public void startCharging() {
        this.charging = true;
        this.timer = CHARGE_TICKS;
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, StormNodeBlockEntity be) {
        if (be.timer < 0) {
            be.timer = QUIET_MIN + level.getRandom().nextInt(QUIET_SPREAD);
        }
        if (--be.timer > 0) {
            if (be.charging) {
                int charge = 1 + (CHARGE_TICKS - be.timer) * 3 / CHARGE_TICKS;
                charge = Math.min(3, charge);
                if (state.getValue(StormNodeBlock.CHARGE) != charge) {
                    level.setBlock(pos, state.setValue(StormNodeBlock.CHARGE, charge), Block.UPDATE_CLIENTS);
                    level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.8F, 0.8F + charge * 0.3F);
                }
            }
            return;
        }
        if (!be.charging) {
            if (!RevivalConfig.STORM_NODES_ACTIVE.get()) {
                be.timer = QUIET_MIN;
                return;
            }
            be.startCharging();
            level.setBlock(pos, state.setValue(StormNodeBlock.CHARGE, 1), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.8F, 1.1F);
            be.setChanged();
            return;
        }
        be.discharge(level, pos);
        be.charging = false;
        be.timer = QUIET_MIN + level.getRandom().nextInt(QUIET_SPREAD);
        level.setBlock(pos, state.setValue(StormNodeBlock.CHARGE, 0), Block.UPDATE_CLIENTS);
        be.setChanged();
    }

    /** The strike: returns how many were hurt. */
    public int discharge(ServerLevel level, BlockPos pos) {
        Vec3 centre = Vec3.atCenterOf(pos).add(0.0, 1.0, 0.0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, centre.x, centre.y, centre.z, 40, 1.2, 1.2, 1.2, 0.4);
        level.sendParticles(ParticleTypes.END_ROD, centre.x, centre.y, centre.z, 12, 0.3, 0.3, 0.3, 0.25);
        level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 0.9F, 1.5F);
        level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 1.0F, 1.2F);
        float damage = RevivalConfig.STORM_NODE_DAMAGE.get().floatValue();
        int hits = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(RADIUS),
                e -> e.isAlive() && e.position().add(0.0, e.getBbHeight() * 0.5, 0.0).distanceTo(centre) <= RADIUS + e.getBbWidth() * 0.5)) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) {
                continue;
            }
            if (damage > 0.0F && e.hurtServer(level, level.damageSources().lightningBolt(), damage)) {
                hits++;
            }
        }
        return hits;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Timer", this.timer);
        output.putBoolean("Charging", this.charging);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.timer = input.getIntOr("Timer", -1);
        this.charging = input.getBooleanOr("Charging", false);
    }
}
