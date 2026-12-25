package net.haeun.witchward.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 네더, 산악, 사바나에 나오는 작고 빠른 원거리 몹 잿불 임프입니다.
 */
public class CinderImpEntity extends Monster implements RangedAttackMob {
	/**
	 * 잿불 임프를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public CinderImpEntity(EntityType<? extends CinderImpEntity> type, Level world) {
		super(type, world);
		this.xpReward = 6;
	}

	/**
	 * 잿불 임프 능력치를 만듭니다.
	 *
	 * @return 체력 14, 이동 속도 0.34
	 */
	public static AttributeSupplier.Builder createImpAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, EliteMobRules.IMP_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, EliteMobRules.IMP_DAMAGE)
				.add(Attributes.MOVEMENT_SPEED, EliteMobRules.IMP_SPEED)
				.add(Attributes.FOLLOW_RANGE, 24.0D);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.1D, EliteMobRules.IMP_SHOT_TICKS, EliteMobRules.IMP_RANGE));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.9D));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	/**
	 * 대상에게 작은 화염구를 던집니다.
	 *
	 * @param target 대상
	 * @param pullProgress 거리 비율
	 */
	@Override
	public void performRangedAttack(LivingEntity target, float pullProgress) {
		double x = getX();
		double y = getY(0.7D);
		double z = getZ();
		CinderBoltEntity bolt = new CinderBoltEntity(level(), this, target.getX() - x, target.getY(0.5D) - y, target.getZ() - z);
		bolt.setPos(x, y, z);
		level().addFreshEntity(bolt);
		playSound(SoundEvents.BLAZE_SHOOT, 0.7F, 1.6F);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (level().isClientSide && this.tickCount % 6 == 0) {
			level().addParticle(ParticleTypes.SMALL_FLAME, getRandomX(0.6D), getRandomY(), getRandomZ(0.6D), 0.0D, 0.02D, 0.0D);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.VEX_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.VEX_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.VEX_DEATH;
	}
}
