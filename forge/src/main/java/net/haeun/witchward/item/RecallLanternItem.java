package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.AltarBlock;
import net.haeun.witchward.block.WardStoneBlock;
import net.haeun.witchward.recall.RecallLanternData;
import net.haeun.witchward.recall.RecallLanternRules;
import net.haeun.witchward.recall.RecallLanternTeleport;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * 결계석이나 제단에 귀속해 친구와 함께 돌아가는 귀환 등불입니다.
 */
public class RecallLanternItem extends Item {
	/**
	 * 귀환 등불을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public RecallLanternItem(Properties settings) {
		super(settings);
	}

	/**
	 * Shift+우클릭으로 결계석이나 제단에 귀속합니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		Level world = context.getLevel();
		BlockPos pos = context.getClickedPos();
		if (player == null || !player.isShiftKeyDown() || !isAnchor(world.getBlockState(pos).getBlock())) {
			return InteractionResult.PASS;
		}
		if (world.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		String name = world.getBlockState(pos).getBlock().getName().getString();
		RecallLanternData.bind(
				context.getItemInHand(),
				world.dimension().location().toString(),
				pos,
				name
		);
		player.displayClientMessage(Component.translatable("message.witch_ward.recall.bound", name, pos.getX(), pos.getY(), pos.getZ()), true);
		WitchWardMod.LOGGER.info("{} bound recall lantern to {} at {}", player.getName().getString(), name, pos);
		return InteractionResult.CONSUME;
	}

	/**
	 * 일반 우클릭으로 귀속 좌표에 귀환합니다.
	 *
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (user.isShiftKeyDown()) {
			return InteractionResultHolder.pass(stack);
		}
		if (world.isClientSide) {
			return InteractionResultHolder.success(stack);
		}
		if (!(world instanceof ServerLevel serverWorld) || !(user instanceof ServerPlayer player)) {
			return InteractionResultHolder.pass(stack);
		}
		return recall(serverWorld, player, stack);
	}

	/**
	 * 귀속 좌표와 차원을 툴팁에 표시합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addPair(tooltip, "recall_lantern");
		if (!RecallLanternData.isBound(stack)) {
			WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.recall_lantern.unbound");
			return;
		}
		BlockPos pos = RecallLanternData.pos(stack);
		WitchItemTooltips.addEffect(
				tooltip,
				"tooltip.witch_ward.recall_lantern.bound",
				RecallLanternData.name(stack),
				RecallLanternData.dimension(stack),
				pos.getX(),
				pos.getY(),
				pos.getZ()
		);
	}

	private static InteractionResultHolder<ItemStack> recall(ServerLevel world, ServerPlayer player, ItemStack stack) {
		if (!RecallLanternData.isBound(stack)) {
			player.displayClientMessage(Component.translatable("message.witch_ward.recall.unbound"), true);
			return InteractionResultHolder.fail(stack);
		}
		String current = world.dimension().location().toString();
		if (!RecallLanternRules.sameDimension(RecallLanternData.dimension(stack), current)) {
			player.displayClientMessage(Component.translatable("message.witch_ward.recall.other_dimension"), true);
			return InteractionResultHolder.fail(stack);
		}
		if (!RecallLanternRules.canRecall(player.getCooldowns().isOnCooldown(stack.getItem()))) {
			player.displayClientMessage(Component.translatable("message.witch_ward.recall.cooldown"), true);
			return InteractionResultHolder.fail(stack);
		}
		BlockPos safe = RecallLanternTeleport.findSafe(world, RecallLanternData.pos(stack));
		if (safe == null) {
			player.displayClientMessage(Component.translatable("message.witch_ward.recall.unsafe"), true);
			WitchWardMod.LOGGER.warn("No safe recall spot for {} near {}", player.getName().getString(), RecallLanternData.pos(stack));
			return InteractionResultHolder.fail(stack);
		}
		RecallLanternTeleport.teleport(world, player, safe);
		player.getCooldowns().addCooldown(stack.getItem(), RecallLanternRules.COOLDOWN_TICKS);
		return InteractionResultHolder.success(stack);
	}

	private static boolean isAnchor(Block block) {
		return block instanceof WardStoneBlock || block instanceof AltarBlock;
	}
}
