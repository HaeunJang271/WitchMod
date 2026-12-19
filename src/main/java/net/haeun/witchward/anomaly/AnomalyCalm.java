package net.haeun.witchward.anomaly;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.night.NightConsumableRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/**
 * 이변 진정 의식이 몹에게 발광과 나약함을 부여합니다.
 */
public final class AnomalyCalm {
	private AnomalyCalm() {
	}

	/**
	 * 진행 중인 이변 몹을 진정시킵니다.
	 *
	 * @param world 서버 월드
	 * @param player 의식을 연 플레이어
	 * @return 이변이 진행 중이면 true
	 */
	public static boolean calm(ServerWorld world, ServerPlayerEntity player) {
		AnomalyManager manager = AnomalyManager.get(world);
		if (manager.getPhase() == AnomalyPhase.IDLE) {
			player.sendMessage(Text.translatable("message.witch_ward.ritual.no_anomaly"), true);
			WitchWardMod.LOGGER.info("Anomaly calm ritual failed because no anomaly is running");
			return false;
		}
		int affected = applyToAnomalyMobs(world.getServer().getOverworld());
		WitchWardMod.LOGGER.info("Anomaly calm ritual affected {} mobs", affected);
		return true;
	}

	private static int applyToAnomalyMobs(ServerWorld world) {
		int affected = 0;
		for (Entity entity : world.iterateEntities()) {
			if (!AnomalyMobTags.isAnomalyMob(entity) || !(entity instanceof LivingEntity living) || !living.isAlive()) {
				continue;
			}
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, NightConsumableRules.CALM_TICKS, 0, false, true, true));
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, NightConsumableRules.CALM_TICKS, 0, false, true, true));
			affected++;
		}
		return affected;
	}
}
