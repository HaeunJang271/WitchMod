package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 결계석을 한 번에 완충하는 일식의 핵입니다.
 */
public class EclipseCoreItem extends Item {
	/**
	 * 일식의 핵을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public EclipseCoreItem(Properties settings) {
		super(settings);
	}

	/**
	 * 일식의 핵 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addPair(tooltip, "eclipse_core");
	}
}
