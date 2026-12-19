package net.haeun.witchward.block;

import net.haeun.witchward.ritual.ChalkCircleRules;
import net.haeun.witchward.ritual.CoopRitualManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/**
 * 바닥에 그리는 납작한 마법진 룬 타일입니다.
 * 충돌 높이는 0이고, 윗면은 양초를 받칩니다.
 */
public class ChalkCircleBlock extends Block {
	private static final VoxelShape OUTLINE = Block.createCuboidShape(
			0.0D,
			0.0D,
			0.0D,
			16.0D,
			ChalkCircleRules.OUTLINE_HEIGHT,
			16.0D
	);
	private static final VoxelShape SUPPORT = Block.createCuboidShape(
			0.0D,
			0.0D,
			0.0D,
			16.0D,
			ChalkCircleRules.CANDLE_SUPPORT_HEIGHT,
			16.0D
	);

	/**
	 * 마법진 블록을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public ChalkCircleBlock(Settings settings) {
		super(settings);
	}

	/**
	 * 클릭할 수 있게 선택 상자만 얇게 둡니다.
	 *
	 * @param state 블록 상태
	 * @param world 월드
	 * @param pos 위치
	 * @param context 모양 문맥
	 * @return 얇은 마법진 상자
	 */
	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return OUTLINE;
	}

	/**
	 * 바닥에 그린 마법진이라 충돌 높이를 0으로 둡니다.
	 *
	 * @param state 블록 상태
	 * @param world 월드
	 * @param pos 위치
	 * @param context 모양 문맥
	 * @return 빈 충돌 상자
	 */
	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return VoxelShapes.empty();
	}

	/**
	 * 충돌이 없어도 양초가 마법진 윗면에 놓이게 받침 면을 제공합니다.
	 *
	 * @param state 블록 상태
	 * @param world 월드
	 * @param pos 위치
	 * @return 양초 받침 면
	 */
	@Override
	public VoxelShape getSidesShape(BlockState state, BlockView world, BlockPos pos) {
		return ChalkCircleRules.supportsCandleOnTop(ChalkCircleRules.COLLISION_HEIGHT)
				? SUPPORT
				: VoxelShapes.empty();
	}

	@Override
	public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
		BlockPos below = pos.down();
		return world.getBlockState(below).isSideSolidFullSquare(world, below, Direction.UP);
	}

	@Override
	public BlockState getStateForNeighborUpdate(
			BlockState state,
			Direction direction,
			BlockState neighborState,
			WorldAccess world,
			BlockPos pos,
			BlockPos neighborPos
	) {
		if (direction == Direction.DOWN && !canPlaceAt(state, world, pos)) {
			return Blocks.AIR.getDefaultState();
		}
		return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
	}

	@Override
	public ActionResult onUse(
			BlockState state,
			World world,
			BlockPos pos,
			PlayerEntity player,
			Hand hand,
			BlockHitResult hit
	) {
		if (!player.isSneaking()) {
			return ActionResult.PASS;
		}
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		if (!(world instanceof ServerWorld serverWorld) || !(player instanceof ServerPlayerEntity serverPlayer)) {
			return ActionResult.PASS;
		}
		return CoopRitualManager.tryStart(serverWorld, pos, serverPlayer) ? ActionResult.CONSUME : ActionResult.CONSUME;
	}

	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		if (random.nextInt(5) != 0) {
			return;
		}
		world.addParticle(
				ParticleTypes.ENCHANT,
				pos.getX() + random.nextDouble(),
				pos.getY() + 0.12D,
				pos.getZ() + random.nextDouble(),
				0.0D,
				0.03D,
				0.0D
		);
	}
}
