package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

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
	public BossCoreItem(Settings settings, String tooltipPath) {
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
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, tooltipPath);
	}
}
