package net.haeun.witchward.brew;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyMobTags;
import net.haeun.witchward.ward.WardProtection;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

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
	public static void apply(World world, double x, double y, double z, LivingEntity attacker) {
		if (!(world instanceof ServerWorld serverWorld)) {
			return;
		}
		Box box = new Box(x, y, z, x, y, z).expand(PurifyingPotionRules.RADIUS);
		BlockPos origin = BlockPos.ofFloored(x, y, z);
		for (LivingEntity living : world.getEntitiesByClass(LivingEntity.class, box, entity -> true)) {
			if (!WardProtection.isInside(origin.getX(), origin.getY(), origin.getZ(), living.getX(), living.getY(), living.getZ(), PurifyingPotionRules.RADIUS)) {
				continue;
			}
			if (living instanceof PlayerEntity player) {
				cleansePlayer(player);
				continue;
			}
			boolean hostile = living instanceof Monster;
			if (PurifyingPotionRules.shouldAffectHostile(hostile, AnomalyMobTags.isAnomalyMob(living))) {
				affectHostile(living, attacker);
			}
		}
		serverWorld.spawnParticles(ParticleTypes.WITCH, x, y, z, 24, 0.8D, 0.4D, 0.8D, 0.02D);
		serverWorld.playSound(null, origin, SoundEvents.ENTITY_SPLASH_POTION_BREAK, SoundCategory.NEUTRAL, 1.0F, 1.1F);
		WitchWardMod.LOGGER.info("Purifying potion splashed at {}", origin);
	}

	private static void cleansePlayer(PlayerEntity player) {
		player.removeStatusEffect(StatusEffects.POISON);
		player.removeStatusEffect(StatusEffects.DARKNESS);
		player.removeStatusEffect(StatusEffects.WEAKNESS);
		player.removeStatusEffect(StatusEffects.WITHER);
		player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, PurifyingPotionRules.REGEN_TICKS, 0));
	}

	private static void affectHostile(LivingEntity living, LivingEntity attacker) {
		living.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, PurifyingPotionRules.GLOW_TICKS, 0));
		if (attacker == null) {
			living.damage(living.getDamageSources().magic(), PurifyingPotionRules.MAGIC_DAMAGE);
			return;
		}
		living.damage(living.getDamageSources().indirectMagic(attacker, attacker), PurifyingPotionRules.MAGIC_DAMAGE);
	}
}
