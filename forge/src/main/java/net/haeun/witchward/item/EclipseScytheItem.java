package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.ability.AbilityCooldowns;
import net.minecraft.core.particles.ParticleTypes;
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
		this(EclipseScytheRules.ATTACK_DAMAGE_BONUS, EclipseScytheRules.ATTACK_SPEED, settings);
	}

	/**
	 * 상위 낫이 능력치를 바꿔 생성할 때 씁니다.
	 *
	 * @param damageBonus 재질 공격력에 더할 값
	 * @param attackSpeed 공격 속도 보정
	 * @param settings 아이템 설정
	 */
	protected EclipseScytheItem(int damageBonus, float attackSpeed, Properties settings) {
		super(Tiers.NETHERITE, damageBonus, attackSpeed, settings);
	}

	/**
	 * 적중 시 위더 II를 3초, 어둠을 2초 동안 걸고 보라색 파티클을 냅니다.
	 *
	 * @param stack 사용한 낫
	 * @param target 맞은 대상
	 * @param attacker 공격자
	 * @return 기본 검 적중 처리 결과
	 */
	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (attacker.level() instanceof ServerLevel world) {
			target.addEffect(new MobEffectInstance(
					MobEffects.WITHER, EclipseScytheRules.MELEE_WITHER_TICKS, EclipseScytheRules.MELEE_WITHER_AMPLIFIER
			), attacker);
			target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, EclipseScytheRules.MELEE_DARKNESS_TICKS, 0), attacker);
			world.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY(0.6D), target.getZ(), 16, 0.35D, 0.45D, 0.35D, 0.05D);
		}
		return super.hurtEnemy(stack, target, attacker);
	}

	/**
	 * 우클릭으로 초승달 참격을 날리고, Shift+우클릭으로 주변을 벱니다.
	 * 두 기술은 쿨다운이 달라 바닐라 아이템 쿨다운 대신 기술별 쿨다운을 씁니다.
	 *
	 * @param world 월드
	 * @param user 사용자
	 * @param hand 사용한 손
	 * @return 사용 결과
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack stack = user.getItemInHand(hand);
		if (!(world instanceof ServerLevel serverWorld)) {
			return InteractionResultHolder.consume(stack);
		}
		boolean sweep = user.isShiftKeyDown();
		AbilityCooldowns cooldowns = sweep ? AbilityCooldowns.SCYTHE_SWEEP : AbilityCooldowns.SCYTHE_SLASH;
		int remaining = cooldowns.remaining(user.getUUID(), world.getGameTime());
		if (remaining > 0) {
			user.displayClientMessage(Component.translatable(
					sweep ? "message.witch_ward.scythe.sweep_cooldown" : "message.witch_ward.scythe.slash_cooldown",
					AbilityCooldowns.seconds(remaining)
			), true);
			return InteractionResultHolder.fail(stack);
		}
		cooldowns.start(
				user.getUUID(),
				world.getGameTime(),
				sweep ? EclipseScytheRules.SWEEP_COOLDOWN_TICKS : EclipseScytheRules.SLASH_COOLDOWN_TICKS
		);
		if (sweep) {
			performSweep(serverWorld, user, stack);
		} else {
			performSlash(serverWorld, user, stack);
		}
		user.swing(hand, true);
		stack.hurtAndBreak(1, user, player -> player.broadcastBreakEvent(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
		return InteractionResultHolder.consume(stack);
	}

	/**
	 * 우클릭 참격을 실행합니다.
	 *
	 * @param world 서버 월드
	 * @param user 사용자
	 * @param stack 사용한 낫
	 */
	protected void performSlash(ServerLevel world, Player user, ItemStack stack) {
		EclipseScytheSlash.launch(world, user, stack);
	}

	/**
	 * Shift+우클릭 광역 베기를 실행합니다.
	 *
	 * @param world 서버 월드
	 * @param user 사용자
	 * @param stack 사용한 낫
	 */
	protected void performSweep(ServerLevel world, Player user, ItemStack stack) {
		EclipseScytheSlash.sweep(world, user, stack, EclipseScytheRules.SWEEP_DAMAGE);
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
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.eclipse_scythe.sweep");
	}
}
