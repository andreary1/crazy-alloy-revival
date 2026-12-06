package com.crazyalloy.revival.entity.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.entity.SpawnRules;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModSounds;
import com.crazyalloy.revival.registry.ModTags;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Scrap Compactor (1.0.0, Scrap Caverns): a heavy industrial robot that still collects and presses waste long after the
 * dumps were abandoned. Wide tracks under side plates, a front intake, short handling arms, a compression chamber and
 * a work light; worn industrial paint with warning stripes and patched-on parts.
 * <ul>
 *   <li><b>Routine</b>: it drives to the mod's scrap heaps (only those, block tag {@code scrap_heaps}), takes them in
 *   with grinding, crushing and puffs of dust, and every {@link #DUMP_EVERY} heaps leaves a block of Compacted Scrap at
 *   its dump (round where it was placed). Config {@code scrapCompactorCollects}: if false it only inspects them.</li>
 *   <li><b>Charge</b>: its worn sensors only notice a player within {@link #SENSE_RANGE} blocks. Before it charges, it
 *   stops its tracks and revs the motor ({@link #REV_TICKS} ticks: engine noise, smoke, red work light), turning to
 *   aim; then it rams straight ahead and cannot steer.</li>
 *   <li><b>Recovery</b>: after a charge it has to manoeuvre to face its target again ({@link #RECOVER_TICKS} ticks,
 *   slow turning, blinking light): the moment to hit it from the sides.</li>
 *   <li><b>Scrap armour</b>: when it has scrap stored (or a heap nearby) it can press plates onto its body
 *   ({@link #PLATING_TICKS} ticks): one layer worth {@link #PLATING_HEALTH} health that takes every hit until broken.
 *   Broken plates fall off as scrap; it can only plate again after {@link #REPLATE_COOLDOWN} ticks.</li>
 * </ul>
 * It needs room to manoeuvre and lives in the big dump chambers.
 */
public class ScrapCompactor extends Monster implements AnimatedMob {
    public static final int ROUTINE = 0, REV = 1, CHARGE = 2, RECOVER = 3, PLATING = 4;
    public static final double SENSE_RANGE = 10.0;
    public static final double CHARGE_RANGE = 12.0;
    public static final int REV_TICKS = 25;
    public static final int CHARGE_TICKS = 20;
    public static final int RECOVER_TICKS = 40;
    public static final int PLATING_TICKS = 40;
    public static final float PLATING_HEALTH = 16.0F;
    public static final int REPLATE_COOLDOWN = 600;
    public static final int DUMP_EVERY = 3;
    public static final double CHARGE_SPEED = 0.55;
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(ScrapCompactor.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_PLATED = SynchedEntityData.defineId(ScrapCompactor.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_WORKING = SynchedEntityData.defineId(ScrapCompactor.class, EntityDataSerializers.BOOLEAN);

    private final AnimationState ramAnimation = new AnimationState();
    private int stateTicks;
    private int chargeCooldown;
    private int replateCooldown;
    private int stored;
    private float plating;
    private Vec3 chargeDir = Vec3.ZERO;
    private boolean hitThisCharge;
    private @Nullable BlockPos home;
    private float rev, revO;

    public ScrapCompactor(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.MOVEMENT_SPEED, 0.18)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    public static boolean checkSpawnRules(EntityType<ScrapCompactor> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random) && SpawnRules.chance(reason, random, RevivalConfig.SCRAP_COMPACTOR_SPAWN_CHANCE::get);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, ROUTINE);
        builder.define(DATA_PLATED, false);
        builder.define(DATA_WORKING, false);
    }

    public int state() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.stateTicks = 0;
    }

    public boolean plated() {
        return this.entityData.get(DATA_PLATED);
    }

    public float platingHealth() {
        return this.plated() ? this.plating : 0.0F;
    }

    public int stored() {
        return this.stored;
    }

    public void setStored(int stored) {
        this.stored = stored;
    }

    public boolean working() {
        return this.entityData.get(DATA_WORKING);
    }

    public @Nullable BlockPos home() {
        return this.home;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STATE.equals(key)) {
            this.stateTicks = 0;
        }
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        this.home = this.blockPosition();
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new CollectGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7) {
            @Override
            public boolean canUse() {
                return ScrapCompactor.this.getTarget() == null && super.canUse();
            }
        });
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    private static boolean valid(@Nullable LivingEntity t) {
        return t != null && t.isAlive() && !(t instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) {
            this.home = this.blockPosition();
        }
        this.stateTicks++;
        if (this.chargeCooldown > 0) {
            this.chargeCooldown--;
        }
        if (this.replateCooldown > 0) {
            this.replateCooldown--;
        }
        LivingEntity target = this.getTarget();
        if (target == null && this.tickCount % 10 == 0) {
            Player p = level.getNearestPlayer(this, SENSE_RANGE);
            if (valid(p) && this.hasLineOfSight(p)) {
                this.setTarget(p);
                target = p;
            }
        }
        if (target != null && (!valid(target) || this.distanceTo(target) > 24.0)) {
            this.setTarget(null);
            target = null;
        }
        int state = this.state();
        switch (state) {
            case ROUTINE -> {
                if (target == null) {
                    return;
                }
                if (this.canPlate()) {
                    this.getNavigation().stop();
                    this.setState(PLATING);
                    this.entityData.set(DATA_WORKING, false);
                } else if (this.distanceTo(target) <= CHARGE_RANGE && this.chargeCooldown <= 0 && this.hasLineOfSight(target)
                        && Math.abs(target.getY() - this.getY()) < 3.0) {
                    this.getNavigation().stop();
                    this.setState(REV);
                    this.entityData.set(DATA_WORKING, false);
                    this.playSound(ModSounds.SCRAP_COMPACTOR_REV.get(), 1.2F, 1.0F);
                } else if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
                    this.getNavigation().moveTo(target, 1.0);
                }
            }
            case REV -> {
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
                if (target != null) {
                    this.turnToward(target.position(), 9.0F);
                }
                if (this.stateTicks % 5 == 0) {
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.6, this.getZ(), 2, 0.3, 0.1, 0.3, 0.01);
                }
                if (this.stateTicks >= REV_TICKS) {
                    this.chargeDir = Vec3.directionFromRotation(0.0F, this.getYRot()).multiply(1.0, 0.0, 1.0).normalize();
                    this.hitThisCharge = false;
                    this.setState(CHARGE);
                }
            }
            case CHARGE -> {
                this.setYRot((float) (Mth.atan2(this.chargeDir.z, this.chargeDir.x) * Mth.RAD_TO_DEG) - 90.0F);
                this.yBodyRot = this.getYRot();
                this.yHeadRot = this.getYRot();
                this.setDeltaMovement(this.chargeDir.x * CHARGE_SPEED, this.getDeltaMovement().y, this.chargeDir.z * CHARGE_SPEED);
                if (this.stateTicks % 4 == 0) {
                    BlockState ground = level.getBlockState(this.blockPosition().below());
                    if (!ground.isAir()) {
                        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.1, this.getZ(), 6, 0.6, 0.05, 0.6, 0.1);
                    }
                }
                if (!this.hitThisCharge) {
                    for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.4),
                            e -> e != this && valid(e) && !(e instanceof ScrapCompactor))) {
                        float damage = (float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE));
                        if (hit.hurtServer(level, this.damageSources().mobAttack(this), damage)) {
                            hit.knockback(1.8, -this.chargeDir.x, -this.chargeDir.z);
                            hit.setDeltaMovement(hit.getDeltaMovement().add(0.0, 0.3, 0.0));
                            hit.hurtMarked = true;
                        }
                        this.hitThisCharge = true;
                        level.broadcastEntityEvent(this, EVENT_ACTION_A);
                        this.playSound(ModSounds.SCRAP_COMPACTOR_CRUSH.get(), 1.0F, 1.0F);
                    }
                }
                if ((this.horizontalCollision && this.stateTicks > 2) || this.stateTicks >= CHARGE_TICKS || this.hitThisCharge && this.stateTicks > 6) {
                    if (this.horizontalCollision) {
                        this.playSound(ModSounds.SCRAP_COMPACTOR_CRUSH.get(), 1.0F, 0.7F);
                    }
                    this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1.0, 0.2));
                    this.setState(RECOVER);
                }
            }
            case RECOVER -> {
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
                if (target != null) {
                    this.turnToward(target.position(), 3.0F);
                }
                if (this.stateTicks >= RECOVER_TICKS) {
                    this.chargeCooldown = 20;
                    this.setState(ROUTINE);
                }
            }
            case PLATING -> {
                this.getNavigation().stop();
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
                if (this.stateTicks % 8 == 0) {
                    level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, ModItems.SCRAP_METAL.get()),
                            this.getX(), this.getY() + 1.0, this.getZ(), 6, 0.6, 0.5, 0.6, 0.05);
                    this.playSound(ModSounds.SCRAP_COMPACTOR_PLATE.get(), 0.6F, 0.9F + this.random.nextFloat() * 0.2F);
                }
                if (this.stateTicks >= PLATING_TICKS) {
                    this.plateUp(level);
                    this.setState(ROUTINE);
                }
            }
            default -> this.setState(ROUTINE);
        }
    }

    private void turnToward(Vec3 at, float maxStep) {
        double dx = at.x - this.getX(), dz = at.z - this.getZ();
        float want = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(Mth.approachDegrees(this.getYRot(), want, maxStep));
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    /** True if it can press on a layer of scrap now: not plated, cooled down, and scrap to hand. */
    public boolean canPlate() {
        return !this.plated() && this.replateCooldown <= 0 && (this.stored > 0 || this.nearbyHeap(6) != null);
    }

    /** Presses a layer of scrap onto its body (uses one stored heap, or a heap next to it). */
    public void plateUp(ServerLevel level) {
        if (this.stored > 0) {
            this.stored--;
        } else {
            BlockPos heap = this.nearbyHeap(6);
            if (heap != null && RevivalConfig.SCRAP_COMPACTOR_COLLECTS.get()) {
                level.destroyBlock(heap, false, this);
            }
        }
        this.plating = PLATING_HEALTH;
        this.entityData.set(DATA_PLATED, true);
        this.playSound(ModSounds.SCRAP_COMPACTOR_PLATE.get(), 1.0F, 0.7F);
    }

    private @Nullable BlockPos nearbyHeap(int range) {
        return BlockPos.findClosestMatch(this.blockPosition(), range, 3, p -> this.level().getBlockState(p).is(ModTags.Blocks.SCRAP_HEAPS))
                .map(BlockPos::immutable).orElse(null);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity attacker && valid(attacker) && this.getTarget() == null) {
            this.setTarget(attacker);
        }
        if (this.plated() && amount > 0.0F && !this.isInvulnerableTo(level, source)) {
            float absorbed = Math.min(amount, this.plating);
            this.plating -= absorbed;
            this.playSound(net.minecraft.sounds.SoundEvents.ANVIL_LAND, 0.4F, 1.6F);
            if (this.plating <= 0.0F) {
                this.entityData.set(DATA_PLATED, false);
                this.replateCooldown = REPLATE_COOLDOWN;
                this.playSound(ModSounds.SCRAP_COMPACTOR_PLATE_BREAK.get(), 1.0F, 1.0F);
                this.spawnAtLocation(level, new ItemStack(ModItems.SCRAP_METAL.get(), 2));
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, ModItems.SCRAP_METAL.get()),
                        this.getX(), this.getY() + 1.0, this.getZ(), 16, 0.7, 0.6, 0.7, 0.1);
            }
            float rest = amount - absorbed;
            if (rest <= 0.0F) {
                this.hurtTime = this.hurtDuration = 6;
                return true;
            }
            amount = rest;
        }
        return super.hurtServer(level, source, amount);
    }

    /** Drives to a scrap heap, takes it in (or just inspects it), and every few heaps leaves Compacted Scrap at its dump. */
    private class CollectGoal extends Goal {
        private @Nullable BlockPos heap;
        private int ticks;
        private int travel;
        private boolean dumping;

        CollectGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            ScrapCompactor self = ScrapCompactor.this;
            if (self.getTarget() != null || self.state() != ROUTINE || self.random.nextInt(40) != 0) {
                return false;
            }
            this.dumping = self.stored >= DUMP_EVERY && self.home != null;
            this.heap = this.dumping ? dumpSpot() : self.nearbyHeap(12);
            return this.heap != null;
        }

        @Override
        public boolean canContinueToUse() {
            ScrapCompactor self = ScrapCompactor.this;
            return this.heap != null && self.getTarget() == null && self.state() == ROUTINE && this.travel < 300;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.travel = 0;
            moveTo();
        }

        private void moveTo() {
            ScrapCompactor.this.getNavigation().moveTo(this.heap.getX() + 0.5, this.heap.getY(), this.heap.getZ() + 0.5, 0.8);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            ScrapCompactor self = ScrapCompactor.this;
            if (this.heap == null || !(self.level() instanceof ServerLevel level)) {
                return;
            }
            self.getLookControl().setLookAt(Vec3.atCenterOf(this.heap));
            boolean close = self.position().distanceToSqr(Vec3.atBottomCenterOf(this.heap)) < 2.8 * 2.8;
            if (!close) {
                this.travel++;
                if (self.getNavigation().isDone()) {
                    moveTo();
                }
                return;
            }
            self.getNavigation().stop();
            if (this.dumping) {
                if (level.getBlockState(this.heap).isAir() && level.getBlockState(this.heap.below()).isFaceSturdy(level, this.heap.below(), Direction.UP)) {
                    level.setBlock(this.heap, ModBlocks.COMPACTED_SCRAP.get().defaultBlockState(), Block.UPDATE_ALL);
                    self.stored -= DUMP_EVERY;
                    self.playSound(ModSounds.SCRAP_COMPACTOR_CRUSH.get(), 0.9F, 0.8F);
                }
                this.heap = null;
                return;
            }
            if (this.ticks++ == 0) {
                self.entityData.set(DATA_WORKING, true);
            }
            if (this.ticks % 10 == 0) {
                self.playSound(ModSounds.SCRAP_COMPACTOR_CRUSH.get(), 0.5F, 1.2F + self.random.nextFloat() * 0.2F);
                level.sendParticles(ParticleTypes.POOF, this.heap.getX() + 0.5, this.heap.getY() + 0.8, this.heap.getZ() + 0.5, 3, 0.3, 0.2, 0.3, 0.02);
            }
            if (this.ticks >= 50) {
                if (RevivalConfig.SCRAP_COMPACTOR_COLLECTS.get() && level.getBlockState(this.heap).is(ModTags.Blocks.SCRAP_HEAPS)) {
                    level.destroyBlock(this.heap, false, self);
                    self.stored++;
                }
                this.heap = null;
            }
        }

        /** A free floor spot next to its dump with fewer than 12 blocks of Compacted Scrap round it. */
        private @Nullable BlockPos dumpSpot() {
            ScrapCompactor self = ScrapCompactor.this;
            BlockPos home = self.home;
            Level level = self.level();
            int piled = 0;
            for (BlockPos p : BlockPos.betweenClosed(home.offset(-4, -2, -4), home.offset(4, 3, 4))) {
                if (level.getBlockState(p).is(ModBlocks.COMPACTED_SCRAP.get())) {
                    piled++;
                }
            }
            if (piled >= 12) {
                return null;
            }
            for (int i = 0; i < 16; i++) {
                BlockPos p = home.offset(self.random.nextInt(7) - 3, self.random.nextInt(3) - 1, self.random.nextInt(7) - 3);
                if (level.getBlockState(p).isAir() && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)
                        && level.getBlockState(p.above()).isAir()) {
                    return p.immutable();
                }
            }
            return null;
        }

        @Override
        public void stop() {
            ScrapCompactor.this.entityData.set(DATA_WORKING, false);
            this.heap = null;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.stateTicks++;
            this.revO = this.rev;
            float want = this.state() == REV ? 1.0F : 0.0F;
            this.rev = Mth.approach(this.rev, want, want > this.rev ? 0.06F : 0.15F);
        } else if (this.state() == ROUTINE && this.getDeltaMovement().horizontalDistanceSqr() > 0.002 && this.tickCount % 12 == 0) {
            this.playSound(ModSounds.SCRAP_COMPACTOR_TRACKS.get(), 0.4F, 1.0F);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.ramAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public AnimationState actionA() {
        return this.ramAnimation;
    }

    /** 0 to 1 as the motor revs before a charge. */
    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.revO, this.rev);
    }

    /** 1 while plated with scrap. */
    @Override
    public float extra(float partialTick) {
        return this.plated() ? 1.0F : 0.0F;
    }

    /** Render phase: 0 routine, 1 revving, 2 charging, 3 recovering (light blinks), 4 plating. */
    @Override
    public int phase() {
        return this.state();
    }

    /** 1 while its intake works a heap. */
    @Override
    public int counter() {
        return this.working() ? 1 : 0;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Stored", this.stored);
        output.putBoolean("Plated", this.plated());
        output.putFloat("Plating", this.plating);
        if (this.home != null) {
            output.putInt("HomeX", this.home.getX());
            output.putInt("HomeY", this.home.getY());
            output.putInt("HomeZ", this.home.getZ());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.stored = input.getIntOr("Stored", 0);
        this.entityData.set(DATA_PLATED, input.getBooleanOr("Plated", false));
        this.plating = input.getFloatOr("Plating", 0.0F);
        int hy = input.getIntOr("HomeY", Integer.MIN_VALUE);
        if (hy != Integer.MIN_VALUE) {
            this.home = new BlockPos(input.getIntOr("HomeX", 0), hy, input.getIntOr("HomeZ", 0));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SCRAP_COMPACTOR.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SCRAP_COMPACTOR.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SCRAP_COMPACTOR.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }
}
