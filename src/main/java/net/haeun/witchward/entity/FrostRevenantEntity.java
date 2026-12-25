package net.haeun.witchward.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * 설원에 나오는 방어형 정예 서리 망령입니다. 때리면 느려지고 얼어붙습니다.
 */
public class FrostRevenantEntity extends HostileEntity {
	/**
	 * 서리 망령을 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public FrostRevenantEntity(EntityType<? extends FrostRevenantEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 14;
	}

	/**
	 * 서리 망령 능력치를 만듭니다.
	 *
	 * @return 체력 44, 방어력 16
	 */
	public static DefaultAttributeContainer.Builder createRevenantAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, EliteMobRules.REVENANT_HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, EliteMobRules.REVENANT_DAMAGE)
				.add(EntityAttributes.GENERIC_ARMOR, EliteMobRules.REVENANT_ARMOR)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.5D)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, EliteMobRules.REVENANT_SPEED)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0D);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0D, false));
		this.goalSelector.add(7, new WanderAroundFarGoal(this, 0.8D));
		this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.add(8, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	public boolean tryAttack(Entity target) {
		if (!super.tryAttack(target)) {
			return false;
		}
		if (target instanceof LivingEntity living) {
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, EliteMobRules.REVENANT_SLOW_TICKS, 1), this);
			living.setFrozenTicks(Math.max(living.getFrozenTicks(), EliteMobRules.REVENANT_FREEZE_TICKS));
		}
		return true;
	}

	@Override
	public EntityGroup getGroup() {
		return EntityGroup.UNDEAD;
	}

	@Override
	public boolean canFreeze() {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_STRAY_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_STRAY_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_STRAY_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 0.7F;
	}
}
