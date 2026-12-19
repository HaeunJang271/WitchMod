package net.haeun.witchward.client;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.moon.MoonPhaseHudRules;
import net.haeun.witchward.night.NightRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/**
 * 밤에만 우측 상단, 포션 효과 아이콘 아래에 달 위상을 표시합니다.
 */
public final class MoonPhaseHudOverlay implements IGuiOverlay {
	private static boolean loggedVisible;

	private MoonPhaseHudOverlay() {
	}

	/**
	 * HUD 오버레이를 등록합니다.
	 *
	 * @param event 오버레이 등록 이벤트
	 */
	public static void register(RegisterGuiOverlaysEvent event) {
		event.registerAboveAll("moon_phase", new MoonPhaseHudOverlay());
		WitchWardMod.LOGGER.info("Registered Witch Ward moon phase HUD");
	}

	/**
	 * 달 위상 HUD를 그립니다.
	 *
	 * @param gui Forge GUI
	 * @param graphics 그리기 문맥
	 * @param partialTick 부분 틱
	 * @param screenWidth 화면 너비
	 * @param screenHeight 화면 높이
	 */
	@Override
	public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
		render(graphics, partialTick);
	}

	private static void render(GuiGraphics context, float tickDelta) {
		Minecraft client = Minecraft.getInstance();
		if (client.level == null || client.player == null) {
			return;
		}
		Level world = client.level;
		boolean nightWindow = NightRules.isNight(world.getDayTime());
		boolean hasSky = world.dimensionType().hasSkyLight() && !world.dimensionType().hasFixedTime();
		if (!MoonPhaseHudRules.shouldShow(
				nightWindow,
				hasSky,
				client.options.hideGui,
				client.screen != null
		)) {
			return;
		}
		try {
			int phase = MoonPhaseHelper.phase(world);
			MoonPhaseHudPainter.draw(context, client.font, client.getWindow().getGuiScaledWidth(), phase);
			if (!loggedVisible) {
				loggedVisible = true;
				WitchWardMod.LOGGER.info("Showing moon phase HUD for phase {}", phase);
			}
		} catch (RuntimeException exception) {
			WitchWardMod.LOGGER.error("Failed to render moon phase HUD", exception);
		}
	}
}
