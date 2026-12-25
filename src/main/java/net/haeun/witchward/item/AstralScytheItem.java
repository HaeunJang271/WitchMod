package net.haeun.witchward.item;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;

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
	public AstralScytheItem(Settings settings) {
		super(AstralScytheRules.ATTACK_DAMAGE_BONUS, AstralScytheRules.ATTACK_SPEED, settings);
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (attacker.getWorld() instanceof ServerWorld world) {
			world.spawnParticles(ParticleTypes.END_ROD, target.getX(), target.getBodyY(0.6D), target.getZ(), 10, 0.35D, 0.45D, 0.35D, 0.05D);
		}
		return super.postHit(stack, target, attacker);
	}

	@Override
	protected void performSlash(ServerWorld world, PlayerEntity user, ItemStack stack) {
		EclipseScytheSlash.launchAstral(world, user, stack);
	}

	@Override
	protected void performSweep(ServerWorld world, PlayerEntity user, ItemStack stack) {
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
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.astral_scythe");
		WitchItemTooltips.addEffect(tooltip, "tooltip.witch_ward.astral_scythe.boss");
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.astral_scythe.use");
		WitchItemTooltips.addUse(tooltip, "tooltip.witch_ward.astral_scythe.sweep");
	}
}
