package net.haeun.witchward.divination;

import net.haeun.witchward.anomaly.AnomalyManager;
import net.haeun.witchward.anomaly.AnomalyPhase;
import net.haeun.witchward.anomaly.AnomalyRules;
import net.haeun.witchward.config.WitchWardConfig;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/**
 * 점술 결과에 붙일 이변 예보 문구를 만듭니다.
 */
public final class AnomalyForecast {
	private AnomalyForecast() {
	}

	/**
	 * 현재 오버월드 이변 상태를 번역 텍스트로 만듭니다.
	 *
	 * @param world 서버 월드
	 * @return 예보 메시지
	 */
	public static Text describe(ServerWorld world) {
		ServerWorld overworld = world.getServer().getOverworld();
		AnomalyManager manager = AnomalyManager.get(overworld);
		boolean idle = manager.getPhase() == AnomalyPhase.IDLE;
		long remaining = AnomalyRules.ticksUntilNextCycle(
				overworld.getTime(),
				manager.getLastStartedGameTime(),
				WitchWardConfig.get().anomalyCycleTicks()
		);
		AnomalyRules.ForecastKind kind = AnomalyRules.forecastKind(idle, remaining);
		if (kind == AnomalyRules.ForecastKind.IN_PROGRESS) {
			return Text.translatable("message.witch_ward.omen.in_progress", manager.getPhase().name());
		}
		if (kind == AnomalyRules.ForecastKind.TONIGHT) {
			return Text.translatable("message.witch_ward.omen.tonight");
		}
		return Text.translatable("message.witch_ward.omen.days", AnomalyRules.remainingDaysCeil(remaining));
	}
}
