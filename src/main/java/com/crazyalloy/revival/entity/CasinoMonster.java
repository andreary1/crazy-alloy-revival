package com.crazyalloy.revival.entity;

import com.crazyalloy.revival.config.RevivalConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Shared base of the Casino's creatures (Living Card, Living Die, Slot Machine). They do not spawn naturally: the
 * Casino places them in its halls ({@code FromCasino}, removed when first loaded if {@link RevivalConfig#CASINO_MOBS}
 * is off) and two spawners keep the halls busy. Spawn eggs, spawners and commands work everywhere.
 */
public abstract class CasinoMonster extends Monster implements AnimatedMob {
    private boolean fromCasino;

    protected CasinoMonster(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    /** Spawners, eggs and commands only: there are no natural Casino creatures outside the structure. */
    public static boolean checkSpawnRules(EntityType<? extends Monster> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return reason != EntitySpawnReason.NATURAL && Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.tickCount < 5 && this.fromCasino && !RevivalConfig.CASINO_MOBS.get()) {
            this.discard();
        }
    }

    public boolean fromCasino() {
        return this.fromCasino;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("FromCasino", this.fromCasino);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.fromCasino = input.getBooleanOr("FromCasino", false);
    }
}
