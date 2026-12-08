package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.SpawnRules;
import com.crazyalloy.revival.entity.VariantMob;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Aero Fish (1.0.0, Aero Gardens): the small bright fish of the Aerial Shoals, swimming through the sky in groups.
 * Four variants ({@link #variant}): yellow, blue with white stripes, orange with a white band, white with blue spots.
 * <p>
 * Shoal (revival design, light on the server: no path finding, one cheap steering step per tick): the fish with the
 * lowest id in a group of nearby fish leads. The leader cruises toward a waypoint, often over water it has seen ("their
 * routes lead to water"), and climbs over anything in its way; the others keep a place round it that depends on their
 * id, so the group holds its shape and turns in wide curves. A player rushing at them (sprinting or fast within
 * {@link #SCARE_RADIUS} blocks) or an Aero Dolphin passing through scatters the group for a moment, then it gathers
 * again. Natural spawning is capped ({@link RevivalConfig#AERO_SHOAL_CAP} fish within 48 blocks).
 * Outside the Aero Gardens they can only swim in water.
 */
public class AeroFish extends PathfinderMob implements VariantMob {
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(AeroFish.class, EntityDataSerializers.INT);
    public static final int VARIANTS = 4;
    public static final double SCARE_RADIUS = 4.5;
    private final boolean sky;
    private @Nullable AeroFish leader;
    private @Nullable Vec3 waypoint;
    private @Nullable BlockPos knownWater;
    private int scatterTicks;
    private Vec3 scatterDir = Vec3.ZERO;

    public AeroFish(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.sky = AeroGardens.isAero(level);
        this.setNoGravity(this.sky);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 3.0).add(Attributes.MOVEMENT_SPEED, 0.5);
    }

    public static boolean checkSpawnRules(EntityType<AeroFish> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        if (!SpawnRules.chance(reason, random, RevivalConfig.AERO_FISH_SPAWN_CHANCE)) {
            return false;
        }
        if (EntitySpawnReason.isSpawner(reason) || reason == EntitySpawnReason.SPAWN_ITEM_USE || reason == EntitySpawnReason.COMMAND) {
            return true;
        }
        int nearby = level.getEntitiesOfClass(AeroFish.class, new AABB(pos).inflate(48.0)).size();
        return nearby < RevivalConfig.AERO_SHOAL_CAP.get() && (level.getBlockState(pos).isAir() || level.getFluidState(pos).isSource());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, 0);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        // One colour per group: the first fish of a spawn group picks it, the rest copy it.
        if (data instanceof Group group) {
            this.setVariant(group.variant);
        } else {
            this.setVariant(this.random.nextInt(VARIANTS));
            data = new Group(this.variant());
        }
        if (this.sky) {
            this.setPos(this.getX(), this.getY() + 3 + this.random.nextInt(6), this.getZ());
        }
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    private record Group(int variant) implements SpawnGroupData {}

    public int variant() {
        return this.entityData.get(DATA_VARIANT);
    }

    public void setVariant(int v) {
        this.entityData.set(DATA_VARIANT, Math.floorMod(v, VARIANTS));
    }

    @Override
    public int textureVariant() {
        return this.variant();
    }

    public boolean scattering() {
        return this.scatterTicks > 0;
    }

    public @Nullable AeroFish leader() {
        return this.leader;
    }

    // ============================================================ the shoal
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        boolean free = this.sky || this.isInWater();
        if (!free) {
            if (this.onGround() && this.random.nextInt(12) == 0) {
                this.setDeltaMovement(this.getDeltaMovement().add((this.random.nextFloat() - 0.5) * 0.3, 0.3, (this.random.nextFloat() - 0.5) * 0.3));
            }
            return;
        }
        if (this.tickCount % 20 == (this.getId() & 15)) {
            this.findLeader(level);
            this.lookForWater(level);
        }
        this.checkScare(level);
        Vec3 desired;
        double speed;
        if (this.scatterTicks > 0) {
            this.scatterTicks--;
            desired = this.scatterDir;
            speed = 0.32;
        } else if (this.leader == null || this.leader == this) {
            desired = this.leaderHeading(level);
            speed = 0.16;
        } else {
            Vec3 slot = this.leader.position().add(this.slotOffset());
            Vec3 toSlot = slot.subtract(this.position());
            double d = toSlot.length();
            desired = d < 0.01 ? this.leader.getDeltaMovement() : toSlot.scale(1.0 / d);
            speed = Mth.clamp(0.08 + d * 0.06, 0.08, 0.3);
        }
        desired = this.avoid(level, desired);
        Vec3 v = this.getDeltaMovement();
        Vec3 target = desired.scale(speed);
        if (!this.sky) {
            // In water outside the gardens: never leave it on purpose.
            BlockPos ahead = BlockPos.containing(this.position().add(target.scale(4.0)));
            if (!level.getFluidState(ahead).isSource()) {
                target = new Vec3(-target.x, Math.min(0.0, target.y), -target.z);
            }
        }
        this.setDeltaMovement(v.add(target.subtract(v).scale(0.15)));
        Vec3 nv = this.getDeltaMovement();
        if (nv.horizontalDistanceSqr() > 1.0E-4) {
            float yaw = (float) (Mth.atan2(nv.z, nv.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 12.0F));
            this.yBodyRot = this.yHeadRot = this.getYRot();
        }
    }

    /** Where this fish keeps itself relative to the leader: a loose ball, about 1-2.5 blocks out. */
    private Vec3 slotOffset() {
        RandomSource r = RandomSource.create(this.getId() * 31L);
        return new Vec3((r.nextDouble() - 0.5) * 4.0, (r.nextDouble() - 0.5) * 1.6, (r.nextDouble() - 0.5) * 4.0);
    }

    private void findLeader(ServerLevel level) {
        List<AeroFish> group = level.getEntitiesOfClass(AeroFish.class, this.getBoundingBox().inflate(10.0), Entity::isAlive);
        AeroFish best = this;
        for (AeroFish f : group) {
            if (f.getId() < best.getId()) {
                best = f;
            }
        }
        this.leader = best;
    }

    private void lookForWater(ServerLevel level) {
        if (this.knownWater != null && this.random.nextInt(8) != 0) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            int x = this.getBlockX() + this.random.nextInt(49) - 24, z = this.getBlockZ() + this.random.nextInt(49) - 24;
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            BlockPos p = new BlockPos(x, top - 1, z);
            if (level.getFluidState(p).isSource()) {
                this.knownWater = p;
                return;
            }
        }
    }

    private Vec3 leaderHeading(ServerLevel level) {
        if (this.waypoint == null || this.waypoint.distanceToSqr(this.position()) < 4.0 || this.random.nextInt(400) == 0) {
            Vec3 base;
            if (this.knownWater != null && this.random.nextInt(5) < 2) {
                base = Vec3.atCenterOf(this.knownWater);
            } else {
                base = this.position().add(this.random.nextInt(41) - 20, 0, this.random.nextInt(41) - 20);
            }
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(base.x), Mth.floor(base.z));
            double y = this.sky ? ground + 2 + this.random.nextInt(12) : Math.min(base.y, ground - 1.5);
            this.waypoint = new Vec3(base.x, y, base.z);
        }
        Vec3 to = this.waypoint.subtract(this.position());
        return to.lengthSqr() < 1.0E-4 ? Vec3.ZERO : to.normalize();
    }

    /** Steers round blocks ahead: up and over first, otherwise to the side. */
    private Vec3 avoid(ServerLevel level, Vec3 dir) {
        if (dir.lengthSqr() < 1.0E-4) {
            return dir;
        }
        AABB ahead = this.getBoundingBox().move(dir.scale(1.5));
        if (level.noCollision(this, ahead)) {
            return dir;
        }
        Vec3 up = new Vec3(dir.x * 0.4, 0.9, dir.z * 0.4).normalize();
        if (level.noCollision(this, this.getBoundingBox().move(up.scale(1.5)))) {
            return up;
        }
        return new Vec3(-dir.z, 0.2, dir.x).normalize();
    }

    private void checkScare(ServerLevel level) {
        if (this.scatterTicks > 0 || this.tickCount % 4 != 0) {
            return;
        }
        AABB around = this.getBoundingBox().inflate(SCARE_RADIUS);
        for (Player p : level.getEntitiesOfClass(Player.class, around, pl -> !pl.isSpectator() && (pl.isSprinting() || pl.getKnownSpeed().lengthSqr() > 0.06))) {
            this.scatter(this.position().subtract(p.position()));
            return;
        }
        for (AeroDolphin d : level.getEntitiesOfClass(AeroDolphin.class, this.getBoundingBox().inflate(3.0), Entity::isAlive)) {
            this.scatter(this.position().subtract(d.position()));
            return;
        }
    }

    /** Darts away from {@code away} for a moment (the whole group does the same, each in its own direction). */
    public void scatter(Vec3 away) {
        Vec3 jitter = new Vec3(this.random.nextDouble() - 0.5, this.random.nextDouble() * 0.6, this.random.nextDouble() - 0.5);
        Vec3 dir = away.lengthSqr() < 1.0E-4 ? jitter : away.normalize().add(jitter);
        this.scatterDir = dir.normalize();
        this.scatterTicks = 20 + this.random.nextInt(15);
    }

    @Override
    public void travel(Vec3 input) {
        if (this.sky || this.isInWater()) {
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.96));
        } else {
            super.travel(input);
        }
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Variant", this.variant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariant(input.getIntOr("Variant", 0));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AeroSounds.AERO_FISH.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return AeroSounds.AERO_FISH.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AeroSounds.AERO_FISH.death().get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }
}
