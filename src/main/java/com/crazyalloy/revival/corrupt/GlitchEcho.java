package com.crazyalloy.revival.corrupt;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A Glitch's false image (1.0.0): drawn like the Glitch but paler and see-through, it makes no ground particles, does
 * nothing and comes apart after {@link #LIFE} ticks (or at the first hit). Never saved.
 */
public class GlitchEcho extends Entity {
    public static final int LIFE = 26;

    public GlitchEcho(EntityType<? extends GlitchEcho> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public GlitchEcho(Level level, double x, double y, double z, float yaw) {
        this(CorruptEntities.GLITCH_ECHO.get(), level);
        this.snapTo(x, y, z, yaw, 0.0F);
    }

    /** 1 when new, 0 when gone. */
    public float fade(float partialTick) {
        return Math.max(0.0F, 1.0F - (this.tickCount + partialTick) / LIFE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.tickCount >= LIFE) {
            this.discard();
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        this.discard();
        return true;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
