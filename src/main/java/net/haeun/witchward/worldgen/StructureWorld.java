package net.haeun.witchward.worldgen;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.WorldAccess;

/**
 * 구조물 배치에 쓰는 지면 검사와 블록 설치 도우미입니다.
 */
public final class StructureWorld {
	private StructureWorld() {
	}

	/**
	 * 지정 좌표의 지면 Y를 찾습니다.
	 *
	 * @param world 월드
	 * @param x X
	 * @param z Z
	 * @return 고체 지면 Y, 없으면 최솟값
	 */
	public static int groundY(WorldAccess world, int x, int z) {
		int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
		BlockPos.Mutable pos = new BlockPos.Mutable(x, top, z);
		while (pos.getY() > world.getBottomY() + 1) {
			BlockState state = world.getBlockState(pos);
			if (!state.isAir() && state.getFluidState().isEmpty() && state.isOpaqueFullCube(world, pos)) {
				return pos.getY();
			}
			pos.move(Direction.DOWN);
		}
		return Integer.MIN_VALUE;
	}

	/**
	 * 중심 주변이 평평하고 물이 없는지 확인합니다.
	 *
	 * @param world 월드
	 * @param center 중심
	 * @param radius 반경
	 * @param maxDelta 허용 높이 차
	 * @return 생성 가능하면 true
	 */
	public static boolean isFlatEnough(WorldAccess world, BlockPos center, int radius, int maxDelta) {
		int base = groundY(world, center.getX(), center.getZ());
		if (base == Integer.MIN_VALUE || base < world.getSeaLevel() - 1) {
			return false;
		}
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				int y = groundY(world, center.getX() + dx, center.getZ() + dz);
				if (y == Integer.MIN_VALUE || !StructureRules.withinHeightDelta(base, y, maxDelta)) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * 블록을 설치합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @param state 블록 상태
	 */
	public static void set(WorldAccess world, BlockPos pos, BlockState state) {
		world.setBlockState(pos, state, Block.NOTIFY_ALL);
	}

	/**
	 * 상자를 놓고 루트 테이블을 연결합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @param facing 방향
	 * @param lootTable 루트 테이블
	 * @param seed 시드
	 */
	public static void placeChest(WorldAccess world, BlockPos pos, Direction facing, Identifier lootTable, long seed) {
		set(world, pos, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, facing));
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity instanceof LootableContainerBlockEntity chest) {
			chest.setLootTable(lootTable, seed);
			return;
		}
		WitchWardMod.LOGGER.warn("Chest loot table was not applied at {}", pos);
	}

	/**
	 * 결계석 초기 마력을 설정합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @param energy 마력
	 */
	public static void chargeWard(WorldAccess world, BlockPos pos, int energy) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity instanceof WardStoneBlockEntity wardStone) {
			wardStone.setEnergy(energy);
			return;
		}
		WitchWardMod.LOGGER.warn("Ward stone energy was not applied at {}", pos);
	}
}
