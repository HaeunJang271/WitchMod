package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.IncenseBurnerBlockEntity;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;

/**
 * 향로에 넣어 피우는 달안개 향입니다.
 */
public class MoonMistIncenseItem extends Item {
	/**
	 * 달안개 향을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public MoonMistIncenseItem(Settings settings) {
		super(settings);
	}

	/**
	 * 설치된 향로를 우클릭하면 향을 피웁니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		if (!(context.getWorld().getBlockEntity(context.getBlockPos()) instanceof IncenseBurnerBlockEntity burner)) {
			return ActionResult.PASS;
		}
		PlayerEntity player = context.getPlayer();
		if (player == null) {
			return ActionResult.PASS;
		}
		if (context.getWorld().isClient) {
			return ActionResult.SUCCESS;
		}
		return burner.tryLight(player, context.getHand()) ? ActionResult.CONSUME : ActionResult.PASS;
	}

	/**
	 * 향로 연료임을 툴팁으로 보여 줍니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		tooltip.add(Text.translatable("tooltip.witch_ward.moon_mist_incense"));
	}
}
