package com.detailedadvancementtooltips.mixin;

import com.detailedadvancementtooltips.ui.DetailedTooltipState;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Captures the hovered advancement widget's node, progress, and exact screen-space tooltip
 * bounds during {@code AdvancementWidget.extractHover}.
 */
@Mixin(AdvancementWidget.class)
public abstract class AdvancementWidgetMixin {
	@Shadow
	@Final
	private AdvancementNode advancementNode;

	@Shadow
	@Final
	private DisplayInfo display;

	@Shadow
	@Final
	private List<FormattedCharSequence> titleLines;

	@Shadow
	@Final
	private int width;

	@Shadow
	@Final
	private List<FormattedCharSequence> description;

	@Shadow
	@Nullable
	private AdvancementProgress progress;

	@Shadow
	@Final
	private int x;

	@Shadow
	@Final
	private int y;

	@Inject(method = "extractHover", at = @At("TAIL"))
	private void detailedAdvancementTooltips$captureHover(
			GuiGraphicsExtractor graphics,
			int scrollX,
			int scrollY,
			float fade,
			int screenX,
			int screenY,
			int screenWidth,
			CallbackInfo ci
	) {
		int titleHeight = 9 * this.titleLines.size() + 9 + 8;
		int titleTop = scrollY + this.y + (26 - titleHeight) / 2;
		int titleBottom = titleTop + titleHeight;
		int descHeight = 6 + this.description.size() * 9;

		boolean flipLeft = screenX + scrollX + this.x + this.width + 26 >= screenWidth;
		boolean flipUp = titleBottom + descHeight >= 113;

		int boxX = flipLeft ? (scrollX + this.x - this.width + 26 + 6) : (scrollX + this.x);
		int boxHeight = this.description.isEmpty() ? titleHeight : (titleHeight + descHeight);
		int boxY = (!this.description.isEmpty() && flipUp) ? (titleBottom - boxHeight) : titleTop;

		// AdvancementsScreen.extractTooltips translates by (leftPos + 9, topPos + 18)
		int screenAnchorX = screenX + 9 + boxX;
		int screenAnchorY = screenY + 18 + boxY;

		DetailedTooltipState.captureHover(
				this.advancementNode,
				this.progress,
				this.display,
				screenAnchorX,
				screenAnchorY,
				this.width,
				boxHeight
		);
	}
}
