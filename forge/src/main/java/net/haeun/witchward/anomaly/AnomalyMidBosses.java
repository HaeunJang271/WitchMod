package net.haeun.witchward.anomaly;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.AshenWraithEntity;
import net.haeun.witchward.entity.MidBossRules;
import net.haeun.witchward.entity.ThornGolemEntity;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;

/**
 * 2·3웨이브 중간 보스를 소환합니다.
 */
public final class AnomalyMidBosses {
	private AnomalyMidBosses() {
	}

	/**
	 * 웨이브에 맞는 중간 보스 1마리를 소환합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 소환 위치
	 * @param wave 웨이브 번호
	 * @return 소환된 중간 보스, 해당 웨이브가 아니면 null
	 */
	public static Mob spawn(ServerLevel world, BlockPos pos, int wave) {
		Mob boss;
		String nameKey;
		if (wave == MidBossRules.WRAITH_WAVE) {
			boss = ModEntities.ASHEN_WRAITH.create(world);
			nameKey = "entity.witch_ward.ashen_wraith";
		} else if (wave == MidBossRules.GOLEM_WAVE) {
			boss = ModEntities.THORN_GOLEM.create(world);
			nameKey = "entity.witch_ward.thorn_golem";
		} else {
			return null;
		}
		if (boss == null) {
			WitchWardMod.LOGGER.warn("Failed to create anomaly mid boss for wave {}", wave);
			return null;
		}
		boss.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, world.random.nextFloat() * 360.0F, 0.0F);
		boss.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
		boss.setPersistenceRequired();
		AnomalyMobTags.mark(boss);
		if (boss instanceof AshenWraithEntity || boss instanceof ThornGolemEntity) {
			boss.setCustomName(Component.translatable(nameKey).withStyle(ChatFormatting.DARK_PURPLE));
			boss.setCustomNameVisible(true);
			boss.setGlowingTag(true);
		}
		world.addFreshEntity(boss);
		WitchWardMod.LOGGER.info("Spawned anomaly mid boss {} for wave {} at {}", boss.getType(), wave, pos);
		return boss;
	}
}
