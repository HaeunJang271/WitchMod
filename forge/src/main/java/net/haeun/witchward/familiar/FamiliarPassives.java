package net.haeun.witchward.familiar;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyManager;
import net.haeun.witchward.anomaly.AnomalyPhase;
import net.haeun.witchward.entity.FamiliarEntity;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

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
		if (!(familiar.level() instanceof ServerLevel world)) {
			return;
		}
		LivingEntity owner = familiar.getOwner();
		if (!(owner instanceof Player player) || !player.isAlive()) {
			return;
		}
		if (familiar.isCat()) {
			tickCat(world, familiar, player);
		} else {
			tickOwl(world, familiar, player);
		}
	}

	private static void tickCat(ServerLevel world, FamiliarEntity familiar, Player owner) {
		if (!FamiliarRules.withinRadius(familiar.distanceToSqr(owner), FamiliarRules.CAT_RADIUS)) {
			return;
		}
		refresh(owner, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, FamiliarRules.EFFECT_TICKS, 0, true, false, true));
		boolean anomalyActive = AnomalyManager.get(world).getPhase() != AnomalyPhase.IDLE;
		if (!FamiliarRules.catAnomalyAura(anomalyActive, true)) {
			return;
		}
		AABB box = owner.getBoundingBox().inflate(FamiliarRules.CAT_RADIUS);
		LivingEntity nearest = null;
		double nearestDist = Double.MAX_VALUE;
		for (LivingEntity hostile : world.getEntitiesOfClass(LivingEntity.class, box, FamiliarPassives::isHostile)) {
			applyHostileDebuff(hostile);
			double dist = familiar.distanceToSqr(hostile);
			if (dist < nearestDist) {
				nearestDist = dist;
				nearest = hostile;
			}
		}
		if (nearest != null && familiar.tickCount % FamiliarRules.APPROACH_INTERVAL == 0 && !familiar.isOrderedToSit()) {
			familiar.getNavigation().moveTo(nearest, 1.15D);
		}
	}

	private static void tickOwl(ServerLevel world, FamiliarEntity familiar, Player owner) {
		boolean night = MoonPhaseHelper.isNight(world);
		boolean fullMoonNight = MoonPhaseHelper.isFullMoonNight(world);
		double radius = FamiliarRules.owlDetectRadius(fullMoonNight);
		if (!FamiliarRules.withinRadius(familiar.distanceToSqr(owner), radius)) {
			return;
		}
		if (FamiliarRules.owlNightVision(night, true)) {
			refreshNightVision(owner);
		}
		if (familiar.tickCount % FamiliarRules.DETECT_INTERVAL != 0) {
			return;
		}
		AABB box = owner.getBoundingBox().inflate(radius);
		for (ItemEntity item : world.getEntitiesOfClass(ItemEntity.class, box, FamiliarPassives::isDetectedItem)) {
			world.sendParticles(ParticleTypes.GLOW, item.getX(), item.getY() + 0.4D, item.getZ(), 4, 0.15D, 0.2D, 0.15D, 0.0D);
		}
	}

	private static void applyHostileDebuff(LivingEntity hostile) {
		refresh(hostile, new MobEffectInstance(MobEffects.WEAKNESS, FamiliarRules.EFFECT_TICKS, 0, true, false, true));
		refresh(hostile, new MobEffectInstance(MobEffects.GLOWING, FamiliarRules.EFFECT_TICKS, 0, true, false, true));
	}

	private static void refresh(LivingEntity entity, MobEffectInstance next) {
		refresh(entity, next, FamiliarRules.EFFECT_TICKS);
	}

	private static void refreshNightVision(LivingEntity owner) {
		refresh(
				owner,
				new MobEffectInstance(MobEffects.NIGHT_VISION, FamiliarRules.NIGHT_VISION_TICKS, 0, true, false, true),
				FamiliarRules.NIGHT_VISION_REFRESH
		);
	}

	private static void refresh(LivingEntity entity, MobEffectInstance next, int minRemaining) {
		MobEffectInstance current = entity.getEffect(next.getEffect());
		if (current != null && current.getAmplifier() > next.getAmplifier()) {
			return;
		}
		if (current != null && current.getAmplifier() == next.getAmplifier() && current.getDuration() > minRemaining) {
			return;
		}
		boolean applied = entity.addEffect(next);
		if (!applied) {
			WitchWardMod.LOGGER.debug("Skipped familiar effect {} on {}", next.getEffect(), entity.getName().getString());
		}
	}

	private static boolean isHostile(LivingEntity entity) {
		return entity instanceof Enemy && entity.isAlive();
	}

	private static boolean isDetectedItem(ItemEntity item) {
		if (item.getItem().isEmpty()) {
			return false;
		}
		if (item.getItem().is(ModItems.NIGHT_HERB) || item.getItem().is(ModItems.MOON_DEW)) {
			return true;
		}
		return FamiliarRules.isDetectedIngredient(BuiltInRegistries.ITEM.getKey(item.getItem().getItem()).toString());
	}
}
