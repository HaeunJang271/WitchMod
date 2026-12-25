package net.haeun.witchward.client;

import org.lwjgl.glfw.GLFW;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideHudLayout;
import net.haeun.witchward.guide.GuideHudMode;
import net.haeun.witchward.guide.GuideProgress;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

/**
 * 화면 오른쪽에 다음 목표를 보여 주는 가이드 HUD입니다.
 */
public final class GuideHudOverlay implements IGuiOverlay {
	/** 표시 방식을 바꾸는 키입니다. 조작 설정에서 바꿀 수 있습니다. */
	public static final KeyMapping TOGGLE_KEY = new KeyMapping(
			"key.witch_ward.guide_hud",
			GLFW.GLFW_KEY_G,
			"key.categories.witch_ward"
	);
	private static final int MAX_SIDEBAR_LINES = 15;

	private GuideHudOverlay() {
	}

	/**
	 * 설정을 읽고 단축키 틱과 접속 종료 이벤트를 등록합니다.
	 */
	public static void register() {
		GuideHudSettings.load();
		MinecraftForge.EVENT_BUS.addListener(GuideHudOverlay::onClientTick);
		MinecraftForge.EVENT_BUS.addListener(GuideHudOverlay::onLoggingOut);
		WitchWardMod.LOGGER.info("Registered Witch Ward guide HUD");
	}

	/**
	 * HUD 오버레이를 등록합니다.
	 *
	 * @param event 오버레이 등록 이벤트
	 */
	public static void register(RegisterGuiOverlaysEvent event) {
		event.registerAboveAll("guide", new GuideHudOverlay());
	}

	/**
	 * 단축키를 등록합니다.
	 *
	 * @param event 단축키 등록 이벤트
	 */
	public static void register(RegisterKeyMappingsEvent event) {
		event.register(TOGGLE_KEY);
	}

	private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		GuideClientData.clear();
	}

	private static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		Minecraft client = Minecraft.getInstance();
		while (TOGGLE_KEY.consumeClick()) {
			GuideHudMode mode = GuideHudSettings.cycle();
			if (!mode.isVisible() && client.player != null) {
				client.player.displayClientMessage(Component.translatable("message.witch_ward.guide.hidden", TOGGLE_KEY.getTranslatedKeyMessage()), true);
			}
		}
	}

	/**
	 * 가이드 HUD를 그립니다.
	 *
	 * @param gui Forge GUI
	 * @param graphics 그리기 문맥
	 * @param partialTick 부분 틱
	 * @param screenWidth 화면 너비
	 * @param screenHeight 화면 높이
	 */
	@Override
	public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
		Minecraft client = gui.getMinecraft();
		if (client.level == null || client.player == null) {
			return;
		}
		GuideProgress progress = GuideClientData.progress();
		GuideHudMode mode = GuideHudSettings.mode();
		if (!GuideHudLayout.shouldShow(
				mode,
				progress != null,
				client.options.hideGui,
				client.options.renderDebug,
				client.screen != null
		)) {
			return;
		}
		GuideHudPainter.draw(graphics, client.font, screenWidth, screenHeight, sidebarLines(client.level), progress, mode);
	}

	private static int sidebarLines(Level level) {
		Scoreboard scoreboard = level.getScoreboard();
		Objective objective = scoreboard.getDisplayObjective(Scoreboard.DISPLAY_SLOT_SIDEBAR);
		return objective == null ? 0 : Math.min(MAX_SIDEBAR_LINES, scoreboard.getPlayerScores(objective).size());
	}
}
