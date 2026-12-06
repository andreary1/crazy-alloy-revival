package com.crazyalloy.revival.entity.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.entity.SpawnRules;
import com.crazyalloy.revival.entity.VariantMob;
import com.crazyalloy.revival.registry.ModBlocks;
import com.crazyalloy.revival.registry.ModItems;
import com.crazyalloy.revival.registry.ModSounds;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Scrap Crab (1.0.0, Techville): an opportunistic crab that lives in a discarded electronic casing: jointed legs, two
 * claws and eyes on stalks under the rim of its shell. Three shells (revival proposal, {@link Shell}), each with its
 * own look, protection and speed: a heavy Metal Box (low, armoured, slow), an old Monitor (tall and wobbly, some
 * armour) and a light Computer Case (little armour, quick).
 * <ul>
 *   <li><b>Hiding</b>: left alone for a while it pulls its legs and claws in and looks like part of a scrap heap.
 *   When a player comes within {@link #PEEK_RANGE} blocks its eyes come out first; closer than
 *   {@link #TERRITORY} blocks it bursts out (action A) and defends its spot.</li>
 *   <li><b>Territory</b>: it attacks with its claws whoever comes too close or breaks a Scrap Pile next to it
 *   (within 8 blocks), and calms down once they leave. Otherwise it drags itself between Scrap Piles and examines them.</li>
 *   <li>It drops parts of its own shell. It never takes or moves blocks.</li>
 * </ul>
 */
public class ScrapCrab extends PathfinderMob implements AnimatedMob, VariantMob {
    public static final double TERRITORY = 3.0;
    public static final double PEEK_RANGE = 7.0;
    public static final int HIDE_AFTER = 120;
    public static final int CALM_DISTANCE = 12;
    private static final Identifier SHELL_MODIFIER = com.crazyalloy.revival.CrazyAlloyRevival.id("scrap_crab_shell");
    private static final EntityDataAccessor<Integer> DATA_SHELL = SynchedEntityData.defineId(ScrapCrab.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HIDE = SynchedEntityData.defineId(ScrapCrab.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_RUMMAGE = SynchedEntityData.defineId(ScrapCrab.class, EntityDataSerializers.BOOLEAN);
    /** Hide states: out and about, fully hidden, eyes peeking. */
    public static final int OUT = 0, HIDDEN = 1, PEEKING = 2;

    public enum Shell {
        /** Heavy metal box: armour 8, speed 0.17. */
        METAL_BOX("metal_box", 8.0, 0.17),
        /** Old monitor: armour 4, speed 0.23. */
        MONITOR("monitor", 4.0, 0.23),
        /** Light computer case: armour 1, speed 0.3. */
        COMPUTER_CASE("computer_case", 1.0, 0.3);

        private final String id;
        public final double armor;
        public final double speed;

        Shell(String id, double armor, double speed) {
            this.id = id;
            this.armor = armor;
            this.speed = speed;
        }

        public String id() {
            return this.id;
        }

        public static Shell byId(String id) {
            for (Shell s : values()) {
                if (s.id.equals(id)) {
                    return s;
                }
            }
            return METAL_BOX;
        }
    }

    private final AnimationState popAnimation = new AnimationState();
    private int still;
    private float hide, hideO;

    public ScrapCrab(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.MOVEMENT_SPEED, 0.17)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    public static boolean checkSpawnRules(EntityType<ScrapCrab> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).isSolid() && SpawnRules.chance(reason, random, RevivalConfig.SCRAP_CRAB_SPAWN_CHANCE::get);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SHELL, 0);
        builder.define(DATA_HIDE, OUT);
        builder.define(DATA_RUMMAGE, false);
    }

    public Shell shell() {
        int i = this.entityData.get(DATA_SHELL);
        return Shell.values()[Mth.clamp(i, 0, Shell.values().length - 1)];
    }

    public void setShell(Shell shell) {
        this.entityData.set(DATA_SHELL, shell.ordinal());
        var armor = this.getAttribute(Attributes.ARMOR);
        if (armor != null) {
            armor.addOrReplacePermanentModifier(new AttributeModifier(SHELL_MODIFIER, shell.armor, AttributeModifier.Operation.ADD_VALUE));
        }
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(shell.speed);
        }
    }

    public int hideState() {
        return this.entityData.get(DATA_HIDE);
    }

    public boolean hidden() {
        return this.hideState() != OUT;
    }

    private void setHide(int state) {
        this.entityData.set(DATA_HIDE, state);
    }

    @Override
    public int textureVariant() {
        return this.shell().ordinal();
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        Shell[] shells = Shell.values();
        this.setShell(shells[level.getRandom().nextInt(shells.length)]);
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true) {
            @Override
            public boolean canUse() {
                return !ScrapCrab.this.hidden() && super.canUse();
            }
        });
        this.goalSelector.addGoal(3, new RummageGoal());
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8) {
            @Override
            public boolean canUse() {
                return !ScrapCrab.this.hidden() && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F) {
            @Override
            public boolean canUse() {
                return ScrapCrab.this.hideState() != HIDDEN && super.canUse();
            }
        });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** Drags itself to a Scrap Pile and pokes about in it for a while. */
    private class RummageGoal extends Goal {
        private BlockPos pile;
        private int ticks;
        private int travel;

        RummageGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            ScrapCrab self = ScrapCrab.this;
            if (self.hidden() || self.getTarget() != null || self.random.nextInt(80) != 0) {
                return false;
            }
            this.pile = BlockPos.findClosestMatch(self.blockPosition(), 10, 3, p -> self.level().getBlockState(p).is(com.crazyalloy.revival.registry.ModTags.Blocks.SCRAP_HEAPS))
                    .map(BlockPos::immutable).orElse(null);
            return this.pile != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.pile != null && !ScrapCrab.this.hidden() && ScrapCrab.this.getTarget() == null && (this.ticks > 0 || this.travel < 200);
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.travel = 0;
            ScrapCrab.this.getNavigation().moveTo(this.pile.getX() + 0.5, this.pile.getY(), this.pile.getZ() + 0.5, 0.8);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            ScrapCrab self = ScrapCrab.this;
            if (this.pile == null) {
                return;
            }
            self.getLookControl().setLookAt(Vec3.atCenterOf(this.pile));
            if (this.ticks > 0) {
                self.getNavigation().stop();
                if (--this.ticks == 0) {
                    this.pile = null;
                }
                return;
            }
            this.travel++;
            if (self.position().distanceToSqr(Vec3.atBottomCenterOf(this.pile)) < 2.2 * 2.2) {
                this.ticks = 60;
                self.entityData.set(DATA_RUMMAGE, true);
                self.playSound(ModSounds.SCRAP_CRAB_RUMMAGE.get(), 0.6F, 1.0F);
            } else if (self.getNavigation().isDone()) {
                self.getNavigation().moveTo(this.pile.getX() + 0.5, this.pile.getY(), this.pile.getZ() + 0.5, 0.8);
            }
        }

        @Override
        public void stop() {
            ScrapCrab.this.entityData.set(DATA_RUMMAGE, false);
            this.pile = null;
            this.ticks = 0;
        }
    }

    public boolean rummaging() {
        return this.entityData.get(DATA_RUMMAGE);
    }

    /** Closest non-creative player within {@code range}. */
    private @Nullable Player nearPlayer(double range) {
        Player p = this.level().getNearestPlayer(this, range);
        return p != null && !p.isCreative() && !p.isSpectator() ? p : null;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        Player close = nearPlayer(TERRITORY);
        if (close != null && this.getTarget() == null) {
            this.defend(close);
        }
        if (this.getTarget() != null) {
            if (!this.getTarget().isAlive() || this.distanceTo(this.getTarget()) > CALM_DISTANCE) {
                this.setTarget(null);
            }
            this.still = 0;
            return;
        }
        if (this.hideState() == OUT) {
            boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4 || this.rummaging();
            this.still = moving || nearPlayer(PEEK_RANGE) != null ? 0 : this.still + 1;
            if (this.still > HIDE_AFTER) {
                this.setHide(HIDDEN);
                this.getNavigation().stop();
                this.playSound(ModSounds.SCRAP_CRAB_HIDE.get(), 0.5F, 1.0F);
            }
        } else {
            this.getNavigation().stop();
            this.setHide(nearPlayer(PEEK_RANGE) != null ? PEEKING : HIDDEN);
        }
    }

    /** Bursts out of hiding (if hidden) and goes for {@code who}. */
    public void defend(Player who) {
        if (this.hidden()) {
            this.setHide(OUT);
            this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
            this.playSound(ModSounds.SCRAP_CRAB_HIDE.get(), 0.8F, 1.5F);
        }
        this.still = 0;
        this.setTarget(who);
    }

    /** Someone broke a Scrap Pile next to this crab. */
    public static void onScrapBroken(ServerLevel level, BlockPos pos, Player player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        for (ScrapCrab crab : level.getEntitiesOfClass(ScrapCrab.class, new net.minecraft.world.phys.AABB(pos).inflate(8.0))) {
            crab.defend(player);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.hidden()) {
            this.setHide(OUT);
            this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
        }
        return hurt;
    }

    @Override
    public boolean isPushable() {
        return !this.hidden() && super.isPushable();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.hideO = this.hide;
            float want = switch (this.hideState()) {
                case HIDDEN -> 1.0F;
                case PEEKING -> 0.6F;
                default -> 0.0F;
            };
            this.hide = Mth.approach(this.hide, want, want > this.hide ? 0.08F : 0.25F);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.popAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public AnimationState actionA() {
        return this.popAnimation;
    }

    /** How far it has withdrawn into its shell: 0 out, 0.6 peeking (only the eyes out), 1 hidden. */
    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.hideO, this.hide);
    }

    /** 1 while it pokes about in a Scrap Pile. */
    @Override
    public float extra(float partialTick) {
        return this.rummaging() ? 1.0F : 0.0F;
    }

    @Override
    public int phase() {
        return this.hideState();
    }

    /** Parts of its shell. */
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        switch (this.shell()) {
            case METAL_BOX -> {
                this.spawnAtLocation(level, new ItemStack(ModItems.SCRAP_METAL.get(), 2 + this.random.nextInt(3)));
                this.spawnAtLocation(level, new ItemStack(Items.IRON_NUGGET, 1 + this.random.nextInt(4)));
            }
            case MONITOR -> {
                this.spawnAtLocation(level, new ItemStack(ModItems.SCRAP_METAL.get(), 1 + this.random.nextInt(2)));
                this.spawnAtLocation(level, new ItemStack(Items.GLASS_PANE, 1 + this.random.nextInt(2)));
                if (this.random.nextFloat() < 0.5F) {
                    this.spawnAtLocation(level, new ItemStack(ModItems.CIRCUIT_BOARD.get()));
                }
            }
            case COMPUTER_CASE -> {
                this.spawnAtLocation(level, new ItemStack(ModItems.RECOVERED_CABLE.get(), 1 + this.random.nextInt(2)));
                if (this.random.nextFloat() < 0.35F) {
                    this.spawnAtLocation(level, new ItemStack(ModItems.CIRCUIT_BOARD.get()));
                }
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("Shell", this.shell().id());
        output.putInt("Hide", this.hideState());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setShell(Shell.byId(input.getStringOr("Shell", "metal_box")));
        this.setHide(input.getIntOr("Hide", OUT));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.hidden() ? null : ModSounds.SCRAP_CRAB.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SCRAP_CRAB.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SCRAP_CRAB.death().get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.SCRAP_CRAB_STEP.get(), 0.2F, 1.4F);
    }
}
