package net.haeun.witchward.worldgen;

import com.mojang.serialization.Codec;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * 마녀 오두막을 코드로 배치합니다.
 */
public class WitchCottageFeature extends Feature<DefaultFeatureConfig> {
	/**
	 * 마녀 오두막 피처를 생성합니다.
	 *
	 * @param codec 설정 코덱
	 */
	public WitchCottageFeature(Codec<DefaultFeatureConfig> codec) {
		super(codec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		return place(context.getWorld(), context.getOrigin(), context.getRandom(), false);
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
	public static boolean place(StructureWorldAccess world, BlockPos origin, Random random, boolean force) {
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

	private static void clearAndFloor(StructureWorldAccess world, BlockPos center) {
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				StructureWorld.set(world, center.add(dx, 0, dz), Blocks.SPRUCE_PLANKS.getDefaultState());
				for (int dy = 1; dy <= 8; dy++) {
					StructureWorld.set(world, center.add(dx, dy, dz), Blocks.AIR.getDefaultState());
				}
			}
		}
	}

	private static void buildWalls(StructureWorldAccess world, BlockPos center) {
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
				if (!edge) {
					continue;
				}
				boolean corner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
				for (int dy = 1; dy <= 3; dy++) {
					BlockPos pos = center.add(dx, dy, dz);
					if (corner) {
						StructureWorld.set(world, pos, Blocks.COBBLESTONE.getDefaultState());
					} else if (dz == -3 && dx == 0 && dy <= 2) {
						placeDoor(world, center.add(0, 1, -3), dy);
					} else if (dy == 2 && (dx == 0 || dz == 0) && !(dz == -3 && dx == 0)) {
						StructureWorld.set(world, pos, Blocks.GLASS_PANE.getDefaultState());
					} else {
						StructureWorld.set(world, pos, Blocks.SPRUCE_PLANKS.getDefaultState());
					}
				}
			}
		}
	}

	private static void placeDoor(StructureWorldAccess world, BlockPos lower, int dy) {
		BlockState door = Blocks.SPRUCE_DOOR.getDefaultState()
				.with(DoorBlock.FACING, Direction.NORTH)
				.with(DoorBlock.HALF, dy == 1 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER);
		StructureWorld.set(world, dy == 1 ? lower : lower.up(), door);
	}

	private static void buildRoof(StructureWorldAccess world, BlockPos center) {
		for (int layer = 0; layer <= 3; layer++) {
			int radius = 3 - layer;
			int y = 4 + layer;
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					StructureWorld.set(world, center.add(dx, y, dz), Blocks.SPRUCE_PLANKS.getDefaultState());
				}
			}
		}
	}

	private static void furnish(StructureWorldAccess world, BlockPos center, Random random) {
		BlockPos campfire = center.add(-2, 0, 1);
		StructureWorld.set(world, campfire, Blocks.CAMPFIRE.getDefaultState().with(CampfireBlock.LIT, true));
		StructureWorld.set(world, campfire.up(), ModBlocks.WITCH_CAULDRON.getDefaultState());
		StructureWorld.set(world, center.add(2, 1, 1), ModBlocks.INCENSE_BURNER.getDefaultState());
		BlockPos ward = center.add(0, 1, 2);
		StructureWorld.set(world, ward, ModBlocks.WARD_STONE.getDefaultState());
		StructureWorld.chargeWard(world, ward, StructureRules.COTTAGE_WARD_ENERGY);
		StructureWorld.placeChest(
				world,
				center.add(2, 1, -1),
				Direction.WEST,
				WitchWardMod.id("chests/witch_cottage"),
				random.nextLong()
		);
		StructureWorld.set(world, center.add(-1, 1, 0), Blocks.PURPLE_CARPET.getDefaultState());
		StructureWorld.set(world, center.add(0, 1, 0), Blocks.PURPLE_CARPET.getDefaultState());
		StructureWorld.set(world, center.add(1, 1, 0), Blocks.PURPLE_CARPET.getDefaultState());
		StructureWorld.set(world, center.add(0, 1, -1), Blocks.PURPLE_CARPET.getDefaultState());
	}
}
