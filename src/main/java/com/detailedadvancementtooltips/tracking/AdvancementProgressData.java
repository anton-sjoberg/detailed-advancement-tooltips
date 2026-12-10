package com.detailedadvancementtooltips.tracking;

import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Immutable progress snapshot for a tracked "collect them all" advancement.
 */
public record AdvancementProgressData(
		String advancementId,
		Component categoryLabel,
		List<Component> remaining,
		List<Component> completed,
		boolean liveEffectTracking
) {
	public AdvancementProgressData {
		remaining = List.copyOf(remaining);
		completed = List.copyOf(completed);
	}

	public int completedCount() {
		return completed.size();
	}

	public int remainingCount() {
		return remaining.size();
	}

	public int totalCount() {
		return completed.size() + remaining.size();
	}

	public boolean isComplete() {
		return remaining.isEmpty();
	}

	public float completionRatio() {
		int total = totalCount();
		return total == 0 ? 1.0f : (float) completed.size() / (float) total;
	}

	public int completionPercent() {
		return Math.round(completionRatio() * 100.0f);
	}
}
