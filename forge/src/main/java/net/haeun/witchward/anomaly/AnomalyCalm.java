package net.haeun.witchward.anomaly;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.night.NightConsumableRules;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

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
	public static boolean calm(ServerLevel world, ServerPlayer player) {
		AnomalyManager manager = AnomalyManager.get(world);
		if (manager.getPhase() == AnomalyPhase.IDLE) {
			player.displayClientMessage(Component.translatable("message.witch_ward.ritual.no_anomaly"), true);
			WitchWardMod.LOGGER.info("Anomaly calm ritual failed because no anomaly is running");
			return false;
		}
		int affected = applyToAnomalyMobs(world.getServer().overworld());
		WitchWardMod.LOGGER.info("Anomaly calm ritual affected {} mobs", affected);
		return true;
	}

	private static int applyToAnomalyMobs(ServerLevel world) {
		int affected = 0;
		for (Entity entity : world.getAllEntities()) {
			if (!AnomalyMobTags.isAnomalyMob(entity) || !(entity instanceof LivingEntity living) || !living.isAlive()) {
				continue;
			}
			living.addEffect(new MobEffectInstance(MobEffects.GLOWING, NightConsumableRules.CALM_TICKS, 0, false, true, true));
			living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, NightConsumableRules.CALM_TICKS, 0, false, true, true));
			affected++;
		}
		return affected;
	}
}
