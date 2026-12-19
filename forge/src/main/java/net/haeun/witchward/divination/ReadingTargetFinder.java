package net.haeun.witchward.divination;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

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
	public static Optional<ServerPlayer> find(ServerLevel world, ServerPlayer reader, BlockPos tablePos) {
		Optional<ServerPlayer> looked = findLookedPlayer(reader);
		if (looked.isPresent()) {
			return looked;
		}
		ServerPlayer nearest = null;
		double best = RANGE * RANGE;
		for (ServerPlayer other : world.players()) {
			if (other == reader || !other.isAlive()) {
				continue;
			}
			double distance = other.distanceToSqr(tablePos.getX() + 0.5D, tablePos.getY() + 0.5D, tablePos.getZ() + 0.5D);
			if (distance <= best) {
				best = distance;
				nearest = other;
			}
		}
		return Optional.ofNullable(nearest);
	}

	private static Optional<ServerPlayer> findLookedPlayer(ServerPlayer reader) {
		Vec3 start = reader.getEyePosition(1.0F);
		Vec3 look = reader.getViewVector(1.0F);
		Vec3 end = start.add(look.scale(RANGE));
		AABB box = reader.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.0D);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(
				reader,
				start,
				end,
				box,
				entity -> entity instanceof ServerPlayer player && player != reader && player.isAlive(),
				RANGE * RANGE
		);
		if (hit != null && hit.getEntity() instanceof ServerPlayer player) {
			return Optional.of(player);
		}
		return Optional.empty();
	}
}
