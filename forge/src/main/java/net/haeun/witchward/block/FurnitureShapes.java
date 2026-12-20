package net.haeun.witchward.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 가구 모델 크기에 맞춘 충돌 상자입니다.
 */
public final class FurnitureShapes {
	public static final VoxelShape CRYSTAL_LAMP = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 15.0D, 12.0D);
	public static final VoxelShape HERB_POT = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 14.0D, 12.0D);
	private static final VoxelShape RACK_NORTH_SOUTH = Block.box(1.0D, 0.0D, 5.0D, 15.0D, 15.0D, 11.0D);
	private static final VoxelShape RACK_EAST_WEST = Block.box(5.0D, 0.0D, 1.0D, 11.0D, 15.0D, 15.0D);

	private FurnitureShapes() {
	}

	/**
	 * 건조대 방향에 맞는 충돌 상자를 반환합니다.
	 *
	 * @param facing 수평 방향
	 * @return 회전된 상자
	 */
	public static VoxelShape dryingRack(Direction facing) {
		return facing.getAxis() == Direction.Axis.X ? RACK_EAST_WEST : RACK_NORTH_SOUTH;
	}
}
