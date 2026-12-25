package net.haeun.witchward.combat;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.EclipseSlashEntity;
import net.haeun.witchward.item.AstralScytheItem;
import net.haeun.witchward.item.AstralScytheRules;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 보스 판정 태그와 보스전 피해 보정입니다.
 */
public final class WitchDamage {
	/** 데이터팩으로 늘릴 수 있는 보스 목록입니다. */
	public static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, WitchWardMod.id("bosses"));

	private WitchDamage() {
	}

	/**
	 * 보스 태그에 든 엔티티인지 확인합니다.
	 *
	 * @param entity 대상
	 * @return 보스이면 true
	 */
	public static boolean isBoss(Entity entity) {
		return entity != null && entity.getType().is(BOSSES);
	}

	/**
	 * 화염 저항으로 막을 수 있는 화염 피해를 만듭니다.
	 *
	 * @param world 서버 월드
	 * @param attacker 공격자
	 * @return 화염 피해 원인
	 */
	public static DamageSource fire(ServerLevel world, Entity attacker) {
		return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.FIREBALL), attacker);
	}

	/**
	 * 성운의 일식 낫으로 보스를 때리면 피해를 올립니다.
	 *
	 * @param target 맞는 대상
	 * @param source 피해 원인
	 * @param amount 원래 피해
	 * @return 보정된 피해
	 */
	public static float scaleAgainstBoss(LivingEntity target, DamageSource source, float amount) {
		if (source == null || !isBoss(target) || !isAstralHit(source)) {
			return amount;
		}
		return amount * AstralScytheRules.BOSS_DAMAGE;
	}

	private static boolean isAstralHit(DamageSource source) {
		if (source.getDirectEntity() instanceof EclipseSlashEntity slash) {
			return slash.isAstral();
		}
		return source.getDirectEntity() == source.getEntity()
				&& source.getEntity() instanceof Player player
				&& player.getMainHandItem().getItem() instanceof AstralScytheItem;
	}
}
