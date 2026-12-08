package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Parasitic Virus (1.0.0, Corrupted Sector): a small hostile creature, an angular dark core with six jointed legs and
 * magenta lines that pulse toward its centre. It floats just above the ground and moves in short bursts.
 * <ul>
 * <li>It looks for a compatible host ({@link VirusHost}: Quarantine Sentinel, Glitch, Hungry Archive) within
 * {@link #HOST_RANGE} blocks that carries no virus yet, and attaches to the top of its body (it rides it, always in
 * view). The host shows an outer light point and trails of abnormal colour, and gets one change: a sentinel fires an
 * extra shot (and turns hostile even if its sector was stabilised), a Glitch shifts twice as often, a Hungry Archive
 * sends back one more bolt.</li>
 * <li>No more than {@code virusMaxInfections} creatures within 48 blocks can be infected at the same time.</li>
 * <li>A hit on the attached virus breaks the connection: it falls to the ground, stunned for {@link #STUN_TICKS}
 * ticks, and the host is free. Its residue can be had without killing the host.</li>
 * <li>Without a host it is fragile (6 health) and only bites on contact.</li>
 * </ul>
 * Drops Viral Residue.
 */
public class ParasiticVirus extends Monster implements AnimatedMob {
    public static final int HOST_RANGE = 12;
    public static final int STUN_TICKS = 60;
    private static final EntityDataAccessor<Integer> DATA_STUN = SynchedEntityData.defineId(ParasiticVirus.class, EntityDataSerializers.INT);
    private static final DustParticleOptions TRAIL = new DustParticleOptions(0xff2fd0, 0.9F);
    private final AnimationState attachAnimation = new AnimationState();
    private int dashCooldown;
    private int biteCooldown;
    private int searchCooldown;

    public ParasiticVirus(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FLYING_SPEED, 0.35)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    public static boolean checkSpawnRules(EntityType<? extends Monster> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        if (reason == EntitySpawnReason.NATURAL && random.nextDouble() >= RevivalConfig.PARASITIC_VIRUS_SPAWN_CHANCE.get()) {
            return false;
        }
        return Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STUN, 0);
    }

    public int stun() {
        return this.entityData.get(DATA_STUN);
    }

    public @Nullable LivingEntity host() {
        return this.getVehicle() instanceof LivingEntity l && l instanceof VirusHost ? l : null;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return com.crazyalloy.revival.entity.Fairy.flyingNavigation(this, level);
    }

    @Override
    public void travel(Vec3 input) {
        if (this.stun() > 0) {
            super.travel(input);
        } else {
            this.travelFlying(input, this.getSpeed());
        }
    }

    @Override
    protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
    }

    /** It never steers its host. */
    @Override
    public boolean canControlVehicle() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        LivingEntity host = this.host();
        if (host != null && source.getEntity() == host) {
            return false;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && host != null && this.isAlive() && source.getEntity() instanceof LivingEntity) {
            detach(level, source.getEntity());
        }
        if (hurt && host != null && source.getEntity() instanceof Player p && host.isAlive()) {
            CorruptedSector.award(p, "free_host");
        }
        return hurt;
    }

    /** Breaks the connection: thrown to the ground and stunned. */
    public void detach(ServerLevel level, @Nullable Entity by) {
        Entity host = this.getVehicle();
        this.stopRiding();
        Vec3 away = by != null ? this.position().subtract(by.position()).multiply(1, 0, 1).normalize().scale(0.4) : Vec3.ZERO;
        this.setDeltaMovement(away.x, -0.3, away.z);
        this.entityData.set(DATA_STUN, STUN_TICKS);
        this.searchCooldown = STUN_TICKS + 40;
        this.playSound(CorruptSounds.VIRUS_DETACH.get(), 1.0F, 1.0F);
        if (host != null) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, host.getX(), host.getY() + host.getBbHeight(), host.getZ(), 12, 0.3, 0.2, 0.3, 0.1);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.dashCooldown > 0) this.dashCooldown--;
        if (this.biteCooldown > 0) this.biteCooldown--;
        if (this.searchCooldown > 0) this.searchCooldown--;
        int stun = this.stun();
        if (stun > 0) {
            this.entityData.set(DATA_STUN, stun - 1);
            this.getNavigation().stop();
            return;
        }
        LivingEntity host = this.host();
        if (host != null) {
            this.setTarget(null);
            if (this.tickCount % 6 == 0) {
                // The connection shows: a light point on top and trails of abnormal colour on the host.
                level.sendParticles(TRAIL, host.getX(), host.getY() + host.getBbHeight() * 0.5, host.getZ(), 3, host.getBbWidth() * 0.4, host.getBbHeight() * 0.3,
                        host.getBbWidth() * 0.4, 0.0);
            }
            return;
        }
        if (this.isPassenger()) {
            return;
        }
        // Look for a host first: that is the real danger.
        if (this.searchCooldown <= 0 && this.tickCount % 10 == 0) {
            LivingEntity candidate = findHost(level);
            if (candidate != null) {
                if (this.distanceToSqr(candidate) < 2.5 * 2.5) {
                    if (this.startRiding(candidate, true, true)) {
                        this.playSound(CorruptSounds.VIRUS_ATTACH.get(), 1.0F, 1.0F);
                        level.broadcastEntityEvent(this, EVENT_ACTION_A);
                        return;
                    }
                } else {
                    this.dashTo(candidate.position().add(0, candidate.getBbHeight(), 0), 0.9);
                    return;
                }
            }
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target instanceof Player p && (p.isCreative() || p.isSpectator())) {
            Player p = level.getNearestPlayer(this, 16.0);
            this.setTarget(p != null && !p.isCreative() && !p.isSpectator() ? p : null);
            this.hover();
            return;
        }
        this.dashTo(target.position().add(0, 0.4, 0), 0.8);
        if (this.biteCooldown <= 0 && this.getBoundingBox().inflate(0.4).intersects(target.getBoundingBox())) {
            this.doHurtTarget(level, target);
            this.biteCooldown = 20;
        }
    }

    private @Nullable LivingEntity findHost(ServerLevel level) {
        if (CorruptedSector.infectionsNear(level, this.blockPosition()) >= RevivalConfig.VIRUS_MAX_INFECTIONS.get()) {
            return null;
        }
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(this.blockPosition()).inflate(HOST_RANGE),
                e -> e instanceof VirusHost h && e.isAlive() && !h.infected() && e.getPassengers().isEmpty())) {
            double d = e.distanceToSqr(this);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    /** Short bursts: a push toward {@code where}, then a pause. */
    private void dashTo(Vec3 where, double speed) {
        this.getLookControl().setLookAt(where.x, where.y, where.z);
        if (this.dashCooldown <= 0) {
            Vec3 d = where.subtract(this.position());
            if (d.lengthSqr() > 0.01) {
                Vec3 push = d.normalize().scale(0.45 * speed);
                this.setDeltaMovement(this.getDeltaMovement().add(push.x, push.y * 0.5 + 0.05, push.z));
            }
            this.dashCooldown = 12 + this.random.nextInt(10);
        }
        this.getMoveControl().setWantedPosition(where.x, Math.max(where.y, this.groundY() + 0.5), where.z, 0.6 * speed);
    }

    private double groundY() {
        BlockPos p = this.blockPosition();
        for (int i = 0; i < 4; i++) {
            if (!this.level().getBlockState(p.below()).getCollisionShape(this.level(), p.below()).isEmpty()) {
                return p.getY();
            }
            p = p.below();
        }
        return this.getY() - 2.0;
    }

    private void hover() {
        if (this.random.nextInt(40) == 0) {
            Vec3 w = this.position().add(this.random.nextGaussian() * 4.0, 0, this.random.nextGaussian() * 4.0);
            this.getMoveControl().setWantedPosition(w.x, this.groundY() + 0.6 + this.random.nextDouble(), w.z, 0.4);
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(this.stun() <= 0 && !this.isPassenger());
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.attachAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public AnimationState actionA() {
        return this.attachAnimation;
    }

    /** 1 while attached (legs clamp round the host), 0 otherwise. */
    @Override
    public float stance(float partialTick) {
        return this.isPassenger() ? 1.0F : 0.0F;
    }

    /** 1 while stunned on the ground. */
    @Override
    public int phase() {
        return this.stun() > 0 ? 1 : 0;
    }

    @Override
    public float extra(float partialTick) {
        // The magenta lines pulse toward the centre.
        return 0.5F + 0.5F * Mth.sin((this.tickCount + partialTick) * 0.3F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CorruptSounds.PARASITIC_VIRUS.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CorruptSounds.PARASITIC_VIRUS.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CorruptSounds.PARASITIC_VIRUS.death().get();
    }
}
