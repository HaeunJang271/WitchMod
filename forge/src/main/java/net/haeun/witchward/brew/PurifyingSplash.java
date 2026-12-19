package net.haeun.witchward.brew;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyMobTags;
import net.haeun.witchward.ward.WardProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 정화 포션이 깨진 자리의 범위 효과를 적용합니다.
 */
public final class PurifyingSplash {
	private PurifyingSplash() {
	}

	/**
	 * 반경 6블록 안의 대상에게 정화 효과를 적용합니다.
	 *
	 * @param world 월드
	 * @param x 충돌 X
	 * @param y 충돌 Y
	 * @param z 충돌 Z
	 * @param attacker 던진 존재
	 */
	public static void apply(Level world, double x, double y, double z, LivingEntity attacker) {
		if (!(world instanceof ServerLevel serverWorld)) {
			return;
		}
		AABB box = new AABB(x, y, z, x, y, z).inflate(PurifyingPotionRules.RADIUS);
		BlockPos origin = BlockPos.containing(x, y, z);
		for (LivingEntity living : world.getEntitiesOfClass(LivingEntity.class, box, entity -> true)) {
			if (!WardProtection.isInside(origin.getX(), origin.getY(), origin.getZ(), living.getX(), living.getY(), living.getZ(), PurifyingPotionRules.RADIUS)) {
				continue;
			}
			if (living instanceof Player player) {
				cleansePlayer(player);
				continue;
			}
			boolean hostile = living instanceof Enemy;
			if (PurifyingPotionRules.shouldAffectHostile(hostile, AnomalyMobTags.isAnomalyMob(living))) {
				affectHostile(living, attacker);
			}
		}
		serverWorld.sendParticles(ParticleTypes.WITCH, x, y, z, 24, 0.8D, 0.4D, 0.8D, 0.02D);
		serverWorld.playSound(null, origin, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, 1.1F);
		WitchWardMod.LOGGER.info("Purifying potion splashed at {}", origin);
	}

	private static void cleansePlayer(Player player) {
		player.removeEffect(MobEffects.POISON);
		player.removeEffect(MobEffects.DARKNESS);
		player.removeEffect(MobEffects.WEAKNESS);
		player.removeEffect(MobEffects.WITHER);
		player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, PurifyingPotionRules.REGEN_TICKS, 0));
	}

	private static void affectHostile(LivingEntity living, LivingEntity attacker) {
		living.addEffect(new MobEffectInstance(MobEffects.GLOWING, PurifyingPotionRules.GLOW_TICKS, 0));
		if (attacker == null) {
			living.hurt(living.damageSources().magic(), PurifyingPotionRules.MAGIC_DAMAGE);
			return;
		}
		living.hurt(living.damageSources().indirectMagic(attacker, attacker), PurifyingPotionRules.MAGIC_DAMAGE);
	}
}
