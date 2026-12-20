package net.haeun.witchward.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * 우클릭으로 켜고 끌 수 있는 부유 크리스탈 램프입니다.
 */
public class CrystalLampBlock extends Block {
	public static final BooleanProperty LIT = Properties.LIT;

	/**
	 * 크리스탈 램프를 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public CrystalLampBlock(Settings settings) {
		super(settings);
		setDefaultState(getStateManager().getDefaultState().with(LIT, true));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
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
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		boolean lit = !state.get(LIT);
		world.setBlockState(pos, state.with(LIT, lit));
		world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 0.8F, lit ? 1.3F : 0.8F);
		net.haeun.witchward.WitchWardMod.LOGGER.info("Crystal lamp lit={} at {}", lit, pos);
		return ActionResult.CONSUME;
	}

	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		if (!state.get(LIT) || random.nextInt(3) != 0) {
			return;
		}
		double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D;
		double y = pos.getY() + 0.7D;
		double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.25D;
		world.addParticle(random.nextBoolean() ? ParticleTypes.END_ROD : ParticleTypes.PORTAL, x, y, z, 0.0D, 0.01D, 0.0D);
	}
}
