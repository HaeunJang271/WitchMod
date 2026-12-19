package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.WardStoneBlockEntity;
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
 * 원소 파편으로 충전하는 결계석 블록입니다.
 */
public class WardStoneBlock extends BaseEntityBlock {
	/**
	 * 결계석 블록을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public WardStoneBlock(Properties settings) {
		super(settings);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new WardStoneBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
		return createTickerHelper(type, ModBlockEntities.WARD_STONE, WardStoneBlockEntity::tick);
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
		if (!(world.getBlockEntity(pos) instanceof WardStoneBlockEntity wardStone)) {
			return InteractionResult.PASS;
		}

		ItemStack stack = player.getItemInHand(hand);
		if (ModItems.isElementShard(stack.getItem())) {
			if (world.isClientSide) {
				return InteractionResult.SUCCESS;
			}
			return wardStone.tryCharge(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
		}
		if (stack.is(ModItems.NIGHT_HERB)) {
			if (world.isClientSide) {
				return InteractionResult.SUCCESS;
			}
			return wardStone.tryHerbCharge(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
		}
		if (stack.is(ModItems.WARD_OIL)) {
			if (world.isClientSide) {
				return InteractionResult.SUCCESS;
			}
			return wardStone.tryOilCharge(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
		}

		if (stack.isEmpty() && isInspectHand(player, hand)) {
			if (world.isClientSide) {
				return InteractionResult.SUCCESS;
			}
			wardStone.showStatus(player);
			return InteractionResult.CONSUME;
		}

		return InteractionResult.PASS;
	}

	private static boolean isInspectHand(Player player, InteractionHand hand) {
		if (hand == InteractionHand.MAIN_HAND) {
			return true;
		}
		return player.getMainHandItem().isEmpty();
	}
}
