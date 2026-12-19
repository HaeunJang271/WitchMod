package net.haeun.witchward.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.moon.MoonPhaseHudRules;
import net.haeun.witchward.night.NightRules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.World;

/**
 * 밤에만 우측 상단, 포션 효과 아이콘 아래에 달 위상을 표시합니다.
 */
public final class MoonPhaseHudOverlay {
	private static boolean loggedVisible;

	private MoonPhaseHudOverlay() {
	}

	/**
	 * HUD 렌더 콜백을 등록합니다.
	 */
	public static void register() {
		HudRenderCallback.EVENT.register(MoonPhaseHudOverlay::render);
		WitchWardMod.LOGGER.info("Registered Witch Ward moon phase HUD");
	}

	private static void render(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.player == null) {
			return;
		}
		World world = client.world;
		boolean nightWindow = NightRules.isNight(world.getTimeOfDay());
		boolean hasSky = world.getDimension().hasSkyLight() && !world.getDimension().hasFixedTime();
		if (!MoonPhaseHudRules.shouldShow(
				nightWindow,
				hasSky,
				client.options.hudHidden,
				client.currentScreen != null
		)) {
			return;
		}
		try {
			int phase = MoonPhaseHelper.phase(world);
			MoonPhaseHudPainter.draw(context, client.textRenderer, client.getWindow().getScaledWidth(), phase);
			if (!loggedVisible) {
				loggedVisible = true;
				WitchWardMod.LOGGER.info("Showing moon phase HUD for phase {}", phase);
			}
		} catch (RuntimeException exception) {
			WitchWardMod.LOGGER.error("Failed to render moon phase HUD", exception);
		}
	}
}
