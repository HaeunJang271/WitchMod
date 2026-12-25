package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 바이옴 보스 전리품 3종과 일식의 핵으로 만드는 일식의 낫 상위 무기입니다.
 * 일식의 낫 전용 인챈트와 쿨다운을 그대로 씁니다.
 */
public class AstralScytheItem extends EclipseScytheItem {
	/**
	 * 성운의 일식 낫을 생성합니다.
	 *
	 * @param settings 아이템 설정
	 */
	public AstralScytheItem(Properties settings) {
		super(AstralScytheRules.ATTACK_DAMAGE_BONUS, AstralScytheRules.ATTACK_SPEED, settings);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (attacker.level() instanceof ServerLevel world) {
			world.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY(0.6D), target.getZ(), 10, 0.35D, 0.45D, 0.35D, 0.05D);
		}
		return super.hurtEnemy(stack, target, attacker);
	}

	@Override
	protected void performSlash(ServerLevel world, Player user, ItemStack stack) {
		EclipseScytheSlash.launchAstral(world, user, stack);
	}

	@Override
	protected void performSweep(ServerLevel world, Player user, ItemStack stack) {
		EclipseScytheSlash.sweep(world, user, stack, AstralScytheRules.SWEEP_DAMAGE);
	}

	/**
	 * 성운의 일식 낫 툴팁을 추가합니다.
	 *
	 * @param stack 아이템
	 * @param world 월드
	 * @param tooltip 툴팁
	 * @param context 문맥
	 */
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.astral_scythe");
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.astral_scythe.boss");
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.astral_scythe.use");
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.astral_scythe.sweep");
	}
}
