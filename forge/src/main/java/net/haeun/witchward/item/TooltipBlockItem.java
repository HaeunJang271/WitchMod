package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * 블록 아이템에 공통 툴팁 규칙을 붙입니다.
 */
public class TooltipBlockItem extends BlockItem {
	private final String tooltipPath;

	/**
	 * 툴팁 경로를 가진 블록 아이템을 만듭니다.
	 *
	 * @param block 블록
	 * @param settings 아이템 설정
	 * @param tooltipPath 툴팁 경로
	 */
	public TooltipBlockItem(Block block, Properties settings, String tooltipPath) {
		super(block, settings);
		this.tooltipPath = tooltipPath;
	}

	/**
	 * 기능과 사용법 툴팁을 추가합니다.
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
