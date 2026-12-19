package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * 결계석에 주입할 수 있는 원소 파편 아이템입니다.
 */
public class ElementShardItem extends Item {
	private final ElementType elementType;

	/**
	 * 원소 파편을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 * @param elementType 원소 종류
	 */
	public ElementShardItem(Settings settings, ElementType elementType) {
		super(settings);
		this.elementType = elementType;
	}

	/**
	 * 이 파편의 원소 종류를 반환합니다.
	 *
	 * @return 원소 종류
	 */
	public ElementType getElementType() {
		return elementType;
	}

	/**
	 * 원소 파편 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, elementType.itemPath());
	}
}
