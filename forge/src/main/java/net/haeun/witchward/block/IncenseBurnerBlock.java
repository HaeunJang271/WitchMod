package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.IncenseBurnerBlockEntity;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 달안개 향을 피워 주변을 이롭게 하는 향로입니다.
 */
public class IncenseBurnerBlock extends BaseEntityBlock {
	/**
	 * 향로 블록을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public IncenseBurnerBlock(Properties settings) {
		super(settings);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new IncenseBurnerBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
		return createTickerHelper(type, ModBlockEntities.INCENSE_BURNER, IncenseBurnerBlockEntity::tick);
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
		if (!(world.getBlockEntity(pos) instanceof IncenseBurnerBlockEntity burner)) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (stack.isEmpty()) {
			if (world.isClientSide) {
				return InteractionResult.SUCCESS;
			}
			burner.showStatus(player);
			return InteractionResult.CONSUME;
		}
		if (!stack.is(ModItems.MOON_MIST_INCENSE)) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		return burner.tryLight(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
	}
}
