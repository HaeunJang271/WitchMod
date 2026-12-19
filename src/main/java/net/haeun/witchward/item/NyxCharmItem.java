package net.haeun.witchward.item;

import net.haeun.witchward.night.NightRules;
import net.haeun.witchward.nyx.NyxBlessing;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * 밤의 닉스 가호를 담은 부적입니다.
 */
public class NyxCharmItem extends Item {
	/**
	 * 닉스의 부적을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public NyxCharmItem(Settings settings) {
		super(settings);
	}

	/**
	 * 밤에 우클릭하면 정화 파동을 일으킵니다.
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
		if (!(world instanceof ServerWorld serverWorld) || !(user instanceof ServerPlayerEntity player)) {
			return TypedActionResult.pass(stack);
		}
		if (player.getItemCooldownManager().isCoolingDown(this)) {
			return TypedActionResult.fail(stack);
		}
		if (!NyxBlessing.pulse(serverWorld, player)) {
			return TypedActionResult.fail(stack);
		}
		player.getItemCooldownManager().set(this, NightRules.NYX_COOLDOWN_TICKS);
		return TypedActionResult.success(stack);
	}
}
