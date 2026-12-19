package net.haeun.witchward.ritual;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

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
		MinecraftForge.EVENT_BUS.register(ChalkCandleUse.class);
		WitchWardMod.LOGGER.info("Registered chalk candle placement");
	}

	/**
	 * 마법진 우클릭 Forge 이벤트를 양초 설치 로직으로 넘깁니다.
	 *
	 * @param event 블록 우클릭 이벤트
	 */
	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		InteractionResult result = onUseBlock(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
		if (result.consumesAction()) {
			event.setCanceled(true);
			event.setCancellationResult(result);
		}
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
	public static InteractionResult onUseBlock(Player player, Level world, InteractionHand hand, BlockHitResult hit) {
		if (player.isSpectator()) {
			return InteractionResult.PASS;
		}
		BlockPos circle = hit.getBlockPos();
		if (!world.getBlockState(circle).is(ModBlocks.CHALK_CIRCLE)) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		try {
			if (isCandleStack(stack)) {
				return placeCandle(player, world, hand, stack, circle);
			}
			if (isLighter(stack)) {
				return lightCandle(player, world, hand, stack, circle);
			}
			return InteractionResult.PASS;
		} catch (RuntimeException exception) {
			WitchWardMod.LOGGER.error("Failed to use candle on chalk circle at {}", circle, exception);
			return InteractionResult.FAIL;
		}
	}

	private static InteractionResult placeCandle(
			Player player,
			Level world,
			InteractionHand hand,
			ItemStack stack,
			BlockPos circle
	) {
		BlockPos above = circle.above();
		BlockState aboveState = world.getBlockState(above);
		boolean empty = aboveState.isAir() || aboveState.canBeReplaced();
		if (!ChalkCircleRules.canPlaceCandleOnCircle(empty, true)) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		Block candle = ((BlockItem) stack.getItem()).getBlock();
		BlockState placed = candle.defaultBlockState();
		if (placed.hasProperty(BlockStateProperties.WATERLOGGED) && !world.getFluidState(above).isEmpty()) {
			placed = placed.setValue(BlockStateProperties.WATERLOGGED, true);
		}
		world.setBlock(above, placed, Block.UPDATE_ALL);
		world.playSound(null, above, SoundEvents.CANDLE_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		player.swing(hand);
		WitchWardMod.LOGGER.info("Placed candle on chalk circle at {}", circle);
		return InteractionResult.SUCCESS;
	}

	private static InteractionResult lightCandle(
			Player player,
			Level world,
			InteractionHand hand,
			ItemStack stack,
			BlockPos circle
	) {
		BlockPos above = circle.above();
		BlockState candle = world.getBlockState(above);
		boolean present = AbstractCandleBlock.isLit(candle) || CandleBlock.canLight(candle);
		boolean lit = AbstractCandleBlock.isLit(candle);
		if (!ChalkCircleRules.canLightCandleOnCircle(present, lit, true)) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		world.setBlock(above, candle.setValue(BlockStateProperties.LIT, true), Block.UPDATE_ALL);
		world.playSound(null, above, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
		damageLighter(player, hand, stack);
		player.swing(hand);
		WitchWardMod.LOGGER.info("Lit candle on chalk circle at {}", circle);
		return InteractionResult.SUCCESS;
	}

	private static boolean isCandleStack(ItemStack stack) {
		if (!(stack.getItem() instanceof BlockItem blockItem) || !(blockItem.getBlock() instanceof CandleBlock)) {
			return false;
		}
		String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
		return ChalkCircleRules.isCandlePath(path);
	}

	private static boolean isLighter(ItemStack stack) {
		return stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE);
	}

	private static void damageLighter(Player player, InteractionHand hand, ItemStack stack) {
		if (player.getAbilities().instabuild) {
			return;
		}
		if (stack.is(Items.FIRE_CHARGE)) {
			stack.shrink(1);
			return;
		}
		if (player instanceof ServerPlayer serverPlayer) {
			stack.hurt(1, serverPlayer.level().getRandom(), serverPlayer);
			return;
		}
		stack.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(hand));
	}
}
