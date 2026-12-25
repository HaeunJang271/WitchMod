package net.haeun.witchward.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 설원에 나오는 방어형 정예 서리 망령입니다. 때리면 느려지고 얼어붙습니다.
 */
public class FrostRevenantEntity extends Monster {
	/**
	 * 서리 망령을 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public FrostRevenantEntity(EntityType<? extends FrostRevenantEntity> type, Level world) {
		super(type, world);
		this.xpReward = 14;
	}

	/**
	 * 서리 망령 능력치를 만듭니다.
	 *
	 * @return 체력 44, 방어력 16
	 */
	public static AttributeSupplier.Builder createRevenantAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, EliteMobRules.REVENANT_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, EliteMobRules.REVENANT_DAMAGE)
				.add(Attributes.ARMOR, EliteMobRules.REVENANT_ARMOR)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
				.add(Attributes.MOVEMENT_SPEED, EliteMobRules.REVENANT_SPEED)
				.add(Attributes.FOLLOW_RANGE, 28.0D);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		if (!super.doHurtTarget(target)) {
			return false;
		}
		if (target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, EliteMobRules.REVENANT_SLOW_TICKS, 1), this);
			living.setTicksFrozen(Math.max(living.getTicksFrozen(), EliteMobRules.REVENANT_FREEZE_TICKS));
		}
		return true;
	}

	@Override
	public MobType getMobType() {
		return MobType.UNDEAD;
	}

	@Override
	public boolean canFreeze() {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.STRAY_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.STRAY_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.STRAY_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.7F;
	}
}
