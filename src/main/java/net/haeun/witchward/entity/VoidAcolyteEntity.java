package net.haeun.witchward.entity;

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
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 어두운 숲과 이변에 나오는 공허의 시종입니다. 저주를 건 뒤 순간이동합니다.
 */
public class VoidAcolyteEntity extends HostileEntity {
	private static final int BLINK_ATTEMPTS = 12;

	/**
	 * 공허의 시종을 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public VoidAcolyteEntity(EntityType<? extends VoidAcolyteEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 14;
	}

	/**
	 * 공허의 시종 능력치를 만듭니다.
	 *
	 * @return 체력 30, 공격력 5
	 */
	public static DefaultAttributeContainer.Builder createAcolyteAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, EliteMobRules.ACOLYTE_HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, EliteMobRules.ACOLYTE_DAMAGE)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, EliteMobRules.ACOLYTE_SPEED)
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
	protected void mobTick() {
		super.mobTick();
		LivingEntity target = getTarget();
		if (target == null
				|| !(getWorld() instanceof ServerWorld world)
				|| !MidBossRules.isAbilityTick(this.age, EliteMobRules.ACOLYTE_HEX_TICKS)
				|| !MidBossRules.withinRadius(squaredDistanceTo(target), EliteMobRules.ACOLYTE_HEX_RANGE)
				|| !canSee(target)) {
			return;
		}
		hex(world, target);
		blinkAround(world, target);
	}

	private void hex(ServerWorld world, LivingEntity target) {
		StatusEffect[] curses = {StatusEffects.WEAKNESS, StatusEffects.SLOWNESS, StatusEffects.BLINDNESS, StatusEffects.MINING_FATIGUE};
		target.addStatusEffect(new StatusEffectInstance(curses[this.random.nextInt(curses.length)], EliteMobRules.ACOLYTE_HEX_LENGTH, 0), this);
		Vec3d start = getEyePos();
		Vec3d line = target.getEyePos().subtract(start);
		for (int i = 0; i <= 12; i++) {
			Vec3d point = start.add(line.multiply(i / 12.0D));
			world.spawnParticles(ParticleTypes.WITCH, point.x, point.y, point.z, 2, 0.05D, 0.05D, 0.05D, 0.0D);
		}
		playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, 1.0F, 0.8F);
	}

	/**
	 * 대상 주변의 디딜 수 있는 곳으로 순간이동합니다.
	 *
	 * @param world 서버 월드
	 * @param target 대상
	 */
	private void blinkAround(ServerWorld world, LivingEntity target) {
		double fromX = getX();
		double fromY = getBodyY(0.5D);
		double fromZ = getZ();
		for (int i = 0; i < BLINK_ATTEMPTS; i++) {
			double angle = this.random.nextDouble() * Math.PI * 2.0D;
			double distance = 4.0D + this.random.nextDouble() * (EliteMobRules.ACOLYTE_BLINK_RANGE - 4.0D);
			double x = target.getX() + Math.cos(angle) * distance;
			double y = target.getY() + this.random.nextInt(5) - 1;
			double z = target.getZ() + Math.sin(angle) * distance;
			if (teleport(x, y, z, false)) {
				world.spawnParticles(ParticleTypes.REVERSE_PORTAL, fromX, fromY, fromZ, 30, 0.3D, 0.7D, 0.3D, 0.05D);
				world.spawnParticles(ParticleTypes.PORTAL, getX(), getBodyY(0.5D), getZ(), 30, 0.3D, 0.7D, 0.3D, 0.2D);
				playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0F, 0.8F);
				return;
			}
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_EVOKER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_EVOKER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_EVOKER_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 0.7F;
	}
}
