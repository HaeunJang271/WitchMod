package net.haeun.witchward.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * 네더, 산악, 사바나에 나오는 작고 빠른 원거리 몹 잿불 임프입니다.
 */
public class CinderImpEntity extends HostileEntity implements RangedAttackMob {
	/**
	 * 잿불 임프를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public CinderImpEntity(EntityType<? extends CinderImpEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 6;
	}

	/**
	 * 잿불 임프 능력치를 만듭니다.
	 *
	 * @return 체력 14, 이동 속도 0.34
	 */
	public static DefaultAttributeContainer.Builder createImpAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, EliteMobRules.IMP_HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, EliteMobRules.IMP_DAMAGE)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, EliteMobRules.IMP_SPEED)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new ProjectileAttackGoal(this, 1.1D, EliteMobRules.IMP_SHOT_TICKS, EliteMobRules.IMP_RANGE));
		this.goalSelector.add(7, new WanderAroundFarGoal(this, 0.9D));
		this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.add(8, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	/**
	 * 대상에게 작은 화염구를 던집니다.
	 *
	 * @param target 대상
	 * @param pullProgress 거리 비율
	 */
	@Override
	public void attack(LivingEntity target, float pullProgress) {
		double x = getX();
		double y = getBodyY(0.7D);
		double z = getZ();
		CinderBoltEntity bolt = new CinderBoltEntity(getWorld(), this, target.getX() - x, target.getBodyY(0.5D) - y, target.getZ() - z);
		bolt.setPosition(x, y, z);
		getWorld().spawnEntity(bolt);
		playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 0.7F, 1.6F);
	}

	@Override
	public void tickMovement() {
		super.tickMovement();
		if (getWorld().isClient && this.age % 6 == 0) {
			getWorld().addParticle(ParticleTypes.SMALL_FLAME, getParticleX(0.6D), getRandomBodyY(), getParticleZ(0.6D), 0.0D, 0.02D, 0.0D);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_VEX_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_VEX_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_VEX_DEATH;
	}
}
