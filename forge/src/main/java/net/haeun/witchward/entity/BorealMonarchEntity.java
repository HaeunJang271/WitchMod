package net.haeun.witchward.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.haeun.witchward.guide.GuideTask;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 설원 보스 극야의 군주입니다.
 * 1페이즈는 고드름 일제 사격과 냉기 장판, 2페이즈는 눈보라 돌진과 얼음 방패를 더합니다.
 */
public class BorealMonarchEntity extends BiomeBossEntity {
	private final Set<UUID> dashHits = new HashSet<>();
	private Vec3 dashDirection = Vec3.ZERO;
	private int dashWarmup;
	private int dashTicks;
	private int shieldTicks;

	/**
	 * 극야의 군주를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public BorealMonarchEntity(EntityType<? extends BorealMonarchEntity> type, Level world) {
		super(type, world, BossEvent.BossBarColor.BLUE);
	}

	/**
	 * 극야의 군주 능력치를 만듭니다.
	 *
	 * @return 체력 480
	 */
	public static AttributeSupplier.Builder createMonarchAttributes() {
		return createBossAttributes(
				BiomeBossRules.MONARCH_HEALTH, BiomeBossRules.MONARCH_DAMAGE, BiomeBossRules.MONARCH_ARMOR, BiomeBossRules.MONARCH_SPEED
		);
	}

	@Override
	protected void tickAbilities(ServerLevel world, int ticks) {
		if (ready(ticks, BiomeBossRules.ICICLE_TICKS)) {
			fireIcicles(world);
		}
		if (ready(ticks, BiomeBossRules.FROST_FIELD_TICKS)) {
			for (ServerPlayer player : playersWithin(world, 24.0D)) {
				addHazard(new GroundHazard(GroundHazard.Kind.FROST, player.position()));
			}
		}
		if (!isPhaseTwo()) {
			return;
		}
		if (MidBossRules.isAbilityTick(ticks, BiomeBossRules.DASH_TICKS)) {
			dashWarmup = BiomeBossRules.DASH_WARMUP;
			playSound(SoundEvents.RAVAGER_ROAR, 1.4F, 1.3F);
		}
		// 2페이즈에 들어온 직후에 첫 방패를 켭니다.
		if (ticks == 20 || MidBossRules.isAbilityTick(ticks, BiomeBossRules.SHIELD_TICKS)) {
			raiseShield();
		}
	}

	@Override
	protected void tickOngoing(ServerLevel world) {
		if (shieldTicks > 0) {
			shieldTicks--;
			if (shieldTicks % 5 == 0) {
				spawnRing(world, ParticleTypes.SNOWFLAKE, getX(), getY(0.3D + (shieldTicks % 20) * 0.02D), getZ(), 1.5D);
				spawnRing(world, ParticleTypes.END_ROD, getX(), getY(0.6D), getZ(), 1.6D);
			}
			if (shieldTicks == 0) {
				playSound(SoundEvents.GLASS_BREAK, 1.5F, 0.7F);
			}
		}
		tickDash(world);
	}

	private void raiseShield() {
		shieldTicks = BiomeBossRules.SHIELD_LENGTH;
		playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.0F, 0.6F);
	}

	/**
	 * 얼음 방패가 켜져 있는지 반환합니다.
	 *
	 * @return 켜져 있으면 true
	 */
	public boolean isShielded() {
		return shieldTicks > 0;
	}

	private void fireIcicles(ServerLevel world) {
		LivingEntity target = getTarget();
		if (target == null || !hasLineOfSight(target)) {
			return;
		}
		int half = isPhaseTwo() ? 3 : 2;
		double x = getX();
		double y = getY() + 2.4D;
		double z = getZ();
		Vec3 aim = new Vec3(target.getX() - x, target.getY(0.5D) - y, target.getZ() - z);
		// 고드름은 중력으로 떨어지므로 거리에 비례해 살짝 위를 노립니다.
		aim = aim.add(0.0D, aim.horizontalDistance() * 0.08D, 0.0D);
		for (int i = -half; i <= half; i++) {
			IcicleEntity icicle = new IcicleEntity(world, this);
			icicle.setPos(x, y, z);
			Vec3 direction = aim.yRot((float) Math.toRadians(i * 9.0D));
			icicle.shoot(direction.x, direction.y, direction.z, 1.6F, 1.0F);
			world.addFreshEntity(icicle);
		}
		playSound(SoundEvents.TRIDENT_THROW, 1.4F, 1.4F);
		playSound(SoundEvents.GLASS_BREAK, 0.8F, 1.6F);
	}

	private void tickDash(ServerLevel world) {
		if (dashWarmup > 0) {
			dashWarmup--;
			getNavigation().stop();
			world.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.3D, getZ(), 8, 0.8D, 0.1D, 0.8D, 0.05D);
			if (dashWarmup == 0) {
				startDash();
			}
			return;
		}
		if (dashTicks <= 0) {
			return;
		}
		dashTicks--;
		setDeltaMovement(dashDirection.x, getDeltaMovement().y, dashDirection.z);
		this.hurtMarked = true;
		world.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(0.5D), getZ(), 40, 0.9D, 1.2D, 0.9D, 0.05D);
		for (ServerPlayer player : playersWithin(world, 6.0D)) {
			if (!getBoundingBox().inflate(0.9D).intersects(player.getBoundingBox()) || !dashHits.add(player.getUUID())) {
				continue;
			}
			strike(player, world.damageSources().mobAttack(this), BiomeBossRules.DASH_DAMAGE);
			player.setTicksFrozen(Math.min(300, player.getTicksFrozen() + 120));
			pushAway(player, 1.4D, 0.55D);
		}
	}

	private void startDash() {
		LivingEntity target = getTarget();
		if (target == null) {
			return;
		}
		Vec3 toTarget = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
		if (toTarget.lengthSqr() < 0.01D) {
			return;
		}
		dashDirection = toTarget.normalize().scale(1.15D);
		dashTicks = BiomeBossRules.DASH_LENGTH;
		dashHits.clear();
		playSound(SoundEvents.TRIDENT_RIPTIDE_3, 1.6F, 0.7F);
	}

	/**
	 * 얼음 방패가 켜진 동안 근접 피해를 줄이고 원거리와 화염 피해를 늘립니다.
	 *
	 * @param source 피해 원인
	 * @param amount 원래 피해
	 * @return 피해를 입었으면 true
	 */
	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (!isShielded() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return super.hurt(source, amount);
		}
		boolean fire = source.is(DamageTypeTags.IS_FIRE);
		boolean ranged = source.isIndirect() || source.is(DamageTypeTags.IS_PROJECTILE);
		if (!fire && !ranged) {
			playSound(SoundEvents.GLASS_HIT, 1.0F, 0.8F);
		}
		return super.hurt(source, BiomeBossRules.shieldedDamage(amount, ranged, fire));
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		return effect.getEffect() != MobEffects.MOVEMENT_SLOWDOWN && super.canBeAffected(effect);
	}

	@Override
	public boolean canFreeze() {
		return false;
	}

	@Override
	protected ParticleOptions phaseParticle() {
		return ParticleTypes.SNOWFLAKE;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.STRAY_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PLAYER_HURT_FREEZE;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WITHER_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.55F;
	}

	@Override
	protected GuideTask guideTask() {
		return GuideTask.SLAY_MONARCH;
	}
}
