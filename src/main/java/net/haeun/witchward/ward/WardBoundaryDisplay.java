package net.haeun.witchward.ward;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.joml.Vector3f;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/**
 * 결계석을 조사하면 보호 반경 원을 잠시 보여 줍니다.
 */
public final class WardBoundaryDisplay {
	private static final DustParticleEffect RING = new DustParticleEffect(new Vector3f(0.62F, 0.22F, 0.90F), 1.35F);
	private static final Map<RevealKey, Integer> REVEALS = new ConcurrentHashMap<>();

	private WardBoundaryDisplay() {
	}

	/**
	 * 해당 결계석의 경계를 잠시 표시합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 결계석 위치
	 */
	public static void reveal(ServerWorld world, BlockPos pos) {
		if (world == null || pos == null) {
			WitchWardMod.LOGGER.warn("Skipped ward boundary reveal because world or pos was null");
			return;
		}
		REVEALS.put(new RevealKey(world.getRegistryKey(), pos.toImmutable()), WardBoundary.REVEAL_TICKS);
		spawnRing(world, pos);
		WitchWardMod.LOGGER.info("Revealed ward boundary at {}", pos);
	}

	/**
	 * 표시 중인 결계 경계를 유지합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 결계석 위치
	 */
	public static void tick(ServerWorld world, BlockPos pos) {
		if (world == null || pos == null) {
			return;
		}
		RevealKey key = new RevealKey(world.getRegistryKey(), pos);
		Integer remaining = REVEALS.get(key);
		if (remaining == null) {
			return;
		}
		if (remaining <= 1) {
			REVEALS.remove(key);
			return;
		}
		int next = remaining - 1;
		REVEALS.put(key, next);
		if (WardBoundary.shouldPulse(next)) {
			spawnRing(world, pos);
		}
	}

	private static void spawnRing(ServerWorld world, BlockPos pos) {
		double centerX = pos.getX() + 0.5D;
		double centerZ = pos.getZ() + 0.5D;
		double radius = WardConstants.protectionRadius();
		for (int i = 0; i < WardBoundary.SEGMENTS; i++) {
			double x = WardBoundary.pointX(centerX, radius, i, WardBoundary.SEGMENTS);
			double z = WardBoundary.pointZ(centerZ, radius, i, WardBoundary.SEGMENTS);
			int groundY = world.getTopY(Heightmap.Type.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
			world.spawnParticles(RING, x, groundY + 0.15D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			world.spawnParticles(RING, x, pos.getY() + 0.6D, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}
	}

	private record RevealKey(RegistryKey<World> worldKey, BlockPos pos) {
	}
}
