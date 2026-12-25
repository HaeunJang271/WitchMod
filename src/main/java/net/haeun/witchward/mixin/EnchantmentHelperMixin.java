package net.haeun.witchward.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.haeun.witchward.enchantment.ScytheEnchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/**
 * 마법 부여대는 인챈트의 대상 분류만 보기 때문에, 낫 전용 인챈트가 일반 검에 나오지 않게 거릅니다.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
	/**
	 * 책과 일식의 낫이 아니면 낫 전용 인챈트를 후보에서 뺍니다.
	 *
	 * @param power 마법 부여 세기
	 * @param stack 대상 아이템
	 * @param treasureAllowed 보물 인챈트 허용 여부
	 * @param cir 후보 목록
	 */
	@Inject(method = "getPossibleEntries", at = @At("RETURN"))
	private static void witchward$filterScytheEnchantments(
			int power,
			ItemStack stack,
			boolean treasureAllowed,
			CallbackInfoReturnable<List<EnchantmentLevelEntry>> cir
	) {
		if (stack.isOf(Items.BOOK)) {
			return;
		}
		cir.getReturnValue().removeIf(entry -> entry.enchantment instanceof ScytheEnchantment && !entry.enchantment.isAcceptableItem(stack));
	}
}
