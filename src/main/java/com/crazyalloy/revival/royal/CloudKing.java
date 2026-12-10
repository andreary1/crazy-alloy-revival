package com.crazyalloy.revival.royal;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.entity.CloudFighter;
import com.crazyalloy.revival.entity.VariantMob;
import com.crazyalloy.revival.registry.ModEntities;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Cloud King (1.0.0 part 7): the boss of the Cloud Dimension, an old Giant who rules from the throne room of his
 * castle. Bigger than the common Giants (rendered 3.4x instead of 2.4x), with a long grey beard, thick brows, a tilted
 * gold crown with sky-blue stones, a dark red cape trimmed with cloud-white fur and an oversized scepter whose head is
 * a metal crown round a stone of condensed cloud.
 * <p>
 * He waits seated ({@link #SEATED}), one hand on the scepter, following visitors with his eyes, and rises
 * ({@link #RISING}, {@link #RISE_TICKS} ticks, unhurt meanwhile) when a player crosses the area in front of the throne
 * or hurts him. The fight ({@link #FIGHT}) is a sequence of heavy, readable moves, each with a visible wind-up and a
 * recovery:
 * <ul>
 * <li><b>Scepter slam</b>: the scepter rises, the direction is locked, and it lands on a marked circle in front of him;
 * then he has to pull it back out of the floor (an opening).</li>
 * <li><b>Stomp</b> (players near his feet): a leg rises, the weight shifts, and a wave runs along the floor up to
 * {@link #STOMP_RADIUS} blocks; the marked ring can be left or jumped.</li>
 * <li><b>Cloud mass</b> (players far away): he gathers condensed cloud at the scepter and throws it in an arc; it bursts
 * where it lands into a short-lived mist ({@link CloudMass}).</li>
 * <li><b>Sweep</b> (from {@link #SECOND_PHASE} health): the shoulders turn first, then the scepter crosses the front in a
 * wide arc; the space right at his body ({@link #SWEEP_INNER}) and behind him is safe.</li>
 * <li><b>Summon</b> (once below {@link #SECOND_PHASE}, again below {@link #FINAL_PHASE} if no guard is left): he strikes
 * the floor with the scepter's foot and two Cloud Fighters come in through the side passages of the hall
 * (at most {@code cloudKingMaxGuards}); he stays by the throne meanwhile.</li>
 * </ul>
 * Below {@link #FINAL_PHASE} the crown hangs crooked, the cape is worn, and he chains two moves (a stomp and then a
 * slam, a slam and then a sweep) before leaning on the scepter to catch his breath ({@link #REST}). His moves never
 * break blocks. Defeated, he falls back seated before the throne, lets the scepter go and fades into cloud; his crown,
 * scepter and treasure appear in the middle of the hall. If every player leaves, he goes back to the throne, healed.
 */
public class CloudKing extends Monster implements AnimatedMob, VariantMob {
    // States (synced) and moves (synced; also the model's phase).
    public static final int SEATED = 0, RISING = 1, FIGHT = 2;
    public static final int NONE = 0, SLAM = 1, STOMP = 2, THROW = 3, SWEEP = 4, SUMMON = 5, REST = 6;
    public static final int RISE_TICKS = 50;
    public static final int SLAM_WINDUP = 22, SLAM_TOTAL = 54;
    public static final int STOMP_WINDUP = 18, STOMP_WAVE = 8, STOMP_TOTAL = 40;
    public static final int THROW_WINDUP = 20, THROW_TOTAL = 34;
    public static final int SWEEP_WINDUP = 26, SWEEP_TOTAL = 46;
    public static final int SUMMON_STRIKE = 16, SUMMON_ARRIVE = 30, SUMMON_TOTAL = 80;
    public static final int REST_TICKS = 60;
    public static final int DEATH_TICKS = 80;
    public static final float SECOND_PHASE = 0.6F, FINAL_PHASE = 0.33F;
    public static final double SLAM_RADIUS = 2.2, STOMP_RADIUS = 6.0, SWEEP_INNER = 2.0, SWEEP_OUTER = 7.0, SWEEP_HALF_ANGLE = 80.0;
    public static final float SLAM_DAMAGE = 12.0F, STOMP_DAMAGE = 8.0F, SWEEP_DAMAGE = 10.0F, MASS_DAMAGE = 6.0F;
    /** How far from his throne he follows a target before walking back. */
    public static final double TETHER = 22.0;
    /** The hall's middle, in blocks in front of the throne: where the loot appears. */
    public static final int HALL_OFFSET = 9;
    public static final String GUARD_TAG = "crazyalloy_revival.royal_guard";

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(CloudKing.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MOVE = SynchedEntityData.defineId(CloudKing.class, EntityDataSerializers.INT);
    private static final DustParticleOptions MARK = new DustParticleOptions(0xdfe9ff, 1.8F);
    private static final DustParticleOptions MARK_HOT = new DustParticleOptions(0x9fc3ff, 2.2F);

    private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
            BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
    private final AnimationState moveAnimation = new AnimationState();
    private final AnimationState riseAnimation = new AnimationState();
    private @Nullable BlockPos home;
    private float homeYaw;
    private int stateTicks;
    private int moveTicks;
    private int cooldown = 30;
    private int absentTicks;
    private int summons;
    /** The move queued after the current one (final phase combos); NONE if there is none. */
    private int queued = NONE;
    private int pattern;
    /** Locked at the start of a slam or a sweep: the impact point / the facing used. */
    private Vec3 lockedPoint = Vec3.ZERO;
    private float lockedYaw;
    private final Set<Integer> stompHit = new HashSet<>();

    public CloudKing(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 300;
        this.bossEvent.setVisible(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.6);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, SEATED);
        builder.define(DATA_MOVE, NONE);
    }

    @Override
    protected void registerGoals() {
        // Everything is driven by customServerAiStep: seated, rising, and the moves of the fight.
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(RevivalConfig.CLOUD_KING_HEALTH.get());
        }
        data = super.finalizeSpawn(level, difficulty, reason, data);
        this.setHealth(this.getMaxHealth());
        this.setPersistenceRequired();
        return data;
    }

    // --- state ------------------------------------------------------------------------------
    public int state() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int s) {
        this.entityData.set(DATA_STATE, s);
        this.stateTicks = 0;
        this.bossEvent.setVisible(s != SEATED);
    }

    public int move() {
        return this.entityData.get(DATA_MOVE);
    }

    public boolean seated() {
        return this.state() == SEATED;
    }

    /** The throne spot: where he sits and goes back to. Set from his position the first time he ticks. */
    public BlockPos home() {
        if (this.home == null) {
            this.home = this.blockPosition();
            this.homeYaw = this.getYRot();
        }
        return this.home;
    }

    public void setHome(BlockPos pos, float yaw) {
        this.home = pos.immutable();
        this.homeYaw = yaw;
    }

    /** Unit vector the throne faces (toward the hall). */
    public Vec3 homeForward() {
        home();
        return Vec3.directionFromRotation(0.0F, this.homeYaw);
    }

    /** The middle of the hall, in front of the throne: loot appears here. */
    public Vec3 hallCenter() {
        Vec3 f = homeForward();
        BlockPos h = home();
        return new Vec3(h.getX() + 0.5 + f.x * HALL_OFFSET, h.getY() + 0.2, h.getZ() + 0.5 + f.z * HALL_OFFSET);
    }

    public float healthFraction() {
        return this.getHealth() / this.getMaxHealth();
    }

    public boolean secondPhase() {
        return healthFraction() < SECOND_PHASE;
    }

    public boolean finalPhase() {
        return healthFraction() < FINAL_PHASE;
    }

    private static float damage(float base) {
        return (float) (base * RevivalConfig.CLOUD_KING_DAMAGE_MULTIPLIER.get());
    }

    // --- boss bar ---------------------------------------------------------------------------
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
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    // --- rules ------------------------------------------------------------------------------
    /** His own court never hurts him (guards' gusts, giants' swings) and nothing hurts him while he rises. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker == this || isCourt(attacker) || this.state() == RISING) {
            return false;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.seated() && this.isAlive()) {
            this.rise(level);
        }
        return hurt;
    }

    public static boolean isCourt(@Nullable Entity e) {
        return e instanceof CloudKing || e instanceof RoyalGiant || (e instanceof CloudFighter && !(e instanceof com.crazyalloy.revival.entity.CloudFighterChampion));
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        // His own mist does not slow him; poison and the like still work.
        return effect.getEffect() != net.minecraft.world.effect.MobEffects.SLOWNESS && super.canBeAffected(effect);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distSqr) {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return !this.seated();
    }

    @Override
    public int getMaxHeadYRot() {
        return 50;
    }

    // --- AI ---------------------------------------------------------------------------------
    private boolean valid(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    /** A player standing in front of the throne within the wake radius (and not far above or below it). */
    public @Nullable Player visitorInFront(ServerLevel level) {
        BlockPos h = home();
        Vec3 c = Vec3.atBottomCenterOf(h);
        Vec3 f = homeForward();
        double r = RevivalConfig.CLOUD_KING_WAKE_RADIUS.get();
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(h).inflate(r, 8, r), this::valid)) {
            Vec3 d = p.position().subtract(c);
            if (Math.abs(d.y) <= 7 && d.x * d.x + d.z * d.z <= r * r && d.x * f.x + d.z * f.z > 0.5) {
                return p;
            }
        }
        return null;
    }

    private @Nullable Player nearestPlayer(ServerLevel level, double range) {
        Player best = null;
        double bestD = range * range;
        for (Player p : level.players()) {
            if (!valid(p)) {
                continue;
            }
            double d = p.distanceToSqr(Vec3.atBottomCenterOf(home()));
            if (d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        home();
        this.bossEvent.setProgress(this.healthFraction());
        this.stateTicks++;
        switch (this.state()) {
            case SEATED -> this.seatedTick(level);
            case RISING -> this.risingTick(level);
            default -> this.fightTick(level);
        }
    }

    private void seatedTick(ServerLevel level) {
        this.getNavigation().stop();
        this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
        this.setYRot(this.homeYaw);
        this.yBodyRot = this.homeYaw;
        Player watched = nearestPlayer(level, 32.0);
        if (watched != null) {
            this.getLookControl().setLookAt(watched, 6.0F, 6.0F);   // he follows the visitor with his eyes
        }
        if (this.stateTicks % 5 == 0) {
            Player visitor = visitorInFront(level);
            if (visitor != null) {
                this.setTarget(visitor);
                this.rise(level);
            }
        }
        if (this.getHealth() < this.getMaxHealth() && this.tickCount % 20 == 0) {
            this.heal(2.0F);
        }
    }

    /** Stands up from the throne: dust and tufts of cloud run along the floor, and the fight begins. */
    public void rise(ServerLevel level) {
        if (!this.seated()) {
            return;
        }
        this.setState(RISING);
        this.entityData.set(DATA_MOVE, NONE);
        level.broadcastEntityEvent(this, EVENT_ACTION_B);
        this.playSound(RoyalSounds.KING_RISE.get(), 3.0F, 1.0F);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(home()).inflate(32))) {
            award(p, "audience_with_the_king");
        }
    }

    private void risingTick(ServerLevel level) {
        this.getNavigation().stop();
        this.setYRot(this.homeYaw);
        this.yBodyRot = this.homeYaw;
        if (this.stateTicks % 3 == 0 && this.stateTicks < RISE_TICKS - 10) {
            double r = 1.5 + this.stateTicks * 0.16;
            for (int i = 0; i < 10; i++) {
                double a = this.random.nextDouble() * Math.PI * 2;
                level.sendParticles(ParticleTypes.CLOUD, this.getX() + Math.cos(a) * r, this.getY() + 0.15, this.getZ() + Math.sin(a) * r, 1, 0.1, 0.02, 0.1, 0.02);
                level.sendParticles(ParticleTypes.DUST_PLUME, this.getX() + Math.cos(a) * r, this.getY() + 0.1, this.getZ() + Math.sin(a) * r, 1, 0.1, 0.02, 0.1, 0.0);
            }
        }
        if (this.stateTicks >= RISE_TICKS) {
            this.setState(FIGHT);
            this.cooldown = 10;
        }
    }

    private void fightTick(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || (target instanceof Player p && !valid(p))
                || target.distanceToSqr(Vec3.atBottomCenterOf(home())) > 48 * 48) {
            Player next = nearestPlayer(level, 40.0);
            this.setTarget(next);
            target = next;
        }
        if (target == null) {
            this.getNavigation().stop();
            if (++this.absentTicks > 300) {
                this.returnToThrone(level);
            }
            return;
        }
        this.absentTicks = 0;
        int m = this.move();
        if (m == NONE) {
            this.getLookControl().setLookAt(target, 12.0F, 12.0F);
            this.approach(level, target);
            if (--this.cooldown <= 0) {
                this.startMove(level, this.chooseMove(level, target), target);
            }
            return;
        }
        this.getNavigation().stop();
        this.moveTicks++;
        switch (m) {
            case SLAM -> this.slamTick(level);
            case STOMP -> this.stompTick(level);
            case THROW -> this.throwTick(level, target);
            case SWEEP -> this.sweepTick(level);
            case SUMMON -> this.summonTick(level, target);
            case REST -> this.restTick(level);
            default -> this.endMove(level, target);
        }
    }

    /** Walks toward the target, but never farther than {@link #TETHER} blocks from the throne. */
    private void approach(ServerLevel level, LivingEntity target) {
        double fromHome = target.position().distanceTo(Vec3.atBottomCenterOf(home()));
        double d = this.distanceTo(target);
        if (fromHome > TETHER) {
            if (this.position().distanceTo(Vec3.atBottomCenterOf(home())) > 3.0) {
                this.getNavigation().moveTo(home().getX() + 0.5, home().getY(), home().getZ() + 0.5, 0.9);
            } else {
                this.getNavigation().stop();
            }
        } else if (d > 4.0) {
            this.getNavigation().moveTo(target, 1.0);
        } else {
            this.getNavigation().stop();
        }
    }

    /** Picks the next move from the distance and the phase. */
    public int chooseMove(ServerLevel level, LivingEntity target) {
        double d = horizontalDistance(target);
        boolean summonsOn = RevivalConfig.CLOUD_KING_SUMMONS.get() && RevivalConfig.CLOUD_KING_MAX_GUARDS.get() > 0;
        if (summonsOn && ((this.summons == 0 && secondPhase()) || (this.summons == 1 && finalPhase() && guards(level).isEmpty()))) {
            return SUMMON;
        }
        this.pattern++;
        boolean far = target.position().distanceTo(Vec3.atBottomCenterOf(home())) > TETHER;
        if (d > 10.0 || far) {
            return THROW;
        }
        if (d <= 4.0) {
            return this.pattern % 3 == 2 ? SLAM : STOMP;
        }
        if (d <= 7.5) {
            return secondPhase() && this.pattern % 2 == 0 ? SWEEP : SLAM;
        }
        return this.pattern % 2 == 0 ? THROW : NONE;   // between: keep walking in, now and then a throw
    }

    public void startMove(ServerLevel level, int move, @Nullable LivingEntity target) {
        if (move == NONE) {
            this.cooldown = 10;
            return;
        }
        this.entityData.set(DATA_MOVE, move);
        this.moveTicks = 0;
        level.broadcastEntityEvent(this, EVENT_ACTION_A);
        if (target != null) {
            float yaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
        this.lockedYaw = this.getYRot();
        Vec3 f = Vec3.directionFromRotation(0.0F, this.lockedYaw);
        switch (move) {
            case SLAM -> {
                double reach = target == null ? 4.0 : Mth.clamp(horizontalDistance(target), 3.0, 5.5);
                this.lockedPoint = new Vec3(this.getX() + f.x * reach, this.getY(), this.getZ() + f.z * reach);
                this.playSound(RoyalSounds.KING_WINDUP.get(), 2.0F, 0.8F);
            }
            case STOMP -> {
                this.stompHit.clear();
                this.playSound(RoyalSounds.KING_WINDUP.get(), 2.0F, 0.6F);
            }
            case SWEEP -> this.playSound(RoyalSounds.KING_WINDUP.get(), 2.0F, 0.7F);
            case THROW -> this.playSound(RoyalSounds.KING_WINDUP.get(), 1.6F, 1.1F);
            case REST -> this.playSound(RoyalSounds.KING_PANT.get(), 2.0F, 1.0F);
            default -> {
            }
        }
    }

    private double horizontalDistance(Entity e) {
        double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void endMove(ServerLevel level, @Nullable LivingEntity target) {
        int finished = this.move();
        this.entityData.set(DATA_MOVE, NONE);
        if (this.queued != NONE) {
            int next = this.queued;
            this.queued = NONE;
            this.startMove(level, next, target);
            return;
        }
        if (finalPhase() && finished != REST && finished != SUMMON && finished != THROW) {
            // Final phase: a second move right away, then a long pause leaning on the scepter.
            int second = finished == STOMP ? SLAM : finished == SLAM ? SWEEP : STOMP;
            this.queued = REST;
            this.startMove(level, second, target);
            return;
        }
        this.cooldown = finished == REST ? 10 : finalPhase() ? 14 : 22;
    }

    // --- moves ------------------------------------------------------------------------------
    private void slamTick(ServerLevel level) {
        if (this.moveTicks < SLAM_WINDUP) {
            if (this.moveTicks % 3 == 0) {
                ring(level, this.lockedPoint, SLAM_RADIUS, this.moveTicks > SLAM_WINDUP - 8 ? MARK_HOT : MARK, 14);
            }
        } else if (this.moveTicks == SLAM_WINDUP) {
            this.slamImpact(level);
        } else if (this.moveTicks >= SLAM_TOTAL) {
            this.endMove(level, this.getTarget());
        } else if (this.moveTicks % 6 == 0) {
            // Pulling the scepter back out of the floor: a little dust where it is stuck.
            level.sendParticles(ParticleTypes.DUST_PLUME, this.lockedPoint.x, this.lockedPoint.y + 0.2, this.lockedPoint.z, 3, 0.3, 0.05, 0.3, 0.0);
        }
    }

    /** The scepter lands on the locked circle; returns how many creatures it hurt. */
    public int slamImpact(ServerLevel level) {
        this.playSound(RoyalSounds.KING_SLAM.get(), 3.0F, 0.8F);
        level.sendParticles(ParticleTypes.CLOUD, this.lockedPoint.x, this.lockedPoint.y + 0.3, this.lockedPoint.z, 30, SLAM_RADIUS * 0.5, 0.1, SLAM_RADIUS * 0.5, 0.05);
        level.sendParticles(ParticleTypes.EXPLOSION, this.lockedPoint.x, this.lockedPoint.y + 0.5, this.lockedPoint.z, 1, 0.0, 0.0, 0.0, 0.0);
        int hit = 0;
        for (LivingEntity e : victims(level, new AABB(this.lockedPoint, this.lockedPoint).inflate(SLAM_RADIUS + 0.5, 3.0, SLAM_RADIUS + 0.5))) {
            double dx = e.getX() - this.lockedPoint.x, dz = e.getZ() - this.lockedPoint.z;
            if (dx * dx + dz * dz <= (SLAM_RADIUS + e.getBbWidth() / 2) * (SLAM_RADIUS + e.getBbWidth() / 2)
                    && e.getY() < this.lockedPoint.y + 2.5 && e.getY() > this.lockedPoint.y - 1.5) {
                if (e.hurtServer(level, this.damageSources().mobAttack(this), damage(SLAM_DAMAGE))) {
                    hit++;
                    e.push(0.0, 0.35, 0.0);
                    e.hurtMarked = true;
                }
            }
        }
        return hit;
    }

    private void stompTick(ServerLevel level) {
        if (this.moveTicks < STOMP_WINDUP) {
            if (this.moveTicks % 3 == 0) {
                ring(level, this.position(), STOMP_RADIUS, this.moveTicks > STOMP_WINDUP - 6 ? MARK_HOT : MARK, 36);
            }
            return;
        }
        int waveTick = this.moveTicks - STOMP_WINDUP;
        if (waveTick == 0) {
            this.playSound(RoyalSounds.KING_STOMP.get(), 3.0F, 0.7F);
        }
        if (waveTick <= STOMP_WAVE) {
            this.stompWave(level, waveTick);
        }
        if (this.moveTicks >= STOMP_TOTAL) {
            this.endMove(level, this.getTarget());
        }
    }

    /** Radius of the stomp's wave {@code waveTick} ticks after the impact. */
    public static double stompRadiusAt(int waveTick) {
        return 1.0 + (STOMP_RADIUS - 1.0) * Math.min(1.0, waveTick / (double) STOMP_WAVE);
    }

    /** One tick of the stomp's wave: hits creatures standing on the ground at the wave's front; returns how many. */
    public int stompWave(ServerLevel level, int waveTick) {
        double r = stompRadiusAt(waveTick);
        ring(level, this.position(), r, null, (int) (r * 6));
        int hit = 0;
        for (LivingEntity e : victims(level, this.getBoundingBox().inflate(STOMP_RADIUS + 1.0, 1.0, STOMP_RADIUS + 1.0))) {
            double d = horizontalDistance(e);
            if (!e.onGround() || Math.abs(e.getY() - this.getY()) > 1.2 || this.stompHit.contains(e.getId())) {
                continue;
            }
            if (d <= r + 0.6) {
                this.stompHit.add(e.getId());
                if (e.hurtServer(level, this.damageSources().mobAttack(this), damage(STOMP_DAMAGE))) {
                    hit++;
                    Vec3 out = new Vec3(e.getX() - this.getX(), 0.0, e.getZ() - this.getZ()).normalize();
                    e.push(out.x * 0.6, 0.3, out.z * 0.6);
                    e.hurtMarked = true;
                }
            }
        }
        return hit;
    }

    private void throwTick(ServerLevel level, LivingEntity target) {
        Vec3 tip = scepterTip();
        if (this.moveTicks < THROW_WINDUP) {
            this.getLookControl().setLookAt(target, 12.0F, 12.0F);
            if (this.moveTicks % 2 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, tip.x, tip.y, tip.z, 3, 0.4, 0.4, 0.4, 0.01);
            }
        } else if (this.moveTicks == THROW_WINDUP) {
            this.throwMass(level, target.position());
        } else if (this.moveTicks >= THROW_TOTAL) {
            this.endMove(level, target);
        }
    }

    /** Where the scepter's head is, roughly (in front of him, above his head). */
    public Vec3 scepterTip() {
        Vec3 f = Vec3.directionFromRotation(0.0F, this.getYRot());
        return new Vec3(this.getX() + f.x * 1.2, this.getY() + this.getBbHeight() + 0.6, this.getZ() + f.z * 1.2);
    }

    /** Throws a cloud mass in an arc that lands at {@code at}; returns it. */
    public CloudMass throwMass(ServerLevel level, Vec3 at) {
        Vec3 tip = scepterTip();
        CloudMass mass = new CloudMass(level, this, tip);
        double dx = at.x - tip.x, dz = at.z - tip.z, dy = at.y - tip.y;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double ticks = Mth.clamp(14.0 + horizontal * 0.9, 14.0, 40.0);
        double g = CloudMass.GRAVITY;
        mass.setDeltaMovement(dx / ticks, (dy + 0.5 * g * ticks * ticks) / ticks, dz / ticks);
        level.addFreshEntity(mass);
        this.playSound(RoyalSounds.KING_THROW.get(), 2.0F, 0.8F);
        return mass;
    }

    private void sweepTick(ServerLevel level) {
        if (this.moveTicks < SWEEP_WINDUP) {
            if (this.moveTicks % 4 == 0) {
                // The arc that will be crossed (not the space at his feet).
                Vec3 f = Vec3.directionFromRotation(0.0F, this.lockedYaw);
                for (int i = -8; i <= 8; i++) {
                    double a = Math.toRadians(i * SWEEP_HALF_ANGLE / 8.0);
                    double cos = Math.cos(a), sin = Math.sin(a);
                    double x = f.x * cos - f.z * sin, z = f.x * sin + f.z * cos;
                    for (double r = SWEEP_INNER + 0.5; r <= SWEEP_OUTER; r += 1.5) {
                        level.sendParticles(this.moveTicks > SWEEP_WINDUP - 8 ? MARK_HOT : MARK, this.getX() + x * r, this.getY() + 0.15, this.getZ() + z * r, 1, 0.1, 0.0, 0.1, 0.0);
                    }
                }
            }
        } else if (this.moveTicks == SWEEP_WINDUP) {
            this.sweepImpact(level);
        } else if (this.moveTicks >= SWEEP_TOTAL) {
            this.endMove(level, this.getTarget());
        }
    }

    /** True if {@code pos} is in the sweep's arc for a king at {@code origin} facing {@code yaw}. */
    public static boolean inSweep(Vec3 origin, float yaw, Vec3 pos) {
        double dx = pos.x - origin.x, dz = pos.z - origin.z;
        double d = Math.sqrt(dx * dx + dz * dz);
        if (d < SWEEP_INNER || d > SWEEP_OUTER || pos.y < origin.y - 1.0 || pos.y > origin.y + 3.0) {
            return false;
        }
        Vec3 f = Vec3.directionFromRotation(0.0F, yaw);
        double cos = (dx * f.x + dz * f.z) / d;
        return cos >= Math.cos(Math.toRadians(SWEEP_HALF_ANGLE));
    }

    /** The scepter crosses the arc; returns how many creatures it hurt. */
    public int sweepImpact(ServerLevel level) {
        this.playSound(RoyalSounds.KING_SWEEP.get(), 3.0F, 0.7F);
        Vec3 f = Vec3.directionFromRotation(0.0F, this.lockedYaw);
        for (int i = -8; i <= 8; i++) {
            double a = Math.toRadians(i * SWEEP_HALF_ANGLE / 8.0);
            double x = f.x * Math.cos(a) - f.z * Math.sin(a), z = f.x * Math.sin(a) + f.z * Math.cos(a);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + x * 4.5, this.getY() + 1.2, this.getZ() + z * 4.5, 1, 0.0, 0.0, 0.0, 0.0);
        }
        int hit = 0;
        Vec3 right = new Vec3(-f.z, 0.0, f.x);
        for (LivingEntity e : victims(level, this.getBoundingBox().inflate(SWEEP_OUTER, 2.0, SWEEP_OUTER))) {
            if (inSweep(this.position(), this.lockedYaw, e.position())
                    && e.hurtServer(level, this.damageSources().mobAttack(this), damage(SWEEP_DAMAGE))) {
                hit++;
                // Swept toward his left (the scepter moves from his right to his left).
                e.push(-right.x * 0.8 + f.x * 0.2, 0.25, -right.z * 0.8 + f.z * 0.2);
                e.hurtMarked = true;
            }
        }
        return hit;
    }

    private void summonTick(ServerLevel level, LivingEntity target) {
        if (this.moveTicks == SUMMON_STRIKE) {
            this.playSound(RoyalSounds.KING_SUMMON.get(), 3.0F, 0.8F);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 40, 2.0, 0.1, 2.0, 0.05);
        } else if (this.moveTicks == SUMMON_ARRIVE) {
            this.summonGuards(level, target);
        } else if (this.moveTicks >= SUMMON_TOTAL) {
            this.endMove(level, target);
        }
    }

    /** Guards he called that are still alive. */
    public List<CloudFighter> guards(ServerLevel level) {
        return level.getEntitiesOfClass(CloudFighter.class, new AABB(home()).inflate(40, 16, 40),
                f -> f.isAlive() && f.entityTags().contains(GUARD_TAG));
    }

    /** Calls up to two Cloud Fighters through the side passages (never above the limit); returns how many came. */
    public int summonGuards(ServerLevel level, @Nullable LivingEntity target) {
        this.summons++;
        int room = RevivalConfig.CLOUD_KING_MAX_GUARDS.get() - guards(level).size();
        int n = Math.min(2, room);
        int came = 0;
        Vec3 c = hallCenter();
        Vec3 f = homeForward();
        Vec3 right = new Vec3(-f.z, 0.0, f.x);
        for (int i = 0; i < n; i++) {
            double side = i == 0 ? 1.0 : -1.0;
            CloudFighter guard = null;
            // The side passages are 12 blocks either side of the hall's middle; nearer spots if those are blocked.
            for (double off : new double[] {12.0, 10.0, 8.0, 6.0}) {
                guard = placeGuard(level, new Vec3(c.x + right.x * side * off, c.y, c.z + right.z * side * off));
                if (guard != null) {
                    break;
                }
            }
            if (guard == null) {
                for (int a = 0; a < 8 && guard == null; a++) {
                    double ang = this.random.nextDouble() * Math.PI * 2;
                    guard = placeGuard(level, new Vec3(this.getX() + Math.cos(ang) * 5, this.getY(), this.getZ() + Math.sin(ang) * 5));
                }
            }
            if (guard != null) {
                came++;
                if (target != null) {
                    guard.setTarget(target);
                }
            }
        }
        return came;
    }

    private @Nullable CloudFighter placeGuard(ServerLevel level, Vec3 at) {
        BlockPos base = BlockPos.containing(at);
        for (int dy = 2; dy >= -3; dy--) {
            BlockPos p = base.above(dy);
            if (level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) {
                continue;
            }
            CloudFighter f = ModEntities.CLOUD_FIGHTER.get().create(level, null, p, EntitySpawnReason.MOB_SUMMONED, false, false);
            if (f != null && level.noCollision(f)) {
                f.addTag(GUARD_TAG);
                f.setPersistenceRequired();
                level.addFreshEntity(f);
                level.sendParticles(ParticleTypes.CLOUD, f.getX(), f.getY() + 1.0, f.getZ(), 20, 0.5, 1.0, 0.5, 0.03);
                return f;
            }
        }
        return null;
    }

    private void restTick(ServerLevel level) {
        if (this.moveTicks % 10 == 0) {
            Vec3 f = Vec3.directionFromRotation(0.0F, this.getYRot());
            level.sendParticles(ParticleTypes.CLOUD, this.getX() + f.x * 1.3, this.getEyeY() - 0.4, this.getZ() + f.z * 1.3, 4, 0.2, 0.1, 0.2, 0.02);
        }
        if (this.moveTicks >= REST_TICKS) {
            this.endMove(level, this.getTarget());
        }
    }

    /** Every creature his moves can hurt round {@code box}: not himself nor his court. */
    private List<LivingEntity> victims(ServerLevel level, AABB box) {
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive() && !isCourt(e)
                && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
    }

    /** Marks a ring on the floor (warning) or draws a wave front ({@code mark} null). */
    private void ring(ServerLevel level, Vec3 c, double r, @Nullable DustParticleOptions mark, int points) {
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2 / points;
            double x = c.x + Math.cos(a) * r, z = c.z + Math.sin(a) * r;
            if (mark != null) {
                level.sendParticles(mark, x, c.y + 0.15, z, 1, 0.05, 0.0, 0.05, 0.0);
            } else {
                level.sendParticles(ParticleTypes.CLOUD, x, c.y + 0.2, z, 1, 0.05, 0.05, 0.05, 0.01);
            }
        }
    }

    /** Every player left: back to the throne, healed, and the guards he called go away. */
    public void returnToThrone(ServerLevel level) {
        for (CloudFighter g : guards(level)) {
            g.discard();
        }
        BlockPos h = home();
        this.snapTo(h.getX() + 0.5, h.getY(), h.getZ() + 0.5, this.homeYaw, 0.0F);
        this.setHealth(this.getMaxHealth());
        this.setTarget(null);
        this.entityData.set(DATA_MOVE, NONE);
        this.queued = NONE;
        this.summons = 0;
        this.absentTicks = 0;
        this.setState(SEATED);
    }

    // --- defeat -----------------------------------------------------------------------------
    @Override
    public void die(DamageSource source) {
        boolean wasDead = this.dead;
        super.die(source);
        if (!wasDead && this.dead && this.level() instanceof ServerLevel level) {
            this.bossEvent.setProgress(0.0F);
            for (CloudFighter g : guards(level)) {
                g.discard();
            }
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(home()).inflate(48))) {
                p.sendSystemMessage(Component.translatable("message.crazyalloy_revival.cloud_king.defeated"));
            }
        }
    }

    /** The crown, the scepter and the treasure appear in the middle of the hall, where they are easy to reach. */
    @Override
    public @Nullable ItemEntity spawnAtLocation(ServerLevel level, ItemStack stack, Vec3 offset) {
        if (!this.isDeadOrDying() || stack.isEmpty()) {
            return super.spawnAtLocation(level, stack, offset);
        }
        Vec3 c = lootSpot(level);
        ItemEntity item = new ItemEntity(level, c.x, c.y + 0.5, c.z, stack, 0.0, 0.15, 0.0);
        item.setDefaultPickUpDelay();
        if (this.captureDrops() != null) {
            this.captureDrops().add(item);
        } else {
            level.addFreshEntity(item);
        }
        return item;
    }

    /** The hall's middle if it has a floor there, else where he fell. */
    public Vec3 lootSpot(ServerLevel level) {
        Vec3 c = hallCenter();
        BlockPos p = BlockPos.containing(c.x, home().getY() + 2, c.z);
        for (int i = 0; i < 10; i++, p = p.below()) {
            if (!level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() && level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                return new Vec3(c.x, p.getY(), c.z);
            }
        }
        return this.position();
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        if (this.level() instanceof ServerLevel level) {
            if (this.deathTime == 30) {
                this.playSound(RoyalSounds.KING_SLAM.get(), 1.5F, 1.4F);   // the scepter falls from his hand
            }
            if (this.deathTime > 40 && this.deathTime % 3 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 2.5, this.getZ(), 12, 1.2, 1.8, 1.2, 0.03);
            }
        }
        if (this.deathTime >= DEATH_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            if (this.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 3.0, this.getZ(), 60, 1.5, 2.0, 1.5, 0.05);
            }
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    // --- animation --------------------------------------------------------------------------
    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.moveAnimation.start(this.tickCount);
        } else if (id == EVENT_ACTION_B) {
            this.riseAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** The current move (slam, stomp, throw, sweep, summon, rest), started when the move starts. */
    @Override
    public AnimationState actionA() {
        return this.moveAnimation;
    }

    /** Rising from the throne. */
    @Override
    public AnimationState actionB() {
        return this.riseAnimation;
    }

    /** Model phase: the move, 10 seated, 11 rising, 12 defeated. */
    @Override
    public int phase() {
        if (this.isDeadOrDying()) {
            return 12;
        }
        return switch (this.state()) {
            case SEATED -> 10;
            case RISING -> 11;
            default -> this.move();
        };
    }

    /** Defeat progress 0 to 1. */
    @Override
    public float extra(float partialTick) {
        return Mth.clamp((this.deathTime + partialTick) / DEATH_TICKS, 0.0F, 1.0F);
    }

    /** 1 in the final phase: crooked crown and worn cape. */
    @Override
    public float stance(float partialTick) {
        return finalPhase() || this.isDeadOrDying() ? 1.0F : 0.0F;
    }

    /** Texture 1 (worn cape) in the final phase. */
    @Override
    public int textureVariant() {
        return finalPhase() || this.isDeadOrDying() ? 1 : 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.state() == FIGHT && this.move() == NONE && this.tickCount % 8 == 0) {
            Vec3 tip = scepterTip();   // a little vapour from the scepter's stone
            this.level().addParticle(ParticleTypes.CLOUD, tip.x, tip.y - 0.5, tip.z, 0.0, 0.01, 0.0);
        }
    }

    // --- save -------------------------------------------------------------------------------
    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        BlockPos h = home();
        output.putInt("ThroneX", h.getX());
        output.putInt("ThroneY", h.getY());
        output.putInt("ThroneZ", h.getZ());
        output.putFloat("ThroneYaw", this.homeYaw);
        output.putInt("KingState", this.state() == RISING ? FIGHT : this.state());
        output.putInt("Summons", this.summons);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        var x = input.getInt("ThroneX");
        if (x.isPresent()) {
            this.home = new BlockPos(x.get(), input.getIntOr("ThroneY", 0), input.getIntOr("ThroneZ", 0));
            this.homeYaw = input.getFloatOr("ThroneYaw", this.getYRot());
        }
        this.setState(input.getIntOr("KingState", SEATED));
        this.summons = input.getIntOr("Summons", 0);
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }

    static void award(Player player, String id) {
        if (player instanceof ServerPlayer sp) {
            com.crazyalloy.revival.item.MaintenanceToolItem.award(sp, id);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.seated() ? null : RoyalSounds.CLOUD_KING.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return RoyalSounds.CLOUD_KING.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return RoyalSounds.CLOUD_KING.death().get();
    }

    @Override
    protected float getSoundVolume() {
        return 2.5F;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(net.minecraft.sounds.SoundEvents.RAVAGER_STEP, 1.2F, 0.4F);
    }

    /** All the creatures his moves would hit now at the locked slam point (for tests). */
    public List<LivingEntity> debugVictims(ServerLevel level, AABB box) {
        return new ArrayList<>(victims(level, box));
    }

    public Vec3 lockedPoint() {
        return this.lockedPoint;
    }

    public float lockedYaw() {
        return this.lockedYaw;
    }
}
