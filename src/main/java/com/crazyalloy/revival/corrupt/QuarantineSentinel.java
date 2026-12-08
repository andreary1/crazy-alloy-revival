package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Quarantine Sentinel (1.0.0, Corrupted Sector): the security system that keeps guarding damaged installations and
 * treats visitors and corrupted creatures alike as possible threats. A heavy walker of light plates stained dark, a
 * horizontal visor and wide metal supports; amber lights while it watches, red lines when it attacks, cyan once its
 * sector is stable. Unlike Techville's flying Security Drones (lens charge, pulses from the air) it walks, scans,
 * marks its line of fire on the ground and raises barriers.
 * <ol>
 * <li><b>Watch</b> (amber): it walks short rounds near its post (entrances, stations, the spire's passages).</li>
 * <li><b>Scan</b> (amber, blinking): for {@link #SCAN_TICKS} ticks it projects a band of light on whoever it noticed
 * within {@link #SIGHT} blocks. Then it closes part of its armour (an animation) and fights.</li>
 * <li><b>Fight</b> (red): before every shot a bright line runs over the ground from it to the target for
 * {@link #AIM_TICKS} ticks; then a fast linear quarantine bolt ({@code sentinelBoltDamage}). Now and then it raises
 * a short amber barrier ({@link QuarantineFieldBlock}, 3 wide and 2 high, only in empty space) between itself and
 * the target. While it keeps the barrier up it does not shoot and the component on its back and sides is exposed:
 * hits from behind or the side do double damage. The barrier fades visibly and can be walked round.</li>
 * <li><b>Stable</b> (cyan): when a nearby Restoration Station is restored (or the Administrator falls) it
 * recognises the sector as stable: a stand-down animation, cyan lights, and from then on it only fights corrupted
 * creatures. A Parasitic Virus on it overrides that (and it fires an extra shot, more often).</li>
 * </ol>
 * It never chases more than {@link #CHASE} blocks from its post.
 */
public class QuarantineSentinel extends Monster implements AnimatedMob, VirusHost {
    public static final int WATCH = 0, SCAN = 1, FIGHT = 2, STABLE = 3;
    public static final int SCAN_TICKS = 30, AIM_TICKS = 25, SHOT_COOLDOWN = 40, BARRIER_COOLDOWN = 300;
    public static final int SIGHT = 16, CHASE = 24;
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(QuarantineSentinel.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_BARRIER = SynchedEntityData.defineId(QuarantineSentinel.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions AMBER = new DustParticleOptions(0xffb020, 0.9F);
    private static final DustParticleOptions RED = new DustParticleOptions(0xff2030, 1.0F);
    private final AnimationState closeAnimation = new AnimationState();
    private final AnimationState standDownAnimation = new AnimationState();
    private @Nullable BlockPos home;
    private boolean calm;
    private boolean summoned;
    private int stateTicks;
    private int aimTicks;
    private int shotCooldown = 20;
    private int barrierCooldown = 120;
    private int barrierTicks;
    private int lostTicks;
    private @Nullable Vec3 patrolTarget;

    public QuarantineSentinel(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 44.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    /** Structures, stations, the Administrator, spawners, eggs and commands only. */
    public static boolean checkSpawnRules(EntityType<? extends Monster> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, WATCH);
        builder.define(DATA_BARRIER, false);
    }

    public int sentinelState() {
        return this.entityData.get(DATA_STATE);
    }

    private void setSentinelState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    public boolean isCalm() {
        return this.calm;
    }

    public boolean barrierUp() {
        return this.entityData.get(DATA_BARRIER);
    }

    public BlockPos home() {
        if (this.home == null) {
            this.home = this.blockPosition();
        }
        return this.home;
    }

    public void setHome(BlockPos home) {
        this.home = home.immutable();
    }

    public void markSummoned() {
        this.summoned = true;
    }

    /** Hostile to players: not calm, or calm but carrying a virus. */
    public boolean hostileToPlayers() {
        return !this.calm || this.infected();
    }

    /** The sector is stable: stand down (returns false if it already was). */
    public boolean calm() {
        if (this.calm) {
            return false;
        }
        this.calm = true;
        this.summoned = false;
        if (this.getTarget() instanceof Player) {
            this.setTarget(null);
        }
        this.barrierTicks = 0;
        this.entityData.set(DATA_BARRIER, false);
        this.aimTicks = 0;
        this.setSentinelState(STABLE);
        this.level().broadcastEntityEvent(this, EVENT_ACTION_B);
        this.playSound(CorruptSounds.SENTINEL_CALM.get(), 1.0F, 1.0F);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.GLOW, this.getX(), this.getY() + 2.2, this.getZ(), 16, 0.4, 0.3, 0.4, 0.02);
        }
        return true;
    }

    private boolean validPlayer(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && this.hostileToPlayers();
    }

    private boolean validTarget(@Nullable LivingEntity e) {
        if (e == null || !e.isAlive() || e == this) {
            return false;
        }
        if (e instanceof Player p) {
            return validPlayer(p);
        }
        return CorruptedSector.isCorruptedCreature(e) && !(e instanceof ParasiticVirus v && v.getVehicle() == this);
    }

    private boolean withinChase(Vec3 pos) {
        BlockPos h = home();
        double dx = pos.x - (h.getX() + 0.5), dz = pos.z - (h.getZ() + 0.5);
        return dx * dx + dz * dz <= (double) CHASE * CHASE;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        if (this.home == null) {
            this.home = this.blockPosition();
        }
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        // Behaviour is a small state machine in customServerAiStep.
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.barrierUp() && source.getSourcePosition() != null) {
            // The component on the back and sides is exposed while it keeps the barrier up.
            Vec3 to = source.getSourcePosition().subtract(this.position()).multiply(1, 0, 1);
            Vec3 facing = Vec3.directionFromRotation(0.0F, this.yBodyRot);
            if (to.lengthSqr() > 0.01 && to.normalize().dot(facing) < 0.5) {
                amount *= 2.0F;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.6, this.getZ(), 10, 0.4, 0.3, 0.4, 0.1);
            }
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof LivingEntity attacker && validTarget(attacker) && this.sentinelState() != FIGHT) {
            this.setTarget(attacker);
            this.setSentinelState(FIGHT);
            this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
        }
        return hurt;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.stateTicks++;
        boolean infected = this.infected();
        if (this.shotCooldown > 0) this.shotCooldown--;
        if (this.barrierCooldown > 0) this.barrierCooldown--;
        if (this.barrierTicks > 0 && --this.barrierTicks == 0) {
            this.entityData.set(DATA_BARRIER, false);
        }
        int state = this.sentinelState();
        if (state == STABLE && infected) {
            state = WATCH;
            this.setSentinelState(WATCH);
        }
        switch (state) {
            case SCAN -> scan(level);
            case FIGHT -> fight(level, infected);
            default -> watch(level);
        }
    }

    private @Nullable LivingEntity look(ServerLevel level) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(SIGHT), this::validTarget)) {
            double d = e.distanceToSqr(this);
            if (d < bestD && d < SIGHT * SIGHT && withinChase(e.position()) && this.getSensing().hasLineOfSight(e)) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    private void watch(ServerLevel level) {
        if (this.tickCount % 5 == 0) {
            LivingEntity seen = look(level);
            if (seen != null) {
                this.setTarget(seen);
                this.getNavigation().stop();
                this.setSentinelState(SCAN);
                this.playSound(CorruptSounds.SENTINEL_SCAN.get(), 1.0F, 1.0F);
                return;
            }
        }
        BlockPos h = home();
        if (this.patrolTarget == null || this.getNavigation().isDone() && this.random.nextInt(80) == 0) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double d = 2.0 + this.random.nextDouble() * 6.0;
            this.patrolTarget = new Vec3(h.getX() + 0.5 + Math.cos(a) * d, h.getY(), h.getZ() + 0.5 + Math.sin(a) * d);
            this.getNavigation().moveTo(this.patrolTarget.x, this.patrolTarget.y, this.patrolTarget.z, 0.6);
        }
        if (this.sentinelState() != STABLE && this.calm && !this.infected()) {
            this.setSentinelState(STABLE);
        }
    }

    private void scan(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (!validTarget(target)) {
            this.setTarget(null);
            this.setSentinelState(this.calm ? STABLE : WATCH);
            return;
        }
        this.getNavigation().stop();
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.stateTicks % 2 == 0) {
            // The scanning band: amber light from the visor over the target.
            Vec3 from = this.getEyePosition();
            Vec3 to = target.position().add(0, target.getBbHeight() * (0.2 + 0.6 * ((this.stateTicks % 20) / 20.0)), 0);
            Vec3 step = to.subtract(from).scale(1.0 / 10.0);
            for (int i = 1; i <= 10; i++) {
                Vec3 p = from.add(step.scale(i));
                level.sendParticles(AMBER, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        if (this.stateTicks >= SCAN_TICKS) {
            this.setSentinelState(FIGHT);
            this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
            this.shotCooldown = 10;
        }
    }

    private void fight(ServerLevel level, boolean infected) {
        LivingEntity target = this.getTarget();
        if (!validTarget(target)) {
            this.endFight();
            return;
        }
        boolean sees = this.getSensing().hasLineOfSight(target);
        this.lostTicks = sees ? 0 : this.lostTicks + 1;
        if (!withinChase(target.position()) || this.lostTicks > 100) {
            this.endFight();
            return;
        }
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.barrierUp()) {
            // Keeping the barrier: it stands still, back exposed.
            this.getNavigation().stop();
            return;
        }
        if (this.aimTicks > 0) {
            this.getNavigation().stop();
            if (this.aimTicks % 3 == 0) {
                // The aiming line on the ground, from its feet to the target.
                Vec3 from = this.position(), to = target.position();
                double len = from.distanceTo(to);
                int steps = Math.max(2, (int) (len * 1.5));
                for (int i = 1; i <= steps; i++) {
                    Vec3 p = from.lerp(to, i / (double) steps);
                    level.sendParticles(RED, p.x, p.y + 0.08, p.z, 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
            if (--this.aimTicks == 0) {
                if (sees) {
                    this.fire(level, target, infected ? 2 : 1);
                }
                this.shotCooldown = infected ? SHOT_COOLDOWN / 2 : SHOT_COOLDOWN;
            }
            return;
        }
        double d = this.distanceTo(target);
        if (this.barrierCooldown <= 0 && d < 10.0 && d > 3.5 && sees && target instanceof Player) {
            if (this.raiseBarrier(level, target) > 0) {
                return;
            }
        }
        if (d > 9.0) {
            this.getNavigation().moveTo(target, 0.8);
        } else if (d < 5.0) {
            Vec3 back = this.position().add(this.position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(3.0));
            this.getNavigation().moveTo(back.x, back.y, back.z, 0.7);
        } else {
            this.getNavigation().stop();
        }
        if (this.shotCooldown <= 0 && sees && d < 18.0) {
            this.aimTicks = AIM_TICKS;
        }
        if (d < 2.5 && this.tickCount % 20 == 0) {
            this.doHurtTarget(level, target);
        }
    }

    private void endFight() {
        this.setTarget(null);
        this.aimTicks = 0;
        this.setSentinelState(this.calm && !this.infected() ? STABLE : WATCH);
        this.getNavigation().moveTo(home().getX() + 0.5, home().getY(), home().getZ() + 0.5, 0.7);
    }

    /** Fires {@code shots} quarantine bolts at the target (the second a little later in the spread). */
    public void fire(ServerLevel level, LivingEntity target, int shots) {
        float damage = RevivalConfig.SENTINEL_BOLT_DAMAGE.get().floatValue();
        Vec3 from = new Vec3(this.getX(), this.getY() + 1.7, this.getZ());
        for (int i = 0; i < shots; i++) {
            DataBolt bolt = new DataBolt(level, this, true, damage);
            bolt.setPos(from);
            Vec3 aim = target.getEyePosition().subtract(0, 0.4, 0).subtract(from);
            bolt.shoot(aim.x, aim.y, aim.z, 1.4F, i == 0 ? 0.5F : 6.0F);
            level.addFreshEntity(bolt);
        }
        this.playSound(CorruptSounds.SENTINEL_SHOOT.get(), 1.0F, 1.0F);
    }

    /** Raises a 3 x 2 barrier halfway to the target, in empty space only; returns how many blocks were placed. */
    public int raiseBarrier(ServerLevel level, LivingEntity target) {
        Vec3 mid = this.position().lerp(target.position(), 0.4);
        Vec3 dir = target.position().subtract(this.position()).multiply(1, 0, 1).normalize();
        Vec3 side = new Vec3(-dir.z, 0, dir.x);
        BlockState field = CorruptBlocks.QUARANTINE_FIELD.get().defaultBlockState();
        int placed = 0;
        for (int s = -1; s <= 1; s++) {
            BlockPos base = BlockPos.containing(mid.add(side.scale(s)));
            for (int h = 0; h < 2; h++) {
                BlockPos p = base.above(h);
                if (level.getBlockState(p).isAir() && level.getEntitiesOfClass(LivingEntity.class, new AABB(p)).isEmpty()) {
                    level.setBlock(p, field, Block.UPDATE_ALL);
                    placed++;
                }
            }
        }
        if (placed > 0) {
            this.barrierTicks = RevivalConfig.SENTINEL_BARRIER_TICKS.get();
            this.entityData.set(DATA_BARRIER, true);
            this.barrierCooldown = BARRIER_COOLDOWN;
            this.playSound(CorruptSounds.SENTINEL_BARRIER.get(), 1.0F, 1.0F);
        } else {
            this.barrierCooldown = 40;
        }
        return placed;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.closeAnimation.start(this.tickCount);
        } else if (id == EVENT_ACTION_B) {
            this.standDownAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public AnimationState actionA() {
        return this.closeAnimation;
    }

    @Override
    public AnimationState actionB() {
        return this.standDownAnimation;
    }

    /** Light colour: amber (watch), amber blinking (scan), red (fight), cyan (stable). */
    @Override
    public int phase() {
        return this.sentinelState();
    }

    /** Barrier stance (arms forward, back plate open), 0 or 1. */
    @Override
    public float stance(float partialTick) {
        return this.barrierUp() ? 1.0F : 0.0F;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        BlockPos h = home();
        output.putInt("HomeX", h.getX());
        output.putInt("HomeY", h.getY());
        output.putInt("HomeZ", h.getZ());
        output.putBoolean("Calm", this.calm);
        output.putBoolean("Summoned", this.summoned);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        var x = input.getInt("HomeX");
        if (x.isPresent()) {
            this.home = new BlockPos(x.get(), input.getIntOr("HomeY", 0), input.getIntOr("HomeZ", 0));
        }
        this.calm = input.getBooleanOr("Calm", false);
        this.summoned = input.getBooleanOr("Summoned", false);
        if (this.calm) {
            this.entityData.set(DATA_STATE, STABLE);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CorruptSounds.QUARANTINE_SENTINEL.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CorruptSounds.QUARANTINE_SENTINEL.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CorruptSounds.QUARANTINE_SENTINEL.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.6F, 1.2F);
    }

    /** Used by the model: 0 to 1 smooth walk speed is enough; kept for symmetry. */
    public float visorGlow(float partialTick) {
        return Mth.clamp(this.stateTicks / 10.0F, 0.0F, 1.0F);
    }
}
