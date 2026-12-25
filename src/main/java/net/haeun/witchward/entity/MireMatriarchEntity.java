package net.haeun.witchward.entity;

import java.util.List;

import net.haeun.witchward.guide.GuideTask;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 늪지 보스 수렁의 대모입니다.
 * 1페이즈는 독 웅덩이와 수령 소환, 2페이즈는 속박 덩굴 장판과 흡혈 파동을 더합니다.
 */
public class MireMatriarchEntity extends BiomeBossEntity {
	private static final int POOL_COLOR = 0x7DFF6B;

	/**
	 * 수렁의 대모를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public MireMatriarchEntity(EntityType<? extends MireMatriarchEntity> type, World world) {
		super(type, world, BossBar.Color.GREEN);
	}

	/**
	 * 수렁의 대모 능력치를 만듭니다.
	 *
	 * @return 체력 420
	 */
	public static DefaultAttributeContainer.Builder createMatriarchAttributes() {
		return createBossAttributes(
				BiomeBossRules.MATRIARCH_HEALTH, BiomeBossRules.MATRIARCH_DAMAGE, BiomeBossRules.MATRIARCH_ARMOR, BiomeBossRules.MATRIARCH_SPEED
		);
	}

	@Override
	protected void tickAbilities(ServerWorld world, int ticks) {
		if (ready(ticks, BiomeBossRules.POISON_POOL_TICKS)) {
			spillPoison(world);
		}
		if (ready(ticks, BiomeBossRules.SPIRIT_TICKS)) {
			callSpirits(world);
		}
		if (!isPhaseTwo()) {
			return;
		}
		if (MidBossRules.isAbilityTick(ticks, BiomeBossRules.VINE_TICKS)) {
			growVines(world);
		}
		if (MidBossRules.isAbilityTick(ticks, BiomeBossRules.DRAIN_TICKS)) {
			drainWave(world);
		}
	}

	/**
	 * 플레이어 발밑과 주변에 독 웅덩이를 만듭니다.
	 *
	 * @param world 서버 월드
	 */
	private void spillPoison(ServerWorld world) {
		for (ServerPlayerEntity player : playersWithin(world, 24.0D)) {
			spawnPool(world, player.getX(), player.getY(), player.getZ());
			double angle = this.random.nextDouble() * Math.PI * 2.0D;
			spawnPool(world, player.getX() + Math.cos(angle) * 4.0D, player.getY(), player.getZ() + Math.sin(angle) * 4.0D);
		}
		playSound(SoundEvents.ENTITY_WITCH_THROW, 1.4F, 0.6F);
	}

	private void spawnPool(ServerWorld world, double x, double y, double z) {
		AreaEffectCloudEntity pool = new AreaEffectCloudEntity(world, x, y, z);
		pool.setOwner(this);
		pool.setRadius(isPhaseTwo() ? 3.2F : 2.6F);
		pool.setWaitTime(20);
		pool.setDuration(isPhaseTwo() ? 200 : 150);
		pool.setColor(POOL_COLOR);
		pool.addEffect(new StatusEffectInstance(StatusEffects.POISON, 80, isPhaseTwo() ? 1 : 0));
		world.spawnEntity(pool);
	}

	/**
	 * 늪의 물에서 수령을 불러냅니다. 최대 4마리까지만 유지합니다.
	 *
	 * @param world 서버 월드
	 */
	private void callSpirits(ServerWorld world) {
		int room = Math.min(2, BiomeBossRules.SPIRIT_LIMIT - minionCount(world));
		for (int i = 0; i < room; i++) {
			DrownedEntity spirit = EntityType.DROWNED.create(world);
			if (spirit == null) {
				return;
			}
			double side = i == 0 ? 2.2D : -2.2D;
			double yaw = Math.toRadians(getYaw());
			spirit.refreshPositionAndAngles(getX() + Math.cos(yaw) * side, getY() + 0.1D, getZ() + Math.sin(yaw) * side, getYaw(), 0.0F);
			spirit.initialize(world, world.getLocalDifficulty(spirit.getBlockPos()), SpawnReason.MOB_SUMMONED, null, null);
			EntityAttributeInstance health = spirit.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
			if (health != null) {
				health.setBaseValue(16.0D);
				spirit.setHealth(spirit.getMaxHealth());
			}
			spirit.setCustomName(Text.translatable("entity.witch_ward.mire_spirit").formatted(Formatting.DARK_AQUA));
			// 낮에도 햇빛에 타지 않게 합니다.
			spirit.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, StatusEffectInstance.INFINITE, 0, true, false));
			joinAsMinion(world, spirit);
			world.spawnParticles(ParticleTypes.SPLASH, spirit.getX(), spirit.getY() + 0.5D, spirit.getZ(), 30, 0.4D, 0.6D, 0.4D, 0.1D);
		}
		if (room > 0) {
			playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT, 1.5F, 0.7F);
		}
	}

	private void growVines(ServerWorld world) {
		for (ServerPlayerEntity player : playersWithin(world, 24.0D)) {
			addHazard(new GroundHazard(GroundHazard.Kind.VINES, player.getPos()));
		}
	}

	/**
	 * 주변 플레이어의 생명력을 빨아들여 회복합니다.
	 *
	 * @param world 서버 월드
	 */
	private void drainWave(ServerWorld world) {
		for (double radius = 3.0D; radius <= BiomeBossRules.DRAIN_RADIUS; radius += 3.0D) {
			spawnRing(world, ParticleTypes.SCULK_SOUL, getX(), getY() + 0.4D, getZ(), radius);
		}
		playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, 1.6F, 0.6F);
		List<ServerPlayerEntity> players = playersWithin(world, BiomeBossRules.DRAIN_RADIUS);
		for (ServerPlayerEntity player : players) {
			if (!strike(player, world.getDamageSources().indirectMagic(this, this), BiomeBossRules.DRAIN_DAMAGE)) {
				continue;
			}
			heal(BiomeBossRules.DRAIN_HEAL);
			Vec3d step = getPos().add(0.0D, 1.8D, 0.0D).subtract(player.getEyePos()).multiply(0.1D);
			for (int i = 0; i < 10; i++) {
				Vec3d point = player.getEyePos().add(step.multiply(i));
				world.spawnParticles(ParticleTypes.DAMAGE_INDICATOR, point.x, point.y, point.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
			}
		}
	}

	@Override
	public boolean canHaveStatusEffect(StatusEffectInstance effect) {
		return effect.getEffectType() != StatusEffects.POISON && super.canHaveStatusEffect(effect);
	}

	@Override
	public boolean canBreatheInWater() {
		return true;
	}

	@Override
	protected ParticleEffect phaseParticle() {
		return ParticleTypes.SPORE_BLOSSOM_AIR;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_WITCH_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 0.6F;
	}

	@Override
	protected GuideTask guideTask() {
		return GuideTask.SLAY_MATRIARCH;
	}
}
