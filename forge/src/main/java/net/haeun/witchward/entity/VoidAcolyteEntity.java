package net.haeun.witchward.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.phys.Vec3;

/**
 * 어두운 숲과 이변에 나오는 공허의 시종입니다. 저주를 건 뒤 순간이동합니다.
 */
public class VoidAcolyteEntity extends Monster {
	private static final int BLINK_ATTEMPTS = 12;

	/**
	 * 공허의 시종을 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public VoidAcolyteEntity(EntityType<? extends VoidAcolyteEntity> type, Level world) {
		super(type, world);
		this.xpReward = 14;
	}

	/**
	 * 공허의 시종 능력치를 만듭니다.
	 *
	 * @return 체력 30, 공격력 5
	 */
	public static AttributeSupplier.Builder createAcolyteAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, EliteMobRules.ACOLYTE_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, EliteMobRules.ACOLYTE_DAMAGE)
				.add(Attributes.MOVEMENT_SPEED, EliteMobRules.ACOLYTE_SPEED)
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
	protected void customServerAiStep() {
		super.customServerAiStep();
		LivingEntity target = getTarget();
		if (target == null
				|| !(level() instanceof ServerLevel world)
				|| !MidBossRules.isAbilityTick(this.tickCount, EliteMobRules.ACOLYTE_HEX_TICKS)
				|| !MidBossRules.withinRadius(distanceToSqr(target), EliteMobRules.ACOLYTE_HEX_RANGE)
				|| !hasLineOfSight(target)) {
			return;
		}
		hex(world, target);
		blinkAround(world, target);
	}

	private void hex(ServerLevel world, LivingEntity target) {
		MobEffect[] curses = {MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.BLINDNESS, MobEffects.DIG_SLOWDOWN};
		target.addEffect(new MobEffectInstance(curses[this.random.nextInt(curses.length)], EliteMobRules.ACOLYTE_HEX_LENGTH, 0), this);
		Vec3 start = getEyePosition();
		Vec3 line = target.getEyePosition().subtract(start);
		for (int i = 0; i <= 12; i++) {
			Vec3 point = start.add(line.scale(i / 12.0D));
			world.sendParticles(ParticleTypes.WITCH, point.x, point.y, point.z, 2, 0.05D, 0.05D, 0.05D, 0.0D);
		}
		playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 0.8F);
	}

	/**
	 * 대상 주변의 디딜 수 있는 곳으로 순간이동합니다.
	 *
	 * @param world 서버 월드
	 * @param target 대상
	 */
	private void blinkAround(ServerLevel world, LivingEntity target) {
		double fromX = getX();
		double fromY = getY(0.5D);
		double fromZ = getZ();
		for (int i = 0; i < BLINK_ATTEMPTS; i++) {
			double angle = this.random.nextDouble() * Math.PI * 2.0D;
			double distance = 4.0D + this.random.nextDouble() * (EliteMobRules.ACOLYTE_BLINK_RANGE - 4.0D);
			double x = target.getX() + Math.cos(angle) * distance;
			double y = target.getY() + this.random.nextInt(5) - 1;
			double z = target.getZ() + Math.sin(angle) * distance;
			if (randomTeleport(x, y, z, false)) {
				world.sendParticles(ParticleTypes.REVERSE_PORTAL, fromX, fromY, fromZ, 30, 0.3D, 0.7D, 0.3D, 0.05D);
				world.sendParticles(ParticleTypes.PORTAL, getX(), getY(0.5D), getZ(), 30, 0.3D, 0.7D, 0.3D, 0.2D);
				playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 0.8F);
				return;
			}
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.EVOKER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.EVOKER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.EVOKER_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.7F;
	}
}
