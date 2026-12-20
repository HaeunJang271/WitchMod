package net.haeun.witchward.ritual;

import java.util.List;

import net.haeun.witchward.block.entity.AltarBlockEntity;
import net.haeun.witchward.registry.ModBlocks;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.block.AbstractCandleBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * 월드에서 3×3 마법진과 중앙 달빛 이슬을 찾습니다.
 */
public final class ChalkCircleFinder {
	private ChalkCircleFinder() {
	}

	/**
	 * 클릭한 위치에서 의식 중앙을 찾습니다.
	 * 바닥을 클릭하면 마법진과 같은 높이의 중앙을 고릅니다.
	 *
	 * @param world 월드
	 * @param clicked 클릭한 위치
	 * @return 네 귀퉁이 마법진이 둘러싼 중앙, 없으면 null
	 */
	public static BlockPos resolveCenter(World world, BlockPos clicked) {
		if (hasCornerCircles(world, clicked)) {
			return clicked.toImmutable();
		}
		BlockPos above = clicked.up();
		if (hasCornerCircles(world, above)) {
			return above.toImmutable();
		}
		return null;
	}

	/**
	 * 클릭한 블록이 의식 중심으로 쓸 수 있는지 확인합니다.
	 *
	 * @param world 월드
	 * @param pos 위치
	 * @return 네 귀퉁이 마법진이 있으면 true
	 */
	public static boolean isCenter(World world, BlockPos pos) {
		return resolveCenter(world, pos) != null;
	}

	/**
	 * 중앙을 기준으로 대형 협동 의식 배치가 완성됐는지 확인합니다.
	 *
	 * @param world 월드
	 * @param center 중앙 위치
	 * @return 네 귀퉁이 마법진과 네 방향의 켜진 양초가 있으면 true
	 */
	public static boolean isLargeCircle(World world, BlockPos center) {
		int corners = 0;
		int candles = 0;
		for (int[] offset : ChalkCircleRules.CORNER_OFFSETS) {
			if (world.getBlockState(center.add(offset[0], 0, offset[1])).isOf(ModBlocks.CHALK_CIRCLE)) {
				corners++;
			}
		}
		for (int[] offset : ChalkCircleRules.SIDE_OFFSETS) {
			if (findLitCandle(world, center.add(offset[0], 0, offset[1])) != CandleColor.OTHER
					|| AbstractCandleBlock.isLitCandle(world.getBlockState(center.add(offset[0], 1, offset[1])))) {
				candles++;
			}
		}
		return ChalkCircleRules.matchesPhotoLayout(corners, candles);
	}

	/**
	 * 네 방향 양초 색을 집계합니다.
	 *
	 * @param world 월드
	 * @param center 중앙 위치
	 * @return 양초 집계
	 */
	public static CandleTally tallyCandles(World world, BlockPos center) {
		CandleTally tally = new CandleTally();
		for (int[] offset : ChalkCircleRules.SIDE_OFFSETS) {
			BlockPos side = center.add(offset[0], 0, offset[1]);
			CandleColor color = findLitCandle(world, side);
			if (color == CandleColor.OTHER) {
				color = colorOfLitCandle(world.getBlockState(side.up()));
			}
			tally.add(color);
		}
		return tally;
	}

	private static boolean hasCornerCircles(World world, BlockPos center) {
		for (int[] offset : ChalkCircleRules.CORNER_OFFSETS) {
			if (!world.getBlockState(center.add(offset[0], 0, offset[1])).isOf(ModBlocks.CHALK_CIRCLE)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 중앙에 달빛 이슬이 있는지 확인합니다.
	 *
	 * @param world 월드
	 * @param center 중앙 위치
	 * @return 제단 또는 드랍 아이템에 있으면 true
	 */
	public static boolean hasMoonDew(World world, BlockPos center) {
		if (world.getBlockEntity(center) instanceof AltarBlockEntity altar && altar.hasMoonDew()) {
			return true;
		}
		return findMoonDewEntity(world, center) != null;
	}

	/**
	 * 중앙의 달빛 이슬 1개를 소모합니다.
	 *
	 * @param world 월드
	 * @param center 중앙 위치
	 * @return 소모했으면 true
	 */
	public static boolean consumeMoonDew(World world, BlockPos center) {
		if (world.getBlockEntity(center) instanceof AltarBlockEntity altar && altar.consumeMoonDew()) {
			return true;
		}
		ItemEntity dew = findMoonDewEntity(world, center);
		if (dew == null) {
			return false;
		}
		ItemStack stack = dew.getStack();
		stack.decrement(1);
		if (stack.isEmpty()) {
			dew.discard();
		} else {
			dew.setStack(stack);
		}
		return true;
	}

	/**
	 * 의식 반경 안의 접속 플레이어를 모읍니다.
	 *
	 * @param world 서버 월드
	 * @param center 중앙 위치
	 * @return 플레이어 목록
	 */
	public static List<ServerPlayerEntity> nearbyPlayers(ServerWorld world, BlockPos center) {
		return nearbyPlayers(world, center, ChalkCircleRules.PLAYER_RADIUS);
	}

	/**
	 * 지정 반경 안의 생존 플레이어를 모읍니다.
	 *
	 * @param world 서버 월드
	 * @param center 중앙 위치
	 * @param radius 반경
	 * @return 생존 플레이어 목록
	 */
	public static List<ServerPlayerEntity> nearbyPlayers(ServerWorld world, BlockPos center, int radius) {
		double cx = center.getX() + 0.5D;
		double cy = center.getY() + 0.5D;
		double cz = center.getZ() + 0.5D;
		return world.getPlayers(player -> player.isAlive()
				&& !player.isSpectator()
				&& ChalkCircleRules.withinRadius(player.squaredDistanceTo(cx, cy, cz), radius));
	}

	private static CandleColor findLitCandle(World world, BlockPos side) {
		if (AbstractCandleBlock.isLitCandle(world.getBlockState(side))) {
			return colorOfLitCandle(world.getBlockState(side));
		}
		if (AbstractCandleBlock.isLitCandle(world.getBlockState(side.up()))) {
			return colorOfLitCandle(world.getBlockState(side.up()));
		}
		return CandleColor.OTHER;
	}

	private static CandleColor colorOfLitCandle(BlockState state) {
		if (!AbstractCandleBlock.isLitCandle(state)) {
			return CandleColor.OTHER;
		}
		Block block = state.getBlock();
		Identifier id = Registries.BLOCK.getId(block);
		return CandleColor.fromBlockPath(id.getPath());
	}

	private static ItemEntity findMoonDewEntity(World world, BlockPos center) {
		Box box = new Box(center).expand(0.8D, 1.4D, 0.8D);
		List<ItemEntity> items = world.getEntitiesByClass(ItemEntity.class, box, entity -> entity.getStack().isOf(ModItems.MOON_DEW));
		return items.isEmpty() ? null : items.get(0);
	}
}
