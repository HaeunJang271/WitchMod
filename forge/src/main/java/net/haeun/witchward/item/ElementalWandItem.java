package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.wand.ElementalWandCaster;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 네 원소를 바꿔 가며 주문을 쓰는 마법 지팡이입니다.
 */
public class ElementalWandItem extends Item {
	/**
	 * 원소 지팡이를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public ElementalWandItem(Properties settings) {
		super(settings);
	}

	/**
	 * Shift+우클릭으로 원소를 바꾸고, 우클릭으로 주문을 씁니다.
	 *
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) {
			return InteractionResultHolder.success(stack);
		}
		if (!(world instanceof ServerLevel serverWorld)) {
			return InteractionResultHolder.pass(stack);
		}
		if (user.isShiftKeyDown()) {
			ElementalWandCaster.cycle(serverWorld, user, stack);
			return InteractionResultHolder.success(stack);
		}
		return ElementalWandCaster.cast(serverWorld, user, stack, this)
				? InteractionResultHolder.success(stack)
				: InteractionResultHolder.fail(stack);
	}

	/**
	 * 현재 원소와 사용법을 툴팁에 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		ElementType element = ElementalWandCaster.read(stack);
		tooltip.add(Component.translatable(
				"tooltip.witch_ward.elemental_wand.element",
				Component.translatable("element.witch_ward." + element.wandKey())
		).withStyle(ChatFormatting.AQUA));
		WitchItemTooltips.addPair(tooltip, "elemental_wand");
	}
}
