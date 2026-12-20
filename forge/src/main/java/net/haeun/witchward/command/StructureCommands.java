package net.haeun.witchward.command;

import net.haeun.witchward.worldgen.WildAltarFeature;
import net.haeun.witchward.worldgen.WitchCottageFeature;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

/**
 * 테스트용 구조물 소환 명령어입니다.
 */
public final class StructureCommands {
	private StructureCommands() {
	}

	/**
	 * 플레이어 앞에 야생 제단을 설치합니다.
	 *
	 * @param source 명령 소스
	 * @return 성공하면 1
	 */
	public static int spawnAltar(CommandSourceStack source) {
		return spawn(source, true);
	}

	/**
	 * 플레이어 앞에 마녀 오두막을 설치합니다.
	 *
	 * @param source 명령 소스
	 * @return 성공하면 1
	 */
	public static int spawnCottage(CommandSourceStack source) {
		return spawn(source, false);
	}

	private static int spawn(CommandSourceStack source, boolean altar) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			source.sendFailure(Component.translatable("command.witch_ward.spawn.need_player"));
			return 0;
		}
		ServerLevel world = player.serverLevel();
		BlockPos origin = player.blockPosition().relative(player.getDirection(), 4);
		RandomSource random = world.getRandom();
		boolean placed = altar
				? WildAltarFeature.place(world, origin, random, true)
				: WitchCottageFeature.place(world, origin, random, true);
		if (!placed) {
			source.sendFailure(Component.translatable("command.witch_ward.spawn.failed"));
			return 0;
		}
		source.sendSuccess(() -> Component.translatable(
				altar ? "command.witch_ward.spawn.altar" : "command.witch_ward.spawn.cottage",
				origin.getX(),
				origin.getY(),
				origin.getZ()
		), true);
		return 1;
	}
}
