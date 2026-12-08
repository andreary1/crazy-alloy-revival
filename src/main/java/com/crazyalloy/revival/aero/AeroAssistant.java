package com.crazyalloy.revival.aero;

import com.crazyalloy.revival.entity.AnimatedMob;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Digital Assistant (1.0.0, Aero Gardens): a small floating helper of light, a white sphere with a cyan face screen
 * and a turning ring, that waits at Arrival Plazas and tends the Glass Gardens. It stays within {@link #RANGE} blocks
 * of its post. When a player comes near it drifts over to them and then toward something they can use (the terminal,
 * the fountain, the way out, a plant), with a little wave of its ring; using it gives a short tip that fits where it
 * is (revival design: gestures and one-line hints instead of a long tutorial). It is a hologram: nothing hurts it.
 */
public class AeroAssistant extends PathfinderMob implements AnimatedMob {
    public static final int RANGE = 8;
    public static final int TIPS = 4;
    private final AnimationState wave = new AnimationState();
    private @Nullable BlockPos home;
    private int tip;

    public AeroAssistant(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
        this.setInvulnerable(true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.3);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        return nav;
    }

    public void setHome(BlockPos pos) {
        this.home = pos;
    }

    public @Nullable BlockPos home() {
        return this.home;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new GuideGoal());
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(3, new HoverGoal());
    }

    /** True if the assistant stands in a Glass Garden (it gives garden tips there, plaza tips elsewhere). */
    private boolean inGarden() {
        BlockPos p = this.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-5, -3, -5), p.offset(5, 2, 5))) {
            if (this.level().getBlockState(q).getBlock() instanceof IrrigationUnitBlock) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide()) {
            String topic = this.inGarden() ? "garden" : "plaza";
            player.sendSystemMessage(Component.translatable("message.crazyalloy_revival.aero_assistant." + topic + "." + this.tip));
            this.tip = (this.tip + 1) % TIPS;
            this.level().broadcastEntityEvent(this, EVENT_ACTION_A);
            this.playSound(AeroSounds.AERO_ASSISTANT.ambient().get(), 0.8F, 1.3F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_ACTION_A) {
            this.wave.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) {
            this.home = this.blockPosition();
        }
    }

    @Override
    public void travel(Vec3 input) {
        this.travelFlying(input, this.getSpeed());
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return !source.isCreativePlayer() || super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.home != null) {
            output.store("Home", BlockPos.CODEC, this.home);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.home = input.read("Home", BlockPos.CODEC).orElse(null);
    }

    @Override
    public AnimationState actionA() {
        return this.wave;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AeroSounds.AERO_ASSISTANT.ambient().get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return AeroSounds.AERO_ASSISTANT.hurt().get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AeroSounds.AERO_ASSISTANT.death().get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    /** A player nearby: float to them, then point the way (to a spot round the post) with a wave. */
    private class GuideGoal extends Goal {
        private @Nullable Player player;
        private int ticks;

        GuideGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (home == null || random.nextInt(40) != 0) {
                return false;
            }
            this.player = level().getNearestPlayer(AeroAssistant.this, 7.0);
            return this.player != null && !this.player.isSpectator() && this.player.blockPosition().closerThan(home, RANGE + 4);
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks > 0 && this.player != null && this.player.isAlive();
        }

        @Override
        public void start() {
            this.ticks = 120;
        }

        @Override
        public void tick() {
            this.ticks--;
            if (this.ticks > 60) {
                Vec3 to = this.player.getEyePosition().add(this.player.getLookAngle().multiply(1, 0, 1).scale(1.8));
                getMoveControl().setWantedPosition(to.x, this.player.getEyeY() - 0.3, to.z, 1.0);
            } else if (this.ticks == 60) {
                level().broadcastEntityEvent(AeroAssistant.this, EVENT_ACTION_A);
                BlockPos h = home;
                double a = random.nextDouble() * Math.PI * 2;
                getMoveControl().setWantedPosition(h.getX() + 0.5 + Math.cos(a) * 3, h.getY() + 1.5, h.getZ() + 0.5 + Math.sin(a) * 3, 0.8);
            }
        }
    }

    /** At rest: slow drifts round the post. */
    private class HoverGoal extends Goal {
        HoverGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return home != null && random.nextInt(60) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            double a = random.nextDouble() * Math.PI * 2;
            double r = random.nextDouble() * RANGE * 0.6;
            getMoveControl().setWantedPosition(home.getX() + 0.5 + Math.cos(a) * r, home.getY() + 0.8 + random.nextDouble() * 1.5,
                    home.getZ() + 0.5 + Math.sin(a) * r, 0.6);
        }
    }
}
