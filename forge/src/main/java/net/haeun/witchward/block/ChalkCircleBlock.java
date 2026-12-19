package net.haeun.witchward.block;

import net.haeun.witchward.ritual.ChalkCircleRules;
import net.haeun.witchward.ritual.CoopRitualManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 바닥에 그리는 납작한 마법진 룬 타일입니다.
 * 충돌 높이는 0이고, 윗면은 양초를 받칩니다.
 */
public class ChalkCircleBlock extends Block {
	private static final VoxelShape OUTLINE = Block.box(
			0.0D,
			0.0D,
			0.0D,
			16.0D,
			ChalkCircleRules.OUTLINE_HEIGHT,
			16.0D
	);
	private static final VoxelShape SUPPORT = Block.box(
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
	public ChalkCircleBlock(Properties settings) {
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
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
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
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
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
	public VoxelShape getBlockSupportShape(BlockState state, BlockGetter world, BlockPos pos) {
		return ChalkCircleRules.supportsCandleOnTop(ChalkCircleRules.COLLISION_HEIGHT)
				? SUPPORT
				: Shapes.empty();
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		BlockPos below = pos.below();
		return world.getBlockState(below).isFaceSturdy(world, below, Direction.UP);
	}

	@Override
	public BlockState updateShape(
			BlockState state,
			Direction direction,
			BlockState neighborState,
			LevelAccessor world,
			BlockPos pos,
			BlockPos neighborPos
	) {
		if (direction == Direction.DOWN && !canSurvive(state, world, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
	}

	@Override
	public InteractionResult use(
			BlockState state,
			Level world,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hit
	) {
		if (!player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (!(world instanceof ServerLevel serverWorld) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}
		return CoopRitualManager.tryStart(serverWorld, pos, serverPlayer) ? InteractionResult.CONSUME : InteractionResult.CONSUME;
	}

	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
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
