package net.haeun.witchward.wand;

import java.util.List;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.item.ElementType;
import net.haeun.witchward.vfx.WitchVfxWand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/**
 * 원소 지팡이의 원소별 궁극기를 실행합니다. 블록은 부수지 않습니다.
 */
public final class ElementalWandUltimates {
	private ElementalWandUltimates() {
	}

	/**
	 * 현재 원소의 궁극기를 발동합니다.
	 *
	 * @param world 서버 월드
	 * @param player 시전자
	 * @param element 원소
	 * @param fullMoonNight 보름달 밤이면 true
	 * @param tier 지팡이 등급
	 */
	public static void cast(ServerWorld world, PlayerEntity player, ElementType element, boolean fullMoonNight, WandTier tier) {
		List<LivingEntity> targets = hostilesAround(world, player);
		WitchVfxWand.playUltimate(world, player, element, ElementalWandRules.ULTIMATE_RADIUS, tier);
		switch (element) {
			case FIRE -> castFire(player, targets, fullMoonNight, tier);
			case WATER -> castWater(player, targets, fullMoonNight, tier);
			case AIR -> castAir(player, targets, fullMoonNight, tier);
			case EARTH -> castEarth(player, targets, fullMoonNight, tier);
		}
		WitchWardMod.LOGGER.debug("Player {} cast {} ultimate on {} targets", player.getName().getString(), element.wandKey(), targets.size());
	}

	private static void castFire(PlayerEntity player, List<LivingEntity> targets, boolean fullMoonNight, WandTier tier) {
		float damage = ElementalWandRules.damage(ElementalWandRules.ULTIMATE_FIRE_DAMAGE, fullMoonNight, tier);
		int seconds = ElementalWandRules.scaleSeconds(ElementalWandRules.ULTIMATE_FIRE_SECONDS, fullMoonNight);
		for (LivingEntity target : targets) {
			target.setOnFireFor(seconds);
			target.damage(player.getDamageSources().explosion(player, player), damage);
			pushAway(player, target, ElementalWandRules.ULTIMATE_FIRE_KNOCKBACK);
		}
	}

	private static void castWater(PlayerEntity player, List<LivingEntity> targets, boolean fullMoonNight, WandTier tier) {
		player.extinguish();
		giveEffect(player, StatusEffects.REGENERATION, ElementalWandRules.ULTIMATE_WATER_REGEN_TICKS, 1, fullMoonNight);
		float damage = ElementalWandRules.damage(ElementalWandRules.ULTIMATE_WATER_DAMAGE, fullMoonNight, tier);
		for (LivingEntity target : targets) {
			target.damage(player.getDamageSources().indirectMagic(player, player), damage);
			giveEffect(target, StatusEffects.SLOWNESS, ElementalWandRules.ULTIMATE_WATER_SLOW_TICKS, 1, fullMoonNight);
		}
	}

	private static void castAir(PlayerEntity player, List<LivingEntity> targets, boolean fullMoonNight, WandTier tier) {
		float damage = ElementalWandRules.damage(ElementalWandRules.ULTIMATE_AIR_DAMAGE, fullMoonNight, tier);
		for (LivingEntity target : targets) {
			target.damage(player.getDamageSources().indirectMagic(player, player), damage);
			pushAway(player, target, ElementalWandRules.ULTIMATE_AIR_KNOCKBACK);
		}
		Vec3d look = player.getRotationVec(1.0F);
		double dash = ElementalWandRules.ULTIMATE_AIR_DASH;
		player.addVelocity(look.x * dash, Math.max(0.35D, look.y * dash * 0.6D), look.z * dash);
		player.velocityModified = true;
		player.fallDistance = 0.0F;
		giveEffect(player, StatusEffects.SPEED, ElementalWandRules.ULTIMATE_AIR_SPEED_TICKS, 1, fullMoonNight);
		giveEffect(player, StatusEffects.SLOW_FALLING, ElementalWandRules.AIR_SLOW_FALL_TICKS, 0, fullMoonNight);
	}

	private static void castEarth(PlayerEntity player, List<LivingEntity> targets, boolean fullMoonNight, WandTier tier) {
		giveEffect(player, StatusEffects.RESISTANCE, ElementalWandRules.ULTIMATE_EARTH_RESISTANCE_TICKS, 0, fullMoonNight);
		float damage = ElementalWandRules.damage(ElementalWandRules.ULTIMATE_EARTH_DAMAGE, fullMoonNight, tier);
		for (LivingEntity target : targets) {
			target.damage(player.getDamageSources().indirectMagic(player, player), damage);
			double resistance = target.getAttributeValue(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
			Vec3d velocity = target.getVelocity();
			target.setVelocity(velocity.x, ElementalWandRules.ULTIMATE_EARTH_LIFT * Math.max(0.0D, 1.0D - resistance), velocity.z);
			target.velocityModified = true;
		}
	}

	private static List<LivingEntity> hostilesAround(ServerWorld world, PlayerEntity player) {
		double radius = ElementalWandRules.ULTIMATE_RADIUS;
		return world.getEntitiesByClass(
				LivingEntity.class,
				player.getBoundingBox().expand(radius),
				entity -> ElementalWandSpells.isHostile(entity) && entity.squaredDistanceTo(player) <= radius * radius
		);
	}

	private static void pushAway(PlayerEntity player, LivingEntity target, double strength) {
		target.takeKnockback(strength, player.getX() - target.getX(), player.getZ() - target.getZ());
	}

	private static void giveEffect(LivingEntity entity, StatusEffect effect, int ticks, int amplifier, boolean fullMoonNight) {
		entity.addStatusEffect(new StatusEffectInstance(
				effect, ElementalWandRules.scaleTicks(ticks, fullMoonNight), amplifier, false, true, true
		));
	}
}
