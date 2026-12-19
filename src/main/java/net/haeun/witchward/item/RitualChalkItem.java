package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.registry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 단단한 블록 윗면에 마법진을 그리는 의식용 분필입니다.
 */
public class RitualChalkItem extends Item {
	/**
	 * 의식용 분필을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public RitualChalkItem(Settings settings) {
		super(settings);
	}

	/**
	 * 단단한 윗면을 우클릭하면 마법진 타일을 설치합니다.
	 *
	 * @param context 사용 문맥
	 * @return 설치 결과
	 */
	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		if (context.getSide() != Direction.UP) {
			return ActionResult.PASS;
		}
		World world = context.getWorld();
		BlockPos clicked = context.getBlockPos();
		BlockState clickedState = world.getBlockState(clicked);
		if (!clickedState.isSideSolidFullSquare(world, clicked, Direction.UP)) {
			return ActionResult.PASS;
		}
		BlockPos placePos = clicked.up();
		if (!world.getBlockState(placePos).isReplaceable()) {
			return ActionResult.FAIL;
		}
		BlockState chalk = ModBlocks.CHALK_CIRCLE.getDefaultState();
		if (!chalk.canPlaceAt(world, placePos)) {
			return ActionResult.FAIL;
		}
		if (world.isClient) {
			return ActionResult.SUCCESS;
		}
		world.setBlockState(placePos, chalk, Block.NOTIFY_ALL);
		world.playSound(null, placePos, SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.BLOCKS, 0.8F, 1.2F);
		damageChalk(context);
		return ActionResult.CONSUME;
	}

	private static void damageChalk(ItemUsageContext context) {
		PlayerEntity player = context.getPlayer();
		ItemStack stack = context.getStack();
		if (player == null || player.getAbilities().creativeMode) {
			return;
		}
		if (player instanceof ServerPlayerEntity serverPlayer) {
			stack.damage(1, serverPlayer.getWorld().getRandom(), serverPlayer);
			return;
		}
		stack.damage(1, player, broken -> broken.sendToolBreakStatus(context.getHand()));
	}

	/**
	 * 의식용 분필 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.ritual_chalk");
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.ritual_chalk.use");
	}
}
