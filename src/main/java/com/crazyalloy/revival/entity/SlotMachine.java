package com.crazyalloy.revival.entity;

import com.crazyalloy.revival.CrazyAlloyRevival;
import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModSounds;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Slot Machine: a tall red cabinet. On top, a red frame around a white window with three reels of coloured symbols
 * (cherry, bell, skull, seven) and a row of bulbs; below, a big dark-grey panel framed in the same red; a pale lever
 * with a red knob sticks out of its right side. Idle it stands still and lit, like the decorative machines around it.
 * <p>
 * When it spots a player its reels flicker and a mechanical clatter wakes it up; it moves in short, heavy hops (the
 * cabinet tips forward before each one and wobbles on landing, the lever swinging late) and attacks by leaning back
 * and slamming its cabinet forward. Revival numbers: 30 health, 6 damage.
 * <p>
 * Defeat (revival proposal, {@link RevivalConfig#SLOT_MACHINE_DRAW}): it is dead at once (no more attacks, cannot be
 * hit) and plays its draw: the lever drops, the reels spin while the cabinet shakes, they stop one by one and the
 * result triggers exactly one event ({@link Outcome}): a small reward next to the cabinet, a short buff for players
 * close by, a threat (warned for 0.75 s and limited to the encounter: a short discharge around the machine or one
 * Living Card or Living Die), confetti, nothing at all (the window goes dark), or a rare jackpot. Then it falls apart.
 * The draw happens once per machine.
 */
public class SlotMachine extends CasinoMonster {
    public static final int PHASE_NONE = 0, PHASE_WAKE = 1, PHASE_WINDUP = 2, PHASE_SLAM = 3, PHASE_RECOVER = 4;
    /** Phase reported while dead: {@code PHASE_DRAW + outcome ordinal}. */
    public static final int PHASE_DRAW = 16;
    public static final int WAKE_TICKS = 16, WINDUP_TICKS = 12, SLAM_TICKS = 6, RECOVER_TICKS = 20, HOP_INTERVAL = 18;
    /** Draw timeline (ticks after death): lever down, spin, reels stop one by one, reveal, then it falls apart. */
    public static final int LEVER_TICKS = 8, REEL_1_STOP = 38, REEL_2_STOP = 46, REVEAL = 54, THREAT_DELAY = 15, REMOVE = 78;
    public static final double SLAM_REACH = 2.6, THREAT_RADIUS = 3.5, BUFF_RADIUS = 6.0;
    public static final ResourceKey<LootTable> REWARD_LOOT = ResourceKey.create(Registries.LOOT_TABLE, CrazyAlloyRevival.id("gameplay/slot_machine_reward"));
    public static final ResourceKey<LootTable> JACKPOT_LOOT = ResourceKey.create(Registries.LOOT_TABLE, CrazyAlloyRevival.id("gameplay/slot_machine_jackpot"));

    /** Reel symbols, in the order they sit around each reel. */
    public static final int CHERRY = 0, BELL = 1, SKULL = 2, SEVEN = 3;

    /** What a draw can give; {@link #weight} out of 100. */
    public enum Outcome {
        NOTHING(30), REWARD(25), BUFF(10), THREAT(18), CONFETTI(14), JACKPOT(3);

        public final int weight;

        Outcome(int weight) {
            this.weight = weight;
        }

        public static Outcome roll(net.minecraft.util.RandomSource random) {
            int r = random.nextInt(100);
            for (Outcome o : values()) {
                r -= o.weight;
                if (r < 0) {
                    return o;
                }
            }
            return NOTHING;
        }
    }

    /**
     * The three symbols the reels stop on for {@code outcome} ({@code seed} varies the losing lines). Three of a kind
     * is a prize (cherries = reward, bells = buff, skulls = threat, sevens = jackpot); two sevens and a cherry is the
     * near miss (confetti); a mixed line is nothing. Used by the server and the model alike.
     */
    public static int[] reels(Outcome outcome, int seed) {
        return switch (outcome) {
            case REWARD -> new int[] {CHERRY, CHERRY, CHERRY};
            case BUFF -> new int[] {BELL, BELL, BELL};
            case THREAT -> new int[] {SKULL, SKULL, SKULL};
            case JACKPOT -> new int[] {SEVEN, SEVEN, SEVEN};
            case CONFETTI -> new int[] {SEVEN, SEVEN, CHERRY};
            case NOTHING -> {
                int[][] lines = {{CHERRY, SKULL, BELL}, {BELL, CHERRY, SEVEN}, {SKULL, BELL, CHERRY}, {SEVEN, BELL, SKULL}, {CHERRY, BELL, SEVEN}};
                yield lines[Math.floorMod(seed, lines.length)];
            }
        };
    }

    private static final EntityDataAccessor<Byte> DATA_PHASE = SynchedEntityData.defineId(SlotMachine.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_OUTCOME = SynchedEntityData.defineId(SlotMachine.class, EntityDataSerializers.BYTE);

    private final AnimationState hopAnimation = new AnimationState();
    private final AnimationState wakeAnimation = new AnimationState();
    private @Nullable LivingEntity woken;
    /** Server: the draw already ran its event (saved, so a reload never runs it twice). */
    private boolean applied;
    /** Server: what the threat will be (0 discharge, 1 card, 2 die), chosen at the reveal. */
    private int threatKind = -1;
    /** For game tests: the next draw's outcome. */
    private @Nullable Outcome forced;
    private float lean, leanO;

    public SlotMachine(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FOLLOW_RANGE, 18.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE, (byte) PHASE_NONE);
        builder.define(DATA_OUTCOME, (byte) -1);
    }

    @Override
    public int phase() {
        Outcome o = this.outcome();
        return o != null && this.isDeadOrDying() ? PHASE_DRAW + o.ordinal() : this.entityData.get(DATA_PHASE);
    }

    private void setPhase(int phase) {
        this.entityData.set(DATA_PHASE, (byte) phase);
    }

    /** The draw's result, or null before death (or when the draw is disabled). */
    public @Nullable Outcome outcome() {
        int o = this.entityData.get(DATA_OUTCOME);
        return o < 0 ? null : Outcome.values()[o];
    }

    public void forceOutcome(Outcome outcome) {
        this.forced = outcome;
    }

    /** Lights: on while it works, blinking for a prize, off once the window goes dark (nothing won). */
    @Override
    public float extra(float partialTick) {
        Outcome o = this.outcome();
        if (o == null || !this.isDeadOrDying()) {
            return 1.0F;
        }
        if (this.deathTime < REVEAL) {
            return this.deathTime < LEVER_TICKS || (this.deathTime / 2) % 2 == 0 ? 1.0F : 0.0F; // chasing bulbs while it spins
        }
        return switch (o) {
            case NOTHING -> 0.0F;
            case REWARD, JACKPOT, BUFF -> (this.deathTime / 3) % 2 == 0 ? 1.0F : 0.0F;
            case THREAT -> (this.deathTime / 5) % 2 == 0 ? 1.0F : 0.0F;
            case CONFETTI -> this.deathTime < REVEAL + 10 ? 1.0F : 0.0F; // a burst and then a sputtering failure
        };
    }

    /** Signed lean: -1 leaning back (wind-up), +1 slammed forward. */
    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.leanO, this.lean);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.leanO = this.lean;
            int p = this.isDeadOrDying() ? PHASE_NONE : this.entityData.get(DATA_PHASE);
            this.lean = Mth.approach(this.lean, p == PHASE_WINDUP ? -1.0F : p == PHASE_SLAM ? 1.0F : 0.0F, p == PHASE_SLAM ? 0.5F : 0.15F);
        }
    }

    /** The window goes grey-dark when nothing was won. */
    @Override
    public int tint(float partialTick) {
        return this.outcome() == Outcome.NOTHING && this.isDeadOrDying() && this.deathTime >= REVEAL ? 0xFF8A8A8A : -1;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MachineGoal());
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Wake up, hop after the target, lean back and slam. Idle it does nothing at all (it passes for decoration). */
    private class MachineGoal extends Goal {
        private int ticks;
        private int hopTimer = HOP_INTERVAL;
        private boolean hit;

        MachineGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = SlotMachine.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void start() {
            SlotMachine.this.setAggressive(true);
        }

        @Override
        public void stop() {
            SlotMachine.this.setAggressive(false);
            setPhase(PHASE_NONE);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            SlotMachine self = SlotMachine.this;
            LivingEntity target = self.getTarget();
            if (target == null) {
                return;
            }
            if (self.woken != target) {
                // Waking up: the reels flicker and the machine clatters before it moves.
                self.woken = target;
                self.level().broadcastEntityEvent(self, EVENT_ACTION_B);
                self.playSound(ModSounds.SLOT_MACHINE_WAKE.get(), 1.2F, 1.0F);
                this.enter(PHASE_WAKE);
            }
            this.ticks++;
            self.getLookControl().setLookAt(target, 20.0F, 20.0F);
            switch (self.phase()) {
                case PHASE_WAKE -> {
                    if (this.ticks >= WAKE_TICKS) {
                        this.enter(PHASE_NONE);
                    }
                }
                case PHASE_WINDUP -> {
                    self.faceTarget(target);
                    if (this.ticks >= WINDUP_TICKS) {
                        Vec3 dir = target.position().subtract(self.position()).multiply(1, 0, 1);
                        dir = dir.lengthSqr() < 1.0E-4 ? Vec3.ZERO : dir.normalize();
                        self.setDeltaMovement(dir.x * 0.35, 0.1, dir.z * 0.35);
                        self.playSound(ModSounds.SLOT_MACHINE_SLAM.get(), 1.0F, 0.9F);
                        this.hit = false;
                        this.enter(PHASE_SLAM);
                    }
                }
                case PHASE_SLAM -> {
                    if (!this.hit && self.distanceTo(target) <= SLAM_REACH && self.level() instanceof ServerLevel level) {
                        this.hit = true;
                        self.doHurtTarget(level, target);
                    }
                    if (this.ticks >= SLAM_TICKS) {
                        this.enter(PHASE_RECOVER);
                    }
                }
                case PHASE_RECOVER -> {
                    if (this.ticks >= RECOVER_TICKS) {
                        this.enter(PHASE_NONE);
                        this.hopTimer = 6;
                    }
                }
                default -> {
                    double dist = self.distanceTo(target);
                    if (dist <= SLAM_REACH - 0.3 && self.getSensing().hasLineOfSight(target)) {
                        self.faceTarget(target);
                        this.enter(PHASE_WINDUP);
                        return;
                    }
                    if (--this.hopTimer == 4 && self.onGround()) {
                        self.level().broadcastEntityEvent(self, EVENT_ACTION_A); // tips forward, then hops
                    }
                    if (this.hopTimer <= 0 && self.onGround()) {
                        this.hopTimer = HOP_INTERVAL;
                        self.faceTarget(target);
                        Vec3 dir = target.position().subtract(self.position()).multiply(1, 0, 1);
                        dir = dir.lengthSqr() < 1.0E-4 ? Vec3.ZERO : dir.normalize();
                        double reach = Math.min(dist - 1.2, 2.2);
                        double speed = Math.max(0.12, reach * 0.16);
                        self.setDeltaMovement(dir.x * speed, 0.38, dir.z * speed);
                        self.needsSync = true;
                    }
                }
            }
        }

        private void enter(int phase) {
            setPhase(phase);
            this.ticks = 0;
        }
    }

    private void faceTarget(LivingEntity target) {
        float yaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    @Override
    public void travel(Vec3 input) {
        // No walking: it only moves by its own hops (and keeps sliding a little on landing).
        if (!this.onGround()) {
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.98, 1.0, 0.98).add(0.0, -0.08, 0.0));
            if (this.onGround()) {
                this.playSound(ModSounds.SLOT_MACHINE_HOP.get(), 0.9F, 0.9F + this.random.nextFloat() * 0.2F);
            }
            return;
        }
        super.travel(Vec3.ZERO);
    }

    // ------------------------------------------------------------------ the draw
    @Override
    public void die(DamageSource source) {
        boolean wasDead = this.dead;
        super.die(source);
        if (!wasDead && this.dead && !this.level().isClientSide() && RevivalConfig.SLOT_MACHINE_DRAW.get() && this.outcome() == null) {
            Outcome o = this.forced != null ? this.forced : Outcome.roll(this.random);
            this.entityData.set(DATA_OUTCOME, (byte) o.ordinal());
            this.setPhase(PHASE_NONE);
            this.playSound(SoundEvents.LEVER_CLICK, 1.0F, 0.6F);
        }
    }

    @Override
    protected void tickDeath() {
        Outcome o = this.outcome();
        if (o == null) {
            super.tickDeath();
            return;
        }
        this.deathTime++;
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        int t = this.deathTime;
        if (t > LEVER_TICKS && t < REVEAL && t % 3 == 0) {
            this.playSound(ModSounds.SLOT_MACHINE_SPIN.get(), 0.7F, 0.8F + 0.6F * t / REVEAL);
        }
        if (t == REEL_1_STOP || t == REEL_2_STOP) {
            this.playSound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 0.9F, 1.2F);
        }
        if (t == REVEAL && !this.applied) {
            this.applied = true;
            this.reveal(level, o);
        }
        if (t == REVEAL + THREAT_DELAY && o == Outcome.THREAT) {
            this.threat(level);
        }
        if (t >= REMOVE && !this.isRemoved()) {
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY(0.5), this.getZ(), 20, 0.4, 0.8, 0.4, 0.02);
            this.playSound(SoundEvents.CHAIN_BREAK, 1.0F, 0.7F);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    /** The result is shown: run its event (once). */
    private void reveal(ServerLevel level, Outcome o) {
        Vec3 c = this.position().add(0, 1.6, 0);
        switch (o) {
            case NOTHING -> {
                this.playSound(ModSounds.SLOT_MACHINE_EMPTY.get(), 1.0F, 1.0F);
                level.sendParticles(ParticleTypes.SMOKE, c.x, c.y, c.z, 12, 0.3, 0.3, 0.3, 0.01);
            }
            case REWARD -> {
                this.playSound(ModSounds.SLOT_MACHINE_WIN.get(), 1.2F, 1.0F);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, c.x, c.y, c.z, 15, 0.5, 0.5, 0.5, 0.0);
                this.payOut(level, REWARD_LOOT);
            }
            case BUFF -> {
                this.playSound(ModSounds.SLOT_MACHINE_WIN.get(), 1.2F, 1.2F);
                for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(BUFF_RADIUS), Player::isAlive)) {
                    p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
                    p.addEffect(new MobEffectInstance(MobEffects.SPEED, 400, 0));
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY(1.0), p.getZ(), 10, 0.4, 0.4, 0.4, 0.0);
                }
            }
            case THREAT -> {
                // The warning: harsh buzz, sparks and smoke; the threat itself comes THREAT_DELAY ticks later.
                this.playSound(ModSounds.SLOT_MACHINE_THREAT.get(), 1.3F, 1.0F);
                boolean threats = RevivalConfig.SLOT_MACHINE_THREATS.get();
                this.threatKind = threats ? this.random.nextInt(3) : -1;
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, c.x, c.y + 0.6, c.z, 3, 0.3, 0.2, 0.3, 0.0);
                level.sendParticles(this.threatKind == 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.LARGE_SMOKE, c.x, c.y, c.z, 20, 0.5, 0.6, 0.5, 0.02);
            }
            case CONFETTI -> {
                this.playSound(ModSounds.SLOT_MACHINE_WIN.get(), 1.4F, 1.4F);
                this.confetti(level, c, 80);
                this.playSound(SoundEvents.FIRE_EXTINGUISH, 0.8F, 0.6F);
            }
            case JACKPOT -> {
                this.playSound(ModSounds.SLOT_MACHINE_JACKPOT.get(), 1.6F, 1.0F);
                this.confetti(level, c, 120);
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, c.x, c.y, c.z, 60, 0.4, 0.6, 0.4, 0.4);
                this.payOut(level, JACKPOT_LOOT);
                for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(16.0), Player::isAlive)) {
                    var adv = level.getServer().getAdvancements().get(CrazyAlloyRevival.id("jackpot"));
                    if (adv != null && !p.getAdvancements().getOrStartProgress(adv).isDone()) {
                        p.getAdvancements().award(adv, "jackpot");
                    }
                }
            }
        }
    }

    /** The threat, after its warning; it only reaches the area of the encounter. */
    private void threat(ServerLevel level) {
        switch (this.threatKind) {
            case 0 -> {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 60, THREAT_RADIUS * 0.5, 0.6, THREAT_RADIUS * 0.5, 0.2);
                this.playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.7F, 1.6F);
                AABB area = this.getBoundingBox().inflate(THREAT_RADIUS);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != this && e.isAlive() && !(e instanceof CasinoMonster)
                        && e.distanceToSqr(this) <= THREAT_RADIUS * THREAT_RADIUS)) {
                    e.hurtServer(level, this.damageSources().magic(), 4.0F);
                }
            }
            case 1, 2 -> {
                EntityType<? extends Mob> type = this.threatKind == 1 ? ModEntities.LIVING_CARD.get() : ModEntities.LIVING_DICE.get();
                Mob mob = type.create(level, EntitySpawnReason.MOB_SUMMONED);
                if (mob != null) {
                    mob.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                    mob.finalizeSpawn(level, level.getCurrentDifficultyAt(this.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
                    level.addFreshEntity(mob);
                    level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY(0.5), this.getZ(), 15, 0.4, 0.5, 0.4, 0.02);
                }
            }
            default -> level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(0.6), this.getZ(), 25, 0.4, 0.5, 0.4, 0.02);
        }
    }

    private void payOut(ServerLevel level, ResourceKey<LootTable> key) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(key);
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, this.position()).create(LootContextParamSets.CHEST);
        List<ItemStack> items = table.getRandomItems(params);
        for (ItemStack stack : items) {
            ItemEntity item = new ItemEntity(level, this.getX(), this.getY() + 1.2, this.getZ(), stack,
                    (this.random.nextDouble() - 0.5) * 0.2, 0.3, (this.random.nextDouble() - 0.5) * 0.2);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
    }

    private void confetti(ServerLevel level, Vec3 c, int count) {
        int[] colors = {0xE83A3A, 0xF2C12E, 0x3AA0E8, 0x4CC24C, 0xE85AC8, 0xFFFFFF};
        for (int color : colors) {
            level.sendParticles(new DustParticleOptions(color, 1.0F), c.x, c.y + 0.5, c.z, count / colors.length, 0.8, 0.8, 0.8, 0.0);
        }
        level.sendParticles(ParticleTypes.FIREWORK, c.x, c.y + 0.5, c.z, count / 4, 0.2, 0.2, 0.2, 0.15);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.hopAnimation.start(this.tickCount);
        } else if (id == EVENT_ACTION_B) {
            this.wakeAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** Tipping forward before a hop. */
    @Override
    public AnimationState actionA() {
        return this.hopAnimation;
    }

    /** Waking up: the reels flicker. */
    @Override
    public AnimationState actionB() {
        return this.wakeAnimation;
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        Outcome o = this.outcome();
        output.putInt("DrawOutcome", o == null ? -1 : o.ordinal());
        output.putBoolean("DrawApplied", this.applied);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_OUTCOME, (byte) input.getIntOr("DrawOutcome", -1));
        this.applied = input.getBooleanOr("DrawApplied", false);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isAggressive() ? ModSounds.SLOT_MACHINE.ambient().get() : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SLOT_MACHINE.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SLOT_MACHINE.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // It hops; the landing has its own sound.
    }
}
