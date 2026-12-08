package com.crazyalloy.revival.corrupt;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
 * The Administrator (1.0.0, Corrupted Sector): the boss of the dimension's maintenance and quarantine systems. A
 * suspended central core inside jointed plates and luminous frames; light parts like the Aero Gardens' equipment,
 * dark containment parts added later. Its wide visor shows analysis and warning symbols instead of a face, and the
 * symbol always tells which command is coming ({@link #phase()}).
 * <p>
 * It hovers over the middle of the arena ({@link #arenaCenter}) and fights with three readable commands:
 * <ul>
 * <li><b>Sweep</b>: a band of light runs across the floor along a line through the target ({@link #SWEEP_WIDTH}
 * blocks wide); after {@link #SWEEP_WARN} ticks a beam crosses exactly that band ({@code administratorSweepDamage}).
 * Step sideways out of it.</li>
 * <li><b>Reorganize</b>: the arena's movable platforms show their destination first (the ones about to appear glow
 * as outlines, the ones about to go out fade) for {@link #REORGANIZE_WARN} ticks, then swap. The main floor never
 * moves.</li>
 * <li><b>Summon</b>: it calls Quarantine Sentinels (at most {@code administratorMaxSentinels} at once). While it
 * keeps the operation up ({@link #SUMMON_TICKS} ticks) its plates open and the core takes full damage; otherwise its
 * plates take most of each hit ({@link #GUARDED_DAMAGE}).</li>
 * </ul>
 * Below half health the same commands combine (two crossing sweeps, a sweep during a reorganization), with the same
 * warnings and shorter pauses. Defeated, the quarantine protocol stops: the core dims, the plates drift apart and the
 * system goes into maintenance. Every Quarantine Barrier of the spire opens, the arena platforms become stable, the
 * sentinels round it stand down and the console stays in maintenance. If all players leave, it withdraws and can be
 * started again from the console.
 */
public class Administrator extends Monster implements AnimatedMob {
    public static final int IDLE = 0, SWEEP = 1, REORGANIZE = 2, SUMMON = 3, COMBO = 4;
    public static final int SWEEP_WARN = 50, SWEEP_WARN_FAST = 36, REORGANIZE_WARN = 40, SUMMON_TICKS = 80;
    public static final double SWEEP_WIDTH = 3.0;
    public static final int ARENA_RADIUS = 14;
    public static final float GUARDED_DAMAGE = 0.35F;
    public static final int DEATH_TICKS = 60;
    private static final EntityDataAccessor<Integer> DATA_COMMAND = SynchedEntityData.defineId(Administrator.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_OPEN = SynchedEntityData.defineId(Administrator.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions WARN = new DustParticleOptions(0xff2040, 1.6F);
    private static final DustParticleOptions BEAM = new DustParticleOptions(0xff60ff, 2.0F);

    private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private final AnimationState commandAnimation = new AnimationState();
    private @Nullable BlockPos arenaCenter;
    private @Nullable BlockPos console;
    private int commandTicks;
    private int cooldown = 60;
    private int next;
    private int absentTicks;
    /** Strips of the sweep in progress: {axis (0 = along x, 1 = along z), coordinate of the strip's middle}. */
    private final List<double[]> strips = new ArrayList<>();
    private boolean reorganizing;

    public Administrator(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 250;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COMMAND, IDLE);
        builder.define(DATA_OPEN, false);
    }

    public int command() {
        return this.entityData.get(DATA_COMMAND);
    }

    private void setCommand(int c) {
        this.entityData.set(DATA_COMMAND, c);
        this.commandTicks = 0;
    }

    public boolean plateOpen() {
        return this.entityData.get(DATA_OPEN);
    }

    public BlockPos arenaCenter() {
        if (this.arenaCenter == null) {
            this.arenaCenter = this.blockPosition().below(AdminConsoleBlock.HOVER);
        }
        return this.arenaCenter;
    }

    public void setArena(BlockPos center, @Nullable BlockPos console) {
        this.arenaCenter = center.immutable();
        this.console = console == null ? null : console.immutable();
    }

    public boolean secondPhase() {
        return this.getHealth() < this.getMaxHealth() * 0.5F;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(RevivalConfig.ADMINISTRATOR_HEALTH.get());
        }
        data = super.finalizeSpawn(level, difficulty, reason, data);
        this.setHealth(this.getMaxHealth());
        this.setPersistenceRequired();
        return data;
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

    // --- combat -----------------------------------------------------------------------------
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker == this || attacker instanceof QuarantineSentinel) {
            return false;
        }
        if (!this.plateOpen() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            amount *= GUARDED_DAMAGE;
        }
        return super.hurtServer(level, source, amount);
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
        return false;
    }

    private @Nullable Player findTarget(ServerLevel level) {
        BlockPos c = arenaCenter();
        Player best = null;
        double bestD = Double.MAX_VALUE;
        for (Player p : level.players()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator()) {
                continue;
            }
            double d = p.distanceToSqr(Vec3.atCenterOf(c));
            if (d < 32 * 32 && d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        BlockPos c = arenaCenter();
        // Hover over the middle of the arena, drifting a little.
        double t = this.tickCount * 0.03;
        Vec3 hover = Vec3.atBottomCenterOf(c).add(Math.cos(t) * 1.5, AdminConsoleBlock.HOVER + Math.sin(t * 1.7) * 0.4, Math.sin(t) * 1.5);
        this.setDeltaMovement(hover.subtract(this.position()).scale(0.08));
        Player target = findTarget(level);
        this.setTarget(target);
        if (target == null) {
            if (++this.absentTicks > 400) {
                this.withdraw(level);
            }
            return;
        }
        this.absentTicks = 0;
        this.getLookControl().setLookAt(target, 10.0F, 10.0F);
        this.lookAt(target, 10.0F, 10.0F);
        this.commandTicks++;
        switch (this.command()) {
            case SWEEP, COMBO -> this.runSweep(level, target);
            case REORGANIZE -> this.runReorganize(level);
            case SUMMON -> this.runSummon(level);
            default -> {
                if (--this.cooldown <= 0) {
                    this.startNext(level, target);
                }
            }
        }
    }

    private void startNext(ServerLevel level, Player target) {
        boolean fast = this.secondPhase();
        int[] order = fast ? new int[] {COMBO, SUMMON, REORGANIZE, COMBO, SWEEP} : new int[] {SWEEP, REORGANIZE, SWEEP, SUMMON};
        int cmd = order[this.next++ % order.length];
        if (cmd == SUMMON && summoned(level).size() >= RevivalConfig.ADMINISTRATOR_MAX_SENTINELS.get()) {
            cmd = SWEEP;
        }
        if (cmd == REORGANIZE && arenaPlatforms(level).isEmpty()) {
            cmd = SWEEP;
        }
        this.setCommand(cmd);
        level.broadcastEntityEvent(this, EVENT_ACTION_A);
        this.playSound(CorruptSounds.ADMIN_COMMAND.get(), 2.0F, 1.0F);
        this.strips.clear();
        switch (cmd) {
            case SWEEP -> this.strips.add(stripThrough(target, this.random.nextBoolean() ? 0 : 1));
            case COMBO -> {
                // Two crossing sweeps, or one sweep while the platforms move.
                if (this.random.nextBoolean() || arenaPlatforms(level).isEmpty()) {
                    this.strips.add(stripThrough(target, 0));
                    this.strips.add(stripThrough(target, 1));
                } else {
                    this.strips.add(stripThrough(target, this.random.nextBoolean() ? 0 : 1));
                    this.beginReorganize(level);
                }
            }
            case REORGANIZE -> this.beginReorganize(level);
            case SUMMON -> this.entityData.set(DATA_OPEN, true);
            default -> {
            }
        }
    }

    /** Warns a sweep strip through {@code target} (along x if {@code alongX}); {@link #fireSweep} then hits it. */
    public void warnSweep(Entity target, boolean alongX) {
        this.strips.add(stripThrough(target, alongX ? 0 : 1));
    }

    /** Strips warned for the sweep in progress. */
    public int warnedStrips() {
        return this.strips.size();
    }

    /** A strip along the x axis (0) or the z axis (1) through the target's position. */
    private double[] stripThrough(Entity target, int axis) {
        return new double[] {axis, axis == 0 ? target.getZ() : target.getX()};
    }

    public int sweepWarn() {
        return this.secondPhase() ? SWEEP_WARN_FAST : SWEEP_WARN;
    }

    /** True if {@code pos} lies in the sweep strip {@code strip} (inside the arena). */
    public boolean inStrip(double[] strip, Vec3 pos) {
        BlockPos c = arenaCenter();
        double along = strip[0] == 0 ? pos.x - (c.getX() + 0.5) : pos.z - (c.getZ() + 0.5);
        double across = strip[0] == 0 ? pos.z - strip[1] : pos.x - strip[1];
        return Math.abs(across) <= SWEEP_WIDTH / 2.0 && Math.abs(along) <= ARENA_RADIUS + 2 && pos.y >= c.getY() - 2 && pos.y <= c.getY() + 4;
    }

    private void runSweep(ServerLevel level, Player target) {
        int warn = this.sweepWarn();
        BlockPos c = arenaCenter();
        if (this.commandTicks < warn) {
            if (this.commandTicks % 4 == 0) {
                for (double[] s : this.strips) {
                    for (int i = -ARENA_RADIUS; i <= ARENA_RADIUS; i++) {
                        for (int w = -1; w <= 1; w++) {
                            double x = s[0] == 0 ? c.getX() + 0.5 + i : s[1] + w;
                            double z = s[0] == 0 ? s[1] + w : c.getZ() + 0.5 + i;
                            level.sendParticles(WARN, x, c.getY() + 1.1, z, 1, 0.2, 0.0, 0.2, 0.0);
                        }
                    }
                }
            }
        } else if (this.commandTicks == warn) {
            this.fireSweep(level);
        }
        if (this.reorganizing) {
            this.runReorganize(level);
        }
        if (this.commandTicks >= warn && !this.reorganizing) {
            this.endCommand();
        }
    }

    /** The beam crosses the warned strips now; returns how many creatures it hit. */
    public int fireSweep(ServerLevel level) {
        BlockPos c = arenaCenter();
        float damage = RevivalConfig.ADMINISTRATOR_SWEEP_DAMAGE.get().floatValue();
        int hit = 0;
        this.playSound(CorruptSounds.ADMIN_SWEEP.get(), 3.0F, 1.0F);
        AABB arena = new AABB(c).inflate(ARENA_RADIUS + 2, 4, ARENA_RADIUS + 2);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, arena, e -> e != this && !(e instanceof QuarantineSentinel) && e.isAlive())) {
            for (double[] s : this.strips) {
                if (this.inStrip(s, e.position())) {
                    if (e.hurtServer(level, this.damageSources().indirectMagic(this, this), damage)) {
                        hit++;
                    }
                    break;
                }
            }
        }
        for (double[] s : this.strips) {
            for (int i = -ARENA_RADIUS; i <= ARENA_RADIUS; i++) {
                double x = s[0] == 0 ? c.getX() + 0.5 + i : s[1];
                double z = s[0] == 0 ? s[1] : c.getZ() + 0.5 + i;
                level.sendParticles(BEAM, x, c.getY() + 1.4, z, 2, 0.3, 0.3, 0.3, 0.0);
                level.sendParticles(ParticleTypes.END_ROD, x, c.getY() + 1.2, z, 1, 0.2, 0.2, 0.2, 0.02);
            }
        }
        return hit;
    }

    /** The arena's movable platforms: Fault Platforms in arena mode round the middle. */
    public List<BlockPos> arenaPlatforms(ServerLevel level) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos c = arenaCenter();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-ARENA_RADIUS - 2, -3, -ARENA_RADIUS - 2), c.offset(ARENA_RADIUS + 2, 3, ARENA_RADIUS + 2))) {
            BlockState s = level.getBlockState(p);
            if (s.is(CorruptBlocks.FAULT_PLATFORM.get()) && s.getValue(FaultPlatformBlock.MODE).arena()) {
                out.add(p.immutable());
            }
        }
        return out;
    }

    /** Shows where the arena platforms go: the solid ones fade, the missing ones glow as outlines. */
    public void beginReorganize(ServerLevel level) {
        this.reorganizing = true;
        for (BlockPos p : arenaPlatforms(level)) {
            BlockState s = level.getBlockState(p);
            FaultPlatformBlock.State st = s.getValue(FaultPlatformBlock.STATE);
            // Show the destination first: what will appear glows as an outline, what will go out fades.
            level.setBlock(p, s.setValue(FaultPlatformBlock.STATE, st.solid() ? FaultPlatformBlock.State.FADING : FaultPlatformBlock.State.INCOMING), Block.UPDATE_CLIENTS);
        }
    }

    private void runReorganize(ServerLevel level) {
        if (this.commandTicks >= REORGANIZE_WARN) {
            this.finishReorganize(level);
            this.reorganizing = false;
            if (this.command() == REORGANIZE || this.commandTicks >= this.sweepWarn()) {
                this.endCommand();
            }
        }
    }

    /** Swaps the arena platforms that were warned (fading go out, incoming appear); returns how many changed. */
    public int finishReorganize(ServerLevel level) {
        int n = 0;
        for (BlockPos p : arenaPlatforms(level)) {
            BlockState s = level.getBlockState(p);
            FaultPlatformBlock.State st = s.getValue(FaultPlatformBlock.STATE);
            if (st == FaultPlatformBlock.State.FADING) {
                level.setBlock(p, s.setValue(FaultPlatformBlock.STATE, FaultPlatformBlock.State.OFF), Block.UPDATE_CLIENTS);
                n++;
            } else if (st == FaultPlatformBlock.State.INCOMING) {
                level.setBlock(p, s.setValue(FaultPlatformBlock.STATE, FaultPlatformBlock.State.SOLID), Block.UPDATE_CLIENTS);
                n++;
            }
        }
        return n;
    }

    public List<QuarantineSentinel> summoned(ServerLevel level) {
        return level.getEntitiesOfClass(QuarantineSentinel.class, new AABB(arenaCenter()).inflate(ARENA_RADIUS + 8), s -> s.isAlive() && !s.isCalm());
    }

    private void runSummon(ServerLevel level) {
        if (this.commandTicks == 20 || this.commandTicks == 45) {
            this.summonOne(level);
        }
        if (this.commandTicks >= SUMMON_TICKS) {
            this.entityData.set(DATA_OPEN, false);
            this.endCommand();
        }
    }

    /** Calls one sentinel to the edge of the main floor, if fewer than the limit are there; returns it or null. */
    public @Nullable QuarantineSentinel summonOne(ServerLevel level) {
        if (summoned(level).size() >= RevivalConfig.ADMINISTRATOR_MAX_SENTINELS.get()) {
            return null;
        }
        BlockPos c = arenaCenter();
        for (int attempt = 0; attempt < 8; attempt++) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            BlockPos p = BlockPos.containing(c.getX() + 0.5 + Math.cos(a) * 6.5, c.getY() + 1, c.getZ() + 0.5 + Math.sin(a) * 6.5);
            QuarantineSentinel s = CorruptEntities.QUARANTINE_SENTINEL.get().create(level, null, p, EntitySpawnReason.MOB_SUMMONED, false, false);
            if (s != null && level.noCollision(s) && !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) {
                s.setHome(c);
                s.markSummoned();
                s.setPersistenceRequired();
                level.addFreshEntity(s);
                level.sendParticles(ParticleTypes.GLOW, s.getX(), s.getY() + 1.2, s.getZ(), 20, 0.4, 0.8, 0.4, 0.02);
                return s;
            }
        }
        return null;
    }

    private void endCommand() {
        this.setCommand(IDLE);
        this.strips.clear();
        this.reorganizing = false;
        this.cooldown = this.secondPhase() ? 30 : 50;
    }

    /** Every player left: it withdraws and the console is ready again. */
    private void withdraw(ServerLevel level) {
        this.resetPlatforms(level, false);
        if (this.console != null) {
            AdminConsoleBlock.setStatus(level, this.console, AdminConsoleBlock.Status.READY);
        }
        for (QuarantineSentinel s : summoned(level)) {
            s.discard();
        }
        this.discard();
    }

    /** Arena platforms back to their resting layout, or (after the defeat) all stable. */
    private void resetPlatforms(ServerLevel level, boolean stable) {
        for (BlockPos p : arenaPlatforms(level)) {
            BlockState s = level.getBlockState(p);
            if (stable) {
                level.setBlock(p, s.setValue(FaultPlatformBlock.MODE, FaultPlatformBlock.Mode.STABLE).setValue(FaultPlatformBlock.STATE, FaultPlatformBlock.State.SOLID), Block.UPDATE_ALL);
            } else {
                boolean a = s.getValue(FaultPlatformBlock.MODE) == FaultPlatformBlock.Mode.ARENA_A;
                level.setBlock(p, s.setValue(FaultPlatformBlock.STATE, a ? FaultPlatformBlock.State.SOLID : FaultPlatformBlock.State.OFF), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        boolean wasDead = this.dead;
        super.die(source);
        if (!wasDead && this.level() instanceof ServerLevel level) {
            this.onDefeated(level);
        }
    }

    /** The protocol stops: the spire's barriers open, the arena settles, sentinels stand down, the console rests. */
    public void onDefeated(ServerLevel level) {
        BlockPos c = arenaCenter();
        this.entityData.set(DATA_OPEN, true);
        this.resetPlatforms(level, true);
        CorruptedSector.openBarriers(level, c, 20, 72, 16);
        CorruptedSector.calmSentinels(level, c, 48);
        if (this.console != null) {
            AdminConsoleBlock.setStatus(level, this.console, AdminConsoleBlock.Status.MAINTENANCE);
        }
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(c).inflate(48))) {
            p.sendSystemMessage(Component.translatable("message.crazyalloy_revival.administrator.defeated"));
            CorruptedSector.award(p, "administrator_defeated");
        }
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        // The core dims and the plates drift apart over three seconds.
        this.setDeltaMovement(0.0, -0.01, 0.0);
        if (this.level() instanceof ServerLevel level && this.deathTime % 5 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.5, this.getZ(), 6, 1.0, 1.0, 1.0, 0.03);
        }
        if (this.deathTime >= DEATH_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.commandAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public AnimationState actionA() {
        return this.commandAnimation;
    }

    /** The visor symbol: idle analysis, sweep warning, reorganize arrows, summon, combined. */
    @Override
    public int phase() {
        return this.isDeadOrDying() ? 5 : this.command();
    }

    /** Plates open (summon or defeat): 0 or 1. */
    @Override
    public float stance(float partialTick) {
        return this.plateOpen() ? 1.0F : 0.0F;
    }

    /** Defeat progress 0 to 1 (the core dims, the plates drift away). */
    @Override
    public float extra(float partialTick) {
        return Mth.clamp((this.deathTime + partialTick) / DEATH_TICKS, 0.0F, 1.0F);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        BlockPos c = arenaCenter();
        output.putInt("ArenaX", c.getX());
        output.putInt("ArenaY", c.getY());
        output.putInt("ArenaZ", c.getZ());
        if (this.console != null) {
            output.putInt("ConsoleX", this.console.getX());
            output.putInt("ConsoleY", this.console.getY());
            output.putInt("ConsoleZ", this.console.getZ());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        var x = input.getInt("ArenaX");
        if (x.isPresent()) {
            this.arenaCenter = new BlockPos(x.get(), input.getIntOr("ArenaY", 0), input.getIntOr("ArenaZ", 0));
        }
        var cx = input.getInt("ConsoleX");
        if (cx.isPresent()) {
            this.console = new BlockPos(cx.get(), input.getIntOr("ConsoleY", 0), input.getIntOr("ConsoleZ", 0));
        }
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CorruptSounds.ADMINISTRATOR.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CorruptSounds.ADMINISTRATOR.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CorruptSounds.ADMINISTRATOR.death().get();
    }
}
