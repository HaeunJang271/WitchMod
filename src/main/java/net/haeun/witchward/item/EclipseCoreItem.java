package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * 결계석을 한 번에 완충하는 일식의 핵입니다.
 */
public class EclipseCoreItem extends Item {
	/**
	 * 일식의 핵을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public EclipseCoreItem(Settings settings) {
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
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, "eclipse_core");
	}
}
