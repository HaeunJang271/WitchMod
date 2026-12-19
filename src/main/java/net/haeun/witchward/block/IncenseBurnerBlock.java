package net.haeun.witchward.block;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.IncenseBurnerBlockEntity;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 달안개 향을 피워 주변을 이롭게 하는 향로입니다.
 */
public class IncenseBurnerBlock extends BlockWithEntity {
	/**
	 * 향로 블록을 생성합니다.
	 *
	 * @param settings 블록 설정
	 */
	public IncenseBurnerBlock(Settings settings) {
		super(settings);
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		return BlockRenderType.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new IncenseBurnerBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		return checkType(type, ModBlockEntities.INCENSE_BURNER, IncenseBurnerBlockEntity::tick);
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
		if (!(world.getBlockEntity(pos) instanceof IncenseBurnerBlockEntity burner)) {
			return ActionResult.PASS;
		}
		ItemStack stack = player.getStackInHand(hand);
		if (stack.isEmpty()) {
			if (world.isClient) {
				return ActionResult.SUCCESS;
			}
			burner.showStatus(player);
			return ActionResult.CONSUME;
		}
		if (!stack.isOf(ModItems.MOON_MIST_INCENSE)) {
			return ActionResult.PASS;
		}
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		return burner.tryLight(player, hand) ? ActionResult.CONSUME : ActionResult.PASS;
	}
}
