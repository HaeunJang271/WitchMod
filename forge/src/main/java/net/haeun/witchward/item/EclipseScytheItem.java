package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;

/**
 * 세 보스 코어로 만드는 최종 무기 일식의 낫입니다.
 */
public class EclipseScytheItem extends SwordItem {
	/**
	 * 일식의 낫을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public EclipseScytheItem(Properties settings) {
		super(Tiers.NETHERITE, EclipseScytheRules.ATTACK_DAMAGE_BONUS, EclipseScytheRules.ATTACK_SPEED, settings);
	}

	/**
	 * 적중 시 20% 확률로 위더 I을 3초 동안 걸고 보라색 파티클을 냅니다.
	 *
	 * @param stack 사용한 낫
	 * @param target 맞은 대상
	 * @param attacker 공격자
	 * @return 기본 검 적중 처리 결과
	 */
	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (attacker.level() instanceof ServerLevel world && EclipseScytheRules.appliesWither(attacker.getRandom().nextFloat())) {
			target.addEffect(new MobEffectInstance(MobEffects.WITHER, EclipseScytheRules.WITHER_TICKS, 0), attacker);
			world.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY(0.6D), target.getZ(), 16, 0.35D, 0.45D, 0.35D, 0.05D);
		}
		return super.hurtEnemy(stack, target, attacker);
	}

	/**
	 * 우클릭으로 전방 균열 참격을 사용합니다.
	 *
	 * @param world 월드
	 * @param user 사용자
	 * @param hand 사용한 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (user.getCooldowns().isOnCooldown(this)) {
			return InteractionResultHolder.fail(stack);
		}
		user.swing(hand, true);
		if (world instanceof ServerLevel serverWorld) {
			EclipseScytheSlash.perform(serverWorld, user);
			stack.hurtAndBreak(1, user, player -> player.broadcastBreakEvent(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
			user.getCooldowns().addCooldown(this, EclipseScytheRules.COOLDOWN_TICKS);
		}
		return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
	}

	/**
	 * 일식의 낫 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addPair(tooltip, "eclipse_scythe");
	}
}
