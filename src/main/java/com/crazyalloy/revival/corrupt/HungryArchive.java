package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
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
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Hungry Archive (1.0.0, Corrupted Sector): a mass of data fragments (plates, symbols, a piece of a window, a panel, a
 * leaf, all squared off) turning slowly round a central opening that widens and narrows. It lives in the depots of
 * the Fragmented Archives. Its fight is a readable cycle:
 * <ol>
 * <li><b>Idle</b> ({@link #IDLE_TICKS}): it drifts and turns.</li>
 * <li><b>Open</b> ({@link #OPEN_TICKS}): the centre opens wide and pulls in projectiles within
 * {@link #ABSORB_RADIUS} blocks. Only arrows (not tridents) and snowballs are taken; dropped items and blocks are
 * never touched. Captured shots circle round its body.</li>
 * <li><b>Charge</b> ({@link #CHARGE_TICKS}): its fragments light up and the opening turns to the target.</li>
 * <li><b>Discharge</b>: one violet bolt, plus one per captured shot (plus one while infected), at most
 * {@code hungryArchiveMaxBolts}; each bolt does the fixed {@code hungryArchiveBoltDamage}, whatever was absorbed
 * and whatever the player's gear.</li>
 * <li><b>Exposed</b> ({@link #EXPOSED_TICKS}): the centre stays bare and it takes double damage.</li>
 * </ol>
 */
public class HungryArchive extends Monster implements AnimatedMob, VirusHost {
    public static final int IDLE = 0, OPEN = 1, CHARGE = 2, EXPOSED = 3;
    public static final int IDLE_TICKS = 60, OPEN_TICKS = 60, CHARGE_TICKS = 30, EXPOSED_TICKS = 60;
    public static final double ABSORB_RADIUS = 5.0;
    public static final int MAX_CAPTURED = 8;
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(HungryArchive.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CAPTURED = SynchedEntityData.defineId(HungryArchive.class, EntityDataSerializers.INT);
    private int stateTicks;
    private float openness, opennessO;

    public HungryArchive(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 8, true);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FLYING_SPEED, 0.2)
                .add(Attributes.MOVEMENT_SPEED, 0.15)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    /** Archives, spawners, eggs and commands only. */
    public static boolean checkSpawnRules(EntityType<? extends Monster> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, IDLE);
        builder.define(DATA_CAPTURED, 0);
    }

    public int archiveState() {
        return this.entityData.get(DATA_STATE);
    }

    public int captured() {
        return this.entityData.get(DATA_CAPTURED);
    }

    private void setArchiveState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    /** Bolts of the next discharge. */
    public int boltCount() {
        return Math.min(RevivalConfig.HUNGRY_ARCHIVE_MAX_BOLTS.get(), 1 + this.captured() + (this.infected() ? 1 : 0));
    }

    /** True for the projectiles it can take: arrows (not tridents) and snowballs. */
    public static boolean absorbable(Entity e) {
        return e instanceof AbstractArrow && !(e instanceof ThrownTrident) || e instanceof Snowball;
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
        if (this.archiveState() == EXPOSED) {
            amount *= 2.0F;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof Player p && !p.isCreative()) {
            this.setTarget(p);
        }
        return hurt;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.stateTicks++;
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target instanceof Player p && (p.isCreative() || p.isSpectator())) {
            Player p = level.getNearestPlayer(this, 16.0);
            target = p != null && !p.isCreative() && !p.isSpectator() ? p : null;
            this.setTarget(target);
        }
        if (target != null) {
            this.getLookControl().setLookAt(target);
            Vec3 away = this.position().subtract(target.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize();
            Vec3 wanted = target.position().add(away.scale(7.0));
            this.getMoveControl().setWantedPosition(wanted.x, target.getY() + 2.0, wanted.z, 0.4);
        }
        switch (this.archiveState()) {
            case OPEN -> {
                this.absorb(level);
                if (this.stateTicks >= OPEN_TICKS) {
                    this.setArchiveState(CHARGE);
                }
            }
            case CHARGE -> {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
                if (this.stateTicks % 5 == 0) {
                    level.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 0.8, this.getZ(), 8, 0.7, 0.7, 0.7, 0.3);
                }
                if (this.stateTicks >= CHARGE_TICKS) {
                    if (target != null) {
                        this.discharge(level, target);
                    }
                    this.setArchiveState(EXPOSED);
                }
            }
            case EXPOSED -> {
                if (this.stateTicks >= EXPOSED_TICKS) {
                    this.setArchiveState(IDLE);
                }
            }
            default -> {
                if (this.stateTicks >= IDLE_TICKS && target != null) {
                    this.setArchiveState(OPEN);
                    this.playSound(CorruptSounds.ARCHIVE_ABSORB.get(), 1.0F, 0.8F);
                }
            }
        }
    }

    /** Pulls in the absorbable projectiles round it; returns how many it took this tick. */
    public int absorb(ServerLevel level) {
        int taken = 0;
        Vec3 c = this.position().add(0, this.getBbHeight() / 2, 0);
        for (Entity e : level.getEntities(this, new AABB(c, c).inflate(ABSORB_RADIUS), HungryArchive::absorbable)) {
            if (e.distanceToSqr(c) > ABSORB_RADIUS * ABSORB_RADIUS) {
                continue;
            }
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, e.getX(), e.getY(), e.getZ(), 6, 0.1, 0.1, 0.1, 0.05);
            e.discard();
            this.entityData.set(DATA_CAPTURED, Math.min(MAX_CAPTURED, this.captured() + 1));
            taken++;
        }
        if (taken > 0) {
            this.playSound(CorruptSounds.ARCHIVE_ABSORB.get(), 1.0F, 1.4F);
        }
        return taken;
    }

    /** Sends back its bolts (count from {@link #boltCount}, each with the fixed damage); returns how many. */
    public int discharge(ServerLevel level, LivingEntity target) {
        int n = this.boltCount();
        float damage = RevivalConfig.HUNGRY_ARCHIVE_BOLT_DAMAGE.get().floatValue();
        Vec3 from = this.position().add(0, this.getBbHeight() / 2, 0);
        for (int i = 0; i < n; i++) {
            DataBolt bolt = new DataBolt(level, this, false, damage);
            bolt.setPos(from);
            Vec3 aim = target.getEyePosition().subtract(0, 0.5, 0).subtract(from);
            bolt.shoot(aim.x, aim.y, aim.z, 0.9F, 2.0F + i * 3.0F);
            level.addFreshEntity(bolt);
        }
        this.entityData.set(DATA_CAPTURED, 0);
        this.playSound(CorruptSounds.ARCHIVE_FIRE.get(), 1.2F, 1.0F);
        return n;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (this.level().isClientSide()) {
            this.opennessO = this.openness;
            int s = this.archiveState();
            float wanted = s == OPEN || s == EXPOSED ? 1.0F : s == CHARGE ? 0.6F : 0.15F + 0.1F * Mth.sin(this.tickCount * 0.1F);
            this.openness = Mth.approach(this.openness, wanted, 0.08F);
        }
    }

    @Override
    public net.minecraft.world.entity.AnimationState actionA() {
        return this.unused;
    }

    private final net.minecraft.world.entity.AnimationState unused = new net.minecraft.world.entity.AnimationState();

    /** How wide the central opening is, 0 to 1. */
    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.opennessO, this.openness);
    }

    @Override
    public int phase() {
        return this.archiveState();
    }

    /** Captured projectiles circling it (the model shows up to four). */
    @Override
    public int counter() {
        return this.captured();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CorruptSounds.HUNGRY_ARCHIVE.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CorruptSounds.HUNGRY_ARCHIVE.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CorruptSounds.HUNGRY_ARCHIVE.death().get();
    }
}
