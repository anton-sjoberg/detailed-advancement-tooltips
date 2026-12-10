package com.detailedadvancementtooltips.ui;

import com.detailedadvancementtooltips.tracking.AdvancementProgressData;
import com.detailedadvancementtooltips.tracking.TrackedAdvancementResolver;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Renders the detailed progress checklist panel in screen-space coordinates on top of
 * the vanilla advancement hover tooltip.
 */
public final class DetailedTooltipRenderer {
	private static final int BACKGROUND_COLOR = 0xF0100010;
	private static final int BORDER_INNER_TASK = 0x805050FF;
	private static final int BORDER_INNER_GOAL = 0x8038C8B8;
	private static final int BORDER_INNER_CHALLENGE = 0x809B4DFF;
	private static final int BORDER_OUTER = 0xFF0A0010;

	private static final int HEADER_TEXT_COLOR = 0xFFFFFFFF;
	private static final int COUNTER_TEXT_COLOR = 0xFFB8C0CC;
	private static final int PROGRESS_TRACK_COLOR = 0xFF282834;
	private static final int PROGRESS_FILL_PARTIAL = 0xFF47C168;
	private static final int PROGRESS_FILL_COMPLETE = 0xFFFFC845;

	private static final int REMAINING_BULLET_COLOR = 0xFFFF6B6B;
	private static final int REMAINING_TEXT_COLOR = 0xFFEAECEF;
	private static final int COMPLETED_BULLET_COLOR = 0xFF55E075;
	private static final int COMPLETED_TEXT_COLOR = 0xFFA2D6AC;
	private static final int FOOTER_TEXT_COLOR = 0xFF8C96A4;

	private static final int SCROLLBAR_TRACK_COLOR = 0x40FFFFFF;
	private static final int SCROLLBAR_THUMB_COLOR = 0xCCFFFFFF;

	private DetailedTooltipRenderer() {
	}

	private record EntryRow(Component label, boolean completed) {
	}

	/**
	 * Renders the detailed tooltip panel if a tracked advancement is currently hovered.
	 */
	public static void render(GuiGraphicsExtractor graphics) {
		AdvancementNode hoveredNode = DetailedTooltipState.getHoveredNode();
		if (hoveredNode == null) {
			DetailedTooltipState.resetScrollIfIdle();
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		Optional<AdvancementProgressData> resolved = TrackedAdvancementResolver.resolve(
				hoveredNode,
				DetailedTooltipState.getHoveredProgress(),
				minecraft.player
		);
		if (resolved.isEmpty()) {
			DetailedTooltipState.resetScrollIfIdle();
			return;
		}

		AdvancementProgressData data = resolved.get();
		boolean shiftDown = minecraft.hasShiftDown();
		Font font = minecraft.font;

		if (data.isComplete() && !shiftDown) {
			renderCompactCompletedBanner(graphics, font, data, DetailedTooltipState.getHoveredDisplay());
			DetailedTooltipState.updateLayoutScrollInfo(0, 0, false);
			return;
		}

		List<EntryRow> entries = buildEntries(data, shiftDown);
		Component headerLeft = buildHeaderLeft(data, shiftDown);
		Component headerRight = Component.literal(
				data.completedCount() + "/" + data.totalCount() + " (" + data.completionPercent() + "%)"
		);
		Component footerText = buildFooterText(data, shiftDown, entries.size() > 6);

		int headerMinWidth = font.width(headerLeft) + 12 + font.width(headerRight);
		int footerMinWidth = font.width(footerText);

		int bulletPrefixWidth = font.width("\u2717 ") + 2;
		List<Integer> itemWidths = new ArrayList<>(entries.size());
		for (EntryRow entry : entries) {
			itemWidths.add(bulletPrefixWidth + font.width(entry.label()));
		}

		TooltipLayout.Result layout = TooltipLayout.compute(
				graphics.guiWidth(),
				graphics.guiHeight(),
				DetailedTooltipState.getAnchorX(),
				DetailedTooltipState.getAnchorY(),
				DetailedTooltipState.getAnchorWidth(),
				DetailedTooltipState.getAnchorHeight(),
				headerMinWidth,
				footerMinWidth,
				itemWidths,
				DetailedTooltipState.getScrollOffset()
		);

		footerText = buildFooterText(data, shiftDown, layout.scrollable());
		DetailedTooltipState.updateLayoutScrollInfo(layout.scrollOffset(), layout.maxScrollOffset(), layout.scrollable());

		graphics.nextStratum();
		drawPanelChrome(graphics, layout.x(), layout.y(), layout.width(), layout.height(), DetailedTooltipState.getHoveredDisplay());

		int innerLeft = layout.x() + TooltipLayout.PADDING_X;
		int innerRight = layout.x() + layout.width() - TooltipLayout.PADDING_X;

		// Header
		graphics.text(font, headerLeft, innerLeft, layout.headerY(), HEADER_TEXT_COLOR, true);
		int rightWidth = font.width(headerRight);
		graphics.text(font, headerRight, innerRight - rightWidth, layout.headerY(), COUNTER_TEXT_COLOR, true);

		// Progress bar
		drawProgressBar(graphics, innerLeft, layout.progressBarY(), innerRight - innerLeft, data.completionRatio(), data.isComplete());

		// Grid items
		int startRow = layout.scrollOffset();
		int endRow = Math.min(layout.totalRows(), startRow + layout.visibleRows());
		for (int row = startRow; row < endRow; row++) {
			int visualRow = row - startRow;
			int rowY = layout.gridStartY() + visualRow * TooltipLayout.ROW_HEIGHT;
			for (int col = 0; col < layout.columns(); col++) {
				int index = row * layout.columns() + col;
				if (index >= entries.size()) {
					break;
				}
				EntryRow entry = entries.get(index);
				int colX = innerLeft + col * (layout.columnWidth() + TooltipLayout.COLUMN_GAP);
				drawEntry(graphics, font, entry, colX, rowY, layout.columnWidth());
			}
		}

		// Scrollbar
		if (layout.scrollable()) {
			drawScrollbar(graphics, layout, innerRight);
		}

		// Footer
		String clippedFooter = clipText(font, footerText.getString(), Math.max(16, innerRight - innerLeft));
		graphics.text(font, clippedFooter, innerLeft, layout.footerY(), FOOTER_TEXT_COLOR, false);
	}

	private static void renderCompactCompletedBanner(
			GuiGraphicsExtractor graphics,
			Font font,
			AdvancementProgressData data,
			DisplayInfo display
	) {
		Component bannerLine = Component.translatable(
				"tooltip.detailed-advancement-tooltips.banner.completed",
				data.completedCount(),
				data.totalCount(),
				data.categoryLabel()
		);
		Component hintLine = Component.translatable("tooltip.detailed-advancement-tooltips.footer.hold_shift_view");

		int contentWidth = Math.max(font.width(bannerLine) + font.width("\u2713 "), font.width(hintLine));
		TooltipLayout.Result layout = TooltipLayout.compute(
				graphics.guiWidth(),
				graphics.guiHeight(),
				DetailedTooltipState.getAnchorX(),
				DetailedTooltipState.getAnchorY(),
				DetailedTooltipState.getAnchorWidth(),
				DetailedTooltipState.getAnchorHeight(),
				contentWidth,
				font.width(hintLine),
				List.of(),
				0
		);

		graphics.nextStratum();
		drawPanelChrome(graphics, layout.x(), layout.y(), layout.width(), layout.height(), display);

		int innerLeft = layout.x() + TooltipLayout.PADDING_X;
		int innerRight = layout.x() + layout.width() - TooltipLayout.PADDING_X;
		int innerWidth = Math.max(16, innerRight - innerLeft);
		int checkWidth = font.width("\u2713 ");
		graphics.text(font, "\u2713 ", innerLeft, layout.headerY(), COMPLETED_BULLET_COLOR, true);
		String clippedBanner = clipText(font, bannerLine.getString(), Math.max(16, innerWidth - checkWidth));
		graphics.text(font, clippedBanner, innerLeft + checkWidth, layout.headerY(), COMPLETED_TEXT_COLOR, true);
		drawProgressBar(graphics, innerLeft, layout.progressBarY(), innerWidth, 1.0f, true);
		String clippedHint = clipText(font, hintLine.getString(), innerWidth);
		graphics.text(font, clippedHint, innerLeft, layout.footerY(), FOOTER_TEXT_COLOR, false);
	}

	private static List<EntryRow> buildEntries(AdvancementProgressData data, boolean shiftDown) {
		List<EntryRow> entries = new ArrayList<>();
		for (Component item : data.remaining()) {
			entries.add(new EntryRow(item, false));
		}
		if (shiftDown || data.isComplete()) {
			for (Component item : data.completed()) {
				entries.add(new EntryRow(item, true));
			}
		}
		return entries;
	}

	private static Component buildHeaderLeft(AdvancementProgressData data, boolean shiftDown) {
		if (data.isComplete()) {
			return Component.translatable(
					"tooltip.detailed-advancement-tooltips.header.completed",
					data.categoryLabel()
			);
		}
		if (shiftDown) {
			return Component.translatable(
					"tooltip.detailed-advancement-tooltips.header.all",
					data.categoryLabel(),
					data.remainingCount()
			);
		}
		String key = data.liveEffectTracking()
				? "tooltip.detailed-advancement-tooltips.header.missing_live"
				: "tooltip.detailed-advancement-tooltips.header.remaining";
		return Component.translatable(key, data.categoryLabel(), data.remainingCount());
	}

	private static Component buildFooterText(AdvancementProgressData data, boolean shiftDown, boolean scrollable) {
		if (data.isComplete()) {
			return scrollable
					? Component.translatable("tooltip.detailed-advancement-tooltips.footer.scroll_only")
					: Component.translatable("tooltip.detailed-advancement-tooltips.footer.showing_all");
		}
		if (shiftDown) {
			return scrollable
					? Component.translatable("tooltip.detailed-advancement-tooltips.footer.showing_all_scroll")
					: Component.translatable("tooltip.detailed-advancement-tooltips.footer.showing_all");
		}
		return scrollable
				? Component.translatable("tooltip.detailed-advancement-tooltips.footer.hold_shift_scroll")
				: Component.translatable("tooltip.detailed-advancement-tooltips.footer.hold_shift");
	}

	private static void drawPanelChrome(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int width,
			int height,
			DisplayInfo display
	) {
		graphics.fill(x + 1, y, x + width - 1, y + height, BACKGROUND_COLOR);
		graphics.fill(x, y + 1, x + 1, y + height - 1, BACKGROUND_COLOR);
		graphics.fill(x + width - 1, y + 1, x + width, y + height - 1, BACKGROUND_COLOR);

		int accent = borderAccentColor(display);
		graphics.outline(x, y, width, height, BORDER_OUTER);
		graphics.outline(x + 1, y + 1, width - 2, height - 2, accent);
	}

	private static int borderAccentColor(DisplayInfo display) {
		if (display == null) {
			return BORDER_INNER_TASK;
		}
		AdvancementType type = display.type();
		return switch (type) {
			case CHALLENGE -> BORDER_INNER_CHALLENGE;
			case GOAL -> BORDER_INNER_GOAL;
			case TASK -> BORDER_INNER_TASK;
		};
	}

	private static void drawProgressBar(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int width,
			float ratio,
			boolean complete
	) {
		graphics.fill(x, y, x + width, y + TooltipLayout.PROGRESS_BAR_HEIGHT, PROGRESS_TRACK_COLOR);
		int filled = Math.clamp(Math.round(width * ratio), 0, width);
		if (filled > 0) {
			int fillColor = complete ? PROGRESS_FILL_COMPLETE : PROGRESS_FILL_PARTIAL;
			graphics.fill(x, y, x + filled, y + TooltipLayout.PROGRESS_BAR_HEIGHT, fillColor);
		}
	}

	private static void drawEntry(
			GuiGraphicsExtractor graphics,
			Font font,
			EntryRow entry,
			int x,
			int y,
			int maxWidth
	) {
		String bullet = entry.completed() ? "\u2713 " : "\u2717 ";
		int bulletColor = entry.completed() ? COMPLETED_BULLET_COLOR : REMAINING_BULLET_COLOR;
		int textColor = entry.completed() ? COMPLETED_TEXT_COLOR : REMAINING_TEXT_COLOR;

		int bulletW = font.width(bullet);
		graphics.text(font, bullet, x, y, bulletColor, false);

		int availableLabelWidth = Math.max(16, maxWidth - bulletW);
		String rawText = entry.label().getString();
		String clipped = clipText(font, rawText, availableLabelWidth);
		graphics.text(font, clipped, x + bulletW, y, textColor, false);
	}

	private static String clipText(Font font, String text, int maxWidth) {
		if (font.width(text) <= maxWidth) {
			return text;
		}
		String ellipsis = "...";
		int ellipsisWidth = font.width(ellipsis);
		if (maxWidth <= ellipsisWidth) {
			return font.plainSubstrByWidth(text, maxWidth);
		}
		return font.plainSubstrByWidth(text, maxWidth - ellipsisWidth) + ellipsis;
	}

	private static void drawScrollbar(GuiGraphicsExtractor graphics, TooltipLayout.Result layout, int innerRight) {
		int trackX = innerRight - 2;
		int trackTop = layout.gridStartY();
		int trackHeight = layout.visibleRows() * TooltipLayout.ROW_HEIGHT;
		graphics.fill(trackX, trackTop, trackX + 2, trackTop + trackHeight, SCROLLBAR_TRACK_COLOR);

		int thumbHeight = Math.max(8, Math.round((float) trackHeight * layout.visibleRows() / layout.totalRows()));
		int maxThumbTravel = Math.max(0, trackHeight - thumbHeight);
		int thumbTop = layout.maxScrollOffset() == 0
				? trackTop
				: trackTop + Math.round((float) maxThumbTravel * layout.scrollOffset() / layout.maxScrollOffset());

		graphics.fill(trackX, thumbTop, trackX + 2, thumbTop + thumbHeight, SCROLLBAR_THUMB_COLOR);
	}
}
