package net.haeun.witchward.anomaly;

import java.util.List;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

/**
 * 이변 동안의 폭풍과 웨이브 전환 번개 연출입니다.
 */
public final class AnomalyWeather {
	public static final int STORM_DURATION = 12000;

	private AnomalyWeather() {
	}

	/**
	 * 이변 경고와 웨이브 동안 폭풍과 천둥을 켭니다.
	 *
	 * @param world 오버월드
	 */
	public static void startStorm(ServerLevel world) {
		world.setWeatherParameters(0, STORM_DURATION, true, true);
		WitchWardMod.LOGGER.info("Anomaly storm started");
	}

	/**
	 * 이변이 끝나면 날씨를 맑게 되돌립니다.
	 *
	 * @param world 오버월드
	 */
	public static void clearStorm(ServerLevel world) {
		world.setWeatherParameters(STORM_DURATION, 0, false, false);
		WitchWardMod.LOGGER.info("Anomaly storm cleared");
	}

	/**
	 * 웨이브 전환 위치에 피해가 없는 시각 전용 번개를 한 번 떨어뜨립니다.
	 *
	 * @param world 오버월드
	 * @param positions 웨이브 소환 위치
	 */
	public static void strikeVisualLightning(ServerLevel world, List<BlockPos> positions) {
		BlockPos pos;
		if (!positions.isEmpty()) {
			pos = positions.get(0);
		} else if (!world.players().isEmpty()) {
			pos = world.players().get(0).blockPosition();
		} else {
			pos = world.getSharedSpawnPos();
		}
		LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world);
		if (lightning == null) {
			WitchWardMod.LOGGER.warn("Failed to create visual lightning for anomaly wave");
			return;
		}
		lightning.moveTo(Vec3.atBottomCenterOf(pos));
		lightning.setVisualOnly(true);
		world.addFreshEntity(lightning);
		WitchWardMod.LOGGER.info("Anomaly visual lightning struck at {}", pos);
	}
}
