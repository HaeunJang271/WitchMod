package net.haeun.witchward.night;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.moon.MoonPhaseRules;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/**
 * 밤의 허브 드랍과 달빛 이슬 채집을 처리합니다.
 */
public final class NightHarvest {
	private NightHarvest() {
	}

	/**
	 * 잔디나 꽃을 캤을 때 밤의 허브를 추가로 떨어뜨립니다.
	 *
	 * @param world 월드
	 * @param player 플레이어
	 * @param pos 위치
	 * @param state 부순 블록
	 */
	public static void tryDropHerb(Level world, Player player, BlockPos pos, BlockState state) {
		if (world.isClientSide || !(world instanceof ServerLevel serverWorld)) {
			return;
		}
		boolean night = NightRules.isNight(world.getDayTime());
		if (!NightRules.shouldDropHerb(night, isForagePlant(state), world.random.nextFloat())) {
			return;
		}
		int herbCount = MoonPhaseRules.harvestCount(1, MoonPhaseHelper.isFullMoonNight(world));
		ItemStack herb = new ItemStack(ModItems.NIGHT_HERB, herbCount);
		ItemEntity drop = new ItemEntity(serverWorld, pos.getX() + 0.5D, pos.getY() + 0.2D, pos.getZ() + 0.5D, herb);
		serverWorld.addFreshEntity(drop);
		WitchWardMod.LOGGER.debug("Dropped night herb at {} for {}", pos, player.getName().getString());
	}

	/**
	 * 빈 유리병으로 달빛 이슬을 모읍니다.
	 *
	 * @param player 플레이어
	 * @param world 월드
	 * @param hand 손
	 * @return 처리했으면 결과, 아니면 PASS
	 */
	public static InteractionResultHolder<ItemStack> tryCollectDew(Player player, Level world, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.GLASS_BOTTLE)) {
			return InteractionResultHolder.pass(stack);
		}
		boolean night = NightRules.isNight(world.getDayTime());
		boolean skyVisible = world.canSeeSky(player.blockPosition().above());
		if (!night || !skyVisible) {
			return InteractionResultHolder.pass(stack);
		}
		if (world.isClientSide) {
			return InteractionResultHolder.success(stack);
		}
		if (!(player instanceof ServerPlayer serverPlayer) || !(world instanceof ServerLevel serverWorld)) {
			return InteractionResultHolder.pass(stack);
		}
		if (serverPlayer.getCooldowns().isOnCooldown(Items.GLASS_BOTTLE)) {
			return InteractionResultHolder.fail(stack);
		}
		boolean nearWater = isNearWater(serverWorld, serverPlayer.blockPosition());
		serverPlayer.getCooldowns().addCooldown(Items.GLASS_BOTTLE, NightRules.DEW_COOLDOWN_TICKS);
		if (!NightRules.dewSucceeds(true, true, nearWater, world.random.nextFloat())) {
			serverPlayer.displayClientMessage(Component.translatable("message.witch_ward.moon_dew.failed"), true);
			return InteractionResultHolder.success(stack);
		}
		int count = MoonPhaseRules.harvestCount(NightRules.dewCount(nearWater), MoonPhaseHelper.isFullMoonNight(world));
		if (!serverPlayer.getAbilities().instabuild) {
			stack.shrink(1);
		}
		ItemStack dew = new ItemStack(ModItems.MOON_DEW, count);
		serverPlayer.getInventory().placeItemBackInInventory(dew);
		serverPlayer.displayClientMessage(Component.translatable("message.witch_ward.moon_dew.collected", count), true);
		WitchWardMod.LOGGER.info("Collected {} moon dew for {}", count, serverPlayer.getName().getString());
		return InteractionResultHolder.success(serverPlayer.getItemInHand(hand));
	}

	/**
	 * 야생 잔디나 꽃인지 확인합니다.
	 *
	 * @param state 블록 상태
	 * @return 채집 대상이면 true
	 */
	public static boolean isForagePlant(BlockState state) {
		return state.is(Blocks.GRASS)
				|| state.is(Blocks.TALL_GRASS)
				|| state.is(Blocks.FERN)
				|| state.is(Blocks.LARGE_FERN)
				|| state.is(BlockTags.FLOWERS);
	}

	private static boolean isNearWater(Level world, BlockPos origin) {
		int radius = NightRules.WATER_RADIUS;
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -1, -radius), origin.offset(radius, 1, radius))) {
			if (world.getFluidState(pos).is(Fluids.WATER) || world.getFluidState(pos).is(Fluids.FLOWING_WATER)) {
				return true;
			}
		}
		return false;
	}
}
