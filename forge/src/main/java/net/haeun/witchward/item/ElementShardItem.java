package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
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
	public ElementShardItem(Properties settings, ElementType elementType) {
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
}
