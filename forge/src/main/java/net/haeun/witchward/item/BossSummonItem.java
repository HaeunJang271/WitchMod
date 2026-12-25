package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.entity.BiomeBossKind;
import net.haeun.witchward.ritual.BossSummoning;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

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
	public BossSummonItem(Properties settings, BiomeBossKind kind) {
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
	public InteractionResult useOn(UseOnContext context) {
		if (context.getLevel().isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (!(context.getLevel() instanceof ServerLevel world) || !(context.getPlayer() instanceof ServerPlayer player)) {
			return InteractionResult.PASS;
		}
		if (!BossSummoning.trySummon(world, context.getClickedPos().relative(context.getClickedFace()), player, kind)) {
			return InteractionResult.FAIL;
		}
		if (!player.getAbilities().instabuild) {
			context.getItemInHand().shrink(1);
		}
		return InteractionResult.CONSUME;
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
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addPairWithWarn(tooltip, kind.itemId());
	}
}
