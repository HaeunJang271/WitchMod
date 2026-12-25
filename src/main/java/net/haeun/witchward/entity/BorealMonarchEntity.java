package net.haeun.witchward.entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.haeun.witchward.guide.GuideTask;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 설원 보스 극야의 군주입니다.
 * 1페이즈는 고드름 일제 사격과 냉기 장판, 2페이즈는 눈보라 돌진과 얼음 방패를 더합니다.
 */
public class BorealMonarchEntity extends BiomeBossEntity {
	private final Set<UUID> dashHits = new HashSet<>();
	private Vec3d dashDirection = Vec3d.ZERO;
	private int dashWarmup;
	private int dashTicks;
	private int shieldTicks;

	/**
	 * 극야의 군주를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public BorealMonarchEntity(EntityType<? extends BorealMonarchEntity> type, World world) {
		super(type, world, BossBar.Color.BLUE);
	}

	/**
	 * 극야의 군주 능력치를 만듭니다.
	 *
	 * @return 체력 480
	 */
	public static DefaultAttributeContainer.Builder createMonarchAttributes() {
		return createBossAttributes(
				BiomeBossRules.MONARCH_HEALTH, BiomeBossRules.MONARCH_DAMAGE, BiomeBossRules.MONARCH_ARMOR, BiomeBossRules.MONARCH_SPEED
		);
	}

	@Override
	protected void tickAbilities(ServerWorld world, int ticks) {
		if (ready(ticks, BiomeBossRules.ICICLE_TICKS)) {
			fireIcicles(world);
		}
		if (ready(ticks, BiomeBossRules.FROST_FIELD_TICKS)) {
			for (ServerPlayerEntity player : playersWithin(world, 24.0D)) {
				addHazard(new GroundHazard(GroundHazard.Kind.FROST, player.getPos()));
			}
		}
		if (!isPhaseTwo()) {
			return;
		}
		if (MidBossRules.isAbilityTick(ticks, BiomeBossRules.DASH_TICKS)) {
			dashWarmup = BiomeBossRules.DASH_WARMUP;
			playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.4F, 1.3F);
		}
		// 2페이즈에 들어온 직후에 첫 방패를 켭니다.
		if (ticks == 20 || MidBossRules.isAbilityTick(ticks, BiomeBossRules.SHIELD_TICKS)) {
			raiseShield();
		}
	}

	@Override
	protected void tickOngoing(ServerWorld world) {
		if (shieldTicks > 0) {
			shieldTicks--;
			if (shieldTicks % 5 == 0) {
				spawnRing(world, ParticleTypes.SNOWFLAKE, getX(), getBodyY(0.3D + (shieldTicks % 20) * 0.02D), getZ(), 1.5D);
				spawnRing(world, ParticleTypes.END_ROD, getX(), getBodyY(0.6D), getZ(), 1.6D);
			}
			if (shieldTicks == 0) {
				playSound(SoundEvents.BLOCK_GLASS_BREAK, 1.5F, 0.7F);
			}
		}
		tickDash(world);
	}

	private void raiseShield() {
		shieldTicks = BiomeBossRules.SHIELD_LENGTH;
		playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, 2.0F, 0.6F);
	}

	/**
	 * 얼음 방패가 켜져 있는지 반환합니다.
	 *
	 * @return 켜져 있으면 true
	 */
	public boolean isShielded() {
		return shieldTicks > 0;
	}

	private void fireIcicles(ServerWorld world) {
		LivingEntity target = getTarget();
		if (target == null || !canSee(target)) {
			return;
		}
		int half = isPhaseTwo() ? 3 : 2;
		double x = getX();
		double y = getY() + 2.4D;
		double z = getZ();
		Vec3d aim = new Vec3d(target.getX() - x, target.getBodyY(0.5D) - y, target.getZ() - z);
		// 고드름은 중력으로 떨어지므로 거리에 비례해 살짝 위를 노립니다.
		aim = aim.add(0.0D, aim.horizontalLength() * 0.08D, 0.0D);
		for (int i = -half; i <= half; i++) {
			IcicleEntity icicle = new IcicleEntity(world, this);
			icicle.setPosition(x, y, z);
			Vec3d direction = aim.rotateY((float) Math.toRadians(i * 9.0D));
			icicle.setVelocity(direction.x, direction.y, direction.z, 1.6F, 1.0F);
			world.spawnEntity(icicle);
		}
		playSound(SoundEvents.ITEM_TRIDENT_THROW, 1.4F, 1.4F);
		playSound(SoundEvents.BLOCK_GLASS_BREAK, 0.8F, 1.6F);
	}

	private void tickDash(ServerWorld world) {
		if (dashWarmup > 0) {
			dashWarmup--;
			getNavigation().stop();
			world.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 0.3D, getZ(), 8, 0.8D, 0.1D, 0.8D, 0.05D);
			if (dashWarmup == 0) {
				startDash();
			}
			return;
		}
		if (dashTicks <= 0) {
			return;
		}
		dashTicks--;
		setVelocity(dashDirection.x, getVelocity().y, dashDirection.z);
		this.velocityModified = true;
		world.spawnParticles(ParticleTypes.SNOWFLAKE, getX(), getBodyY(0.5D), getZ(), 40, 0.9D, 1.2D, 0.9D, 0.05D);
		for (ServerPlayerEntity player : playersWithin(world, 6.0D)) {
			if (!getBoundingBox().expand(0.9D).intersects(player.getBoundingBox()) || !dashHits.add(player.getUuid())) {
				continue;
			}
			strike(player, world.getDamageSources().mobAttack(this), BiomeBossRules.DASH_DAMAGE);
			player.setFrozenTicks(Math.min(300, player.getFrozenTicks() + 120));
			pushAway(player, 1.4D, 0.55D);
		}
	}

	private void startDash() {
		LivingEntity target = getTarget();
		if (target == null) {
			return;
		}
		Vec3d toTarget = target.getPos().subtract(getPos()).multiply(1.0D, 0.0D, 1.0D);
		if (toTarget.lengthSquared() < 0.01D) {
			return;
		}
		dashDirection = toTarget.normalize().multiply(1.15D);
		dashTicks = BiomeBossRules.DASH_LENGTH;
		dashHits.clear();
		playSound(SoundEvents.ITEM_TRIDENT_RIPTIDE_3, 1.6F, 0.7F);
	}

	/**
	 * 얼음 방패가 켜진 동안 근접 피해를 줄이고 원거리와 화염 피해를 늘립니다.
	 *
	 * @param source 피해 원인
	 * @param amount 원래 피해
	 * @return 피해를 입었으면 true
	 */
	@Override
	public boolean damage(DamageSource source, float amount) {
		if (!isShielded() || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return super.damage(source, amount);
		}
		boolean fire = source.isIn(DamageTypeTags.IS_FIRE);
		boolean ranged = source.isIndirect() || source.isIn(DamageTypeTags.IS_PROJECTILE);
		if (!fire && !ranged) {
			playSound(SoundEvents.BLOCK_GLASS_HIT, 1.0F, 0.8F);
		}
		return super.damage(source, BiomeBossRules.shieldedDamage(amount, ranged, fire));
	}

	@Override
	public boolean canHaveStatusEffect(StatusEffectInstance effect) {
		return effect.getEffectType() != StatusEffects.SLOWNESS && super.canHaveStatusEffect(effect);
	}

	@Override
	public boolean canFreeze() {
		return false;
	}

	@Override
	protected ParticleEffect phaseParticle() {
		return ParticleTypes.SNOWFLAKE;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_STRAY_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_PLAYER_HURT_FREEZE;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_WITHER_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 0.55F;
	}

	@Override
	protected GuideTask guideTask() {
		return GuideTask.SLAY_MONARCH;
	}
}
