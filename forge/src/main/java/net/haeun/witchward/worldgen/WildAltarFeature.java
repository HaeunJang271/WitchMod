package net.haeun.witchward.worldgen;

import com.mojang.serialization.Codec;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 야생 폐허 제단을 코드로 배치합니다.
 */
public class WildAltarFeature extends Feature<NoneFeatureConfiguration> {
	/**
	 * 야생 제단 피처를 생성합니다.
	 *
	 * @param codec 설정 코덱
	 */
	public WildAltarFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		return place(context.level(), context.origin(), context.random(), false);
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
	public static boolean place(WorldGenLevel world, BlockPos origin, RandomSource random, boolean force) {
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
				StructureWorld.set(world, center.offset(dx, 0, dz), moss
						? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
						: Blocks.STONE_BRICKS.defaultBlockState());
				for (int dy = 1; dy <= 4; dy++) {
					StructureWorld.set(world, center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
				}
			}
		}
		placePillar(world, center.offset(-2, 1, -2));
		placePillar(world, center.offset(2, 1, -2));
		placePillar(world, center.offset(-2, 1, 2));
		placePillar(world, center.offset(2, 1, 2));
		StructureWorld.set(world, center.above(), ModBlocks.ALTAR.defaultBlockState());
		StructureWorld.placeChest(
				world,
				center.offset(0, 1, 2),
				Direction.NORTH,
				WitchWardMod.id("chests/wild_altar"),
				random.nextLong()
		);
		WitchWardMod.LOGGER.info("Placed wild altar at {}", center);
		return true;
	}

	private static void placePillar(WorldGenLevel world, BlockPos base) {
		StructureWorld.set(world, base, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
		StructureWorld.set(world, base.above(), Blocks.STONE_BRICK_WALL.defaultBlockState());
		StructureWorld.set(
				world,
				base.above(2),
				Blocks.PURPLE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1).setValue(CandleBlock.LIT, true)
		);
	}
}
