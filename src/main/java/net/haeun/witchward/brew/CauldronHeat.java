package net.haeun.witchward.brew;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 가마솥 아래 열원으로 끓음 상태를 판정합니다.
 */
public final class CauldronHeat {
	private CauldronHeat() {
	}

	/**
	 * 가마솥 아래가 불, 캠프파이어, 용암, 마그마인지 확인합니다.
	 *
	 * @param world 월드
	 * @param cauldronPos 가마솥 위치
	 * @return 끓는 열원이면 true
	 */
	public static boolean isBoiling(World world, BlockPos cauldronPos) {
		if (world == null || cauldronPos == null) {
			return false;
		}
		BlockState below = world.getBlockState(cauldronPos.down());
		if (below.isOf(Blocks.FIRE) || below.isOf(Blocks.SOUL_FIRE) || below.isOf(Blocks.LAVA) || below.isOf(Blocks.MAGMA_BLOCK)) {
			return true;
		}
		if (below.isOf(Blocks.CAMPFIRE) || below.isOf(Blocks.SOUL_CAMPFIRE)) {
			return Boolean.TRUE.equals(below.get(CampfireBlock.LIT));
		}
		return false;
	}
}
