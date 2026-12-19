package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;

/**
 * 결계석에 발라 에너지를 채우는 결계 오일입니다.
 */
public class WardOilItem extends Item {
	/**
	 * 결계 오일을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public WardOilItem(Settings settings) {
		super(settings);
	}

	/**
	 * 결계석을 우클릭하면 에너지를 40 충전합니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		if (!(context.getWorld().getBlockEntity(context.getBlockPos()) instanceof WardStoneBlockEntity wardStone)) {
			return ActionResult.PASS;
		}
		PlayerEntity player = context.getPlayer();
		if (player == null) {
			return ActionResult.PASS;
		}
		if (context.getWorld().isClient) {
			return ActionResult.SUCCESS;
		}
		return wardStone.tryOilCharge(player, context.getHand()) ? ActionResult.CONSUME : ActionResult.PASS;
	}

	/**
	 * 충전량을 툴팁으로 보여 줍니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		tooltip.add(Text.translatable("tooltip.witch_ward.ward_oil"));
	}
}
