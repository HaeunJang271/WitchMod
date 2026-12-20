package net.haeun.witchward.block;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 우클릭으로 켜고 끌 수 있는 부유 크리스탈 램프입니다.
 */
public class CrystalLampBlock extends Block {
	public static final BooleanProperty LIT = BlockStateProperties.LIT;

	/**
	 * 크리스탈 램프를 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public CrystalLampBlock(Properties settings) {
		super(settings);
		registerDefaultState(stateDefinition.any().setValue(LIT, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return FurnitureShapes.CRYSTAL_LAMP;
	}

	/**
	 * 점등과 소등을 전환합니다.
	 *
	 * @param state 블록 상태
	 * @param world 월드
	 * @param pos 위치
	 * @param player 플레이어
	 * @param hand 손
	 * @param hit 히트 결과
	 * @return 처리 결과
	 */
	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		boolean lit = !state.getValue(LIT);
		world.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_ALL);
		world.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, lit ? 1.3F : 0.8F);
		WitchWardMod.LOGGER.info("Crystal lamp lit={} at {}", lit, pos);
		return InteractionResult.CONSUME;
	}

	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT) || random.nextInt(3) != 0) {
			return;
		}
		double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D;
		double y = pos.getY() + 0.7D;
		double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D;
		world.addParticle(random.nextBoolean() ? ParticleTypes.END_ROD : ParticleTypes.PORTAL, x, y, z, 0.0D, 0.01D, 0.0D);
	}
}
