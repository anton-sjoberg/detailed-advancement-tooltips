package com.detailedadvancementtooltips.mixin;

import com.detailedadvancementtooltips.ui.DetailedTooltipRenderer;
import com.detailedadvancementtooltips.ui.DetailedTooltipState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Renders the detailed progress checklist in screen coordinates after vanilla tooltips,
 * routes mouse-wheel scrolling when the detailed checklist overflows, and clears state on close.
 */
@Mixin(AdvancementsScreen.class)
public abstract class AdvancementsScreenMixin {
	@Inject(method = "extractTooltips", at = @At("HEAD"))
	private void detailedAdvancementTooltips$beginTooltipFrame(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		DetailedTooltipState.beginFrame();
	}

	@Inject(method = "extractTooltips", at = @At("RETURN"))
	private void detailedAdvancementTooltips$renderDetailedTooltip(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		DetailedTooltipRenderer.render(graphics);
	}

	@Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
	private void detailedAdvancementTooltips$scrollDetailedTooltip(
			double mouseX,
			double mouseY,
			double scrollX,
			double scrollY,
			CallbackInfoReturnable<Boolean> cir
	) {
		if (DetailedTooltipState.handleScroll(scrollY)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "removed", at = @At("HEAD"))
	private void detailedAdvancementTooltips$clearOnRemoved(CallbackInfo ci) {
		DetailedTooltipState.clearAll();
	}
}
