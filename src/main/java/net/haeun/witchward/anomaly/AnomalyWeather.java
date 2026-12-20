package net.haeun.witchward.anomaly;

import java.util.List;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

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
	public static void startStorm(ServerWorld world) {
		world.setWeather(0, STORM_DURATION, true, true);
		WitchWardMod.LOGGER.info("Anomaly storm started");
	}

	/**
	 * 이변이 끝나면 날씨를 맑게 되돌립니다.
	 *
	 * @param world 오버월드
	 */
	public static void clearStorm(ServerWorld world) {
		world.setWeather(STORM_DURATION, 0, false, false);
		WitchWardMod.LOGGER.info("Anomaly storm cleared");
	}

	/**
	 * 웨이브 전환 위치에 피해가 없는 시각 전용 번개를 한 번 떨어뜨립니다.
	 *
	 * @param world 오버월드
	 * @param positions 웨이브 소환 위치
	 */
	public static void strikeVisualLightning(ServerWorld world, List<BlockPos> positions) {
		BlockPos pos;
		if (!positions.isEmpty()) {
			pos = positions.get(0);
		} else if (!world.getPlayers().isEmpty()) {
			pos = world.getPlayers().get(0).getBlockPos();
		} else {
			pos = world.getSpawnPos();
		}
		LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
		if (lightning == null) {
			WitchWardMod.LOGGER.warn("Failed to create visual lightning for anomaly wave");
			return;
		}
		lightning.refreshPositionAfterTeleport(Vec3d.ofBottomCenter(pos));
		lightning.setCosmetic(true);
		world.spawnEntity(lightning);
		WitchWardMod.LOGGER.info("Anomaly visual lightning struck at {}", pos);
	}
}
