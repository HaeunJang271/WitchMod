package net.haeun.witchward.command;

import com.mojang.brigadier.CommandDispatcher;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.haeun.witchward.anomaly.AnomalyManager;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.moon.MoonPhaseRules;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/**
 * Witch Ward OP 명령어를 등록합니다.
 */
public final class WitchWardCommands {
	private WitchWardCommands() {
	}

	/**
	 * {@code /witchward} 명령어를 등록합니다.
	 */
	public static void register() {
		CommandRegistrationCallback.EVENT.register(WitchWardCommands::registerCommands);
	}

	private static void registerCommands(
			CommandDispatcher<ServerCommandSource> dispatcher,
			net.minecraft.command.CommandRegistryAccess registryAccess,
			CommandManager.RegistrationEnvironment environment
	) {
		dispatcher.register(CommandManager.literal("witchward")
				.requires(source -> source.hasPermissionLevel(2))
				.then(CommandManager.literal("anomaly")
						.then(CommandManager.literal("start").executes(context -> start(context.getSource())))
						.then(CommandManager.literal("stop").executes(context -> stop(context.getSource()))))
				.then(CommandManager.literal("status").executes(context -> status(context.getSource())))
				.then(CommandManager.literal("moon")
						.executes(context -> moonStatus(context.getSource()))
						.then(CommandManager.literal("full").executes(context -> setMoon(context.getSource(), MoonPhaseRules.FULL_MOON)))
						.then(CommandManager.literal("new").executes(context -> setMoon(context.getSource(), MoonPhaseRules.NEW_MOON))))
				.then(CommandManager.literal("spawn_altar").executes(context -> StructureCommands.spawnAltar(context.getSource())))
				.then(CommandManager.literal("spawn_cottage").executes(context -> StructureCommands.spawnCottage(context.getSource())))
				.then(MobSummonCommands.branch()));
	}

	private static int start(ServerCommandSource source) {
		ServerWorld overworld = source.getServer().getOverworld();
		if (!AnomalyManager.get(overworld).startByCommand()) {
			source.sendError(Text.translatable("command.witch_ward.anomaly.already_running"));
			return 0;
		}
		source.sendFeedback(() -> Text.translatable("command.witch_ward.anomaly.started"), true);
		return 1;
	}

	private static int stop(ServerCommandSource source) {
		ServerWorld overworld = source.getServer().getOverworld();
		if (!AnomalyManager.get(overworld).stopByCommand()) {
			source.sendError(Text.translatable("command.witch_ward.anomaly.not_running"));
			return 0;
		}
		source.sendFeedback(() -> Text.translatable("command.witch_ward.anomaly.stopped"), true);
		return 1;
	}

	private static int status(ServerCommandSource source) {
		ServerWorld overworld = source.getServer().getOverworld();
		source.sendFeedback(() -> AnomalyManager.get(overworld).createStatusText(), false);
		return 1;
	}

	private static int moonStatus(ServerCommandSource source) {
		ServerWorld overworld = source.getServer().getOverworld();
		int phase = MoonPhaseHelper.phase(overworld);
		boolean night = MoonPhaseHelper.isNight(overworld);
		source.sendFeedback(() -> Text.translatable(
				"command.witch_ward.moon.status",
				phase,
				Text.translatable(MoonPhaseRules.nameKey(phase)),
				night ? Text.translatable("command.witch_ward.moon.night") : Text.translatable("command.witch_ward.moon.day"),
				effectText(overworld)
		), false);
		return 1;
	}

	private static int setMoon(ServerCommandSource source, int targetPhase) {
		ServerWorld overworld = source.getServer().getOverworld();
		long nextTime = MoonPhaseRules.nightTimeForPhase(
				overworld.getTimeOfDay(),
				MoonPhaseHelper.phase(overworld),
				targetPhase
		);
		overworld.setTimeOfDay(nextTime);
		source.sendFeedback(() -> Text.translatable(
				"command.witch_ward.moon.set",
				Text.translatable(MoonPhaseRules.nameKey(targetPhase))
		), true);
		return 1;
	}

	private static Text effectText(ServerWorld world) {
		if (MoonPhaseHelper.isFullMoonNight(world)) {
			return Text.translatable("command.witch_ward.moon.effect.full");
		}
		if (MoonPhaseHelper.isNewMoonNight(world)) {
			return Text.translatable("command.witch_ward.moon.effect.new");
		}
		return Text.translatable("command.witch_ward.moon.effect.none");
	}
}
