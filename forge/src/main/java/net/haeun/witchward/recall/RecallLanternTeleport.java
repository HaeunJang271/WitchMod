package net.haeun.witchward.recall;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 귀환 등불의 안전 좌표 탐색과 순간이동을 담당합니다.
 */
public final class RecallLanternTeleport {
	private static final int[][] OFFSETS = {
			{0, 0},
			{1, 0},
			{-1, 0},
			{0, 1},
			{0, -1},
			{1, 1},
			{1, -1},
			{-1, 1},
			{-1, -1}
	};

	private RecallLanternTeleport() {
	}

	/**
	 * 귀속 블록 위에서 설 수 있는 위치를 찾습니다.
	 *
	 * @param world 월드
	 * @param bound 귀속 블록
	 * @return 설 수 있는 발 위치, 없으면 null
	 */
	public static BlockPos findSafe(Level world, BlockPos bound) {
		for (int[] offset : OFFSETS) {
			BlockPos feet = bound.offset(offset[0], 1, offset[1]);
			if (canStand(world, feet)) {
				return feet;
			}
		}
		for (int y = 2; y <= 4; y++) {
			BlockPos feet = bound.above(y);
			if (canStand(world, feet)) {
				return feet;
			}
		}
		return null;
	}

	/**
	 * 플레이어를 안전 좌표로 옮기고 소리와 파티클을 냅니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param feet 도착 발 위치
	 */
	public static void teleport(ServerLevel world, ServerPlayer player, BlockPos feet) {
		double x = feet.getX() + 0.5D;
		double y = feet.getY();
		double z = feet.getZ() + 0.5D;
		world.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.4D, 0.6D, 0.4D, 0.05D);
		player.teleportTo(world, x, y, z, player.getYRot(), player.getXRot());
		world.playSound(null, feet, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
		world.sendParticles(ParticleTypes.END_ROD, x, y + 1.0D, z, 16, 0.3D, 0.5D, 0.3D, 0.02D);
		world.sendParticles(ParticleTypes.PORTAL, x, y + 1.0D, z, 24, 0.4D, 0.6D, 0.4D, 0.05D);
		WitchWardMod.LOGGER.info("{} recalled to {}, {}, {}", player.getName().getString(), feet.getX(), feet.getY(), feet.getZ());
	}

	private static boolean canStand(Level world, BlockPos feet) {
		BlockPos head = feet.above();
		BlockPos below = feet.below();
		return isFree(world, feet) && isFree(world, head) && !isFree(world, below);
	}

	private static boolean isFree(Level world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		return state.getCollisionShape(world, pos).isEmpty();
	}
}
