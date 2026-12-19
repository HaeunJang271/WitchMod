package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.familiar.FamiliarInventory;
import net.haeun.witchward.familiar.FamiliarKind;
import net.haeun.witchward.familiar.FamiliarService;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * 사역마를 소환하고 종류를 바꾸는 패밀리어 계약서입니다.
 */
public class FamiliarContractItem extends Item {
	/**
	 * 계약서를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public FamiliarContractItem(Settings settings) {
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
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (world.isClient) {
			return TypedActionResult.success(stack);
		}
		if (!(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.pass(stack);
		}
		if (player.isSneaking()) {
			FamiliarService.toggleKind(player, stack);
		} else {
			FamiliarService.summonOrRecall(player, stack);
		}
		return TypedActionResult.consume(stack);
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
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		FamiliarKind kind = FamiliarInventory.kindOf(stack);
		String key = kind == FamiliarKind.OWL ? "familiar.witch_ward.owl" : "familiar.witch_ward.cat";
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.familiar_contract", Text.translatable(key));
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.familiar_contract.use");
	}
}
