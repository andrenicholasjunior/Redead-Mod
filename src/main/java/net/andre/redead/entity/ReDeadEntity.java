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
import net.minecraft.world.level.Level;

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

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int screamCooldown;
    private int screamTicks;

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

        LivingEntity target = this.getTarget();
        if (target instanceof Player && this.distanceToSqr(target) <= 36.0D && this.screamCooldown == 0) {
            this.screamCooldown = 100;
            this.screamTicks = 12;
            this.setAggressive(true);
            this.playSound(ReDeadSounds.SCREAM, 1.0F, 0.9F);
        }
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
