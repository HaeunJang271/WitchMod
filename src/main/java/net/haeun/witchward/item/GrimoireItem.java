package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.grimoire.GrimoireProgress;
import net.haeun.witchward.vfx.WitchVfx;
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
 * 우클릭으로 수집 도감을 여는 마녀 그리모어입니다.
 */
public class GrimoireItem extends Item {
	/**
	 * 그리모어를 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public GrimoireItem(Settings settings) {
		super(settings);
	}

	/**
	 * 서버에서 수집 목록을 보낸 뒤 그리모어 화면을 엽니다.
	 *
	 * @param world 월드
	 * @param user 플레이어
	 * @param hand 손
	 * @return 사용 결과
	 */
	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		WitchVfx.playGrimoireOpen(user);
		if (world.isClient) {
			return TypedActionResult.success(stack);
		}
		if (!(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.pass(stack);
		}
		GrimoireProgress.open(player);
		return TypedActionResult.success(stack);
	}

	/**
	 * 그리모어 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPair(tooltip, "grimoire");
	}
}
