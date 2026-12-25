package net.haeun.witchward.wand;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.WandFireballEntity;
import net.haeun.witchward.item.ElementType;
import net.haeun.witchward.vfx.WitchVfxWand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 원소 지팡이의 네 가지 주문을 실행합니다.
 */
public final class ElementalWandSpells {
	private ElementalWandSpells() {
	}

	/**
	 * 선택된 원소 주문을 시전합니다.
	 *
	 * @param world 서버 월드
	 * @param player 시전자
	 * @param element 원소
	 * @param fullMoonNight 보름달 밤이면 true
	 * @param tier 지팡이 등급
	 * @return 시전에 성공하면 true
	 */
	public static boolean cast(ServerLevel world, Player player, ElementType element, boolean fullMoonNight, WandTier tier) {
		if (world == null || player == null) {
			WitchWardMod.LOGGER.warn("Skipped wand cast because world or player was null");
			return false;
		}
		ElementType safe = element == null ? ElementType.FIRE : element;
		return switch (safe) {
			case FIRE -> castFire(world, player, fullMoonNight, tier);
			case WATER -> castWater(world, player, fullMoonNight, tier);
			case AIR -> castAir(world, player, fullMoonNight);
			case EARTH -> castEarth(world, player, fullMoonNight, tier);
		};
	}

	private static boolean castFire(ServerLevel world, Player player, boolean fullMoonNight, WandTier tier) {
		Vec3 look = player.getLookAngle().normalize();
		WandFireballEntity fireball = new WandFireballEntity(world, player);
		fireball.setPos(player.getEyePosition().add(look.scale(0.45D)));
		fireball.configure(
				ElementalWandRules.damage(ElementalWandRules.FIRE_DAMAGE, fullMoonNight, tier),
				ElementalWandRules.scaleSeconds(ElementalWandRules.FIRE_SECONDS, fullMoonNight)
		);
		fireball.setDeltaMovement(look.scale(ElementalWandRules.FIRE_SPEED));
		fireball.xPower = 0.0D;
		fireball.yPower = 0.0D;
		fireball.zPower = 0.0D;
		fireball.hasImpulse = true;
		world.addFreshEntity(fireball);
		WitchVfxWand.playCast(world, player, ElementType.FIRE, fireball.position());
		WitchWardMod.LOGGER.info("Player {} cast fire wand spell", player.getName().getString());
		return true;
	}

	private static boolean castWater(ServerLevel world, Player player, boolean fullMoonNight, WandTier tier) {
		player.clearFire();
		Vec3 look = player.getLookAngle();
		AABB box = player.getBoundingBox().inflate(ElementalWandRules.WATER_RANGE);
		int slowTicks = ElementalWandRules.scaleTicks(ElementalWandRules.WATER_SLOW_TICKS, fullMoonNight);
		int hit = 0;
		for (LivingEntity hostile : world.getEntitiesOfClass(LivingEntity.class, box, ElementalWandSpells::isHostile)) {
			Vec3 delta = hostile.position().subtract(player.position());
			if (!ElementalWandRules.inFrontCone(
					look.x, look.y, look.z, delta.x, delta.y, delta.z,
					ElementalWandRules.WATER_RANGE, ElementalWandRules.WATER_MIN_DOT
			)) {
				continue;
			}
			hostile.hurt(
					player.damageSources().indirectMagic(player, player),
					ElementalWandRules.damage(ElementalWandRules.WATER_DAMAGE, fullMoonNight, tier)
			);
			hostile.knockback(1.8D, player.getX() - hostile.getX(), player.getZ() - hostile.getZ());
			hostile.addEffect(new MobEffectInstance(
					MobEffects.MOVEMENT_SLOWDOWN, slowTicks, ElementalWandRules.WATER_SLOW_AMPLIFIER, false, true, true
			));
			hit++;
		}
		WitchVfxWand.playCast(world, player, ElementType.WATER, player.position().add(look.scale(2.0D)));
		WitchWardMod.LOGGER.info("Player {} cast water wand spell on {} targets", player.getName().getString(), hit);
		return true;
	}

	private static boolean castAir(ServerLevel world, Player player, boolean fullMoonNight) {
		Vec3 look = player.getLookAngle().normalize();
		player.push(look.x * ElementalWandRules.AIR_DASH, Math.max(0.42D, look.y * 0.9D + 0.38D), look.z * ElementalWandRules.AIR_DASH);
		player.hurtMarked = true;
		player.fallDistance = 0.0F;
		player.addEffect(new MobEffectInstance(
				MobEffects.SLOW_FALLING,
				ElementalWandRules.scaleTicks(ElementalWandRules.AIR_SLOW_FALL_TICKS, fullMoonNight),
				0,
				false,
				true,
				true
		));
		WitchVfxWand.playCast(world, player, ElementType.AIR, player.position());
		WitchWardMod.LOGGER.info("Player {} cast air wand spell", player.getName().getString());
		return true;
	}

	private static boolean castEarth(ServerLevel world, Player player, boolean fullMoonNight, WandTier tier) {
		LivingEntity target = nearestHostileInFront(world, player);
		if (target == null) {
			WitchWardMod.LOGGER.info("Earth wand spell found no hostile target");
			return false;
		}
		int ticks = ElementalWandRules.scaleTicks(ElementalWandRules.EARTH_EFFECT_TICKS, fullMoonNight);
		target.addEffect(new MobEffectInstance(
				MobEffects.MOVEMENT_SLOWDOWN, ticks, ElementalWandRules.EARTH_SLOW_AMPLIFIER, false, true, true
		));
		target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 0, false, true, true));
		target.hurt(
				player.damageSources().indirectMagic(player, player),
				ElementalWandRules.damage(ElementalWandRules.EARTH_DAMAGE, fullMoonNight, tier)
		);
		WitchVfxWand.playCast(world, player, ElementType.EARTH, target.position());
		WitchWardMod.LOGGER.info("Player {} bound {} with earth wand spell", player.getName().getString(), target.getName().getString());
		return true;
	}

	private static LivingEntity nearestHostileInFront(ServerLevel world, Player player) {
		Vec3 look = player.getLookAngle();
		AABB box = player.getBoundingBox().inflate(ElementalWandRules.EARTH_RANGE);
		LivingEntity nearest = null;
		double nearestDist = Double.MAX_VALUE;
		for (LivingEntity hostile : world.getEntitiesOfClass(LivingEntity.class, box, ElementalWandSpells::isHostile)) {
			Vec3 delta = hostile.position().subtract(player.position());
			if (!ElementalWandRules.inFrontCone(look.x, look.y, look.z, delta.x, delta.y, delta.z, ElementalWandRules.EARTH_RANGE, 0.0D)) {
				continue;
			}
			double dist = delta.lengthSqr();
			if (dist < nearestDist) {
				nearestDist = dist;
				nearest = hostile;
			}
		}
		return nearest;
	}

	static boolean isHostile(LivingEntity entity) {
		return entity instanceof Enemy && entity.isAlive();
	}
}
