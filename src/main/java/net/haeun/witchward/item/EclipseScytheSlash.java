package net.haeun.witchward.item;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.EclipseSlashEntity;
import net.haeun.witchward.registry.ModEnchantments;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;

/**
 * 일식의 낫 우클릭 기술인 초승달 참격과 광역 일식 베기를 실행합니다.
 */
public final class EclipseScytheSlash {
	private EclipseScytheSlash() {
	}

	/**
	 * 바라보는 방향으로 초승달 참격을 날립니다.
	 *
	 * @param world 서버 월드
	 * @param user 낫을 사용한 플레이어
	 * @param stack 사용한 낫
	 */
	public static void launch(ServerWorld world, PlayerEntity user, ItemStack stack) {
		world.spawnEntity(createSlash(world, user, stack));
		world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 0.6F);
		world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_WITHER_SHOOT, SoundCategory.PLAYERS, 0.35F, 1.5F);
		WitchWardMod.LOGGER.debug("{} launched an eclipse slash", user.getName().getString());
	}

	/**
	 * 성운의 일식 낫으로 세 갈래 강화 참격을 날립니다.
	 *
	 * @param world 서버 월드
	 * @param user 낫을 사용한 플레이어
	 * @param stack 사용한 낫
	 */
	public static void launchAstral(ServerWorld world, PlayerEntity user, ItemStack stack) {
		for (int i = 0; i < AstralScytheRules.SLASH_COUNT; i++) {
			EclipseSlashEntity slash = createSlash(world, user, stack);
			slash.empower(user, AstralScytheRules.slashAngle(i));
			world.spawnEntity(slash);
		}
		world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.2F, 0.5F);
		world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_TRIDENT_THUNDER, SoundCategory.PLAYERS, 0.35F, 1.7F);
	}

	private static EclipseSlashEntity createSlash(ServerWorld world, PlayerEntity user, ItemStack stack) {
		return new EclipseSlashEntity(
				world,
				user,
				EnchantmentHelper.getLevel(ModEnchantments.ECLIPSE_EDGE, stack),
				EnchantmentHelper.getLevel(ModEnchantments.CRESCENT_REACH, stack),
				EnchantmentHelper.getLevel(ModEnchantments.UMBRA_SIPHON, stack)
		);
	}

	/**
	 * 주변 5블록의 대상을 베어 밀쳐내고 사용자의 체력을 2 회복합니다.
	 *
	 * @param world 서버 월드
	 * @param user 낫을 사용한 플레이어
	 * @param stack 사용한 낫
	 * @param baseDamage 인챈트 적용 전 피해
	 */
	public static void sweep(ServerWorld world, PlayerEntity user, ItemStack stack, float baseDamage) {
		float damage = EclipseScytheRules.withEdge(
				baseDamage, EnchantmentHelper.getLevel(ModEnchantments.ECLIPSE_EDGE, stack)
		);
		double radius = EclipseScytheRules.SWEEP_RADIUS;
		Box area = user.getBoundingBox().expand(radius, EclipseScytheRules.SWEEP_HEIGHT, radius);
		int hits = 0;
		for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, entity -> canHit(user, entity))) {
			double dx = target.getX() - user.getX();
			double dz = target.getZ() - user.getZ();
			if (!EclipseScytheRules.insideSweep(dx, target.getY() - user.getY(), dz)) {
				continue;
			}
			target.damage(world.getDamageSources().playerAttack(user), damage);
			target.takeKnockback(EclipseScytheRules.SWEEP_KNOCKBACK, -dx, -dz);
			hits++;
		}
		user.heal(EclipseScytheRules.SWEEP_HEAL);
		spawnSweepParticles(world, user);
		world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.2F, 0.5F);
		world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.35F, 1.4F);
		WitchWardMod.LOGGER.debug("{} used eclipse sweep and hit {} targets", user.getName().getString(), hits);
	}

	/**
	 * 낫 기술이 맞힐 수 있는 대상인지 확인합니다. 플레이어, 자신의 길들인 동물과 사역마, 탈것은 제외합니다.
	 *
	 * @param user 낫 사용자
	 * @param entity 대상
	 * @return 맞힐 수 있으면 true
	 */
	public static boolean canHit(@Nullable Entity user, LivingEntity entity) {
		if (entity == user || !entity.isAlive() || entity instanceof ArmorStandEntity || entity instanceof PlayerEntity) {
			return false;
		}
		if (user == null) {
			return true;
		}
		if (entity.isConnectedThroughVehicle(user)) {
			return false;
		}
		return !(entity instanceof TameableEntity tameable) || !user.getUuid().equals(tameable.getOwnerUuid());
	}

	private static void spawnSweepParticles(ServerWorld world, PlayerEntity user) {
		double y = user.getY() + 1.0D;
		for (double radius = 1.5D; radius <= EclipseScytheRules.SWEEP_RADIUS; radius += 1.75D) {
			int points = (int) (radius * 10.0D);
			for (int i = 0; i < points; i++) {
				double angle = Math.PI * 2.0D * i / points;
				double x = user.getX() + Math.cos(angle) * radius;
				double z = user.getZ() + Math.sin(angle) * radius;
				world.spawnParticles(ParticleTypes.WITCH, x, y, z, 1, 0.05D, 0.1D, 0.05D, 0.0D);
				if (i % 2 == 0) {
					world.spawnParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
				}
				if (i % 5 == 0) {
					world.spawnParticles(ParticleTypes.SWEEP_ATTACK, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
				}
			}
		}
	}
}
