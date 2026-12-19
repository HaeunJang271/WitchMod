package net.haeun.witchward.client;

import net.haeun.witchward.moon.MoonPhaseDisc;
import net.haeun.witchward.moon.MoonPhaseHudRules;
import net.haeun.witchward.moon.MoonPhaseRules;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * 달 위상 HUD의 패널, 원반, 이름을 그립니다.
 */
public final class MoonPhaseHudPainter {
	private static final int PANEL_COLOR = 0xE0141020;
	private static final int BORDER_COLOR = 0xFFE8D48A;
	private static final int LIT_COLOR = 0xFFF6E7B2;
	private static final int SHADE_COLOR = 0xFF2A2438;
	private static final int RIM_COLOR = 0xFFD8C48A;
	private static final int TEXT_COLOR = 0xFFF6E7B2;

	private MoonPhaseHudPainter() {
	}

	/**
	 * 우측 상단에 달 원반과 위상 이름을 그립니다.
	 *
	 * @param context 그리기 문맥
	 * @param textRenderer 글꼴
	 * @param screenWidth 화면 너비
	 * @param phase 달 위상
	 */
	public static void draw(GuiGraphics context, Font textRenderer, int screenWidth, int phase) {
		Component name = Component.translatable(MoonPhaseRules.nameKey(phase));
		int textWidth = textRenderer.width(name);
		int panelWidth = MoonPhaseHudRules.panelWidth(textWidth);
		int panelLeft = MoonPhaseHudRules.panelLeft(screenWidth, panelWidth);
		int panelTop = MoonPhaseHudRules.panelTop();
		context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + MoonPhaseHudRules.PANEL_HEIGHT, PANEL_COLOR);
		context.renderOutline(panelLeft, panelTop, panelWidth, MoonPhaseHudRules.PANEL_HEIGHT, BORDER_COLOR);
		drawDisc(context, MoonPhaseHudRules.discLeft(panelLeft), MoonPhaseHudRules.discTop(panelTop), phase);
		context.drawString(
				textRenderer,
				name,
				MoonPhaseHudRules.textLeft(panelLeft),
				MoonPhaseHudRules.textTop(panelTop),
				TEXT_COLOR
		);
	}

	private static void drawDisc(GuiGraphics context, int left, int top, int phase) {
		for (int y = 0; y < MoonPhaseDisc.SIZE; y++) {
			for (int x = 0; x < MoonPhaseDisc.SIZE; x++) {
				int color = colorOf(MoonPhaseDisc.pixel(phase, x, y));
				if (color == 0) {
					continue;
				}
				context.fill(left + x, top + y, left + x + 1, top + y + 1, color);
			}
		}
	}

	private static int colorOf(MoonPhaseDisc.Pixel pixel) {
		return switch (pixel) {
			case LIT -> LIT_COLOR;
			case SHADE -> SHADE_COLOR;
			case RIM -> RIM_COLOR;
			case EMPTY -> 0;
		};
	}
}
