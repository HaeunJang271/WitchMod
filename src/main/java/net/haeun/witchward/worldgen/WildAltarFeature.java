package net.haeun.witchward.worldgen;

import com.mojang.serialization.Codec;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * 야생 폐허 제단을 코드로 배치합니다.
 */
public class WildAltarFeature extends Feature<DefaultFeatureConfig> {
	/**
	 * 야생 제단 피처를 생성합니다.
	 *
	 * @param codec 설정 코덱
	 */
	public WildAltarFeature(Codec<DefaultFeatureConfig> codec) {
		super(codec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		return place(context.getWorld(), context.getOrigin(), context.getRandom(), false);
	}

	/**
	 * 야생 제단을 배치합니다.
	 *
	 * @param world 월드
	 * @param origin 기준 위치
	 * @param random 난수
	 * @param force 평평하지 않아도 설치하면 true
	 * @return 설치에 성공하면 true
	 */
	public static boolean place(StructureWorldAccess world, BlockPos origin, Random random, boolean force) {
		if (!force && !StructureWorld.isFlatEnough(world, origin, StructureRules.ALTAR_RADIUS, StructureRules.MAX_HEIGHT_DELTA)) {
			return false;
		}
		int floorY = StructureWorld.groundY(world, origin.getX(), origin.getZ());
		if (floorY == Integer.MIN_VALUE) {
			WitchWardMod.LOGGER.warn("Skipped wild altar because ground was missing at {}", origin);
			return false;
		}
		BlockPos center = new BlockPos(origin.getX(), floorY, origin.getZ());
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				boolean moss = (dx + dz) % 2 == 0;
				StructureWorld.set(world, center.add(dx, 0, dz), moss
						? Blocks.MOSSY_COBBLESTONE.getDefaultState()
						: Blocks.STONE_BRICKS.getDefaultState());
				for (int dy = 1; dy <= 4; dy++) {
					StructureWorld.set(world, center.add(dx, dy, dz), Blocks.AIR.getDefaultState());
				}
			}
		}
		placePillar(world, center.add(-2, 1, -2));
		placePillar(world, center.add(2, 1, -2));
		placePillar(world, center.add(-2, 1, 2));
		placePillar(world, center.add(2, 1, 2));
		StructureWorld.set(world, center.up(), ModBlocks.ALTAR.getDefaultState());
		StructureWorld.placeChest(
				world,
				center.add(0, 1, 2),
				Direction.NORTH,
				WitchWardMod.id("chests/wild_altar"),
				random.nextLong()
		);
		WitchWardMod.LOGGER.info("Placed wild altar at {}", center);
		return true;
	}

	private static void placePillar(StructureWorldAccess world, BlockPos base) {
		StructureWorld.set(world, base, Blocks.MOSSY_STONE_BRICKS.getDefaultState());
		StructureWorld.set(world, base.up(), Blocks.STONE_BRICK_WALL.getDefaultState());
		StructureWorld.set(
				world,
				base.up(2),
				Blocks.PURPLE_CANDLE.getDefaultState().with(CandleBlock.CANDLES, 1).with(CandleBlock.LIT, true)
		);
	}
}
