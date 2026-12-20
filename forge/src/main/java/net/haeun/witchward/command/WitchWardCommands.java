package net.haeun.witchward.command;

import com.mojang.brigadier.CommandDispatcher;

import net.haeun.witchward.anomaly.AnomalyManager;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.moon.MoonPhaseRules;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;

/**
 * Witch Ward OP 명령어를 등록합니다.
 */
public final class WitchWardCommands {
	private WitchWardCommands() {
	}

	/**
	 * {@code /witchward} 명령어를 등록합니다.
	 */
	public static void register(RegisterCommandsEvent event) {
		registerCommands(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection());
	}

	private static void registerCommands(
			CommandDispatcher<CommandSourceStack> dispatcher,
			net.minecraft.commands.CommandBuildContext registryAccess,
			Commands.CommandSelection environment
	) {
		dispatcher.register(Commands.literal("witchward")
				.requires(source -> source.hasPermission(2))
				.then(Commands.literal("anomaly")
						.then(Commands.literal("start").executes(context -> start(context.getSource())))
						.then(Commands.literal("stop").executes(context -> stop(context.getSource()))))
				.then(Commands.literal("status").executes(context -> status(context.getSource())))
				.then(Commands.literal("moon")
						.executes(context -> moonStatus(context.getSource()))
						.then(Commands.literal("full").executes(context -> setMoon(context.getSource(), MoonPhaseRules.FULL_MOON)))
						.then(Commands.literal("new").executes(context -> setMoon(context.getSource(), MoonPhaseRules.NEW_MOON))))
				.then(Commands.literal("spawn_altar").executes(context -> StructureCommands.spawnAltar(context.getSource())))
				.then(Commands.literal("spawn_cottage").executes(context -> StructureCommands.spawnCottage(context.getSource())))
				.then(MobSummonCommands.branch()));
	}

	private static int start(CommandSourceStack source) {
		ServerLevel overworld = source.getServer().overworld();
		if (!AnomalyManager.get(overworld).startByCommand()) {
			source.sendFailure(Component.translatable("command.witch_ward.anomaly.already_running"));
			return 0;
		}
		source.sendSuccess(() -> Component.translatable("command.witch_ward.anomaly.started"), true);
		return 1;
	}

	private static int stop(CommandSourceStack source) {
		ServerLevel overworld = source.getServer().overworld();
		if (!AnomalyManager.get(overworld).stopByCommand()) {
			source.sendFailure(Component.translatable("command.witch_ward.anomaly.not_running"));
			return 0;
		}
		source.sendSuccess(() -> Component.translatable("command.witch_ward.anomaly.stopped"), true);
		return 1;
	}

	private static int status(CommandSourceStack source) {
		ServerLevel overworld = source.getServer().overworld();
		source.sendSuccess(() -> AnomalyManager.get(overworld).createStatusText(), false);
		return 1;
	}

	private static int moonStatus(CommandSourceStack source) {
		ServerLevel overworld = source.getServer().overworld();
		int phase = MoonPhaseHelper.phase(overworld);
		boolean night = MoonPhaseHelper.isNight(overworld);
		source.sendSuccess(() -> Component.translatable(
				"command.witch_ward.moon.status",
				phase,
				Component.translatable(MoonPhaseRules.nameKey(phase)),
				night ? Component.translatable("command.witch_ward.moon.night") : Component.translatable("command.witch_ward.moon.day"),
				effectText(overworld)
		), false);
		return 1;
	}

	private static int setMoon(CommandSourceStack source, int targetPhase) {
		ServerLevel overworld = source.getServer().overworld();
		long nextTime = MoonPhaseRules.nightTimeForPhase(
				overworld.getDayTime(),
				MoonPhaseHelper.phase(overworld),
				targetPhase
		);
		overworld.setDayTime(nextTime);
		source.sendSuccess(() -> Component.translatable(
				"command.witch_ward.moon.set",
				Component.translatable(MoonPhaseRules.nameKey(targetPhase))
		), true);
		return 1;
	}

	private static Component effectText(ServerLevel world) {
		if (MoonPhaseHelper.isFullMoonNight(world)) {
			return Component.translatable("command.witch_ward.moon.effect.full");
		}
		if (MoonPhaseHelper.isNewMoonNight(world)) {
			return Component.translatable("command.witch_ward.moon.effect.new");
		}
		return Component.translatable("command.witch_ward.moon.effect.none");
	}
}
