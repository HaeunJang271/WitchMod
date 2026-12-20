package net.haeun.witchward.worldgen;

import com.mojang.serialization.Codec;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 마녀 오두막을 코드로 배치합니다.
 */
public class WitchCottageFeature extends Feature<NoneFeatureConfiguration> {
	/**
	 * 마녀 오두막 피처를 생성합니다.
	 *
	 * @param codec 설정 코덱
	 */
	public WitchCottageFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		return place(context.level(), context.origin(), context.random(), false);
	}

	/**
	 * 마녀 오두막을 배치합니다.
	 *
	 * @param world 월드
	 * @param origin 기준 위치
	 * @param random 난수
	 * @param force 평평하지 않아도 설치하면 true
	 * @return 설치에 성공하면 true
	 */
	public static boolean place(WorldGenLevel world, BlockPos origin, RandomSource random, boolean force) {
		if (!force && !StructureWorld.isFlatEnough(world, origin, StructureRules.COTTAGE_RADIUS, StructureRules.MAX_HEIGHT_DELTA)) {
			return false;
		}
		int floorY = StructureWorld.groundY(world, origin.getX(), origin.getZ());
		if (floorY == Integer.MIN_VALUE) {
			WitchWardMod.LOGGER.warn("Skipped witch cottage because ground was missing at {}", origin);
			return false;
		}
		BlockPos center = new BlockPos(origin.getX(), floorY, origin.getZ());
		clearAndFloor(world, center);
		buildWalls(world, center);
		buildRoof(world, center);
		furnish(world, center, random);
		WitchWardMod.LOGGER.info("Placed witch cottage at {}", center);
		return true;
	}

	private static void clearAndFloor(WorldGenLevel world, BlockPos center) {
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				StructureWorld.set(world, center.offset(dx, 0, dz), Blocks.SPRUCE_PLANKS.defaultBlockState());
				for (int dy = 1; dy <= 8; dy++) {
					StructureWorld.set(world, center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
				}
			}
		}
	}

	private static void buildWalls(WorldGenLevel world, BlockPos center) {
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
				if (!edge) {
					continue;
				}
				boolean corner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
				for (int dy = 1; dy <= 3; dy++) {
					BlockPos pos = center.offset(dx, dy, dz);
					if (corner) {
						StructureWorld.set(world, pos, Blocks.COBBLESTONE.defaultBlockState());
					} else if (dz == -3 && dx == 0 && dy <= 2) {
						placeDoor(world, center.offset(0, 1, -3), dy);
					} else if (dy == 2 && (dx == 0 || dz == 0) && !(dz == -3 && dx == 0)) {
						StructureWorld.set(world, pos, Blocks.GLASS_PANE.defaultBlockState());
					} else {
						StructureWorld.set(world, pos, Blocks.SPRUCE_PLANKS.defaultBlockState());
					}
				}
			}
		}
	}

	private static void placeDoor(WorldGenLevel world, BlockPos lower, int dy) {
		BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, Direction.NORTH)
				.setValue(DoorBlock.HALF, dy == 1 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER);
		StructureWorld.set(world, dy == 1 ? lower : lower.above(), door);
	}

	private static void buildRoof(WorldGenLevel world, BlockPos center) {
		for (int layer = 0; layer <= 3; layer++) {
			int radius = 3 - layer;
			int y = 4 + layer;
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					StructureWorld.set(world, center.offset(dx, y, dz), Blocks.SPRUCE_PLANKS.defaultBlockState());
				}
			}
		}
	}

	private static void furnish(WorldGenLevel world, BlockPos center, RandomSource random) {
		BlockPos campfire = center.offset(-2, 0, 1);
		StructureWorld.set(world, campfire, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
		StructureWorld.set(world, campfire.above(), ModBlocks.WITCH_CAULDRON.defaultBlockState());
		StructureWorld.set(world, center.offset(2, 1, 1), ModBlocks.INCENSE_BURNER.defaultBlockState());
		BlockPos ward = center.offset(0, 1, 2);
		StructureWorld.set(world, ward, ModBlocks.WARD_STONE.defaultBlockState());
		StructureWorld.chargeWard(world, ward, StructureRules.COTTAGE_WARD_ENERGY);
		StructureWorld.placeChest(
				world,
				center.offset(2, 1, -1),
				Direction.WEST,
				WitchWardMod.id("chests/witch_cottage"),
				random.nextLong()
		);
		StructureWorld.set(world, center.offset(-1, 1, 0), Blocks.PURPLE_CARPET.defaultBlockState());
		StructureWorld.set(world, center.offset(0, 1, 0), Blocks.PURPLE_CARPET.defaultBlockState());
		StructureWorld.set(world, center.offset(1, 1, 0), Blocks.PURPLE_CARPET.defaultBlockState());
		StructureWorld.set(world, center.offset(0, 1, -1), Blocks.PURPLE_CARPET.defaultBlockState());
	}
}
