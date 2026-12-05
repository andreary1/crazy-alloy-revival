package com.crazyalloy.revival.entity;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;

/**
 * Cloud Fighter Champion (0.9.0): a rare, stronger Cloud Fighter found alone in its own arena. Wider shoulders, denser
 * fists, a bigger whirlwind and bands of cloud spinning around the forearms; grey storm patches on the chest.
 * <p>
 * It keeps the Cloud Fighter's two-punch combo and gale punch (what the player learned from the common fighters still
 * works) and adds two moves, each with a clear wind-up and a recovery after it:
 * <ul>
 *   <li><b>Charge</b>: leans forward and gathers its whirlwind ({@link #DASH_WINDUP} ticks), then rushes in a straight
 *   line ({@link #DASH_TICKS} ticks); the first thing it runs into is hit hard. Then it must brake and pull itself
 *   together ({@link #DASH_RECOVERY} ticks).</li>
 *   <li><b>Ground wave</b>: presses both fists to the ground ({@link #WAVE_WINDUP} ticks), then a ring of air rolls out
 *   along the floor up to {@link #WAVE_RADIUS} blocks. It only hits what is on the ground in the ring as it passes:
 *   jump over it or stay out of reach. A long pause follows, while its arms and whirlwind come apart.</li>
 * </ul>
 * A boss bar shows its health. It drops the Gale Core (its own reward). Revival numbers: 220 health, 8 damage.
 */
public class CloudFighterChampion extends CloudFighter {
    public static final int DASH_WINDUP = 14, DASH_TICKS = 12, DASH_RECOVERY = 35, DASH_COOLDOWN = 140;
    public static final int WAVE_WINDUP = 20, WAVE_TICKS = 10, WAVE_RECOVERY = 45, WAVE_COOLDOWN = 220;
    public static final double WAVE_RADIUS = 7.0, DASH_SPEED = 0.9;

    private final ServerBossEvent bossEvent = new ServerBossEvent(net.minecraft.util.Mth.createInsecureUUID(this.random), this.getDisplayName(),
            BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_10);
    private int dashCooldown = 60, waveCooldown = 100;
    private Vec3 dashDir = Vec3.ZERO;
    private boolean dashHit;
    private final Set<LivingEntity> waveHit = new HashSet<>();

    public CloudFighterChampion(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 80;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return CloudFighter.createAttributes()
                .add(Attributes.MAX_HEALTH, 220.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected int durationOf(int phase) {
        return switch (phase) {
            case PHASE_DASH_WINDUP -> DASH_WINDUP;
            case PHASE_DASH -> DASH_TICKS;
            case PHASE_WAVE_WINDUP -> WAVE_WINDUP;
            case PHASE_WAVE -> WAVE_TICKS;
            default -> super.durationOf(phase);
        };
    }

    /** Picks a special move when one is ready: the wave at middle range, the charge from further away. */
    @Override
    protected boolean fightTick(ServerLevel level, LivingEntity target, double dist) {
        if (this.waveCooldown <= 0 && dist <= WAVE_RADIUS - 1.0 && dist >= 2.0 && target.onGround()) {
            this.startWave(level);
            return true;
        }
        if (this.dashCooldown <= 0 && dist >= 5.0 && dist <= 14.0) {
            this.startDash(level, target);
            return true;
        }
        return false;
    }

    public void startWave(ServerLevel level) {
        this.getNavigation().stop();
        this.setPhase(PHASE_WAVE_WINDUP, WAVE_WINDUP);
        this.playSound(SoundEvents.BREEZE_INHALE, 1.5F, 0.5F);
    }

    public void startDash(ServerLevel level, LivingEntity target) {
        this.getNavigation().stop();
        this.dashDir = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
        this.setPhase(PHASE_DASH_WINDUP, DASH_WINDUP);
        this.playSound(SoundEvents.BREEZE_CHARGE, 1.5F, 0.5F);
    }

    @Override
    protected void phaseTick(ServerLevel level, LivingEntity target, int phase, int elapsed) {
        if (phase == PHASE_DASH_WINDUP) {
            if (target != null && elapsed < DASH_WINDUP - 4) {
                this.dashDir = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
            }
            this.setYRot((float) (Math.atan2(this.dashDir.z, this.dashDir.x) * 180.0 / Math.PI) - 90.0F);
            this.yBodyRot = this.getYRot();
            level.sendParticles(ParticleTypes.SMALL_GUST, this.getX(), this.getY() + 0.3, this.getZ(), 2, 0.4, 0.1, 0.4, 0.0);
        } else if (phase == PHASE_DASH) {
            this.setDeltaMovement(this.dashDir.x * DASH_SPEED, this.getDeltaMovement().y, this.dashDir.z * DASH_SPEED);
            this.hurtMarked = true;
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.5, this.getZ(), 3, 0.5, 0.3, 0.5, 0.0);
            if (!this.dashHit) {
                float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) + 4.0F;
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.6),
                        e -> e != this && e.isAlive() && !(e instanceof CloudFighter) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                    if (this.strike(level, e, damage, 0.9, 0.25)) {
                        this.dashHit = true;
                        this.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.2F, 0.8F);
                        break;
                    }
                }
            }
            if (this.horizontalCollision) {
                this.phaseTicks = 0; // ran into a wall: stop at once
            }
        } else if (phase == PHASE_WAVE_WINDUP) {
            if (elapsed % 3 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 4, 0.8, 0.05, 0.8, 0.0);
            }
        } else if (phase == PHASE_WAVE) {
            double radius = WAVE_RADIUS * elapsed / (double) WAVE_TICKS;
            this.waveRing(level, radius);
        }
    }

    /** The ground wave at its current radius: hits what stands on the ground in the band it is passing. */
    public int waveRing(ServerLevel level, double radius) {
        int points = (int) Math.max(8, radius * 6);
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2.0 / points;
            level.sendParticles(ParticleTypes.CLOUD, this.getX() + Math.cos(a) * radius, this.getY() + 0.15, this.getZ() + Math.sin(a) * radius, 1, 0.05, 0.02, 0.05, 0.0);
        }
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        int hits = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius + 1.0, 1.0, radius + 1.0),
                e -> e != this && e.isAlive() && !(e instanceof CloudFighter) && !this.waveHit.contains(e))) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) {
                continue;
            }
            double d = e.position().subtract(this.position()).horizontalDistance();
            boolean low = e.getY() - this.getY() < 0.6 && e.getY() - this.getY() > -1.5;
            if (Math.abs(d - radius) <= 1.0 + e.getBbWidth() * 0.5 && low && (e.onGround() || e.getY() - this.getY() < 0.25)) {
                this.waveHit.add(e);
                if (this.strike(level, e, damage, 0.6, 0.3)) {
                    hits++;
                }
            }
        }
        return hits;
    }

    @Override
    protected boolean phaseEnd(ServerLevel level, LivingEntity target, int phase) {
        switch (phase) {
            case PHASE_DASH_WINDUP -> {
                this.dashHit = false;
                this.setPhase(PHASE_DASH, DASH_TICKS);
                this.playSound(SoundEvents.BREEZE_JUMP, 1.4F, 0.6F);
                return true;
            }
            case PHASE_DASH -> {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1.0, 0.2));
                this.dashCooldown = DASH_COOLDOWN;
                this.setPhase(PHASE_RECOVER, DASH_RECOVERY);
                return true;
            }
            case PHASE_WAVE_WINDUP -> {
                this.waveHit.clear();
                this.setPhase(PHASE_WAVE, WAVE_TICKS);
                this.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.6F, 0.5F);
                return true;
            }
            case PHASE_WAVE -> {
                this.waveCooldown = WAVE_COOLDOWN;
                this.setPhase(PHASE_RECOVER, WAVE_RECOVERY);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
        }
        if (this.waveCooldown > 0) {
            this.waveCooldown--;
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }
}
