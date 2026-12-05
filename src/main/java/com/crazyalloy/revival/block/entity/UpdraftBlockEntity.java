package com.crazyalloy.revival.block.entity;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.registry.ModBlockEntities;
import com.crazyalloy.revival.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The rising air over an Updraft Vent.
 * <p>
 * The column is {@link #RADIUS} blocks around the vent's centre and reaches {@link #height} blocks up, or less if a
 * solid block caps it. Inside it a creature, item or player rises gradually ({@link #RISE_SPEED} blocks per tick at
 * most), keeps its normal sideways control and takes no fall damage; at the top it hovers, so it can step off onto
 * the landing. Sneaking sinks slowly back down. Players are moved on their own client (their movement is theirs);
 * everything else on the server.
 * <p>
 * The column always shows: the vent's top is animated, and spiralling cloud particles rise from it (always-visible
 * particles, so they still appear with reduced particle settings), dense at the base and sparser higher up. A wind
 * sound plays near the base.
 */
public class UpdraftBlockEntity extends BlockEntity {
    public static final double RADIUS = 1.25;
    public static final double RISE_SPEED = 0.32;
    public static final int MAX_HEIGHT = 48;
    /** Height of the column; 0 = the config's default for crafted vents. */
    private int height;
    private int reach = -1;

    public UpdraftBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.UPDRAFT.get(), pos, state);
    }

    public void setHeight(int height) {
        this.height = Mth.clamp(height, 0, MAX_HEIGHT);
        this.reach = -1;
        this.setChanged();
    }

    public int configuredHeight() {
        return this.height > 0 ? this.height : RevivalConfig.UPDRAFT_CRAFTED_HEIGHT.get();
    }

    /** Blocks of open air the column really reaches (stops under the first solid block). */
    public int reach() {
        if (this.reach < 0 && this.level != null) {
            int h = this.configuredHeight();
            int r = 0;
            while (r < h) {
                BlockPos p = this.worldPosition.above(r + 1);
                if (!this.level.getBlockState(p).getCollisionShape(this.level, p).isEmpty()) {
                    break;
                }
                r++;
            }
            this.reach = r;
        }
        return Math.max(this.reach, 0);
    }

    /** The y the column lifts to: entities hover with their feet just under it. */
    public double topY() {
        return this.worldPosition.getY() + 1 + this.reach();
    }

    public AABB column() {
        double cx = this.worldPosition.getX() + 0.5, cz = this.worldPosition.getZ() + 0.5;
        return new AABB(cx - RADIUS, this.worldPosition.getY() + 1, cz - RADIUS, cx + RADIUS, this.topY() + 0.5, cz + RADIUS);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, UpdraftBlockEntity be) {
        if (!RevivalConfig.UPDRAFTS_ENABLED.get()) {
            return;
        }
        if ((level.getGameTime() + pos.asLong()) % 20 == 0) {
            be.reach = -1; // blocks may have been placed or broken in the column
        }
        if (be.reach() <= 0) {
            return;
        }
        double top = be.topY();
        for (Entity e : level.getEntities((Entity) null, be.column(), e -> !e.isSpectator() && !e.isPassenger() && !e.noPhysics
                && !(e instanceof com.crazyalloy.revival.entity.CloudDog))) { // the dog keeps its paws on the ground (it only points updrafts out)
            if (e instanceof Player p && p.getAbilities().flying) {
                continue;
            }
            if (level.isClientSide()) {
                if (e.isLocalInstanceAuthoritative()) {
                    lift(e, top); // the local player
                }
            } else if (e instanceof Player) {
                e.resetFallDistance(); // the server keeps its own fall distance for players
                if (e instanceof net.minecraft.server.level.ServerPlayer player && e.getY() > pos.getY() + 3) {
                    awardRide(player);
                }
            } else {
                lift(e, top);
            }
        }
        if (level.isClientSide()) {
            be.clientEffects(level, pos, top);
        }
    }

    private static void awardRide(net.minecraft.server.level.ServerPlayer player) {
        var adv = player.level().getServer().getAdvancements().get(com.crazyalloy.revival.CrazyAlloyRevival.id("riding_the_wind"));
        if (adv != null && !player.getAdvancements().getOrStartProgress(adv).isDone()) {
            player.getAdvancements().award(adv, "lifted");
        }
    }

    /** One tick of lift for one entity: rise toward the top, hover there, sink slowly while sneaking. */
    public static void lift(Entity e, double top) {
        Vec3 v = e.getDeltaMovement();
        double target;
        if (e.isShiftKeyDown()) {
            target = -0.12;
        } else if (e.getY() < top - 0.6) {
            target = RISE_SPEED;
        } else {
            target = 0.0; // hover just under the top
        }
        double vy = v.y + (target - v.y) * 0.25;
        if (target == 0.0) {
            vy = Math.max(vy, 0.0);
        }
        e.setDeltaMovement(v.x, vy, v.z);
        e.resetFallDistance();
        if (!e.level().isClientSide()) {
            e.hurtMarked = true;
        }
    }

    private void clientEffects(Level level, BlockPos pos, double top) {
        var random = level.getRandom();
        double cx = pos.getX() + 0.5, cz = pos.getZ() + 0.5;
        double t = level.getGameTime() * 0.3;
        double span = top - pos.getY() - 1;
        // Dense at the base.
        for (int i = 0; i < 2; i++) {
            double a = t + i * Math.PI + random.nextDouble() * 0.6;
            double r = 0.4 + random.nextDouble() * 0.8;
            level.addAlwaysVisibleParticle(ParticleTypes.CLOUD, true, cx + Math.cos(a) * r, pos.getY() + 1.1, cz + Math.sin(a) * r,
                    -Math.sin(a) * 0.05, 0.25, Math.cos(a) * 0.05);
        }
        // Sparser along the column, spiralling.
        if (random.nextInt(2) == 0) {
            double y = pos.getY() + 1 + random.nextDouble() * span;
            double a = t * 1.3 + y * 0.6;
            level.addAlwaysVisibleParticle(ParticleTypes.WHITE_SMOKE, true, cx + Math.cos(a) * 1.0, y, cz + Math.sin(a) * 1.0, 0.0, 0.18, 0.0);
        }
        if (random.nextInt(60) == 0) {
            level.playLocalSound(cx, pos.getY() + 1.5, cz, ModSounds.UPDRAFT_WIND.get(), SoundSource.AMBIENT, 0.6F, 0.9F + random.nextFloat() * 0.2F, false);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("Height", this.height);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.height = input.getIntOr("Height", 0);
        this.reach = -1;
    }

    /** The client needs the height to lift its player. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
