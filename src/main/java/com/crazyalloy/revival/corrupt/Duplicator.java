package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.entity.VariantMob;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Duplicator (1.0.0, Corrupted Sector): a processing program of the Fragmented Archives, a glowing core inside two
 * geometric frames that turn slowly while it rests.
 * <ul>
 * <li>On seeing a player the frames spread and it projects a copy beside itself: {@link #CHARGE_TICKS} ticks during
 * which its core shines much brighter (the true core is easy to spot). A hit during the projection interrupts it and
 * no copy appears.</li>
 * <li>Copies share its silhouette but have a dark centre and a broken mark; they have {@link #COPY_HEALTH} health,
 * only make simple contact attacks, never copy themselves, give no reward and no experience.</li>
 * <li>At most {@code duplicatorMaxCopies} copies at once. The original keeps behind them and pulses all the time.</li>
 * <li>When the original is destroyed every copy comes apart: the encounter ends clearly. Only the original drops
 * the reward (Distortion Fragment, Record Fragment chance).</li>
 * </ul>
 */
public class Duplicator extends Monster implements AnimatedMob, VariantMob {
    public static final int CHARGE_TICKS = 40;
    public static final float COPY_HEALTH = 4.0F;
    private static final EntityDataAccessor<Boolean> DATA_COPY = SynchedEntityData.defineId(Duplicator.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_CHARGE = SynchedEntityData.defineId(Duplicator.class, EntityDataSerializers.INT);
    private @Nullable UUID original;
    private int cooldown = 40;
    private int attackCooldown;

    public Duplicator(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FLYING_SPEED, 0.3)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    /** Archives, spawners, eggs and commands only. */
    public static boolean checkSpawnRules(EntityType<? extends Monster> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COPY, false);
        builder.define(DATA_CHARGE, 0);
    }

    public boolean isCopy() {
        return this.entityData.get(DATA_COPY);
    }

    public int charge() {
        return this.entityData.get(DATA_CHARGE);
    }

    public @Nullable UUID originalId() {
        return this.original;
    }

    @Override
    public int textureVariant() {
        return this.isCopy() ? 1 : 0;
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
        this.travelFlying(input, this.getSpeed());
    }

    @Override
    protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.charge() > 0 && !this.isCopy()) {
            // Interrupted: no copy this time.
            this.entityData.set(DATA_CHARGE, 0);
            this.cooldown = 60;
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.6, this.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
        }
        if (hurt && source.getEntity() instanceof Player p && !p.isCreative() && this.getTarget() == null) {
            this.setTarget(p);
        }
        return hurt;
    }

    /** The live copies of this original (searched within 48 blocks). */
    public List<Duplicator> copies(ServerLevel level) {
        UUID id = this.getUUID();
        return level.getEntitiesOfClass(Duplicator.class, new AABB(this.blockPosition()).inflate(48.0), d -> d.isCopy() && id.equals(d.original) && d.isAlive());
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target instanceof Player p && (p.isCreative() || p.isSpectator())) {
            Player p = level.getNearestPlayer(this, 16.0);
            target = p != null && !p.isCreative() && !p.isSpectator() && this.hasLineOfSight(p) ? p : null;
            this.setTarget(target);
        }
        if (this.isCopy()) {
            copyStep(level, target);
            return;
        }
        int charge = this.charge();
        if (charge > 0) {
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
            if (target != null) {
                this.getLookControl().setLookAt(target);
            }
            if (charge >= CHARGE_TICKS) {
                this.entityData.set(DATA_CHARGE, 0);
                this.project(level);
            } else {
                this.entityData.set(DATA_CHARGE, charge + 1);
            }
            return;
        }
        if (target == null) {
            if (this.tickCount % 60 == 0) {
                Vec3 w = this.position().add(this.random.nextGaussian() * 3.0, this.random.nextGaussian() * 0.5, this.random.nextGaussian() * 3.0);
                this.getMoveControl().setWantedPosition(w.x, w.y, w.z, 0.4);
            }
            return;
        }
        this.getLookControl().setLookAt(target);
        // Keep a little behind the copies: about 6 blocks from the target, at its head height.
        Vec3 away = this.position().subtract(target.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize();
        Vec3 wanted = target.position().add(away.scale(6.0));
        this.getMoveControl().setWantedPosition(wanted.x, target.getY() + 1.5, wanted.z, 0.5);
        if (this.cooldown > 0) {
            this.cooldown--;
        } else if (this.copies(level).size() < RevivalConfig.DUPLICATOR_MAX_COPIES.get()) {
            this.entityData.set(DATA_CHARGE, 1);
            level.broadcastEntityEvent(this, EVENT_ACTION_A);
            this.playSound(CorruptSounds.DUPLICATOR_PROJECT.get(), 1.0F, 0.8F);
        } else {
            this.cooldown = 40;
        }
        this.contactAttack(level, target);
    }

    private void copyStep(ServerLevel level, @Nullable LivingEntity target) {
        if (this.tickCount % 10 == 0) {
            Entity o = this.original == null ? null : level.getEntity(this.original);
            if (!(o instanceof Duplicator d) || !d.isAlive() || d.distanceToSqr(this) > 48 * 48) {
                this.dissolve(level);
                return;
            }
        }
        if (target != null) {
            this.getMoveControl().setWantedPosition(target.getX(), target.getY() + 0.8, target.getZ(), 0.8);
            this.contactAttack(level, target);
        }
    }

    private void contactAttack(ServerLevel level, LivingEntity target) {
        if (this.attackCooldown <= 0 && this.getBoundingBox().inflate(0.5).intersects(target.getBoundingBox())) {
            this.doHurtTarget(level, target);
            this.attackCooldown = 20;
        }
    }

    /** Projects one copy beside itself; returns it (null if there was no room). */
    public @Nullable Duplicator project(ServerLevel level) {
        // Copies never copy, and an original never exceeds its limit.
        if (this.isCopy() || this.copies(level).size() >= RevivalConfig.DUPLICATOR_MAX_COPIES.get()) {
            return null;
        }
        Duplicator copy = CorruptEntities.DUPLICATOR.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (copy == null) {
            return null;
        }
        double a = this.random.nextDouble() * Math.PI * 2.0;
        copy.snapTo(this.getX() + Math.cos(a) * 1.8, this.getY(), this.getZ() + Math.sin(a) * 1.8, this.getYRot(), 0.0F);
        if (!level.noCollision(copy)) {
            copy.snapTo(this.getX(), this.getY() + 1.2, this.getZ(), this.getYRot(), 0.0F);
        }
        copy.entityData.set(DATA_COPY, true);
        copy.original = this.getUUID();
        var hp = copy.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) {
            hp.setBaseValue(COPY_HEALTH);
        }
        copy.setHealth(COPY_HEALTH);
        copy.xpReward = 0;
        copy.setTarget(this.getTarget());
        level.addFreshEntity(copy);
        level.sendParticles(ParticleTypes.GLOW, copy.getX(), copy.getY() + 0.6, copy.getZ(), 12, 0.3, 0.3, 0.3, 0.02);
        this.cooldown = 80;
        return copy;
    }

    private void dissolve(ServerLevel level) {
        level.sendParticles(ParticleTypes.GLOW, this.getX(), this.getY() + 0.6, this.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
        this.discard();
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.isCopy() && this.level() instanceof ServerLevel level) {
            for (Duplicator d : this.copies(level)) {
                d.dissolve(level);
            }
        }
    }

    @Override
    protected boolean shouldDropLoot(ServerLevel level) {
        return !this.isCopy() && super.shouldDropLoot(level);
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
    }

    @Override
    public net.minecraft.world.entity.AnimationState actionA() {
        return this.projectAnimation;
    }

    private final net.minecraft.world.entity.AnimationState projectAnimation = new net.minecraft.world.entity.AnimationState();

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.projectAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** How far the frames have spread (0 resting, 1 projecting). */
    @Override
    public float stance(float partialTick) {
        return this.charge() > 0 ? Math.min(1.0F, (this.charge() + partialTick) / 10.0F) : (this.getTarget() != null || this.isAggressive() ? 0.3F : 0.0F);
    }

    /** Core brightness: a steady pulse for the original, much brighter while projecting, dark for a copy. */
    @Override
    public float extra(float partialTick) {
        if (this.isCopy()) {
            return 0.0F;
        }
        float pulse = 0.6F + 0.4F * Mth.sin((this.tickCount + partialTick) * 0.25F);
        return this.charge() > 0 ? 1.0F : pulse;
    }

    @Override
    public int phase() {
        return this.isCopy() ? 1 : 0;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return this.isCopy() || super.removeWhenFarAway(distance);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Copy", this.isCopy());
        if (this.original != null) {
            output.putString("Original", this.original.toString());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_COPY, input.getBooleanOr("Copy", false));
        this.original = input.getString("Original").map(s -> {
            try {
                return UUID.fromString(s);
            } catch (IllegalArgumentException e) {
                return null;
            }
        }).orElse(null);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CorruptSounds.DUPLICATOR.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CorruptSounds.DUPLICATOR.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CorruptSounds.DUPLICATOR.death().get();
    }
}
