package com.crazyalloy.revival.entity;

import com.crazyalloy.revival.registry.ModSounds;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Living Card: a big, flat playing card (white, with the symbol of its suit in the middle of the face) that hovers
 * upright just above the floor of the Casino's halls. Four looks, one behaviour: spades and clubs in black, hearts and
 * diamonds in red ({@link CardSuit}).
 * <p>
 * It has no limbs, so the card itself does the acting: idle it sways gently; it turns its face to a player it spots
 * and leans in; to attack it turns partly edge-on (wind-up), slides fast at the target and cuts with its edge, then
 * straightens up and backs off a little before coming again, like cards being reshuffled. A few faint white flakes
 * follow it so that it can be tracked even edge-on. Revival numbers: 14 health, 4 damage.
 * Drops 1 to 3 Throwing Cards of its own suit.
 */
public class LivingCard extends CasinoMonster implements VariantMob {
    public static final int PHASE_NONE = 0, PHASE_WINDUP = 1, PHASE_DASH = 2, PHASE_RECOVER = 3, PHASE_RETREAT = 4;
    public static final int WINDUP_TICKS = 12, DASH_TICKS = 10, RECOVER_TICKS = 10, RETREAT_TICKS = 20, COOLDOWN_TICKS = 25;
    /** Distance from which it starts the wind-up of a dash. */
    public static final double DASH_RANGE = 5.0;
    public static final double DASH_SPEED = 0.62;

    private static final EntityDataAccessor<Byte> DATA_SUIT = SynchedEntityData.defineId(LivingCard.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_PHASE = SynchedEntityData.defineId(LivingCard.class, EntityDataSerializers.BYTE);

    private final AnimationState noticeAnimation = new AnimationState();
    private boolean suitChosen;
    private @Nullable LivingEntity noticed;
    private float stance, stanceO, edge, edgeO;

    public LivingCard(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SUIT, (byte) 0);
        builder.define(DATA_PHASE, (byte) PHASE_NONE);
    }

    public CardSuit suit() {
        return CardSuit.byIndex(this.entityData.get(DATA_SUIT));
    }

    public void setSuit(CardSuit suit) {
        this.entityData.set(DATA_SUIT, (byte) suit.ordinal());
        this.suitChosen = true;
    }

    @Override
    public int textureVariant() {
        return this.suit().ordinal();
    }

    @Override
    public int phase() {
        return this.entityData.get(DATA_PHASE);
    }

    private void setPhase(int phase) {
        this.entityData.set(DATA_PHASE, (byte) phase);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        if (!this.suitChosen) {
            this.setSuit(CardSuit.byIndex(level.getRandom().nextInt(4)));
        }
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new CardFightGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, LivingCard.class).setAlertOthers(LivingCard.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /**
     * Approach, wind up edge-on, dash, recover upright, back off a little, again. The card is only dangerous while it
     * dashes: it cuts once per dash, when its edge reaches the target.
     */
    private class CardFightGoal extends Goal {
        private int ticks;
        private int cooldown = 10;
        private Vec3 dashDir = Vec3.ZERO;
        private boolean hit;

        CardFightGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = LivingCard.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse() || LivingCard.this.phase() == PHASE_DASH || LivingCard.this.phase() == PHASE_RECOVER;
        }

        @Override
        public void start() {
            LivingCard.this.setAggressive(true);
            setPhase(PHASE_NONE);
        }

        @Override
        public void stop() {
            LivingCard.this.setAggressive(false);
            setPhase(PHASE_NONE);
            LivingCard.this.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingCard self = LivingCard.this;
            LivingEntity target = self.getTarget();
            if (target != null && self.noticed != target) {
                // First sight of this target: it turns its face to it and leans in.
                self.noticed = target;
                self.level().broadcastEntityEvent(self, EVENT_ACTION_A);
            }
            int phase = self.phase();
            this.ticks++;
            switch (phase) {
                case PHASE_WINDUP -> {
                    self.getNavigation().stop();
                    if (target != null) {
                        self.getLookControl().setLookAt(target, 30.0F, 30.0F);
                    }
                    if (this.ticks >= WINDUP_TICKS) {
                        Vec3 to = target != null ? target.position().subtract(self.position()) : self.getLookAngle();
                        Vec3 flat = new Vec3(to.x, 0.0, to.z);
                        this.dashDir = flat.lengthSqr() < 1.0E-4 ? self.getLookAngle().multiply(1, 0, 1).normalize() : flat.normalize();
                        this.hit = false;
                        this.enter(PHASE_DASH);
                        self.playSound(ModSounds.LIVING_CARD_DASH.get(), 1.0F, 0.9F + self.random.nextFloat() * 0.2F);
                    }
                }
                case PHASE_DASH -> {
                    self.setDeltaMovement(this.dashDir.x * DASH_SPEED, self.getDeltaMovement().y, this.dashDir.z * DASH_SPEED);
                    self.setYRot((float) (Mth.atan2(this.dashDir.z, this.dashDir.x) * Mth.RAD_TO_DEG) - 90.0F);
                    self.yBodyRot = self.getYRot();
                    if (!this.hit && target != null && self.getBoundingBox().inflate(0.35).intersects(target.getBoundingBox())
                            && self.level() instanceof ServerLevel level) {
                        this.hit = true;
                        self.doHurtTarget(level, target);
                        this.enter(PHASE_RECOVER);
                    } else if (this.ticks >= DASH_TICKS || self.horizontalCollision) {
                        this.enter(PHASE_RECOVER);
                    }
                }
                case PHASE_RECOVER -> {
                    self.setDeltaMovement(self.getDeltaMovement().multiply(0.5, 1.0, 0.5));
                    if (this.ticks >= RECOVER_TICKS) {
                        this.enter(PHASE_RETREAT);
                        if (target != null) {
                            // Back off a few blocks, away from the target.
                            Vec3 away = self.position().subtract(target.position()).multiply(1, 0, 1);
                            away = away.lengthSqr() < 1.0E-4 ? new Vec3(self.random.nextDouble() - 0.5, 0, self.random.nextDouble() - 0.5) : away;
                            Vec3 goal = self.position().add(away.normalize().scale(3.5));
                            self.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0);
                        }
                    }
                }
                case PHASE_RETREAT -> {
                    if (target != null) {
                        self.getLookControl().setLookAt(target, 30.0F, 30.0F);
                    }
                    if (this.ticks >= RETREAT_TICKS || self.getNavigation().isDone()) {
                        this.cooldown = COOLDOWN_TICKS;
                        this.enter(PHASE_NONE);
                    }
                }
                default -> {
                    if (target == null) {
                        return;
                    }
                    self.getLookControl().setLookAt(target, 30.0F, 30.0F);
                    if (this.cooldown > 0) {
                        this.cooldown--;
                    }
                    double dist = self.distanceTo(target);
                    if (this.cooldown <= 0 && dist <= DASH_RANGE && self.getSensing().hasLineOfSight(target)) {
                        this.enter(PHASE_WINDUP);
                        self.playSound(ModSounds.LIVING_CARD_FLICK.get(), 0.8F, 1.0F);
                    } else if (self.tickCount % 5 == 0 || self.getNavigation().isDone()) {
                        self.getNavigation().moveTo(target, dist > DASH_RANGE + 2 ? 1.15 : 0.8);
                    }
                }
            }
        }

        private void enter(int phase) {
            setPhase(phase);
            this.ticks = 0;
            if (phase == PHASE_WINDUP || phase == PHASE_DASH) {
                LivingCard.this.getNavigation().stop();
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.stanceO = this.stance;
            this.stance = Mth.approach(this.stance, this.isAggressive() ? 1.0F : 0.0F, 0.1F);
            this.edgeO = this.edge;
            int p = this.phase();
            this.edge = Mth.approach(this.edge, p == PHASE_WINDUP ? 0.7F : p == PHASE_DASH ? 1.0F : p == PHASE_RECOVER ? 0.3F : 0.0F, 0.2F);
            // A few faint flakes, so it can be followed even edge-on.
            if (this.random.nextInt(this.phase() == PHASE_DASH ? 1 : 6) == 0) {
                this.level().addParticle(ParticleTypes.WHITE_ASH, this.getRandomX(0.5), this.getY() + 0.3 + this.random.nextDouble() * 1.0,
                        this.getRandomZ(0.5), 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.noticeAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    /** Turning its face to the player it just spotted. */
    @Override
    public AnimationState actionA() {
        return this.noticeAnimation;
    }

    /** How far it has turned edge-on (wind-up and dash), 0 to 1. */
    @Override
    public float extra(float partialTick) {
        return Mth.lerp(partialTick, this.edgeO, this.edge);
    }

    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.stanceO, this.stance);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false; // it hovers
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        this.spawnAtLocation(level, new ItemStack(this.suit().throwingCard(), 1 + this.random.nextInt(3)));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("Suit", this.suit().id());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getString("Suit").ifPresent(id -> {
            for (CardSuit s : CardSuit.values()) {
                if (s.id().equals(id)) {
                    this.setSuit(s);
                }
            }
        });
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.LIVING_CARD.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.LIVING_CARD.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.LIVING_CARD.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // It hovers: no footsteps.
    }

    @Override
    protected float getSoundVolume() {
        return 0.7F;
    }
}
