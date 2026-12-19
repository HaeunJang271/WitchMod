package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 결계석에 발라 에너지를 채우는 결계 오일입니다.
 */
public class WardOilItem extends Item {
	/**
	 * 결계 오일을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public WardOilItem(Properties settings) {
		super(settings);
	}

	/**
	 * 결계석을 우클릭하면 에너지를 40 충전합니다.
	 *
	 * @param context 사용 문맥
	 * @return 처리 결과
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof WardStoneBlockEntity wardStone)) {
			return InteractionResult.PASS;
		}
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}
		if (context.getLevel().isClientSide) {
			return InteractionResult.SUCCESS;
		}
		return wardStone.tryOilCharge(player, context.getHand()) ? InteractionResult.CONSUME : InteractionResult.PASS;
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
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		tooltip.add(Component.translatable("tooltip.witch_ward.ward_oil"));
	}
}
