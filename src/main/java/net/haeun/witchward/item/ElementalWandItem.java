package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.wand.ElementalWandCaster;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * 네 원소를 바꿔 가며 주문을 쓰는 마법 지팡이입니다.
 */
public class ElementalWandItem extends Item {
	/**
	 * 원소 지팡이를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public ElementalWandItem(Settings settings) {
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
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (world.isClient) {
			return TypedActionResult.success(stack);
		}
		if (!(world instanceof ServerWorld serverWorld)) {
			return TypedActionResult.pass(stack);
		}
		if (user.isSneaking()) {
			ElementalWandCaster.cycle(serverWorld, user, stack);
			return TypedActionResult.success(stack);
		}
		return ElementalWandCaster.cast(serverWorld, user, stack, this)
				? TypedActionResult.success(stack)
				: TypedActionResult.fail(stack);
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
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		ElementType element = ElementalWandCaster.read(stack);
		tooltip.add(Text.translatable("tooltip.witch_ward.elemental_wand.element", Text.translatable("element.witch_ward." + element.wandKey()))
				.formatted(Formatting.AQUA));
		WitchItemTooltips.addPair(tooltip, "elemental_wand");
	}
}
