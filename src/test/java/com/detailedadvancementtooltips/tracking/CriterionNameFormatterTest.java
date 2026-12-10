package com.detailedadvancementtooltips.tracking;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CriterionNameFormatterTest {

	@Test
	void formats264OverworldAndNetherBiomesUsingVanillaTranslations() {
		assertEquals("Plains", CriterionNameFormatter.format("minecraft:adventure/adventuring_time", "minecraft:plains").getString());
		assertEquals("Pale Garden", CriterionNameFormatter.format("minecraft:adventure/adventuring_time", "minecraft:pale_garden").getString());
		assertEquals("Dappled Forest", CriterionNameFormatter.format("minecraft:adventure/adventuring_time", "minecraft:dappled_forest").getString());
		assertEquals("Sulfur Caves", CriterionNameFormatter.format("minecraft:adventure/adventuring_time", "minecraft:sulfur_caves").getString());
		assertEquals("Ice Caves", CriterionNameFormatter.format("minecraft:adventure/adventuring_time", "minecraft:ice_caves").getString());
		assertEquals("Soul Sand Valley", CriterionNameFormatter.format("minecraft:nether/explore_nether", "minecraft:soul_sand_valley").getString());
	}

	@Test
	void formats264MonstersAndAnimalsIncludingNewMobs() {
		assertEquals("Camel Husk", CriterionNameFormatter.format("minecraft:adventure/kill_all_mobs", "minecraft:camel_husk").getString());
		assertEquals("Frostbite", CriterionNameFormatter.format("minecraft:adventure/kill_all_mobs", "minecraft:frostbite").getString());
		assertEquals("Parched", CriterionNameFormatter.format("minecraft:adventure/kill_all_mobs", "minecraft:parched").getString());
		assertEquals("Zombie Nautilus", CriterionNameFormatter.format("minecraft:adventure/kill_all_mobs", "minecraft:zombie_nautilus").getString());
		assertEquals("Creaking", CriterionNameFormatter.format("minecraft:adventure/kill_all_mobs", "minecraft:creaking").getString());
		assertEquals("Nautilus", CriterionNameFormatter.format("minecraft:husbandry/bred_all_animals", "minecraft:nautilus").getString());
		assertEquals("Sniffer", CriterionNameFormatter.format("minecraft:husbandry/bred_all_animals", "minecraft:sniffer").getString());
	}

	@Test
	void formatsBalancedDietWithBareAndNamespacedKeys() {
		assertEquals("Apple", CriterionNameFormatter.format("minecraft:husbandry/balanced_diet", "apple").getString());
		assertEquals("Suspicious Stew", CriterionNameFormatter.format("minecraft:husbandry/balanced_diet", "suspicious_stew").getString());
		assertEquals("Honey Bottle", CriterionNameFormatter.format("minecraft:husbandry/balanced_diet", "minecraft:honey_bottle").getString());
		assertEquals("Enchanted Golden Apple", CriterionNameFormatter.format("minecraft:husbandry/balanced_diet", "enchanted_golden_apple").getString());
	}

	@Test
	void formatsArmorTrimsCleanlyWithoutRawPrefixesOrSuffixes() {
		List<String> trimKeys = List.of(
				"armor_trimmed_minecraft:rib_armor_trim_smithing_template_smithing_trim",
				"armor_trimmed_minecraft:silence_armor_trim_smithing_template_smithing_trim",
				"armor_trimmed_minecraft:snout_armor_trim_smithing_template_smithing_trim",
				"armor_trimmed_minecraft:spire_armor_trim_smithing_template_smithing_trim",
				"armor_trimmed_minecraft:tide_armor_trim_smithing_template_smithing_trim",
				"armor_trimmed_minecraft:vex_armor_trim_smithing_template_smithing_trim",
				"armor_trimmed_minecraft:ward_armor_trim_smithing_template_smithing_trim",
				"armor_trimmed_minecraft:wayfinder_armor_trim_smithing_template_smithing_trim"
		);

		for (String key : trimKeys) {
			String text = CriterionNameFormatter.format("minecraft:adventure/trim_with_all_exclusive_armor_patterns", key).getString();
			assertFalse(text.contains("armor_trimmed"), "Raw prefix leaked in: " + text);
			assertFalse(text.contains("smithing_template"), "Raw suffix leaked in: " + text);
			assertFalse(text.contains("minecraft:"), "Raw namespace leaked in: " + text);
			assertTrue(text.endsWith("Armor Trim"), "Expected Armor Trim label, got: " + text);
		}
	}

	@Test
	void formatsAllPotionsAndAllEffectsIncluding264Effects() {
		for (String effect : TrackedAdvancementResolver.ALL_POTIONS_EFFECTS) {
			String label = CriterionNameFormatter.format(TrackedAdvancementResolver.ALL_POTIONS_ID, effect).getString();
			assertFalse(label.contains("minecraft:"), "Namespace leaked for " + effect + ": " + label);
			assertFalse(label.startsWith("effect."), "Missing vanilla translation for " + effect + ": " + label);
		}
		for (String effect : TrackedAdvancementResolver.ALL_EFFECTS_EFFECTS) {
			String label = CriterionNameFormatter.format(TrackedAdvancementResolver.ALL_EFFECTS_ID, effect).getString();
			assertFalse(label.contains("minecraft:"), "Namespace leaked for " + effect + ": " + label);
			assertFalse(label.startsWith("effect."), "Missing vanilla translation for " + effect + ": " + label);
		}
		assertEquals(
				"Breath of the Nautilus",
				CriterionNameFormatter.format(TrackedAdvancementResolver.ALL_EFFECTS_ID, "minecraft:breath_of_the_nautilus").getString()
		);
		assertEquals(
				"Freezing",
				CriterionNameFormatter.format(TrackedAdvancementResolver.ALL_POTIONS_ID, "minecraft:freezing").getString()
		);
	}

	@Test
	void formatsCatWolfFrogVariantsAndGenericFallback() {
		Component cat = CriterionNameFormatter.format("minecraft:husbandry/complete_catalogue", "minecraft:british_shorthair");
		assertEquals("British Shorthair", cat.getString());

		Component wolf = CriterionNameFormatter.format("minecraft:husbandry/whole_pack", "minecraft:chestnut");
		assertEquals("Chestnut", wolf.getString());

		Component frog = CriterionNameFormatter.format("minecraft:husbandry/leash_all_frog_variants", "minecraft:temperate");
		assertEquals("Temperate", frog.getString());

		Component custom = CriterionNameFormatter.format("custom:mod/explore_all", "custom:crystal_cavern");
		assertEquals("Crystal Cavern", custom.getString());
	}

	@Test
	void modEnUsLangDefinesAllRequiredUiAndVariantKeys() throws Exception {
		try (InputStream in = getClass().getClassLoader().getResourceAsStream("assets/detailed-advancement-tooltips/lang/en_us.json")) {
			assertNotNull(in, "Missing mod en_us.json on classpath");
			JsonObject lang = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();

			List<String> cats = List.of(
					"all_black", "black", "british_shorthair", "calico", "jellie",
					"persian", "ragdoll", "red", "siamese", "tabby", "white"
			);
			for (String cat : cats) {
				assertTrue(lang.has("tooltip.detailed-advancement-tooltips.cat." + cat), "Missing cat key: " + cat);
			}

			List<String> wolves = List.of(
					"ashen", "black", "chestnut", "pale", "rusty", "snowy", "spotted", "striped", "woods"
			);
			for (String wolf : wolves) {
				assertTrue(lang.has("tooltip.detailed-advancement-tooltips.wolf." + wolf), "Missing wolf key: " + wolf);
			}

			for (String frog : List.of("cold", "temperate", "warm")) {
				assertTrue(lang.has("tooltip.detailed-advancement-tooltips.frog." + frog), "Missing frog key: " + frog);
			}

			List<String> uiKeys = List.of(
					"category.biomes", "category.monsters", "category.foods", "category.animals",
					"category.cats", "category.wolves", "category.frogs", "category.trims",
					"category.effects", "category.tasks", "category.criteria",
					"header.remaining", "header.missing_live", "header.all", "header.completed",
					"banner.completed",
					"footer.hold_shift", "footer.hold_shift_scroll", "footer.showing_all",
					"footer.showing_all_scroll", "footer.scroll_only", "footer.hold_shift_view",
					"criterion.brush_archaeology", "criterion.pottery_sherd"
			);
			for (String key : uiKeys) {
				assertTrue(lang.has("tooltip.detailed-advancement-tooltips." + key), "Missing UI key: " + key);
			}
		}
	}
}
