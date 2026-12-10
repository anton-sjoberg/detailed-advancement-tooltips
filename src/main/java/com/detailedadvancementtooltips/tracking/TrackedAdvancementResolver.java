package com.detailedadvancementtooltips.tracking;

import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Resolves detailed remaining and completed criteria for multi-requirement "collect them all"
 * advancements as well as live active-effect challenges ({@code all_potions} and {@code all_effects}).
 */
public final class TrackedAdvancementResolver {
	public static final String ALL_POTIONS_ID = "minecraft:nether/all_potions";
	public static final String ALL_EFFECTS_ID = "minecraft:nether/all_effects";

	/**
	 * Exact effect list from {@code data/minecraft/advancement/nether/all_potions.json} in Minecraft 26.4.
	 */
	public static final List<String> ALL_POTIONS_EFFECTS = List.of(
			"minecraft:fire_resistance",
			"minecraft:freezing",
			"minecraft:infested",
			"minecraft:invisibility",
			"minecraft:jump_boost",
			"minecraft:night_vision",
			"minecraft:oozing",
			"minecraft:poison",
			"minecraft:regeneration",
			"minecraft:resistance",
			"minecraft:slow_falling",
			"minecraft:slowness",
			"minecraft:speed",
			"minecraft:strength",
			"minecraft:water_breathing",
			"minecraft:weakness",
			"minecraft:weaving",
			"minecraft:wind_charged"
	);

	/**
	 * Exact effect list from {@code data/minecraft/advancement/nether/all_effects.json} in Minecraft 26.4.
	 */
	public static final List<String> ALL_EFFECTS_EFFECTS = List.of(
			"minecraft:absorption",
			"minecraft:bad_omen",
			"minecraft:blindness",
			"minecraft:breath_of_the_nautilus",
			"minecraft:conduit_power",
			"minecraft:darkness",
			"minecraft:dolphins_grace",
			"minecraft:fire_resistance",
			"minecraft:freezing",
			"minecraft:glowing",
			"minecraft:haste",
			"minecraft:hero_of_the_village",
			"minecraft:hunger",
			"minecraft:infested",
			"minecraft:invisibility",
			"minecraft:jump_boost",
			"minecraft:levitation",
			"minecraft:mining_fatigue",
			"minecraft:nausea",
			"minecraft:night_vision",
			"minecraft:oozing",
			"minecraft:poison",
			"minecraft:raid_omen",
			"minecraft:regeneration",
			"minecraft:resistance",
			"minecraft:slow_falling",
			"minecraft:slowness",
			"minecraft:speed",
			"minecraft:strength",
			"minecraft:trial_omen",
			"minecraft:water_breathing",
			"minecraft:weakness",
			"minecraft:weaving",
			"minecraft:wind_charged",
			"minecraft:wither"
	);

	private TrackedAdvancementResolver() {
	}

	/**
	 * Computes detailed progress for the given advancement node, or {@link Optional#empty()}
	 * if it is a single-criterion advancement not requiring detailed checklist tracking.
	 */
	public static Optional<AdvancementProgressData> resolve(
			@Nullable AdvancementNode node,
			@Nullable AdvancementProgress progress,
			@Nullable LocalPlayer player
	) {
		if (node == null) {
			return Optional.empty();
		}

		String advancementId = node.holder().id().toString();
		List<List<String>> requirements = node.advancement().requirements().requirements();

		Set<String> completedCriteria = new HashSet<>();
		if (progress != null) {
			for (String doneKey : progress.getCompletedCriteria()) {
				completedCriteria.add(doneKey);
			}
			for (List<String> group : requirements) {
				for (String key : group) {
					CriterionProgress cp = progress.getCriterion(key);
					if (cp != null && cp.isDone()) {
						completedCriteria.add(key);
					}
				}
			}
		}

		boolean isAlreadyDone = progress != null && progress.isDone();

		Set<String> activeEffects = new HashSet<>();
		if (player != null) {
			for (MobEffectInstance instance : player.getActiveEffects()) {
				activeEffects.add(instance.getEffect().getRegisteredName());
			}
		}

		return resolveRaw(
				advancementId,
				requirements,
				completedCriteria,
				isAlreadyDone,
				activeEffects,
				key -> CriterionNameFormatter.format(advancementId, key)
		);
	}

	/**
	 * Pure, Minecraft-runtime-independent resolver for unit testing and clean separation of concerns.
	 */
	public static Optional<AdvancementProgressData> resolveRaw(
			String advancementId,
			List<List<String>> requirements,
			Set<String> completedCriteria,
			boolean advancementDone,
			Set<String> activeEffectIds,
			Function<String, Component> formatter
	) {
		if (ALL_POTIONS_ID.equals(advancementId) || ALL_EFFECTS_ID.equals(advancementId)) {
			List<String> expectedEffects = ALL_POTIONS_ID.equals(advancementId)
					? ALL_POTIONS_EFFECTS
					: ALL_EFFECTS_EFFECTS;
			return Optional.of(buildEffectProgress(advancementId, expectedEffects, advancementDone, activeEffectIds, formatter));
		}

		if (requirements.size() <= 1) {
			return Optional.empty();
		}

		List<Component> remaining = new ArrayList<>();
		List<Component> completed = new ArrayList<>();

		for (List<String> group : requirements) {
			if (group.isEmpty()) {
				continue;
			}
			String completedMatch = null;
			for (String key : group) {
				if (completedCriteria.contains(key)) {
					completedMatch = key;
					break;
				}
			}
			if (completedMatch != null || advancementDone) {
				String keyToFormat = completedMatch != null ? completedMatch : group.getFirst();
				completed.add(formatter.apply(keyToFormat));
			} else {
				remaining.add(formatter.apply(group.getFirst()));
			}
		}

		Comparator<Component> byLocalizedText = Comparator.comparing(Component::getString, String.CASE_INSENSITIVE_ORDER);
		remaining.sort(byLocalizedText);
		completed.sort(byLocalizedText);

		return Optional.of(new AdvancementProgressData(
				advancementId,
				CriterionNameFormatter.categoryLabel(advancementId),
				remaining,
				completed,
				false
		));
	}

	private static AdvancementProgressData buildEffectProgress(
			String advancementId,
			List<String> expectedEffects,
			boolean advancementDone,
			Set<String> activeEffectIds,
			Function<String, Component> formatter
	) {
		List<Component> remaining = new ArrayList<>();
		List<Component> completed = new ArrayList<>();

		for (String effectId : expectedEffects) {
			Component label = formatter.apply(effectId);
			if (advancementDone || activeEffectIds.contains(effectId)) {
				completed.add(label);
			} else {
				remaining.add(label);
			}
		}

		Comparator<Component> byLocalizedText = Comparator.comparing(Component::getString, String.CASE_INSENSITIVE_ORDER);
		remaining.sort(byLocalizedText);
		completed.sort(byLocalizedText);

		return new AdvancementProgressData(
				advancementId,
				CriterionNameFormatter.categoryLabel(advancementId),
				remaining,
				completed,
				true
		);
	}
}
