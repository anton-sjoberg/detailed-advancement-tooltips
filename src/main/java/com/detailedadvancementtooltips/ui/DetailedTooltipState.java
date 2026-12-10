package com.detailedadvancementtooltips.ui;

import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import org.jetbrains.annotations.Nullable;

/**
 * Holds per-frame hovered advancement bounds captured from {@code AdvancementWidget.extractHover}
 * and persistent scroll state while hovering the same advancement.
 */
public final class DetailedTooltipState {
	private static @Nullable AdvancementNode hoveredNode;
	private static @Nullable AdvancementProgress hoveredProgress;
	private static @Nullable DisplayInfo hoveredDisplay;
	private static int anchorX;
	private static int anchorY;
	private static int anchorWidth;
	private static int anchorHeight;

	private static @Nullable String lastAdvancementId;
	private static int scrollOffset;
	private static int lastMaxScrollOffset;
	private static boolean lastScrollable;

	private DetailedTooltipState() {
	}

	/**
	 * Clears per-frame hover capture before {@code AdvancementsScreen.extractTooltips} runs.
	 */
	public static void beginFrame() {
		hoveredNode = null;
		hoveredProgress = null;
		hoveredDisplay = null;
	}

	/**
	 * Records the currently hovered advancement widget and its screen-space tooltip anchor box.
	 */
	public static void captureHover(
			AdvancementNode node,
			@Nullable AdvancementProgress progress,
			DisplayInfo display,
			int screenAnchorX,
			int screenAnchorY,
			int screenAnchorWidth,
			int screenAnchorHeight
	) {
		hoveredNode = node;
		hoveredProgress = progress;
		hoveredDisplay = display;
		anchorX = screenAnchorX;
		anchorY = screenAnchorY;
		anchorWidth = screenAnchorWidth;
		anchorHeight = screenAnchorHeight;

		String id = node.holder().id().toString();
		if (!id.equals(lastAdvancementId)) {
			lastAdvancementId = id;
			scrollOffset = 0;
			lastMaxScrollOffset = 0;
			lastScrollable = false;
		}
	}

	/**
	 * Finalizes frame state if nothing was hovered this frame.
	 */
	public static void resetScrollIfIdle() {
		if (hoveredNode == null) {
			lastAdvancementId = null;
			scrollOffset = 0;
			lastMaxScrollOffset = 0;
			lastScrollable = false;
		}
	}

	/**
	 * Clears all state when closing the Advancements screen.
	 */
	public static void clearAll() {
		beginFrame();
		lastAdvancementId = null;
		scrollOffset = 0;
		lastMaxScrollOffset = 0;
		lastScrollable = false;
	}

	public static @Nullable AdvancementNode getHoveredNode() {
		return hoveredNode;
	}

	public static @Nullable AdvancementProgress getHoveredProgress() {
		return hoveredProgress;
	}

	public static @Nullable DisplayInfo getHoveredDisplay() {
		return hoveredDisplay;
	}

	public static int getAnchorX() {
		return anchorX;
	}

	public static int getAnchorY() {
		return anchorY;
	}

	public static int getAnchorWidth() {
		return anchorWidth;
	}

	public static int getAnchorHeight() {
		return anchorHeight;
	}

	public static int getScrollOffset() {
		return scrollOffset;
	}

	public static void updateLayoutScrollInfo(int clampedOffset, int maxScrollOffset, boolean scrollable) {
		scrollOffset = clampedOffset;
		lastMaxScrollOffset = maxScrollOffset;
		lastScrollable = scrollable;
	}

	/**
	 * Handles mouse wheel scrolling while hovering a scrollable detailed tooltip.
	 *
	 * @return {@code true} if the scroll event was consumed by the detailed tooltip.
	 */
	public static boolean handleScroll(double scrollDeltaY) {
		if (hoveredNode == null || !lastScrollable || lastMaxScrollOffset <= 0 || scrollDeltaY == 0.0) {
			return false;
		}
		int step = scrollDeltaY > 0.0 ? -1 : 1;
		scrollOffset = Math.clamp(scrollOffset + step, 0, lastMaxScrollOffset);
		return true;
	}
}
