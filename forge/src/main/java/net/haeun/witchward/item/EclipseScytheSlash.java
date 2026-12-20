package net.haeun.witchward.item;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.FamiliarEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 일식의 낫 우클릭 균열 참격을 실행합니다.
 */
public final class EclipseScytheSlash {
	private EclipseScytheSlash() {
	}

	/**
	 * 사용자 전방 6블록 부채꼴의 대상에게 피해 8과 넉백을 줍니다.
	 *
	 * @param world 서버 월드
	 * @param user 낫을 사용한 플레이어
	 */
	public static void perform(ServerLevel world, Player user) {
		Vec3 look = user.getViewVector(1.0F);
		double range = EclipseScytheRules.SLASH_RANGE;
		AABB area = user.getBoundingBox().inflate(range, EclipseScytheRules.SLASH_HEIGHT, range);
		int hits = 0;
		for (LivingEntity target : world.getEntitiesOfClass(LivingEntity.class, area, entity -> canHit(user, entity))) {
			double dx = target.getX() - user.getX();
			double dy = target.getY() - user.getY();
			double dz = target.getZ() - user.getZ();
			if (!EclipseScytheRules.insideSlash(dx, dy, dz, look.x, look.z)) {
				continue;
			}
			target.hurt(world.damageSources().playerAttack(user), EclipseScytheRules.SLASH_DAMAGE);
			target.knockback(EclipseScytheRules.KNOCKBACK, -dx, -dz);
			hits++;
		}
		spawnParticles(world, user, look);
		world.playSound(null, user.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.7F);
		WitchWardMod.LOGGER.info("{} used eclipse scythe slash and hit {} targets", user.getName().getString(), hits);
	}

	private static boolean canHit(Player user, LivingEntity entity) {
		if (entity == user || !entity.isAlive() || entity instanceof ArmorStand || entity instanceof Player) {
			return false;
		}
		if (entity instanceof FamiliarEntity familiar) {
			return familiar.getOwnerUUID() == null || !familiar.getOwnerUUID().equals(user.getUUID());
		}
		return true;
	}

	private static void spawnParticles(ServerLevel world, Player user, Vec3 look) {
		double baseAngle = Math.atan2(look.z, look.x);
		for (int step = 1; step <= 6; step++) {
			double radius = step;
			for (int degree = -45; degree <= 45; degree += 9) {
				double angle = baseAngle + Math.toRadians(degree);
				double x = user.getX() + Math.cos(angle) * radius;
				double z = user.getZ() + Math.sin(angle) * radius;
				double y = user.getY() + 1.0D;
				world.sendParticles(ParticleTypes.SWEEP_ATTACK, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
				world.sendParticles(ParticleTypes.PORTAL, x, y, z, 3, 0.15D, 0.25D, 0.15D, 0.2D);
			}
		}
	}
}
