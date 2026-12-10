package com.detailedadvancementtooltips.tracking;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

/**
 * Formats advancement criterion keys into localized, human-readable {@link Component} labels.
 */
public final class CriterionNameFormatter {
	private static final String PREFIX = "tooltip.detailed-advancement-tooltips.";
	private static final String TRIM_PREFIX = "armor_trimmed_";
	private static final String TRIM_SUFFIX = "_armor_trim_smithing_template_smithing_trim";
	private static final String TRIM_ALT_SUFFIX = "_smithing_trim";

	private static final List<String> GENERIC_TRANSLATION_PREFIXES = List.of(
			"biome",
			"entity",
			"item",
			"block",
			"effect",
			"trim_pattern"
	);

	private CriterionNameFormatter() {
	}

	/**
	 * Resolves a human-readable category label for the given advancement ID.
	 */
	public static Component categoryLabel(String advancementId) {
		return switch (advancementId) {
			case "minecraft:adventure/adventuring_time", "minecraft:nether/explore_nether" ->
					translatableOrFallback(PREFIX + "category.biomes", "Biomes");
			case "minecraft:adventure/kill_all_mobs" ->
					translatableOrFallback(PREFIX + "category.monsters", "Monsters");
			case "minecraft:husbandry/balanced_diet" ->
					translatableOrFallback(PREFIX + "category.foods", "Foods");
			case "minecraft:husbandry/bred_all_animals" ->
					translatableOrFallback(PREFIX + "category.animals", "Animals");
			case "minecraft:husbandry/complete_catalogue" ->
					translatableOrFallback(PREFIX + "category.cats", "Cat Variants");
			case "minecraft:husbandry/whole_pack" ->
					translatableOrFallback(PREFIX + "category.wolves", "Wolf Variants");
			case "minecraft:husbandry/leash_all_frog_variants" ->
					translatableOrFallback(PREFIX + "category.frogs", "Frog Variants");
			case "minecraft:adventure/trim_with_all_exclusive_armor_patterns" ->
					translatableOrFallback(PREFIX + "category.trims", "Armor Trims");
			case "minecraft:nether/all_potions", "minecraft:nether/all_effects" ->
					translatableOrFallback(PREFIX + "category.effects", "Active Effects");
			case "minecraft:adventure/salvage_sherd" ->
					translatableOrFallback(PREFIX + "category.tasks", "Tasks");
			default -> translatableOrFallback(PREFIX + "category.criteria", "Criteria");
		};
	}

	/**
	 * Formats a single criterion or effect key for display in the detailed tooltip.
	 */
	public static Component format(String advancementId, String criterionKey) {
		return switch (advancementId) {
			case "minecraft:adventure/adventuring_time", "minecraft:nether/explore_nether" ->
					formatNamespaced("biome", criterionKey);
			case "minecraft:adventure/kill_all_mobs", "minecraft:husbandry/bred_all_animals" ->
					formatNamespaced("entity", criterionKey);
			case "minecraft:husbandry/balanced_diet" ->
					formatNamespaced("item", criterionKey);
			case "minecraft:husbandry/complete_catalogue" ->
					formatVariant("cat", criterionKey);
			case "minecraft:husbandry/whole_pack" ->
					formatVariant("wolf", criterionKey);
			case "minecraft:husbandry/leash_all_frog_variants" ->
					formatVariant("frog", criterionKey);
			case "minecraft:adventure/trim_with_all_exclusive_armor_patterns" ->
					formatArmorTrim(criterionKey);
			case "minecraft:nether/all_potions", "minecraft:nether/all_effects" ->
					formatNamespaced("effect", criterionKey);
			case "minecraft:adventure/salvage_sherd" ->
					formatSalvageSherd(criterionKey);
			default -> formatGeneric(criterionKey);
		};
	}

	/**
	 * Returns the canonical vanilla translation key if applicable, or {@code null} for fallback.
	 */
	static String resolveVanillaKey(String category, String rawId) {
		NamespacedId parsed = parseId(rawId);
		return category + "." + parsed.namespace() + "." + parsed.path().replace('/', '.');
	}

	private static Component formatNamespaced(String category, String rawId) {
		String key = resolveVanillaKey(category, rawId);
		return translatableOrFallback(key, toTitleCase(parseId(rawId).path()));
	}

	private static Component formatVariant(String variantGroup, String rawId) {
		String path = parseId(rawId).path();
		String key = PREFIX + variantGroup + "." + path;
		return translatableOrFallback(key, toTitleCase(path));
	}

	private static Component formatArmorTrim(String criterionKey) {
		String stripped = criterionKey;
		if (stripped.startsWith(TRIM_PREFIX)) {
			stripped = stripped.substring(TRIM_PREFIX.length());
		}
		NamespacedId parsed = parseId(stripped);
		String pattern = parsed.path();
		if (pattern.endsWith(TRIM_SUFFIX)) {
			pattern = pattern.substring(0, pattern.length() - TRIM_SUFFIX.length());
		} else if (pattern.endsWith(TRIM_ALT_SUFFIX)) {
			pattern = pattern.substring(0, pattern.length() - TRIM_ALT_SUFFIX.length());
		}
		String key = "trim_pattern." + parsed.namespace() + "." + pattern;
		return translatableOrFallback(key, toTitleCase(pattern) + " Armor Trim");
	}

	private static Component formatSalvageSherd(String criterionKey) {
		if ("has_sherd".equals(criterionKey)) {
			return translatableOrFallback(PREFIX + "criterion.pottery_sherd", "Collect a Pottery Sherd");
		}
		return translatableOrFallback(PREFIX + "criterion.brush_archaeology", "Brush Suspicious Block");
	}

	private static Component formatGeneric(String criterionKey) {
		String candidate = criterionKey;
		if (candidate.startsWith(TRIM_PREFIX)) {
			return formatArmorTrim(candidate);
		}
		NamespacedId parsed = parseId(candidate);
		Language lang = Language.getInstance();
		String suffix = parsed.namespace() + "." + parsed.path().replace('/', '.');
		for (String prefix : GENERIC_TRANSLATION_PREFIXES) {
			String key = prefix + "." + suffix;
			if (lang.has(key)) {
				return Component.translatable(key);
			}
		}
		return Component.literal(toTitleCase(parsed.path()));
	}

	private static Component translatableOrFallback(String translationKey, String fallbackText) {
		Language lang = Language.getInstance();
		if (lang.has(translationKey)) {
			return Component.translatable(translationKey);
		}
		return Component.literal(fallbackText);
	}

	static NamespacedId parseId(String raw) {
		int colon = raw.indexOf(':');
		if (colon >= 0) {
			return new NamespacedId(raw.substring(0, colon), raw.substring(colon + 1));
		}
		return new NamespacedId("minecraft", raw);
	}

	/**
	 * Converts a snake_case or path string into Title Case words (e.g. {@code "pale_garden"} -> {@code "Pale Garden"}).
	 */
	public static String toTitleCase(String rawPath) {
		String cleaned = rawPath;
		int slash = cleaned.lastIndexOf('/');
		if (slash >= 0 && slash + 1 < cleaned.length()) {
			cleaned = cleaned.substring(slash + 1);
		}
		String[] parts = cleaned.split("_+");
		StringBuilder sb = new StringBuilder();
		for (String part : parts) {
			if (part.isEmpty()) {
				continue;
			}
			if (!sb.isEmpty()) {
				sb.append(' ');
			}
			sb.append(Character.toUpperCase(part.charAt(0)));
			if (part.length() > 1) {
				sb.append(part.substring(1).toLowerCase(Locale.ROOT));
			}
		}
		return sb.isEmpty() ? rawPath : sb.toString();
	}

	record NamespacedId(String namespace, String path) {
	}
}
