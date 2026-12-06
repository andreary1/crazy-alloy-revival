package com.crazyalloy.revival.entity.tech;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.AnimatedMob;
import com.crazyalloy.revival.entity.Fairy;
import com.crazyalloy.revival.entity.projectile.EnergyPulse;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Security Drone (1.0.0, Techville): a flying guard of restricted areas. A compact dark core with four rotor pods, a
 * movable lens underneath and a light band that shows its state.
 * <ol>
 *   <li><b>Patrol</b> (blue): it flies short legs around its post ({@link #home()}, set where it was placed), stops,
 *   turns its lens and looks around.</li>
 *   <li><b>Alert</b> (yellow): a player who enters its zone ({@code securityDroneZoneRadius} blocks around the post,
 *   marked in structures with hazard stripes and lamps) gets a short warning and beeps. Leaving the zone ends it.</li>
 *   <li><b>Attack</b> (red): after {@code securityDroneWarnTicks} ticks in the zone it attacks: it keeps an angle near
 *   the target at a reachable height (2 to 4 blocks above it) and fires slow energy pulses. Before every shot its lens
 *   brightens for {@link #CHARGE_TICKS} ticks (the stance), so the shot can be dodged or blocked by cover.</li>
 *   <li><b>Search</b> (yellow): it never chases far. When the target gets more than {@code securityDroneChaseRange}
 *   blocks from the post, or is out of sight for {@link #LOST_TICKS} ticks, it circles the last place it saw it for
 *   {@link #SEARCH_TICKS} ticks, then flies back to its post.</li>
 * </ol>
 * Creative and spectator players are ignored. Drones are placed by structures only (no natural spawns).
 */
public class SecurityDrone extends Monster implements AnimatedMob {
    public static final int STATE_PATROL = 0, STATE_ALERT = 1, STATE_ATTACK = 2, STATE_SEARCH = 3;
    public static final int CHARGE_TICKS = 15;
    public static final int SHOT_COOLDOWN = 35;
    public static final int LOST_TICKS = 100;
    public static final int SEARCH_TICKS = 80;
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(SecurityDrone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_CHARGING = SynchedEntityData.defineId(SecurityDrone.class, EntityDataSerializers.BOOLEAN);

    private final AnimationState shotAnimation = new AnimationState();
    private @Nullable BlockPos home;
    private int alertTicks;
    private int searchTicks;
    private int lostTicks;
    private int shotCooldown;
    private int chargeTicks;
    private int patrolPause;
    private @Nullable Vec3 patrolTarget;
    private @Nullable Vec3 lastSeen;
    private boolean fromStructure;
    private float charge, chargeO;

    public SecurityDrone(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FLYING_SPEED, 0.4)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    /** Structures, spawners, eggs and commands only. */
    public static boolean checkSpawnRules(EntityType<? extends Monster> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, STATE_PATROL);
        builder.define(DATA_CHARGING, false);
    }

    public int state() {
        return this.entityData.get(DATA_STATE);
    }

    private void setState(int state) {
        this.entityData.set(DATA_STATE, state);
    }

    public boolean charging() {
        return this.entityData.get(DATA_CHARGING);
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

    public static int zoneRadius() {
        return RevivalConfig.SECURITY_DRONE_ZONE_RADIUS.get();
    }

    /** True if {@code pos} is inside this drone's restricted zone (a cylinder around its post). */
    public boolean inZone(Vec3 pos) {
        BlockPos h = home();
        double dx = pos.x - (h.getX() + 0.5), dz = pos.z - (h.getZ() + 0.5);
        int r = zoneRadius();
        return dx * dx + dz * dz <= r * r && pos.y > h.getY() - 10 && pos.y < h.getY() + 12;
    }

    private boolean withinChase(Vec3 pos) {
        BlockPos h = home();
        double dx = pos.x - (h.getX() + 0.5), dz = pos.z - (h.getZ() + 0.5);
        int r = RevivalConfig.SECURITY_DRONE_CHASE_RANGE.get();
        return dx * dx + dz * dz <= r * r;
    }

    private static boolean validIntruder(Player p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        this.home = this.blockPosition();
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void registerGoals() {
        // Behaviour is a small state machine in customServerAiStep.
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return Fairy.flyingNavigation(this, level);
    }

    @Override
    public void travel(Vec3 input) {
        this.travelFlying(input, this.getSpeed());
    }

    @Override
    protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof Player p && validIntruder(p) && this.state() != STATE_ATTACK) {
            // Attacked from outside the zone: it fights back, still within its chase range.
            this.setTarget(p);
            this.setState(STATE_ATTACK);
            this.lostTicks = 0;
        }
        return hurt;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.tickCount < 5 && this.fromStructure && !RevivalConfig.SECURITY_DRONES.get()) {
            this.discard();
            return;
        }
        if (this.shotCooldown > 0) {
            this.shotCooldown--;
        }
        switch (this.state()) {
            case STATE_PATROL -> patrol(level);
            case STATE_ALERT -> alert(level);
            case STATE_ATTACK -> attack(level);
            default -> search(level);
        }
        this.entityData.set(DATA_CHARGING, this.chargeTicks > 0);
    }

    private @Nullable Player intruder(ServerLevel level) {
        Player best = null;
        double bestD = Double.MAX_VALUE;
        for (Player p : level.players()) {
            if (validIntruder(p) && inZone(p.position()) && this.getSensing().hasLineOfSight(p)) {
                double d = p.distanceToSqr(this);
                if (d < bestD) {
                    bestD = d;
                    best = p;
                }
            }
        }
        return best;
    }

    private void patrol(ServerLevel level) {
        Player intruder = intruder(level);
        if (intruder != null) {
            this.setTarget(intruder);
            this.setState(STATE_ALERT);
            this.alertTicks = RevivalConfig.SECURITY_DRONE_WARN_TICKS.get();
            this.getNavigation().stop();
            this.playSound(ModSounds.SECURITY_DRONE_ALERT.get(), 1.0F, 1.0F);
            if (intruder instanceof ServerPlayer sp) {
                sp.sendOverlayMessage(Component.translatable("message.crazyalloy_revival.security_drone.warning"));
            }
            return;
        }
        BlockPos h = home();
        if (this.patrolPause > 0) {
            // A stop on the route: hover in place and sweep the lens around.
            this.patrolPause--;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
            if (this.patrolPause % 20 == 0) {
                this.setYRot(this.getYRot() + 60.0F + this.random.nextFloat() * 60.0F);
                this.yHeadRot = this.getYRot();
            }
            return;
        }
        if (this.patrolTarget == null || this.position().distanceToSqr(this.patrolTarget) < 1.0 || this.random.nextInt(200) == 0) {
            if (this.patrolTarget != null) {
                this.patrolPause = 30 + this.random.nextInt(40);
            }
            double r = Math.max(2.0, zoneRadius() * 0.6);
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double d = this.random.nextDouble() * r;
            this.patrolTarget = new Vec3(h.getX() + 0.5 + Math.cos(a) * d, h.getY() + 1.0 + this.random.nextDouble() * 2.5, h.getZ() + 0.5 + Math.sin(a) * d);
        }
        this.getMoveControl().setWantedPosition(this.patrolTarget.x, this.patrolTarget.y, this.patrolTarget.z, 0.5);
    }

    private void alert(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (!(target instanceof Player p) || !validIntruder(p) || !inZone(p.position())) {
            // Left the zone (or gone): back to the patrol.
            this.setTarget(null);
            this.setState(STATE_PATROL);
            return;
        }
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.hoverNear(target, 6.0, 0.4);
        if (this.alertTicks % 20 == 0) {
            this.playSound(ModSounds.SECURITY_DRONE_ALERT.get(), 0.7F, 1.2F);
        }
        if (--this.alertTicks <= 0) {
            this.setState(STATE_ATTACK);
            this.shotCooldown = 10;
            this.lostTicks = 0;
            this.playSound(ModSounds.SECURITY_DRONE_ALERT.get(), 1.0F, 0.7F);
        }
    }

    private void attack(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target instanceof Player p && !validIntruder(p)) {
            this.toSearch(null);
            return;
        }
        boolean sees = this.getSensing().hasLineOfSight(target);
        if (sees) {
            this.lastSeen = target.position();
            this.lostTicks = 0;
        } else {
            this.lostTicks++;
        }
        if (!withinChase(target.position()) || this.lostTicks > LOST_TICKS) {
            this.toSearch(this.lastSeen);
            return;
        }
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.chargeTicks > 0) {
            // Charging: hold still while the lens brightens, then fire if the target is still in sight.
            this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
            if (--this.chargeTicks == 0) {
                if (sees) {
                    this.shoot(target);
                }
                this.shotCooldown = SHOT_COOLDOWN;
            }
            return;
        }
        this.hoverNear(target, 5.0, 0.7);
        if (this.shotCooldown <= 0 && sees && this.distanceToSqr(target) < 18.0 * 18.0) {
            this.chargeTicks = CHARGE_TICKS;
            this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
            this.playSound(ModSounds.SECURITY_DRONE_CHARGE.get(), 0.8F, 1.0F);
        }
    }

    /** Fires one pulse at the target's chest. */
    public void shoot(LivingEntity target) {
        EnergyPulse pulse = new EnergyPulse(this.level(), this);
        Vec3 from = new Vec3(this.getX(), this.getY(0.2), this.getZ());
        pulse.setPos(from);
        Vec3 aim = target.getEyePosition().subtract(0, 0.4, 0).subtract(from);
        pulse.shoot(aim.x, aim.y, aim.z, 0.7F, 1.5F);
        this.level().addFreshEntity(pulse);
        this.playSound(ModSounds.SECURITY_DRONE_SHOOT.get(), 1.0F, 1.0F + (this.random.nextFloat() - 0.5F) * 0.2F);
    }

    private void toSearch(@Nullable Vec3 where) {
        this.setTarget(null);
        this.chargeTicks = 0;
        this.lastSeen = where;
        this.searchTicks = SEARCH_TICKS;
        this.setState(STATE_SEARCH);
    }

    private void search(ServerLevel level) {
        Player intruder = intruder(level);
        if (intruder != null) {
            // Back inside the zone during the search: straight to the attack, no second warning.
            this.setTarget(intruder);
            this.setState(STATE_ATTACK);
            this.lostTicks = 0;
            return;
        }
        if (--this.searchTicks <= 0 || this.lastSeen == null) {
            this.lastSeen = null;
            this.patrolTarget = Vec3.atCenterOf(home()).add(0, 1.5, 0);
            this.setState(STATE_PATROL);
            return;
        }
        double a = this.tickCount * 0.08;
        Vec3 c = this.lastSeen;
        if (!withinChase(c)) {
            Vec3 h = Vec3.atCenterOf(home());
            c = h.add(c.subtract(h).normalize().scale(RevivalConfig.SECURITY_DRONE_CHASE_RANGE.get() - 2));
        }
        this.getMoveControl().setWantedPosition(c.x + Math.cos(a) * 3.0, c.y + 3.0, c.z + Math.sin(a) * 3.0, 0.6);
        this.setYRot(this.getYRot() + 8.0F);
    }

    /** Keeps about {@code distance} blocks from the target, 2 to 4 blocks above it (reachable), sidestepping a little. */
    private void hoverNear(LivingEntity target, double distance, double speed) {
        Vec3 away = this.position().subtract(target.position()).multiply(1, 0, 1);
        if (away.lengthSqr() < 0.01) {
            away = new Vec3(1, 0, 0);
        }
        away = away.normalize();
        Vec3 side = new Vec3(-away.z, 0, away.x).scale(Mth.sin(this.tickCount * 0.05F) * 1.5);
        Vec3 wanted = target.position().add(away.scale(distance)).add(side);
        double y = target.getY() + 2.0 + (1.0 + Mth.sin(this.tickCount * 0.07F)) ;
        this.getMoveControl().setWantedPosition(wanted.x, y, wanted.z, speed);
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (this.level().isClientSide()) {
            this.chargeO = this.charge;
            this.charge = Mth.approach(this.charge, this.charging() ? 1.0F : 0.0F, this.charging() ? 1.0F / CHARGE_TICKS : 0.2F);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.shotAnimation.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public AnimationState actionA() {
        return this.shotAnimation;
    }

    /** Lens brightness while charging a shot, 0 to 1. */
    @Override
    public float stance(float partialTick) {
        return Mth.lerp(partialTick, this.chargeO, this.charge);
    }

    /** Light band colour: patrol, alert, attack, search. */
    @Override
    public int phase() {
        return this.state();
    }

    public void markFromStructure() {
        this.fromStructure = true;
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
        output.putBoolean("FromStructure", this.fromStructure);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        var x = input.getInt("HomeX");
        if (x.isPresent()) {
            this.home = new BlockPos(x.get(), input.getIntOr("HomeY", 0), input.getIntOr("HomeZ", 0));
        }
        this.fromStructure = input.getBooleanOr("FromStructure", false);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SECURITY_DRONE.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SECURITY_DRONE.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SECURITY_DRONE.death().get();
    }
}
