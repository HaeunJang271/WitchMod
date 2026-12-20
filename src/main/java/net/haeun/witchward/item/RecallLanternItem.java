package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.block.AltarBlock;
import net.haeun.witchward.block.WardStoneBlock;
import net.haeun.witchward.recall.RecallLanternData;
import net.haeun.witchward.recall.RecallLanternRules;
import net.haeun.witchward.recall.RecallLanternTeleport;
import net.minecraft.block.Block;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 결계석이나 제단에 귀속해 친구와 함께 돌아가는 귀환 등불입니다.
 */
public class RecallLanternItem extends Item {
	/**
	 * 귀환 등불을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public RecallLanternItem(Settings settings) {
		super(settings);
	}

	/**
	 * Shift+우클릭으로 결계석이나 제단에 귀속합니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		PlayerEntity player = context.getPlayer();
		World world = context.getWorld();
		BlockPos pos = context.getBlockPos();
		if (player == null || !player.isSneaking() || !isAnchor(world.getBlockState(pos).getBlock())) {
			return ActionResult.PASS;
		}
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		String name = world.getBlockState(pos).getBlock().getName().getString();
		RecallLanternData.bind(
				context.getStack(),
				world.getRegistryKey().getValue().toString(),
				pos,
				name
		);
		player.sendMessage(Text.translatable("message.witch_ward.recall.bound", name, pos.getX(), pos.getY(), pos.getZ()), true);
		WitchWardMod.LOGGER.info("{} bound recall lantern to {} at {}", player.getName().getString(), name, pos);
		return ActionResult.CONSUME;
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
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (user.isSneaking()) {
			return TypedActionResult.pass(stack);
		}
		if (world.isClient) {
			return TypedActionResult.success(stack);
		}
		if (!(world instanceof ServerWorld serverWorld) || !(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.pass(stack);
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
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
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

	private static TypedActionResult<ItemStack> recall(ServerWorld world, ServerPlayerEntity player, ItemStack stack) {
		if (!RecallLanternData.isBound(stack)) {
			player.sendMessage(Text.translatable("message.witch_ward.recall.unbound"), true);
			return TypedActionResult.fail(stack);
		}
		String current = world.getRegistryKey().getValue().toString();
		if (!RecallLanternRules.sameDimension(RecallLanternData.dimension(stack), current)) {
			player.sendMessage(Text.translatable("message.witch_ward.recall.other_dimension"), true);
			return TypedActionResult.fail(stack);
		}
		if (!RecallLanternRules.canRecall(player.getItemCooldownManager().isCoolingDown(stack.getItem()))) {
			player.sendMessage(Text.translatable("message.witch_ward.recall.cooldown"), true);
			return TypedActionResult.fail(stack);
		}
		BlockPos safe = RecallLanternTeleport.findSafe(world, RecallLanternData.pos(stack));
		if (safe == null) {
			player.sendMessage(Text.translatable("message.witch_ward.recall.unsafe"), true);
			WitchWardMod.LOGGER.warn("No safe recall spot for {} near {}", player.getName().getString(), RecallLanternData.pos(stack));
			return TypedActionResult.fail(stack);
		}
		RecallLanternTeleport.teleport(world, player, safe);
		player.getItemCooldownManager().set(stack.getItem(), RecallLanternRules.COOLDOWN_TICKS);
		return TypedActionResult.success(stack);
	}

	private static boolean isAnchor(Block block) {
		return block instanceof WardStoneBlock || block instanceof AltarBlock;
	}
}
