package com.detailedadvancementtooltips.ui;

import java.util.List;

/**
 * Pure, framework-independent layout & positioning engine for the detailed advancement tooltip panel.
 */
public final class TooltipLayout {
	public static final int SCREEN_MARGIN = 4;
	public static final int ANCHOR_GAP = 4;
	public static final int PADDING_X = 8;
	public static final int PADDING_Y = 7;
	public static final int COLUMN_GAP = 10;
	public static final int HEADER_HEIGHT = 12;
	public static final int PROGRESS_BAR_HEIGHT = 3;
	public static final int PROGRESS_BAR_GAP = 5;
	public static final int ROW_HEIGHT = 11;
	public static final int FOOTER_GAP = 4;
	public static final int FOOTER_HEIGHT = 10;
	public static final int SCROLLBAR_WIDTH = 5;
	public static final int MIN_COLUMN_WIDTH = 72;
	public static final int MAX_COLUMN_WIDTH = 148;

	private TooltipLayout() {
	}

	/**
	 * Computed screen-space geometry for the detailed tooltip panel.
	 */
	public record Result(
			int x,
			int y,
			int width,
			int height,
			int columns,
			int columnWidth,
			int totalRows,
			int visibleRows,
			int scrollOffset,
			int maxScrollOffset,
			boolean scrollable,
			int headerY,
			int progressBarY,
			int gridStartY,
			int footerY
	) {
	}

	/**
	 * Computes optimal column count, panel dimensions, scroll clamping, and non-overlapping
	 * screen placement around the vanilla advancement hover box.
	 */
	public static Result compute(
			int screenWidth,
			int screenHeight,
			int anchorX,
			int anchorY,
			int anchorWidth,
			int anchorHeight,
			int headerMinWidth,
			int footerMinWidth,
			List<Integer> itemWidths,
			int requestedScrollOffset
	) {
		int availableScreenWidth = Math.max(120, screenWidth - 2 * SCREEN_MARGIN);
		int availableScreenHeight = Math.max(60, screenHeight - 2 * SCREEN_MARGIN);

		int itemCount = itemWidths.size();
		int desiredColumns = itemCount <= 6 ? 1 : (itemCount <= 16 ? 2 : 3);

		int maxItemWidth = MIN_COLUMN_WIDTH;
		for (int w : itemWidths) {
			if (w > maxItemWidth) {
				maxItemWidth = w;
			}
		}
		int naturalColWidth = Math.clamp(maxItemWidth, MIN_COLUMN_WIDTH, MAX_COLUMN_WIDTH);

		int columns = desiredColumns;
		int columnWidth = naturalColWidth;
		while (columns > 1) {
			int needed = PADDING_X * 2 + columns * columnWidth + (columns - 1) * COLUMN_GAP + SCROLLBAR_WIDTH;
			if (needed <= availableScreenWidth) {
				break;
			}
			columns--;
		}

		// Ensure even 1-column layout fits within narrow screens
		int maxSingleContentWidth = Math.max(60, availableScreenWidth - PADDING_X * 2);
		int gridContentWidth = columns * columnWidth + (columns - 1) * COLUMN_GAP;
		if (gridContentWidth > maxSingleContentWidth) {
			columnWidth = Math.max(48, (maxSingleContentWidth - (columns - 1) * COLUMN_GAP) / columns);
			gridContentWidth = columns * columnWidth + (columns - 1) * COLUMN_GAP;
		}

		int totalRows = itemCount == 0 ? 0 : Math.ceilDiv(itemCount, columns);
		int staticChromeHeight = PADDING_Y * 2
				+ HEADER_HEIGHT
				+ PROGRESS_BAR_GAP + PROGRESS_BAR_HEIGHT + PROGRESS_BAR_GAP
				+ (footerMinWidth > 0 ? FOOTER_GAP + FOOTER_HEIGHT : 0);

		int maxGridHeight = Math.max(ROW_HEIGHT, availableScreenHeight - staticChromeHeight);
		int maxVisibleRows = Math.max(1, maxGridHeight / ROW_HEIGHT);
		int visibleRows = totalRows == 0 ? 0 : Math.min(totalRows, maxVisibleRows);
		boolean scrollable = totalRows > visibleRows;

		int maxScrollOffset = Math.max(0, totalRows - visibleRows);
		int clampedScroll = Math.clamp(requestedScrollOffset, 0, maxScrollOffset);

		int scrollbarSpace = scrollable ? SCROLLBAR_WIDTH : 0;
		int contentWidth = Math.max(gridContentWidth + scrollbarSpace, Math.max(headerMinWidth, footerMinWidth));
		int panelWidth = Math.min(availableScreenWidth, Math.max(140, contentWidth + PADDING_X * 2));
		// Re-adjust columnWidth if panelWidth was expanded by header/footer or clamped by screenWidth
		int usableGridWidth = Math.max(48, panelWidth - PADDING_X * 2 - scrollbarSpace);
		columnWidth = Math.max(48, (usableGridWidth - (columns - 1) * COLUMN_GAP) / columns);

		int gridHeight = visibleRows * ROW_HEIGHT;
		int panelHeight = Math.min(availableScreenHeight, staticChromeHeight + gridHeight);

		Position pos = choosePosition(
				screenWidth, screenHeight,
				anchorX, anchorY, anchorWidth, anchorHeight,
				panelWidth, panelHeight
		);

		int headerY = pos.y() + PADDING_Y;
		int progressBarY = headerY + HEADER_HEIGHT + PROGRESS_BAR_GAP - 2;
		int gridStartY = progressBarY + PROGRESS_BAR_HEIGHT + PROGRESS_BAR_GAP;
		int footerY = pos.y() + panelHeight - PADDING_Y - FOOTER_HEIGHT + 1;

		return new Result(
				pos.x(),
				pos.y(),
				panelWidth,
				panelHeight,
				columns,
				columnWidth,
				totalRows,
				visibleRows,
				clampedScroll,
				maxScrollOffset,
				scrollable,
				headerY,
				progressBarY,
				gridStartY,
				footerY
		);
	}

	private static Position choosePosition(
			int screenWidth,
			int screenHeight,
			int anchorX,
			int anchorY,
			int anchorWidth,
			int anchorHeight,
			int panelWidth,
			int panelHeight
	) {
		int maxX = Math.max(SCREEN_MARGIN, screenWidth - SCREEN_MARGIN - panelWidth);
		int maxY = Math.max(SCREEN_MARGIN, screenHeight - SCREEN_MARGIN - panelHeight);

		int centeredX = Math.clamp(anchorX + (anchorWidth - panelWidth) / 2, SCREEN_MARGIN, maxX);

		int belowY = anchorY + anchorHeight + ANCHOR_GAP;
		if (belowY + panelHeight <= screenHeight - SCREEN_MARGIN) {
			return new Position(centeredX, belowY);
		}

		int aboveY = anchorY - ANCHOR_GAP - panelHeight;
		if (aboveY >= SCREEN_MARGIN) {
			return new Position(centeredX, aboveY);
		}

		int centeredY = Math.clamp(anchorY + (anchorHeight - panelHeight) / 2, SCREEN_MARGIN, maxY);

		int rightX = anchorX + anchorWidth + ANCHOR_GAP;
		if (rightX + panelWidth <= screenWidth - SCREEN_MARGIN) {
			return new Position(rightX, centeredY);
		}

		int leftX = anchorX - ANCHOR_GAP - panelWidth;
		if (leftX >= SCREEN_MARGIN) {
			return new Position(leftX, centeredY);
		}

		// Fallback: place below or above whichever has more room, clamped strictly inside screen bounds
		int roomBelow = (screenHeight - SCREEN_MARGIN) - (anchorY + anchorHeight + ANCHOR_GAP);
		int roomAbove = (anchorY - ANCHOR_GAP) - SCREEN_MARGIN;
		int fallbackY = roomBelow >= roomAbove
				? Math.clamp(belowY, SCREEN_MARGIN, maxY)
				: Math.clamp(aboveY, SCREEN_MARGIN, maxY);

		return new Position(centeredX, fallbackY);
	}

	private record Position(int x, int y) {
	}
}
