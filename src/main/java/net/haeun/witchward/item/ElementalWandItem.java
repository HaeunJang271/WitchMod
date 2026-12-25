package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.vfx.WitchVfxWand;
import net.haeun.witchward.wand.ElementalWandCaster;
import net.haeun.witchward.wand.ElementalWandRules;
import net.haeun.witchward.wand.WandTier;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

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
	public ElementalWandItem(Settings settings, WandTier tier) {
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
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (user.isSneaking()) {
			user.setCurrentHand(hand);
			return TypedActionResult.consume(stack);
		}
		if (!(world instanceof ServerWorld serverWorld)) {
			return TypedActionResult.success(stack);
		}
		return ElementalWandCaster.cast(serverWorld, user, stack, this, tier)
				? TypedActionResult.success(stack)
				: TypedActionResult.fail(stack);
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
	public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
		if (!(world instanceof ServerWorld serverWorld) || !(user instanceof PlayerEntity player)) {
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
	public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
		if (world instanceof ServerWorld serverWorld && user instanceof PlayerEntity player
				&& MAX_USE_TICKS - remainingUseTicks < ElementalWandRules.ULTIMATE_CHARGE_TICKS) {
			ElementalWandCaster.cycle(serverWorld, player, stack);
		}
	}

	@Override
	public int getMaxUseTime(ItemStack stack) {
		return MAX_USE_TICKS;
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.BOW;
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return tier == WandTier.GREATER || super.hasGlint(stack);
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
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		ElementType element = ElementalWandCaster.read(stack);
		tooltip.add(Text.translatable("tooltip.witch_ward.elemental_wand.element", Text.translatable("element.witch_ward." + element.wandKey()))
				.formatted(Formatting.AQUA));
		tooltip.add(Text.translatable("tooltip.witch_ward.elemental_wand.ultimate", ElementalWandCaster.ultimateName(element))
				.formatted(Formatting.GOLD));
		WitchItemTooltips.addEffect(tooltip, WitchTooltipKeys.effect(tier.itemPath()));
		WitchItemTooltips.addUse(tooltip, WitchTooltipKeys.use("elemental_wand"));
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.elemental_wand.charge");
	}
}
