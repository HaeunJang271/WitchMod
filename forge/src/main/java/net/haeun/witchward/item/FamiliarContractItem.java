package net.haeun.witchward.item;

import net.minecraft.world.item.Item;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.familiar.FamiliarInventory;
import net.haeun.witchward.familiar.FamiliarKind;
import net.haeun.witchward.familiar.FamiliarService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 사역마를 소환하고 종류를 바꾸는 패밀리어 계약서입니다.
 */
public class FamiliarContractItem extends Item {
	/**
	 * 계약서를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public FamiliarContractItem(Properties settings) {
		super(settings);
	}

	/**
	 * 우클릭으로 소환하거나 회수하고, Shift+우클릭으로 종류를 바꿉니다.
	 *
	 * @param world 월드
	 * @param user 사용자
	 * @param hand 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (world.isClientSide) {
			return InteractionResultHolder.success(stack);
		}
		if (!(user instanceof ServerPlayer player)) {
			return InteractionResultHolder.pass(stack);
		}
		if (player.isShiftKeyDown()) {
			FamiliarService.toggleKind(player, stack);
		} else {
			FamiliarService.summonOrRecall(player, stack);
		}
		return InteractionResultHolder.consume(stack);
	}

	/**
	 * 현재 선택된 사역마 종류를 툴팁으로 보여 줍니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		FamiliarKind kind = FamiliarInventory.kindOf(stack);
		String key = kind == FamiliarKind.OWL ? "familiar.witch_ward.owl" : "familiar.witch_ward.cat";
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.familiar_contract", Component.translatable(key));
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.familiar_contract.use");
	}
}
