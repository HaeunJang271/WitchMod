package net.haeun.witchward.ritual;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.block.AbstractCandleBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CandleBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 높이 0인 마법진 위에 양초를 올리고 불을 붙입니다.
 */
public final class ChalkCandleUse {
	private ChalkCandleUse() {
	}

	/**
	 * 마법진 우클릭으로 양초 설치와 점화를 처리합니다.
	 */
	public static void register() {
		UseBlockCallback.EVENT.register(ChalkCandleUse::onUseBlock);
		WitchWardMod.LOGGER.info("Registered chalk candle placement");
	}

	/**
	 * 마법진을 양초나 점화 도구로 우클릭했는지 처리합니다.
	 *
	 * @param player 플레이어
	 * @param world 월드
	 * @param hand 손
	 * @param hit 클릭 결과
	 * @return 처리했으면 SUCCESS, 아니면 PASS
	 */
	public static ActionResult onUseBlock(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
		if (player.isSpectator()) {
			return ActionResult.PASS;
		}
		BlockPos circle = hit.getBlockPos();
		if (!world.getBlockState(circle).isOf(ModBlocks.CHALK_CIRCLE)) {
			return ActionResult.PASS;
		}
		ItemStack stack = player.getStackInHand(hand);
		try {
			if (isCandleStack(stack)) {
				return placeCandle(player, world, hand, stack, circle);
			}
			if (isLighter(stack)) {
				return lightCandle(player, world, hand, stack, circle);
			}
			return ActionResult.PASS;
		} catch (RuntimeException exception) {
			WitchWardMod.LOGGER.error("Failed to use candle on chalk circle at {}", circle, exception);
			return ActionResult.FAIL;
		}
	}

	private static ActionResult placeCandle(
			PlayerEntity player,
			World world,
			Hand hand,
			ItemStack stack,
			BlockPos circle
	) {
		BlockPos above = circle.up();
		BlockState aboveState = world.getBlockState(above);
		boolean empty = aboveState.isAir() || aboveState.isReplaceable();
		if (!ChalkCircleRules.canPlaceCandleOnCircle(empty, true)) {
			return ActionResult.PASS;
		}
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		Block candle = ((BlockItem) stack.getItem()).getBlock();
		BlockState placed = candle.getDefaultState();
		if (placed.contains(Properties.WATERLOGGED) && !world.getFluidState(above).isEmpty()) {
			placed = placed.with(Properties.WATERLOGGED, true);
		}
		world.setBlockState(above, placed, Block.NOTIFY_ALL);
		world.playSound(null, above, SoundEvents.BLOCK_CANDLE_PLACE, SoundCategory.BLOCKS, 1.0F, 1.0F);
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		player.swingHand(hand);
		WitchWardMod.LOGGER.info("Placed candle on chalk circle at {}", circle);
		return ActionResult.SUCCESS;
	}

	private static ActionResult lightCandle(
			PlayerEntity player,
			World world,
			Hand hand,
			ItemStack stack,
			BlockPos circle
	) {
		BlockPos above = circle.up();
		BlockState candle = world.getBlockState(above);
		boolean present = AbstractCandleBlock.isLitCandle(candle) || CandleBlock.canBeLit(candle);
		boolean lit = AbstractCandleBlock.isLitCandle(candle);
		if (!ChalkCircleRules.canLightCandleOnCircle(present, lit, true)) {
			return ActionResult.PASS;
		}
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		world.setBlockState(above, candle.with(Properties.LIT, true), Block.NOTIFY_ALL);
		world.playSound(null, above, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
		damageLighter(player, hand, stack);
		player.swingHand(hand);
		WitchWardMod.LOGGER.info("Lit candle on chalk circle at {}", circle);
		return ActionResult.SUCCESS;
	}

	private static boolean isCandleStack(ItemStack stack) {
		if (!(stack.getItem() instanceof BlockItem blockItem) || !(blockItem.getBlock() instanceof CandleBlock)) {
			return false;
		}
		String path = Registries.ITEM.getId(stack.getItem()).getPath();
		return ChalkCircleRules.isCandlePath(path);
	}

	private static boolean isLighter(ItemStack stack) {
		return stack.isOf(Items.FLINT_AND_STEEL) || stack.isOf(Items.FIRE_CHARGE);
	}

	private static void damageLighter(PlayerEntity player, Hand hand, ItemStack stack) {
		if (player.getAbilities().creativeMode) {
			return;
		}
		if (stack.isOf(Items.FIRE_CHARGE)) {
			stack.decrement(1);
			return;
		}
		if (player instanceof ServerPlayerEntity serverPlayer) {
			stack.damage(1, serverPlayer.getWorld().getRandom(), serverPlayer);
			return;
		}
		stack.damage(1, player, broken -> broken.sendToolBreakStatus(hand));
	}
}
