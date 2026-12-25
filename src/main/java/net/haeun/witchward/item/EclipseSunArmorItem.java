package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * 태양의 성유물로 만드는 태양일식 흉갑과 왕관입니다.
 */
public class EclipseSunArmorItem extends ArmorItem {
	private final String path;

	/**
	 * 태양일식 방어구를 생성합니다.
	 *
	 * @param type 방어구 부위
	 * @param settings 아이템 설정
	 * @param path 아이템 경로
	 */
	public EclipseSunArmorItem(Type type, Settings settings, String path) {
		super(EclipseSunArmorMaterial.INSTANCE, type, settings);
		this.path = path;
	}

	/**
	 * 부위 효과와 보스전 피해 감소를 툴팁에 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, path);
	}
}
