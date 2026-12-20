package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 중간 보스가 떨어뜨리는 코어 아이템입니다.
 */
public class BossCoreItem extends Item {
	private final String tooltipPath;

	/**
	 * 보스 코어를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 * @param tooltipPath 툴팁 번역 경로
	 */
	public BossCoreItem(Properties settings, String tooltipPath) {
		super(settings);
		this.tooltipPath = tooltipPath;
	}

	/**
	 * 보스 코어의 색상 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addPair(tooltip, tooltipPath);
	}
}
