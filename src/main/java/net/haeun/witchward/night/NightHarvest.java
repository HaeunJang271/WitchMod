package net.haeun.witchward.night;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.moon.MoonPhaseRules;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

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
	public static void tryDropHerb(World world, PlayerEntity player, BlockPos pos, BlockState state) {
		if (world.isClient || !(world instanceof ServerWorld serverWorld)) {
			return;
		}
		boolean night = NightRules.isNight(world.getTimeOfDay());
		if (!NightRules.shouldDropHerb(night, isForagePlant(state), world.random.nextFloat())) {
			return;
		}
		int herbCount = MoonPhaseRules.harvestCount(1, MoonPhaseHelper.isFullMoonNight(world));
		ItemStack herb = new ItemStack(ModItems.NIGHT_HERB, herbCount);
		ItemEntity drop = new ItemEntity(serverWorld, pos.getX() + 0.5D, pos.getY() + 0.2D, pos.getZ() + 0.5D, herb);
		serverWorld.spawnEntity(drop);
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
	public static TypedActionResult<ItemStack> tryCollectDew(PlayerEntity player, World world, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (!stack.isOf(Items.GLASS_BOTTLE)) {
			return TypedActionResult.pass(stack);
		}
		boolean night = NightRules.isNight(world.getTimeOfDay());
		boolean skyVisible = world.isSkyVisible(player.getBlockPos().up());
		if (!night || !skyVisible) {
			return TypedActionResult.pass(stack);
		}
		if (world.isClient) {
			return TypedActionResult.success(stack);
		}
		if (!(player instanceof ServerPlayerEntity serverPlayer) || !(world instanceof ServerWorld serverWorld)) {
			return TypedActionResult.pass(stack);
		}
		if (serverPlayer.getItemCooldownManager().isCoolingDown(Items.GLASS_BOTTLE)) {
			return TypedActionResult.fail(stack);
		}
		boolean nearWater = isNearWater(serverWorld, serverPlayer.getBlockPos());
		serverPlayer.getItemCooldownManager().set(Items.GLASS_BOTTLE, NightRules.DEW_COOLDOWN_TICKS);
		if (!NightRules.dewSucceeds(true, true, nearWater, world.random.nextFloat())) {
			serverPlayer.sendMessage(Text.translatable("message.witch_ward.moon_dew.failed"), true);
			return TypedActionResult.success(stack);
		}
		int count = MoonPhaseRules.harvestCount(NightRules.dewCount(nearWater), MoonPhaseHelper.isFullMoonNight(world));
		if (!serverPlayer.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		ItemStack dew = new ItemStack(ModItems.MOON_DEW, count);
		serverPlayer.getInventory().offerOrDrop(dew);
		serverPlayer.sendMessage(Text.translatable("message.witch_ward.moon_dew.collected", count), true);
		WitchWardMod.LOGGER.info("Collected {} moon dew for {}", count, serverPlayer.getName().getString());
		return TypedActionResult.success(serverPlayer.getStackInHand(hand));
	}

	/**
	 * 야생 잔디나 꽃인지 확인합니다.
	 *
	 * @param state 블록 상태
	 * @return 채집 대상이면 true
	 */
	public static boolean isForagePlant(BlockState state) {
		return state.isOf(Blocks.GRASS)
				|| state.isOf(Blocks.TALL_GRASS)
				|| state.isOf(Blocks.FERN)
				|| state.isOf(Blocks.LARGE_FERN)
				|| state.isIn(BlockTags.FLOWERS);
	}

	private static boolean isNearWater(World world, BlockPos origin) {
		int radius = NightRules.WATER_RADIUS;
		for (BlockPos pos : BlockPos.iterate(origin.add(-radius, -1, -radius), origin.add(radius, 1, radius))) {
			if (world.getFluidState(pos).isOf(Fluids.WATER) || world.getFluidState(pos).isOf(Fluids.FLOWING_WATER)) {
				return true;
			}
		}
		return false;
	}
}
