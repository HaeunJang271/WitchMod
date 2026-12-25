package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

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
	public EclipseSunArmorItem(Type type, Properties settings, String path) {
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
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addPair(tooltip, path);
	}

	/**
	 * 착용 텍스처 경로를 반환합니다.
	 *
	 * @param stack 아이템
	 * @param entity 착용자
	 * @param slot 부위
	 * @param type 오버레이 종류
	 * @return 태양일식 장비 텍스처
	 */
	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
		return "witch_ward:textures/models/armor/eclipse_sun_layer_1.png";
	}
}
