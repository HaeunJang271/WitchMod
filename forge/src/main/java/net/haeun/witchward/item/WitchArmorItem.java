package net.haeun.witchward.item;

import java.util.List;
import java.util.function.Consumer;

import net.haeun.witchward.client.render.WitchArmorRenderer;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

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
	public WitchArmorItem(Type type, Properties settings, String pieceTooltipKey) {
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
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		tooltip.add(Component.translatable(pieceTooltipKey).withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.translatable("tooltip.witch_ward.witch_set").withStyle(ChatFormatting.LIGHT_PURPLE));
	}

	/**
	 * 마녀 장비의 커스텀 방어구 모델을 등록합니다.
	 *
	 * @param consumer 클라이언트 확장 소비자
	 */
	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(WitchArmorRenderer.extensions());
	}

	/**
	 * 마녀 장비 방어구 텍스처 경로를 반환합니다.
	 *
	 * @param stack 아이템
	 * @param entity 착용 엔티티
	 * @param slot 장비 칸
	 * @param type 텍스처 종류
	 * @return 방어구 텍스처 경로
	 */
	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
		if (stack.is(ModItems.WITCH_HAT)) {
			return "witch_ward:textures/models/armor/witch_hat_model.png";
		}
		return "witch_ward:textures/models/armor/witch_layer_1.png";
	}
}
