package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.entity.BiomeBossKind;
import net.haeun.witchward.ritual.BossSummoning;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;

/**
 * 정해진 바이옴의 땅에 쓰거나 제단에 바쳐 보스를 부르는 아이템입니다.
 */
public class BossSummonItem extends Item {
	private final BiomeBossKind kind;

	/**
	 * 소환 아이템을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 * @param kind 부를 보스
	 */
	public BossSummonItem(Settings settings, BiomeBossKind kind) {
		super(settings);
		this.kind = kind;
	}

	/**
	 * 클릭한 면 위에 보스를 소환하고 성공했을 때만 1개를 씁니다.
	 *
	 * @param context 사용 문맥
	 * @return 사용 결과
	 */
	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		if (context.getWorld().isClient) {
			return ActionResult.SUCCESS;
		}
		if (!(context.getWorld() instanceof ServerWorld world) || !(context.getPlayer() instanceof ServerPlayerEntity player)) {
			return ActionResult.PASS;
		}
		if (!BossSummoning.trySummon(world, context.getBlockPos().offset(context.getSide()), player, kind)) {
			return ActionResult.FAIL;
		}
		if (!player.getAbilities().creativeMode) {
			context.getStack().decrement(1);
		}
		return ActionResult.CONSUME;
	}

	/**
	 * 소환 아이템 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addPairWithWarn(tooltip, kind.itemId());
	}
}
