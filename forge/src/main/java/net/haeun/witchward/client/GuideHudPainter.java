package net.haeun.witchward.client;

import java.util.ArrayList;
import java.util.List;

import net.haeun.witchward.guide.GuideHudLayout;
import net.haeun.witchward.guide.GuideHudMode;
import net.haeun.witchward.guide.GuideProgress;
import net.haeun.witchward.guide.GuideStage;
import net.haeun.witchward.guide.GuideTask;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * 가이드 HUD의 패널, 체크박스, 팁을 그립니다.
 */
public final class GuideHudPainter {
	private static final int PANEL_COLOR = 0xC8261340;
	private static final int BORDER_COLOR = 0xFFC9A227;
	private static final int DIVIDER_COLOR = 0x60C9A227;
	private static final int TITLE_COLOR = 0xFFF6E7B2;
	private static final int STEP_COLOR = 0xFFB79AD9;
	private static final int TASK_COLOR = 0xFFE8E0F0;
	private static final int DONE_COLOR = 0xFF9C8DB0;
	private static final int TIP_COLOR = 0xFFB79AD9;
	private static final int BOX_COLOR = 0xFF8A6FB0;

	private record Row(List<FormattedCharSequence> lines, boolean done) {
	}

	private GuideHudPainter() {
	}

	/**
	 * 현재 목표를 화면 오른쪽에 그립니다.
	 *
	 * @param context 그리기 문맥
	 * @param font 글꼴
	 * @param screenWidth 화면 너비
	 * @param screenHeight 화면 높이
	 * @param sidebarLines 오른쪽 점수판 줄 수
	 * @param progress 진행 상태
	 * @param mode 표시 방식
	 */
	public static void draw(
			GuiGraphics context,
			Font font,
			int screenWidth,
			int screenHeight,
			int sidebarLines,
			GuideProgress progress,
			GuideHudMode mode
	) {
		GuideStage stage = progress.currentStage();
		if (stage == null) {
			drawHeader(context, font, screenWidth, screenHeight, sidebarLines, Component.translatable("guide.witch_ward.free"), Component.empty());
			return;
		}
		Component title = Component.translatable(stage.titleKey());
		if (mode == GuideHudMode.COLLAPSED) {
			Component count = Component.translatable("guide.witch_ward.count", progress.doneCount(stage), stage.tasks().size());
			drawHeader(context, font, screenWidth, screenHeight, sidebarLines, title, count);
			return;
		}
		drawStage(context, font, screenWidth, screenHeight, sidebarLines, progress, stage, title);
	}

	private static void drawHeader(
			GuiGraphics context,
			Font font,
			int screenWidth,
			int screenHeight,
			int sidebarLines,
			Component title,
			Component side
	) {
		int sideWidth = font.width(side);
		int content = font.width(title) + (sideWidth > 0 ? GuideHudLayout.HEADER_GAP + sideWidth : 0);
		int width = GuideHudLayout.panelWidth(content, 0);
		int height = GuideHudLayout.LINE_HEIGHT + GuideHudLayout.PADDING;
		int left = GuideHudLayout.panelLeft(screenWidth, width);
		int top = GuideHudLayout.panelTop(screenHeight, height, sidebarLines);
		drawPanel(context, left, top, width, height);
		int y = top + GuideHudLayout.PADDING / 2 + 1;
		context.drawString(font, title, left + GuideHudLayout.PADDING, y, TITLE_COLOR);
		context.drawString(font, side, left + width - GuideHudLayout.PADDING - sideWidth, y, STEP_COLOR);
	}

	private static void drawStage(
			GuiGraphics context,
			Font font,
			int screenWidth,
			int screenHeight,
			int sidebarLines,
			GuideProgress progress,
			GuideStage stage,
			Component title
	) {
		int maxText = GuideHudLayout.maxTextWidth(screenWidth);
		Component step = Component.translatable("guide.witch_ward.count", stage.number(), GuideStage.values().length);
		int stepWidth = font.width(step);
		List<FormattedCharSequence> titleLines = font.split(title, maxText - GuideHudLayout.HEADER_GAP - stepWidth);
		List<FormattedCharSequence> tipLines = font.split(Component.translatable(stage.tipKey()), maxText);
		List<Row> rows = new ArrayList<>();
		int content = Math.max(widest(font, titleLines) + GuideHudLayout.HEADER_GAP + stepWidth, widest(font, tipLines));
		int height = GuideHudLayout.PADDING * 2 + (titleLines.size() + tipLines.size()) * GuideHudLayout.LINE_HEIGHT + GuideHudLayout.DIVIDER_HEIGHT * 2 - 2;
		for (GuideTask task : stage.tasks()) {
			List<FormattedCharSequence> lines = font.split(taskText(progress, task), maxText - GuideHudLayout.CHECKBOX_INDENT);
			rows.add(new Row(lines, progress.isDone(task)));
			content = Math.max(content, GuideHudLayout.CHECKBOX_INDENT + widest(font, lines));
			height += lines.size() * GuideHudLayout.LINE_HEIGHT;
		}
		height += (rows.size() - 1) * GuideHudLayout.ROW_GAP;
		int width = GuideHudLayout.panelWidth(content, GuideHudLayout.MIN_WIDTH);
		int left = GuideHudLayout.panelLeft(screenWidth, width);
		int top = GuideHudLayout.panelTop(screenHeight, height, sidebarLines);
		drawPanel(context, left, top, width, height);

		int textLeft = left + GuideHudLayout.PADDING;
		int textRight = left + width - GuideHudLayout.PADDING;
		int y = top + GuideHudLayout.PADDING;
		context.drawString(font, step, textRight - stepWidth, y, STEP_COLOR);
		y = drawLines(context, font, titleLines, textLeft, y, TITLE_COLOR);
		y = drawDivider(context, textLeft, textRight, y);
		for (Row row : rows) {
			drawCheckbox(context, textLeft, y, row.done());
			y = drawLines(context, font, row.lines(), textLeft + GuideHudLayout.CHECKBOX_INDENT, y, row.done() ? DONE_COLOR : TASK_COLOR);
			y += GuideHudLayout.ROW_GAP;
		}
		y = drawDivider(context, textLeft, textRight, y - GuideHudLayout.ROW_GAP);
		drawLines(context, font, tipLines, textLeft, y, TIP_COLOR);
	}

	private static Component taskText(GuideProgress progress, GuideTask task) {
		Component name = Component.translatable(task.translationKey());
		if (task.required() == 1) {
			return name;
		}
		return Component.translatable("guide.witch_ward.task_count", name, progress.count(task), task.required());
	}

	private static int widest(Font font, List<FormattedCharSequence> lines) {
		int width = 0;
		for (FormattedCharSequence line : lines) {
			width = Math.max(width, font.width(line));
		}
		return width;
	}

	private static int drawLines(GuiGraphics context, Font font, List<FormattedCharSequence> lines, int x, int y, int color) {
		for (FormattedCharSequence line : lines) {
			context.drawString(font, line, x, y, color);
			y += GuideHudLayout.LINE_HEIGHT;
		}
		return y;
	}

	private static int drawDivider(GuiGraphics context, int left, int right, int y) {
		int line = y + 1;
		context.fill(left, line, right, line + 1, DIVIDER_COLOR);
		return y + GuideHudLayout.DIVIDER_HEIGHT;
	}

	private static void drawPanel(GuiGraphics context, int left, int top, int width, int height) {
		context.fill(left, top, left + width, top + height, PANEL_COLOR);
		context.renderOutline(left, top, width, height, BORDER_COLOR);
	}

	private static void drawCheckbox(GuiGraphics context, int x, int y, boolean done) {
		int size = GuideHudLayout.CHECKBOX_SIZE;
		context.renderOutline(x, y, size, size, done ? BORDER_COLOR : BOX_COLOR);
		if (done) {
			context.fill(x + 2, y + 2, x + size - 2, y + size - 2, BORDER_COLOR);
		}
	}
}
