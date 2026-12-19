package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.block.Block;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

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
	public TooltipBlockItem(Block block, Settings settings, String tooltipPath) {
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
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, tooltipPath);
	}
}
