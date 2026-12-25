package net.haeun.witchward.item;

import net.haeun.witchward.ability.AbilityCooldowns;
import net.haeun.witchward.entity.EclipseSlashEntity;
import net.haeun.witchward.registry.ModEnchantments;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;

/**
 * 월식 흡수 인챈트의 처치 보상을 처리합니다.
 */
public final class EclipseScytheSiphon {
	private EclipseScytheSiphon() {
	}

	/**
	 * 낫이나 초승달 참격으로 처치했으면 체력을 회복하고 낫 기술 쿨다운을 줄입니다.
	 *
	 * @param victim 죽은 엔티티
	 * @param source 피해 원인
	 */
	public static void onDeath(LivingEntity victim, DamageSource source) {
		if (!(source.getAttacker() instanceof PlayerEntity player) || player == victim
				|| !(player.getWorld() instanceof ServerWorld world)) {
			return;
		}
		int level = siphonLevel(player, source);
		if (level <= 0) {
			return;
		}
		player.heal(EclipseScytheRules.siphonHeal(level));
		AbilityCooldowns.SCYTHE_SLASH.reduce(player.getUuid(), EclipseScytheRules.SIPHON_COOLDOWN_CUT);
		AbilityCooldowns.SCYTHE_SWEEP.reduce(player.getUuid(), EclipseScytheRules.SIPHON_COOLDOWN_CUT);
		world.spawnParticles(ParticleTypes.SOUL, victim.getX(), victim.getBodyY(0.5D), victim.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.03D);
	}

	private static int siphonLevel(PlayerEntity player, DamageSource source) {
		if (source.getSource() instanceof EclipseSlashEntity slash) {
			return slash.siphonLevel();
		}
		if (source.getSource() != player) {
			return 0;
		}
		return EnchantmentHelper.getLevel(ModEnchantments.UMBRA_SIPHON, player.getMainHandStack());
	}
}
