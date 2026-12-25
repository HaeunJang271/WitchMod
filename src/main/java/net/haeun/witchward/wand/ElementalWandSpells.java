package net.haeun.witchward.wand;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.WandFireballEntity;
import net.haeun.witchward.item.ElementType;
import net.haeun.witchward.vfx.WitchVfxWand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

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
	public static boolean cast(ServerWorld world, PlayerEntity player, ElementType element, boolean fullMoonNight, WandTier tier) {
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

	private static boolean castFire(ServerWorld world, PlayerEntity player, boolean fullMoonNight, WandTier tier) {
		Vec3d look = player.getRotationVec(1.0F).normalize();
		WandFireballEntity fireball = new WandFireballEntity(world, player);
		fireball.setPosition(player.getEyePos().add(look.multiply(0.45D)));
		fireball.configure(
				ElementalWandRules.damage(ElementalWandRules.FIRE_DAMAGE, fullMoonNight, tier),
				ElementalWandRules.scaleSeconds(ElementalWandRules.FIRE_SECONDS, fullMoonNight)
		);
		fireball.setVelocity(look.multiply(ElementalWandRules.FIRE_SPEED));
		fireball.powerX = 0.0D;
		fireball.powerY = 0.0D;
		fireball.powerZ = 0.0D;
		fireball.velocityModified = true;
		world.spawnEntity(fireball);
		WitchVfxWand.playCast(world, player, ElementType.FIRE, fireball.getPos());
		WitchWardMod.LOGGER.info("Player {} cast fire wand spell", player.getName().getString());
		return true;
	}

	private static boolean castWater(ServerWorld world, PlayerEntity player, boolean fullMoonNight, WandTier tier) {
		player.extinguish();
		Vec3d look = player.getRotationVec(1.0F);
		Box box = player.getBoundingBox().expand(ElementalWandRules.WATER_RANGE);
		int slowTicks = ElementalWandRules.scaleTicks(ElementalWandRules.WATER_SLOW_TICKS, fullMoonNight);
		int hit = 0;
		for (LivingEntity hostile : world.getEntitiesByClass(LivingEntity.class, box, ElementalWandSpells::isHostile)) {
			Vec3d delta = hostile.getPos().subtract(player.getPos());
			if (!ElementalWandRules.inFrontCone(
					look.x, look.y, look.z, delta.x, delta.y, delta.z,
					ElementalWandRules.WATER_RANGE, ElementalWandRules.WATER_MIN_DOT
			)) {
				continue;
			}
			hostile.damage(
					player.getDamageSources().indirectMagic(player, player),
					ElementalWandRules.damage(ElementalWandRules.WATER_DAMAGE, fullMoonNight, tier)
			);
			hostile.takeKnockback(1.8D, player.getX() - hostile.getX(), player.getZ() - hostile.getZ());
			hostile.addStatusEffect(new StatusEffectInstance(
					StatusEffects.SLOWNESS, slowTicks, ElementalWandRules.WATER_SLOW_AMPLIFIER, false, true, true
			));
			hit++;
		}
		WitchVfxWand.playCast(world, player, ElementType.WATER, player.getPos().add(look.multiply(2.0D)));
		WitchWardMod.LOGGER.info("Player {} cast water wand spell on {} targets", player.getName().getString(), hit);
		return true;
	}

	private static boolean castAir(ServerWorld world, PlayerEntity player, boolean fullMoonNight) {
		Vec3d look = player.getRotationVec(1.0F).normalize();
		player.addVelocity(look.x * ElementalWandRules.AIR_DASH, Math.max(0.42D, look.y * 0.9D + 0.38D), look.z * ElementalWandRules.AIR_DASH);
		player.velocityModified = true;
		player.fallDistance = 0.0F;
		player.addStatusEffect(new StatusEffectInstance(
				StatusEffects.SLOW_FALLING,
				ElementalWandRules.scaleTicks(ElementalWandRules.AIR_SLOW_FALL_TICKS, fullMoonNight),
				0,
				false,
				true,
				true
		));
		WitchVfxWand.playCast(world, player, ElementType.AIR, player.getPos());
		WitchWardMod.LOGGER.info("Player {} cast air wand spell", player.getName().getString());
		return true;
	}

	private static boolean castEarth(ServerWorld world, PlayerEntity player, boolean fullMoonNight, WandTier tier) {
		LivingEntity target = nearestHostileInFront(world, player);
		if (target == null) {
			WitchWardMod.LOGGER.info("Earth wand spell found no hostile target");
			return false;
		}
		int ticks = ElementalWandRules.scaleTicks(ElementalWandRules.EARTH_EFFECT_TICKS, fullMoonNight);
		target.addStatusEffect(new StatusEffectInstance(
				StatusEffects.SLOWNESS, ticks, ElementalWandRules.EARTH_SLOW_AMPLIFIER, false, true, true
		));
		target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, ticks, 0, false, true, true));
		target.damage(
				player.getDamageSources().indirectMagic(player, player),
				ElementalWandRules.damage(ElementalWandRules.EARTH_DAMAGE, fullMoonNight, tier)
		);
		WitchVfxWand.playCast(world, player, ElementType.EARTH, target.getPos());
		WitchWardMod.LOGGER.info("Player {} bound {} with earth wand spell", player.getName().getString(), target.getName().getString());
		return true;
	}

	private static LivingEntity nearestHostileInFront(ServerWorld world, PlayerEntity player) {
		Vec3d look = player.getRotationVec(1.0F);
		Box box = player.getBoundingBox().expand(ElementalWandRules.EARTH_RANGE);
		LivingEntity nearest = null;
		double nearestDist = Double.MAX_VALUE;
		for (LivingEntity hostile : world.getEntitiesByClass(LivingEntity.class, box, ElementalWandSpells::isHostile)) {
			Vec3d delta = hostile.getPos().subtract(player.getPos());
			if (!ElementalWandRules.inFrontCone(look.x, look.y, look.z, delta.x, delta.y, delta.z, ElementalWandRules.EARTH_RANGE, 0.0D)) {
				continue;
			}
			double dist = delta.lengthSquared();
			if (dist < nearestDist) {
				nearestDist = dist;
				nearest = hostile;
			}
		}
		return nearest;
	}

	static boolean isHostile(LivingEntity entity) {
		return entity instanceof Monster && entity.isAlive();
	}
}
