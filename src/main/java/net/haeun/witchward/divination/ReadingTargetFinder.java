package net.haeun.witchward.divination;

import java.util.Optional;

import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * 점술 테이블에서 리딩을 받을 상대를 찾습니다.
 */
public final class ReadingTargetFinder {
	public static final double RANGE = 8.0D;

	private ReadingTargetFinder() {
	}

	/**
	 * 바라보는 플레이어를 우선하고, 없으면 테이블 근처의 다른 플레이어를 고릅니다.
	 *
	 * @param world 서버 월드
	 * @param reader 리딩하는 플레이어
	 * @param tablePos 테이블 위치
	 * @return 상대 플레이어
	 */
	public static Optional<ServerPlayerEntity> find(ServerWorld world, ServerPlayerEntity reader, BlockPos tablePos) {
		Optional<ServerPlayerEntity> looked = findLookedPlayer(reader);
		if (looked.isPresent()) {
			return looked;
		}
		ServerPlayerEntity nearest = null;
		double best = RANGE * RANGE;
		for (ServerPlayerEntity other : world.getPlayers()) {
			if (other == reader || !other.isAlive()) {
				continue;
			}
			double distance = other.squaredDistanceTo(tablePos.getX() + 0.5D, tablePos.getY() + 0.5D, tablePos.getZ() + 0.5D);
			if (distance <= best) {
				best = distance;
				nearest = other;
			}
		}
		return Optional.ofNullable(nearest);
	}

	private static Optional<ServerPlayerEntity> findLookedPlayer(ServerPlayerEntity reader) {
		Vec3d start = reader.getCameraPosVec(1.0F);
		Vec3d look = reader.getRotationVec(1.0F);
		Vec3d end = start.add(look.multiply(RANGE));
		Box box = reader.getBoundingBox().stretch(look.multiply(RANGE)).expand(1.0D);
		EntityHitResult hit = ProjectileUtil.raycast(
				reader,
				start,
				end,
				box,
				entity -> entity instanceof ServerPlayerEntity player && player != reader && player.isAlive(),
				RANGE * RANGE
		);
		if (hit != null && hit.getEntity() instanceof ServerPlayerEntity player) {
			return Optional.of(player);
		}
		return Optional.empty();
	}
}
