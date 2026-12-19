package net.haeun.witchward.brew;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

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
	public static boolean isBoiling(Level world, BlockPos cauldronPos) {
		if (world == null || cauldronPos == null) {
			return false;
		}
		BlockState below = world.getBlockState(cauldronPos.below());
		if (below.is(Blocks.FIRE) || below.is(Blocks.SOUL_FIRE) || below.is(Blocks.LAVA) || below.is(Blocks.MAGMA_BLOCK)) {
			return true;
		}
		if (below.is(Blocks.CAMPFIRE) || below.is(Blocks.SOUL_CAMPFIRE)) {
			return Boolean.TRUE.equals(below.getValue(CampfireBlock.LIT));
		}
		return false;
	}
}
