package net.haeun.witchward.ward;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 로드된 결계석 위치를 월드별로 추적합니다.
 * 스폰 차단처럼 자주 조회되는 경로에서 청크 전체 검색을 피하기 위한 구성입니다.
 */
public final class WardStoneTracker {
	private static final WardStoneTracker INSTANCE = new WardStoneTracker(WitchWardMod.LOGGER);

	private final Logger logger;
	private final Map<RegistryKey<World>, Set<BlockPos>> stonesByWorld = new ConcurrentHashMap<>();

	/**
	 * 추적기를 생성합니다.
	 *
	 * @param logger 로거
	 */
	public WardStoneTracker(Logger logger) {
		this.logger = logger;
	}

	/**
	 * 모드 전역 추적기를 반환합니다.
	 *
	 * @return 싱글턴 추적기
	 */
	public static WardStoneTracker getInstance() {
		return INSTANCE;
	}

	/**
	 * 결계석을 추적 목록에 추가합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 */
	public void add(World world, BlockPos pos) {
		if (world == null || pos == null) {
			logger.warn("Skipped ward stone registration because world or pos was null");
			return;
		}
		stonesByWorld.computeIfAbsent(world.getRegistryKey(), key -> ConcurrentHashMap.newKeySet()).add(pos.toImmutable());
	}

	/**
	 * 결계석을 추적 목록에서 제거합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 */
	public void remove(World world, BlockPos pos) {
		if (world == null || pos == null) {
			logger.warn("Skipped ward stone removal because world or pos was null");
			return;
		}
		Set<BlockPos> stones = stonesByWorld.get(world.getRegistryKey());
		if (stones != null) {
			stones.remove(pos);
		}
	}

	/**
	 * 월드가 언로드되면 해당 추적 목록을 비웁니다.
	 *
	 * @param world 서버 월드
	 */
	public void clear(ServerWorld world) {
		if (world == null) {
			logger.warn("Skipped ward tracker clear because world was null");
			return;
		}
		stonesByWorld.remove(world.getRegistryKey());
	}

	/**
	 * 로드된 결계석 위치를 반환합니다.
	 *
	 * @param world 월드
	 * @return 읽기 전용 위치 목록
	 */
	public Set<BlockPos> getLoadedStones(World world) {
		if (world == null) {
			logger.warn("Loaded ward query received a null world");
			return Set.of();
		}
		Set<BlockPos> stones = stonesByWorld.get(world.getRegistryKey());
		if (stones == null || stones.isEmpty()) {
			return Set.of();
		}
		return Collections.unmodifiableSet(stones);
	}

	/**
	 * 에너지가 1 이상인 결계석 위치를 반환합니다.
	 *
	 * @param world 서버 월드
	 * @return 활성 결계석 목록
	 */
	public List<BlockPos> getActiveStones(ServerWorld world) {
		List<BlockPos> active = new ArrayList<>();
		for (BlockPos stonePos : getLoadedStones(world)) {
			BlockEntity blockEntity = world.getBlockEntity(stonePos);
			if (blockEntity instanceof WardStoneBlockEntity wardStone && WardEnergy.isActive(wardStone.getEnergy())) {
				active.add(stonePos);
			}
		}
		return active;
	}

	/**
	 * 지정 반경 안에서 가장 가까운 결계석을 찾습니다.
	 *
	 * @param world 서버 월드
	 * @param origin 기준 위치
	 * @param radius 검색 반경
	 * @return 가장 가까운 결계석 위치, 없으면 null
	 */
	public BlockPos findNearestStone(ServerWorld world, BlockPos origin, int radius) {
		BlockPos nearest = null;
		double best = (double) radius * (double) radius;
		for (BlockPos stonePos : getLoadedStones(world)) {
			double distance = stonePos.getSquaredDistance(origin);
			if (distance <= best) {
				best = distance;
				nearest = stonePos;
			}
		}
		return nearest;
	}

	/**
	 * 활성 결계석이 하나라도 있는지 확인합니다.
	 *
	 * @param world 서버 월드
	 * @return 활성 결계석이 있으면 true
	 */
	public boolean hasActiveWard(ServerWorld world) {
		return !getActiveStones(world).isEmpty();
	}

	/**
	 * 해당 좌표가 활성 결계석의 보호 반경 안인지 확인합니다.
	 *
	 * @param world 서버 월드
	 * @param x 대상 X
	 * @param y 대상 Y
	 * @param z 대상 Z
	 * @return 활성 결계 안이면 true
	 */
	public boolean isProtected(ServerWorld world, double x, double y, double z) {
		if (world == null) {
			logger.warn("Protection query received a null world");
			return false;
		}
		Set<BlockPos> stones = stonesByWorld.get(world.getRegistryKey());
		if (stones == null || stones.isEmpty()) {
			return false;
		}
		for (BlockPos stonePos : stones) {
			if (!WardProtection.isInside(
					stonePos.getX(),
					stonePos.getY(),
					stonePos.getZ(),
					x,
					y,
					z,
					WardConstants.protectionRadius()
			)) {
				continue;
			}
			BlockEntity blockEntity = world.getBlockEntity(stonePos);
			if (blockEntity instanceof WardStoneBlockEntity wardStone && WardEnergy.isActive(wardStone.getEnergy())) {
				return true;
			}
		}
		return false;
	}
}
