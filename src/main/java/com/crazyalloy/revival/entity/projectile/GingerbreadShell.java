package com.crazyalloy.revival.entity.projectile;

import com.crazyalloy.revival.config.RevivalConfig;
import com.crazyalloy.revival.entity.classic.GingerbreadMinion;
import com.crazyalloy.revival.registry.ModEntities;
import com.crazyalloy.revival.registry.ModItems;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Gingerbread Cannon shot (1.0.0): a lump of gingerbread that deals a little damage and, where it lands (a block or a
 * creature), calls Gingerbread Minions for the player who fired it, in free spots next to the impact.
 */
public class GingerbreadShell extends CandyProjectile {
    public GingerbreadShell(EntityType<? extends GingerbreadShell> type, Level level) {
        super(type, level);
    }

    public GingerbreadShell(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.GINGERBREAD_SHELL.get(), owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.GINGERBREAD.get();
    }

    @Override
    protected float damage() {
        return 4.0F;
    }

    @Override
    protected SoundEvent impactSound() {
        return SoundEvents.PACKED_MUD_BREAK;
    }

    @Override
    protected void onHit(HitResult hit) {
        if (this.level() instanceof ServerLevel level && this.getOwner() instanceof LivingEntity owner) {
            Vec3 at = hit.getLocation();
            if (hit instanceof BlockHitResult block && block.getDirection() != Direction.UP) {
                at = at.add(Vec3.atLowerCornerOf(block.getDirection().getUnitVec3i()).scale(0.6));
            }
            summon(level, owner, at, RevivalConfig.GINGERBREAD_CANNON_MINIONS.get());
        }
        super.onHit(hit);
    }

    /** Calls up to {@code count} minions for {@code owner} near {@code at}; returns how many came. */
    public static int summon(ServerLevel level, LivingEntity owner, Vec3 at, int count) {
        EntityType<GingerbreadMinion> type = ModEntities.GINGERBREAD_MINION.get();
        int made = 0;
        BlockPos base = BlockPos.containing(at);
        for (int attempt = 0; attempt < 24 && made < count; attempt++) {
            BlockPos p = attempt == 0 ? base : base.offset(level.getRandom().nextInt(5) - 2, 0, level.getRandom().nextInt(5) - 2);
            BlockPos spot = freeSpot(level, type, p);
            if (spot == null) {
                continue;
            }
            GingerbreadMinion minion = type.create(level, EntitySpawnReason.MOB_SUMMONED);
            if (minion == null) {
                break;
            }
            minion.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
            minion.setOwner(owner);
            level.addFreshEntity(minion);
            made++;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()),
                    minion.getX(), minion.getY(0.5), minion.getZ(), 14, 0.3, 0.3, 0.3, 0.05);
            level.sendParticles(ParticleTypes.WHITE_ASH, minion.getX(), minion.getY(0.6), minion.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
        }
        if (made > 0) {
            level.playSound(null, BlockPos.containing(at), SoundEvents.PACKED_MUD_PLACE, owner.getSoundSource(), 1.0F, 1.3F);
            limit(level, owner);
        }
        return made;
    }

    /** A spot at or near {@code p} (up to 2 blocks up or down) where a minion stands on something and fits. */
    private static BlockPos freeSpot(ServerLevel level, EntityType<?> type, BlockPos p) {
        for (int dy : new int[] {0, 1, -1, 2, -2}) {
            BlockPos q = p.above(dy);
            if (level.getBlockState(q.below()).isFaceSturdy(level, q.below(), Direction.UP)
                    && level.noCollision(type.getSpawnAABB(q.getX() + 0.5, q.getY(), q.getZ() + 0.5))
                    && level.getFluidState(q).isEmpty()) {
                return q;
            }
        }
        return null;
    }

    /** Keeps the owner's minions under the configured limit: the oldest crumble first. */
    private static void limit(ServerLevel level, LivingEntity owner) {
        List<? extends GingerbreadMinion> mine = level.getEntities(EntityTypeTest.forClass(GingerbreadMinion.class),
                m -> owner.getUUID().equals(m.getOwnerUUID()));
        int max = RevivalConfig.GINGERBREAD_MINION_MAX.get();
        if (mine.size() > max) {
            mine.stream().sorted(Comparator.comparingInt(GingerbreadMinion::life).reversed()).limit(mine.size() - max)
                    .forEach(m -> m.crumble(level));
        }
    }

    @Override
    protected void onHitEntity(net.minecraft.world.phys.EntityHitResult hit) {
        Entity target = hit.getEntity();
        // It does not hurt its own side (the owner, or the owner's minions and pets).
        if (target == this.getOwner() || target instanceof GingerbreadMinion m && this.getOwner() != null && this.getOwner().getUUID().equals(m.getOwnerUUID())
                || target instanceof Player && target == this.getOwner()) {
            return;
        }
        super.onHitEntity(hit);
    }
}
