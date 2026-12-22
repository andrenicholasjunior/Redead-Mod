package net.andre.redead.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import net.andre.redead.sound.ReDeadSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ReDeadEntity extends Monster implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin()
            .thenLoop("animation.redead.standing.idle");
    private static final RawAnimation RESTING = RawAnimation.begin()
            .thenLoop("animation.redead.resting");
    private static final RawAnimation WALKING = RawAnimation.begin()
            .thenLoop("animation.redead.walking");
    private static final RawAnimation ATTACK = RawAnimation.begin()
            .thenPlay("animation.redead.attack");
    private static final RawAnimation DEATH = RawAnimation.begin()
            .thenPlay("animation.redead.death");
    private static final RawAnimation GRAB = RawAnimation.begin()
            .thenLoop("animation.redead.riding");

    private static final int GRAB_DURATION_TICKS = 30 * 20;
    private static final int GRAB_COOLDOWN_TICKS = 80;

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int screamCooldown;
    private int screamTicks;
    private int grabTicks;
    private int grabCooldown;
    private double grabX;
    private double grabY;
    private double grabZ;

    public ReDeadEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.20D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.20D, true));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.16D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            return;
        }

        if (this.screamCooldown > 0) {
            this.screamCooldown--;
        }
        if (this.screamTicks > 0) {
            this.screamTicks--;
            if (this.screamTicks == 0) {
                this.setAggressive(false);
            }
        }

        if (this.grabCooldown > 0) {
            this.grabCooldown--;
        }

        if (this.grabTicks > 0) {
            this.tickGrab();
            return;
        }

        LivingEntity target = this.getTarget();
        if (target instanceof Player player && this.grabCooldown == 0
                && player.isAlive() && !player.isSpectator()
                && this.distanceToSqr(player) <= 9.0D) {
            this.startGrab(player);
            return;
        }

        if (target instanceof Player && this.distanceToSqr(target) <= 36.0D && this.screamCooldown == 0) {
            this.screamCooldown = 100;
            this.screamTicks = 12;
            this.setAggressive(true);
            this.playSound(ReDeadSounds.SCREAM, 1.0F, 0.9F);
        }
    }

    private void startGrab(Player player) {
        this.grabTicks = GRAB_DURATION_TICKS;
        this.grabX = player.getX();
        this.grabY = player.getY();
        this.grabZ = player.getZ();
        this.setAggressive(false);
        this.getNavigation().stop();
        this.playSound(ReDeadSounds.HUMP, 1.0F, 1.0F);
        this.applyGrabEffects(player);
        this.lockVictim(player);
        this.attachTo(player);
    }

    private void tickGrab() {
        LivingEntity target = this.getTarget();
        if (!(target instanceof Player player) || !player.isAlive() || player.isSpectator()
                || player.isRemoved() || this.isDeadOrDying()
                || this.distanceToSqr(player) > 36.0D) {
            this.stopGrab();
            return;
        }

        this.grabTicks--;
        if (this.grabTicks <= 0) {
            this.stopGrab();
            return;
        }

        this.getNavigation().stop();
        this.lockVictim(player);
        this.attachTo(player);

        if (this.grabTicks % 20 == 0) {
            this.applyGrabEffects(player);
        }
    }

    private void lockVictim(Player player) {
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        player.teleportTo(this.grabX, this.grabY, this.grabZ);
    }

    private void attachTo(Player player) {
        double radians = Math.toRadians(player.getYRot());
        double x = player.getX() - Math.sin(radians) * 0.7D;
        double z = player.getZ() + Math.cos(radians) * 0.7D;
        this.setPos(x, player.getY(), z);
        this.setYRot(player.getYRot() + 180.0F);
        this.setXRot(0.0F);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
        this.setDeltaMovement(Vec3.ZERO);
        this.getLookControl().setLookAt(player, 30.0F, 30.0F);
    }

    private void applyGrabEffects(Player player) {
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 4, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 60, 4, false, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1, false, false, true));
    }

    private void stopGrab() {
        this.grabTicks = 0;
        this.grabCooldown = GRAB_COOLDOWN_TICKS;
        LivingEntity target = this.getTarget();
        if (target instanceof Player player) {
            player.setDeltaMovement(Vec3.ZERO);
        }
        this.setAggressive(false);
        this.setTarget(null);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ReDeadSounds.MOAN;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ReDeadSounds.HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReDeadSounds.DIE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<ReDeadEntity>("redead_main", 0, state -> {
            ReDeadEntity entity = state.animatable();
            if (entity.isDeadOrDying()) {
                return state.setAndContinue(DEATH);
            }
            if (entity.grabTicks > 0) {
                return state.setAndContinue(GRAB);
            }
            if (entity.isAggressive()) {
                return state.setAndContinue(ATTACK);
            }
            if (entity.getDeltaMovement().horizontalDistanceSqr() > 0.0004D) {
                return state.setAndContinue(WALKING);
            }
            if (entity.getTarget() == null) {
                return state.setAndContinue(RESTING);
            }
            return state.setAndContinue(IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
