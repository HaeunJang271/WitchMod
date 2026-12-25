package net.haeun.witchward.client.screen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.grimoire.GrimoireRecipeOrder;
import net.haeun.witchward.registry.ModBlocks;
import net.haeun.witchward.ritual.AltarRitual;
import net.haeun.witchward.ritual.AltarRitualRegistry;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/**
 * 제작대 조합법과 제단 의식을 3×3 격자로 그립니다.
 * 조합법은 서버가 보낸 실제 레시피에서 읽으므로 데이터팩으로 바꿔도 그대로 맞습니다.
 */
public final class GrimoireRecipePainter {
	/** 항목 하나의 높이이자 스크롤 한 칸입니다. */
	public static final int ENTRY_HEIGHT = 64;
	private static final int SLOT = 18;
	private static final int GRID_SIZE = 9;
	private static final int ARROW_LEFT = 60;
	private static final int RESULT_LEFT = 80;
	private static final int TEXT_LEFT = 106;
	private static final int MAX_TEXT_LINES = 4;
	private static final long CYCLE_MILLIS = 1500L;
	/** 제단 의식 공물을 격자의 상하좌우 칸에 놓습니다. */
	private static final int[] RITUAL_SLOTS = {1, 3, 5, 7};

	private final List<Entry> entries;

	/**
	 * 현재 월드의 레시피와 등록된 의식으로 목록을 만듭니다.
	 *
	 * @param world 클라이언트 월드
	 */
	public GrimoireRecipePainter(ClientWorld world) {
		this.entries = new ArrayList<>();
		addCraftingEntries(world);
		for (AltarRitual ritual : AltarRitualRegistry.all()) {
			this.entries.add(ritualEntry(ritual));
		}
	}

	/**
	 * 목록을 스크롤하며 그립니다.
	 *
	 * @param context 그리기 문맥
	 * @param textRenderer 글꼴
	 * @param left 왼쪽
	 * @param top 위쪽
	 * @param width 너비
	 * @param height 높이
	 * @param scroll 스크롤 오프셋
	 * @param mouseX 마우스 X
	 * @param mouseY 마우스 Y
	 * @return 마우스가 가리키는 아이템, 없으면 빈 스택
	 */
	public ItemStack draw(
			DrawContext context,
			TextRenderer textRenderer,
			int left,
			int top,
			int width,
			int height,
			int scroll,
			int mouseX,
			int mouseY
	) {
		ItemStack hovered = ItemStack.EMPTY;
		boolean mouseInside = mouseX >= left && mouseX < left + width && mouseY >= top && mouseY < top + height;
		context.enableScissor(left, top, left + width, top + height);
		for (int i = 0; i < entries.size(); i++) {
			int y = top + i * ENTRY_HEIGHT - scroll;
			if (y + ENTRY_HEIGHT <= top || y >= top + height) {
				continue;
			}
			ItemStack hit = drawEntry(context, textRenderer, entries.get(i), left, y, width, mouseX, mouseY);
			if (mouseInside && !hit.isEmpty()) {
				hovered = hit;
			}
		}
		context.disableScissor();
		return hovered;
	}

	/**
	 * 목록 전체 높이를 반환합니다.
	 *
	 * @return 픽셀 높이
	 */
	public int contentHeight() {
		return entries.size() * ENTRY_HEIGHT;
	}

	private void addCraftingEntries(ClientWorld world) {
		Map<String, List<CraftingRecipe>> byResult = new TreeMap<>(GrimoireRecipeOrder.comparator());
		for (CraftingRecipe recipe : world.getRecipeManager().listAllOfType(RecipeType.CRAFTING)) {
			Identifier result = Registries.ITEM.getId(recipe.getOutput(world.getRegistryManager()).getItem());
			if (WitchWardMod.MOD_ID.equals(recipe.getId().getNamespace()) && WitchWardMod.MOD_ID.equals(result.getNamespace())) {
				byResult.computeIfAbsent(result.getPath(), path -> new ArrayList<>()).add(recipe);
			}
		}
		byResult.forEach((path, recipes) -> {
			recipes.sort(Comparator.comparing(CraftingRecipe::getId));
			ItemStack result = recipes.get(0).getOutput(world.getRegistryManager());
			entries.add(new Entry(
					result.getName(),
					Text.translatable("recipe.witch_ward." + path),
					new ItemStack(Items.CRAFTING_TABLE),
					result,
					recipes.stream().map(GrimoireRecipePainter::craftingGrid).toList()
			));
		});
	}

	private static Entry ritualEntry(AltarRitual ritual) {
		List<List<ItemStack>> grid = emptyGrid();
		for (int i = 0; i < ritual.ingredients().size() && i < RITUAL_SLOTS.length; i++) {
			grid.set(RITUAL_SLOTS[i], List.of(new ItemStack(ritual.ingredients().get(i))));
		}
		// 아이템을 만드는 의식은 의식 ID가 결과 아이템 ID와 같습니다.
		ItemStack result = Registries.ITEM.getOrEmpty(WitchWardMod.id(ritual.id())).map(ItemStack::new).orElse(ItemStack.EMPTY);
		return new Entry(
				Text.translatable("ritual.witch_ward." + ritual.id()),
				Text.translatable("ritual.witch_ward." + ritual.id() + ".desc"),
				new ItemStack(ModBlocks.ALTAR),
				result,
				List.of(grid)
		);
	}

	private static List<List<ItemStack>> craftingGrid(CraftingRecipe recipe) {
		List<List<ItemStack>> grid = emptyGrid();
		List<Ingredient> ingredients = recipe.getIngredients();
		int columns = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
		for (int i = 0; i < ingredients.size(); i++) {
			int slot = i / columns * 3 + i % columns;
			if (slot < GRID_SIZE) {
				grid.set(slot, Arrays.asList(ingredients.get(i).getMatchingStacks()));
			}
		}
		return grid;
	}

	private static List<List<ItemStack>> emptyGrid() {
		List<List<ItemStack>> grid = new ArrayList<>();
		for (int i = 0; i < GRID_SIZE; i++) {
			grid.add(List.of());
		}
		return grid;
	}

	private static ItemStack drawEntry(
			DrawContext context,
			TextRenderer textRenderer,
			Entry entry,
			int left,
			int top,
			int width,
			int mouseX,
			int mouseY
	) {
		int cycle = (int) (Util.getMeasuringTimeMs() / CYCLE_MILLIS);
		int variant = Math.floorMod(cycle, entry.grids().size());
		List<List<ItemStack>> grid = entry.grids().get(variant);
		ItemStack hovered = ItemStack.EMPTY;
		for (int i = 0; i < GRID_SIZE; i++) {
			List<ItemStack> options = grid.get(i);
			ItemStack stack = options.isEmpty() ? ItemStack.EMPTY : options.get(Math.floorMod(cycle, options.size()));
			if (drawSlot(context, stack, left + i % 3 * SLOT, top + i / 3 * SLOT, mouseX, mouseY)) {
				hovered = stack;
			}
		}
		context.drawItem(entry.station(), left + ARROW_LEFT, top + 4);
		if (isOver(left + ARROW_LEFT, top + 4, mouseX, mouseY)) {
			hovered = entry.station();
		}
		if (!entry.result().isEmpty()) {
			context.drawTextWithShadow(textRenderer, Text.literal("→"), left + ARROW_LEFT + 4, top + 24, 0xF6E7B2);
			if (drawSlot(context, entry.result(), left + RESULT_LEFT, top + SLOT, mouseX, mouseY)) {
				hovered = entry.result();
			}
			context.drawItemInSlot(textRenderer, entry.result(), left + RESULT_LEFT + 1, top + SLOT + 1);
		}
		drawText(context, textRenderer, entry, variant, left + TEXT_LEFT, top, width - TEXT_LEFT);
		context.fill(left, top + ENTRY_HEIGHT - 5, left + width, top + ENTRY_HEIGHT - 4, 0xFF3A3048);
		return hovered;
	}

	private static void drawText(DrawContext context, TextRenderer textRenderer, Entry entry, int variant, int left, int top, int width) {
		Text title = entry.grids().size() == 1
				? entry.name()
				: Text.translatable("screen.witch_ward.grimoire.variant", entry.name(), variant + 1, entry.grids().size());
		context.drawTextWithShadow(textRenderer, title, left, top + 2, 0xF6E7B2);
		int y = top + 15;
		for (var line : textRenderer.wrapLines(entry.description(), width).stream().limit(MAX_TEXT_LINES).toList()) {
			context.drawTextWithShadow(textRenderer, line, left, y, 0xE8E0F0);
			y += 10;
		}
	}

	private static boolean drawSlot(DrawContext context, ItemStack stack, int x, int y, int mouseX, int mouseY) {
		context.fill(x, y, x + SLOT, y + SLOT, 0xFF1A1424);
		context.drawBorder(x, y, SLOT, SLOT, 0xFF5A4A78);
		if (stack.isEmpty()) {
			return false;
		}
		context.drawItem(stack, x + 1, y + 1);
		return isOver(x, y, mouseX, mouseY);
	}

	private static boolean isOver(int x, int y, int mouseX, int mouseY) {
		return mouseX >= x && mouseX < x + SLOT && mouseY >= y && mouseY < y + SLOT;
	}

	private record Entry(Text name, Text description, ItemStack station, ItemStack result, List<List<List<ItemStack>>> grids) {
	}
}
