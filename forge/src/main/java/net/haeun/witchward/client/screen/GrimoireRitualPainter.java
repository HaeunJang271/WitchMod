package net.haeun.witchward.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import net.haeun.witchward.ritual.AltarRitual;
import net.haeun.witchward.ritual.AltarRitualRegistry;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

/**
 * 제단 의식 레시피 목록을 그립니다.
 */
public final class GrimoireRitualPainter {
	private GrimoireRitualPainter() {
	}

	/**
	 * 등록된 의식의 재료와 결과 줄을 만듭니다.
	 *
	 * @return 표시할 텍스트 줄
	 */
	public static List<Component> lines() {
		List<Component> lines = new ArrayList<>();
		for (AltarRitual ritual : AltarRitualRegistry.all()) {
			lines.add(Component.translatable("ritual.witch_ward." + ritual.id()));
			lines.add(Component.translatable("screen.witch_ward.grimoire.ingredients", ingredientText(ritual.ingredients())));
			lines.add(Component.translatable("screen.witch_ward.grimoire.result", Component.translatable(ritual.successMessageKey())));
			lines.add(Component.empty());
		}
		return lines;
	}

	/**
	 * 의식 목록을 스크롤하며 그립니다.
	 *
	 * @param context 그리기 문맥
	 * @param textRenderer 글꼴
	 * @param left 왼쪽
	 * @param top 위쪽
	 * @param width 너비
	 * @param height 높이
	 * @param scroll 스크롤 오프셋
	 */
	public static void draw(GuiGraphics context, Font textRenderer, int left, int top, int width, int height, int scroll) {
		int y = top - scroll;
		for (Component line : lines()) {
			if (y + 10 >= top && y <= top + height) {
				for (var wrapped : textRenderer.split(line, width)) {
					context.drawString(textRenderer, wrapped, left, y, 0xE8E0F0);
					y += 10;
				}
			} else {
				y += 10 * Math.max(1, textRenderer.split(line, width).size());
			}
		}
	}

	/**
	 * 의식 목록 전체 높이를 반환합니다.
	 *
	 * @param textRenderer 글꼴
	 * @param width 너비
	 * @return 픽셀 높이
	 */
	public static int contentHeight(Font textRenderer, int width) {
		int height = 0;
		for (Component line : lines()) {
			height += 10 * Math.max(1, textRenderer.split(line, width).size());
		}
		return height;
	}

	private static Component ingredientText(List<Item> ingredients) {
		String joined = ingredients.stream()
				.map(item -> item.getDescription().getString())
				.collect(Collectors.joining(", "));
		return Component.literal(joined);
	}
}
