package net.haeun.witchward.item;

import net.haeun.witchward.ability.AbilityCooldowns;
import net.haeun.witchward.entity.EclipseSlashEntity;
import net.haeun.witchward.registry.ModEnchantments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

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
		if (!(source.getEntity() instanceof Player player) || player == victim
				|| !(player.level() instanceof ServerLevel world)) {
			return;
		}
		int level = siphonLevel(player, source);
		if (level <= 0) {
			return;
		}
		player.heal(EclipseScytheRules.siphonHeal(level));
		AbilityCooldowns.SCYTHE_SLASH.reduce(player.getUUID(), EclipseScytheRules.SIPHON_COOLDOWN_CUT);
		AbilityCooldowns.SCYTHE_SWEEP.reduce(player.getUUID(), EclipseScytheRules.SIPHON_COOLDOWN_CUT);
		world.sendParticles(ParticleTypes.SOUL, victim.getX(), victim.getY(0.5D), victim.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.03D);
	}

	private static int siphonLevel(Player player, DamageSource source) {
		if (source.getDirectEntity() instanceof EclipseSlashEntity slash) {
			return slash.siphonLevel();
		}
		if (source.getDirectEntity() != player) {
			return 0;
		}
		return EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.UMBRA_SIPHON, player.getMainHandItem());
	}
}
