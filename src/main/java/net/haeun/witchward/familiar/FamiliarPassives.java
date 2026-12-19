package net.haeun.witchward.familiar;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyManager;
import net.haeun.witchward.anomaly.AnomalyPhase;
import net.haeun.witchward.entity.FamiliarEntity;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

/**
 * 고양이와 부엉이 사역마의 패시브를 적용합니다.
 */
public final class FamiliarPassives {
	private FamiliarPassives() {
	}

	/**
	 * 서버 틱마다 종류별 패시브를 적용합니다.
	 *
	 * @param familiar 사역마
	 */
	public static void tick(FamiliarEntity familiar) {
		if (!(familiar.getWorld() instanceof ServerWorld world)) {
			return;
		}
		LivingEntity owner = familiar.getOwner();
		if (!(owner instanceof PlayerEntity player) || !player.isAlive()) {
			return;
		}
		if (familiar.isCat()) {
			tickCat(world, familiar, player);
		} else {
			tickOwl(world, familiar, player);
		}
	}

	private static void tickCat(ServerWorld world, FamiliarEntity familiar, PlayerEntity owner) {
		if (!FamiliarRules.withinRadius(familiar.squaredDistanceTo(owner), FamiliarRules.CAT_RADIUS)) {
			return;
		}
		refresh(owner, new StatusEffectInstance(StatusEffects.SPEED, FamiliarRules.EFFECT_TICKS, 0, true, false, true));
		boolean anomalyActive = AnomalyManager.get(world).getPhase() != AnomalyPhase.IDLE;
		if (!FamiliarRules.catAnomalyAura(anomalyActive, true)) {
			return;
		}
		Box box = owner.getBoundingBox().expand(FamiliarRules.CAT_RADIUS);
		LivingEntity nearest = null;
		double nearestDist = Double.MAX_VALUE;
		for (LivingEntity hostile : world.getEntitiesByClass(LivingEntity.class, box, FamiliarPassives::isHostile)) {
			applyHostileDebuff(hostile);
			double dist = familiar.squaredDistanceTo(hostile);
			if (dist < nearestDist) {
				nearestDist = dist;
				nearest = hostile;
			}
		}
		if (nearest != null && familiar.age % FamiliarRules.APPROACH_INTERVAL == 0 && !familiar.isSitting()) {
			familiar.getNavigation().startMovingTo(nearest, 1.15D);
		}
	}

	private static void tickOwl(ServerWorld world, FamiliarEntity familiar, PlayerEntity owner) {
		boolean night = MoonPhaseHelper.isNight(world);
		boolean fullMoonNight = MoonPhaseHelper.isFullMoonNight(world);
		double radius = FamiliarRules.owlDetectRadius(fullMoonNight);
		if (!FamiliarRules.withinRadius(familiar.squaredDistanceTo(owner), radius)) {
			return;
		}
		if (FamiliarRules.owlNightVision(night, true)) {
			refreshNightVision(owner);
		}
		if (familiar.age % FamiliarRules.DETECT_INTERVAL != 0) {
			return;
		}
		Box box = owner.getBoundingBox().expand(radius);
		for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, box, FamiliarPassives::isDetectedItem)) {
			world.spawnParticles(ParticleTypes.GLOW, item.getX(), item.getY() + 0.4D, item.getZ(), 4, 0.15D, 0.2D, 0.15D, 0.0D);
		}
	}

	private static void applyHostileDebuff(LivingEntity hostile) {
		refresh(hostile, new StatusEffectInstance(StatusEffects.WEAKNESS, FamiliarRules.EFFECT_TICKS, 0, true, false, true));
		refresh(hostile, new StatusEffectInstance(StatusEffects.GLOWING, FamiliarRules.EFFECT_TICKS, 0, true, false, true));
	}

	private static void refresh(LivingEntity entity, StatusEffectInstance next) {
		refresh(entity, next, FamiliarRules.EFFECT_TICKS);
	}

	private static void refreshNightVision(LivingEntity owner) {
		refresh(
				owner,
				new StatusEffectInstance(StatusEffects.NIGHT_VISION, FamiliarRules.NIGHT_VISION_TICKS, 0, true, false, true),
				FamiliarRules.NIGHT_VISION_REFRESH
		);
	}

	private static void refresh(LivingEntity entity, StatusEffectInstance next, int minRemaining) {
		StatusEffectInstance current = entity.getStatusEffect(next.getEffectType());
		if (current != null && current.getAmplifier() > next.getAmplifier()) {
			return;
		}
		if (current != null && current.getAmplifier() == next.getAmplifier() && current.getDuration() > minRemaining) {
			return;
		}
		boolean applied = entity.addStatusEffect(next);
		if (!applied) {
			WitchWardMod.LOGGER.debug("Skipped familiar effect {} on {}", next.getEffectType(), entity.getName().getString());
		}
	}

	private static boolean isHostile(LivingEntity entity) {
		return entity instanceof Monster && entity.isAlive();
	}

	private static boolean isDetectedItem(ItemEntity item) {
		if (item.getStack().isEmpty()) {
			return false;
		}
		if (item.getStack().isOf(ModItems.NIGHT_HERB) || item.getStack().isOf(ModItems.MOON_DEW)) {
			return true;
		}
		return FamiliarRules.isDetectedIngredient(Registries.ITEM.getId(item.getStack().getItem()).toString());
	}
}
