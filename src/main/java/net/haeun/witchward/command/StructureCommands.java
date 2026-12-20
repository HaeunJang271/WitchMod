package net.haeun.witchward.command;

import net.haeun.witchward.worldgen.WildAltarFeature;
import net.haeun.witchward.worldgen.WitchCottageFeature;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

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
	public static int spawnAltar(ServerCommandSource source) {
		return spawn(source, true);
	}

	/**
	 * 플레이어 앞에 마녀 오두막을 설치합니다.
	 *
	 * @param source 명령 소스
	 * @return 성공하면 1
	 */
	public static int spawnCottage(ServerCommandSource source) {
		return spawn(source, false);
	}

	private static int spawn(ServerCommandSource source, boolean altar) {
		ServerPlayerEntity player = source.getPlayer();
		if (player == null) {
			source.sendError(Text.translatable("command.witch_ward.spawn.need_player"));
			return 0;
		}
		ServerWorld world = player.getServerWorld();
		BlockPos origin = player.getBlockPos().offset(player.getHorizontalFacing(), 4);
		Random random = world.getRandom();
		boolean placed = altar
				? WildAltarFeature.place(world, origin, random, true)
				: WitchCottageFeature.place(world, origin, random, true);
		if (!placed) {
			source.sendError(Text.translatable("command.witch_ward.spawn.failed"));
			return 0;
		}
		source.sendFeedback(() -> Text.translatable(
				altar ? "command.witch_ward.spawn.altar" : "command.witch_ward.spawn.cottage",
				origin.getX(),
				origin.getY(),
				origin.getZ()
		), true);
		return 1;
	}
}
