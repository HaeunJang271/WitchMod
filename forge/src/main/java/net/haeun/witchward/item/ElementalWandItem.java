package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.vfx.WitchVfxWand;
import net.haeun.witchward.wand.ElementalWandCaster;
import net.haeun.witchward.wand.ElementalWandRules;
import net.haeun.witchward.wand.WandTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * 네 원소를 바꿔 가며 주문과 궁극기를 쓰는 마법 지팡이입니다.
 */
public class ElementalWandItem extends Item {
	private static final int MAX_USE_TICKS = 72000;

	private final WandTier tier;

	/**
	 * 원소 지팡이를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 * @param tier 지팡이 등급
	 */
	public ElementalWandItem(Properties settings, WandTier tier) {
		super(settings);
		this.tier = tier;
	}

	/**
	 * 우클릭으로 주문을 쓰고, Shift+우클릭으로 궁극기를 준비합니다.
	 * Shift+우클릭을 짧게 떼면 원소가 바뀌고, 누르고 있으면 궁극기가 나갑니다.
	 *
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (user.isShiftKeyDown()) {
			user.startUsingItem(hand);
			return InteractionResultHolder.consume(stack);
		}
		if (!(world instanceof ServerLevel serverWorld)) {
			return InteractionResultHolder.success(stack);
		}
		return ElementalWandCaster.cast(serverWorld, user, stack, this, tier)
				? InteractionResultHolder.success(stack)
				: InteractionResultHolder.fail(stack);
	}

	/**
	 * 충전이 끝나는 순간 궁극기를 한 번 발동합니다.
	 *
	 * @param world 월드
	 * @param user 사용자
	 * @param stack 지팡이
	 * @param remainingUseTicks 남은 사용 틱
	 */
	@Override
	public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
		if (!(world instanceof ServerLevel serverWorld) || !(user instanceof Player player)) {
			return;
		}
		int used = MAX_USE_TICKS - remainingUseTicks;
		if (used < ElementalWandRules.ULTIMATE_CHARGE_TICKS) {
			if (used % 3 == 2) {
				WitchVfxWand.playCharge(serverWorld, player, ElementalWandCaster.read(stack));
			}
		} else if (used == ElementalWandRules.ULTIMATE_CHARGE_TICKS) {
			ElementalWandCaster.castUltimate(serverWorld, player, stack, tier);
		}
	}

	/**
	 * 충전이 끝나기 전에 떼면 다음 원소로 바꿉니다.
	 *
	 * @param stack 지팡이
	 * @param world 월드
	 * @param user 사용자
	 * @param remainingUseTicks 남은 사용 틱
	 */
	@Override
	public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
		if (world instanceof ServerLevel serverWorld && user instanceof Player player
				&& MAX_USE_TICKS - remainingUseTicks < ElementalWandRules.ULTIMATE_CHARGE_TICKS) {
			ElementalWandCaster.cycle(serverWorld, player, stack);
		}
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return MAX_USE_TICKS;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return tier == WandTier.GREATER || super.isFoil(stack);
	}

	/**
	 * 현재 원소, 궁극기, 사용법을 툴팁에 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		ElementType element = ElementalWandCaster.read(stack);
		tooltip.add(Component.translatable("tooltip.witch_ward.elemental_wand.element", Component.translatable("element.witch_ward." + element.wandKey()))
				.withStyle(ChatFormatting.AQUA));
		tooltip.add(Component.translatable("tooltip.witch_ward.elemental_wand.ultimate", ElementalWandCaster.ultimateName(element))
				.withStyle(ChatFormatting.GOLD));
		WitchItemTooltips.addEffect(tooltip, WitchTooltipKeys.effect(tier.itemPath()));
		WitchItemTooltips.addUse(tooltip, WitchTooltipKeys.use("elemental_wand"));
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.elemental_wand.charge");
	}
}
