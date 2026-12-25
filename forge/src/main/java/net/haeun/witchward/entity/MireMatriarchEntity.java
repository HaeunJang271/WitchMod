package net.haeun.witchward.entity;

import java.util.List;

import net.haeun.witchward.guide.GuideTask;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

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
	public MireMatriarchEntity(EntityType<? extends MireMatriarchEntity> type, Level world) {
		super(type, world, BossEvent.BossBarColor.GREEN);
	}

	/**
	 * 수렁의 대모 능력치를 만듭니다.
	 *
	 * @return 체력 420
	 */
	public static AttributeSupplier.Builder createMatriarchAttributes() {
		return createBossAttributes(
				BiomeBossRules.MATRIARCH_HEALTH, BiomeBossRules.MATRIARCH_DAMAGE, BiomeBossRules.MATRIARCH_ARMOR, BiomeBossRules.MATRIARCH_SPEED
		);
	}

	@Override
	protected void tickAbilities(ServerLevel world, int ticks) {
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
	private void spillPoison(ServerLevel world) {
		for (ServerPlayer player : playersWithin(world, 24.0D)) {
			spawnPool(world, player.getX(), player.getY(), player.getZ());
			double angle = this.random.nextDouble() * Math.PI * 2.0D;
			spawnPool(world, player.getX() + Math.cos(angle) * 4.0D, player.getY(), player.getZ() + Math.sin(angle) * 4.0D);
		}
		playSound(SoundEvents.WITCH_THROW, 1.4F, 0.6F);
	}

	private void spawnPool(ServerLevel world, double x, double y, double z) {
		AreaEffectCloud pool = new AreaEffectCloud(world, x, y, z);
		pool.setOwner(this);
		pool.setRadius(isPhaseTwo() ? 3.2F : 2.6F);
		pool.setWaitTime(20);
		pool.setDuration(isPhaseTwo() ? 200 : 150);
		pool.setFixedColor(POOL_COLOR);
		pool.addEffect(new MobEffectInstance(MobEffects.POISON, 80, isPhaseTwo() ? 1 : 0));
		world.addFreshEntity(pool);
	}

	/**
	 * 늪의 물에서 수령을 불러냅니다. 최대 4마리까지만 유지합니다.
	 *
	 * @param world 서버 월드
	 */
	private void callSpirits(ServerLevel world) {
		int room = Math.min(2, BiomeBossRules.SPIRIT_LIMIT - minionCount(world));
		for (int i = 0; i < room; i++) {
			Drowned spirit = EntityType.DROWNED.create(world);
			if (spirit == null) {
				return;
			}
			double side = i == 0 ? 2.2D : -2.2D;
			double yaw = Math.toRadians(getYRot());
			spirit.moveTo(getX() + Math.cos(yaw) * side, getY() + 0.1D, getZ() + Math.sin(yaw) * side, getYRot(), 0.0F);
			spirit.finalizeSpawn(world, world.getCurrentDifficultyAt(spirit.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
			AttributeInstance health = spirit.getAttribute(Attributes.MAX_HEALTH);
			if (health != null) {
				health.setBaseValue(16.0D);
				spirit.setHealth(spirit.getMaxHealth());
			}
			spirit.setCustomName(Component.translatable("entity.witch_ward.mire_spirit").withStyle(ChatFormatting.DARK_AQUA));
			// 낮에도 햇빛에 타지 않게 합니다.
			spirit.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, true, false));
			joinAsMinion(world, spirit);
			world.sendParticles(ParticleTypes.SPLASH, spirit.getX(), spirit.getY() + 0.5D, spirit.getZ(), 30, 0.4D, 0.6D, 0.4D, 0.1D);
		}
		if (room > 0) {
			playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 1.5F, 0.7F);
		}
	}

	private void growVines(ServerLevel world) {
		for (ServerPlayer player : playersWithin(world, 24.0D)) {
			addHazard(new GroundHazard(GroundHazard.Kind.VINES, player.position()));
		}
	}

	/**
	 * 주변 플레이어의 생명력을 빨아들여 회복합니다.
	 *
	 * @param world 서버 월드
	 */
	private void drainWave(ServerLevel world) {
		for (double radius = 3.0D; radius <= BiomeBossRules.DRAIN_RADIUS; radius += 3.0D) {
			spawnRing(world, ParticleTypes.SCULK_SOUL, getX(), getY() + 0.4D, getZ(), radius);
		}
		playSound(SoundEvents.EVOKER_CAST_SPELL, 1.6F, 0.6F);
		List<ServerPlayer> players = playersWithin(world, BiomeBossRules.DRAIN_RADIUS);
		for (ServerPlayer player : players) {
			if (!strike(player, world.damageSources().indirectMagic(this, this), BiomeBossRules.DRAIN_DAMAGE)) {
				continue;
			}
			heal(BiomeBossRules.DRAIN_HEAL);
			Vec3 step = position().add(0.0D, 1.8D, 0.0D).subtract(player.getEyePosition()).scale(0.1D);
			for (int i = 0; i < 10; i++) {
				Vec3 point = player.getEyePosition().add(step.scale(i));
				world.sendParticles(ParticleTypes.DAMAGE_INDICATOR, point.x, point.y, point.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
			}
		}
	}

	@Override
	public boolean canBeAffected(MobEffectInstance effect) {
		return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	protected ParticleOptions phaseParticle() {
		return ParticleTypes.SPORE_BLOSSOM_AIR;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.WITCH_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.RAVAGER_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.6F;
	}

	@Override
	protected GuideTask guideTask() {
		return GuideTask.SLAY_MATRIARCH;
	}
}
