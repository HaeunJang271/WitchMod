package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

/**
 * 마녀 모자와 망토, 부츠에 공통 툴팁을 붙인 방어구입니다.
 */
public class WitchArmorItem extends ArmorItem {
	private final String pieceTooltipKey;

	/**
	 * 마녀 방어구를 생성합니다.
	 *
	 * @param type 방어구 부위
	 * @param settings 아이템 설정
	 * @param pieceTooltipKey 단독 효과 툴팁 키
	 */
	public WitchArmorItem(Type type, Settings settings, String pieceTooltipKey) {
		super(WitchArmorMaterial.INSTANCE, type, settings);
		this.pieceTooltipKey = pieceTooltipKey;
	}

	/**
	 * 단독 효과와 세트 효과 안내를 툴팁에 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		tooltip.add(Text.translatable(pieceTooltipKey).formatted(Formatting.GRAY));
		tooltip.add(Text.translatable("tooltip.witch_ward.witch_set").formatted(Formatting.LIGHT_PURPLE));
	}
}
