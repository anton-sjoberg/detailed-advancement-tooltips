package com.detailedadvancementtooltips.tracking;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TrackedAdvancementResolverTest {

	@Test
	void tracksMultiRequirementAdvancementAtZeroPercentWhenProgressIsNullOrEmpty() {
		List<List<String>> reqs = List.of(
				List.of("minecraft:nether_wastes"),
				List.of("minecraft:soul_sand_valley"),
				List.of("minecraft:crimson_forest"),
				List.of("minecraft:warped_forest"),
				List.of("minecraft:basalt_deltas")
		);

		Optional<AdvancementProgressData> result = TrackedAdvancementResolver.resolveRaw(
				"minecraft:nether/explore_nether",
				reqs,
				Set.of(),
				false,
				Set.of(),
				key -> CriterionNameFormatter.format("minecraft:nether/explore_nether", key)
		);

		assertTrue(result.isPresent());
		AdvancementProgressData data = result.get();
		assertEquals(0, data.completedCount());
		assertEquals(5, data.remainingCount());
		assertEquals(5, data.totalCount());
		assertEquals(0, data.completionPercent());
		assertFalse(data.isComplete());
		assertFalse(data.liveEffectTracking());
		assertEquals("Biomes", data.categoryLabel().getString());
	}

	@Test
	void tracksPartialProgressAndSortsAlphabetically() {
		List<List<String>> reqs = List.of(
				List.of("minecraft:blaze"),
				List.of("minecraft:camel_husk"),
				List.of("minecraft:frostbite"),
				List.of("minecraft:zombie_nautilus")
		);

		Optional<AdvancementProgressData> result = TrackedAdvancementResolver.resolveRaw(
				"minecraft:adventure/kill_all_mobs",
				reqs,
				Set.of("minecraft:blaze", "minecraft:frostbite"),
				false,
				Set.of(),
				key -> CriterionNameFormatter.format("minecraft:adventure/kill_all_mobs", key)
		);

		assertTrue(result.isPresent());
		AdvancementProgressData data = result.get();
		assertEquals(2, data.completedCount());
		assertEquals(2, data.remainingCount());
		assertEquals(50, data.completionPercent());
		assertEquals(List.of("Camel Husk", "Zombie Nautilus"), data.remaining().stream().map(c -> c.getString()).toList());
		assertEquals(List.of("Blaze", "Frostbite"), data.completed().stream().map(c -> c.getString()).toList());
	}

	@Test
	void treatsOrGroupAsSatisfiedWhenAnyAlternativeCriterionIsCompleted() {
		List<List<String>> reqs = List.of(
				List.of("desert_pyramid", "desert_well", "ocean_ruin_cold"),
				List.of("has_sherd")
		);

		Optional<AdvancementProgressData> result = TrackedAdvancementResolver.resolveRaw(
				"minecraft:adventure/salvage_sherd",
				reqs,
				Set.of("ocean_ruin_cold"),
				false,
				Set.of(),
				key -> CriterionNameFormatter.format("minecraft:adventure/salvage_sherd", key)
		);

		assertTrue(result.isPresent());
		AdvancementProgressData data = result.get();
		assertEquals(1, data.completedCount());
		assertEquals(1, data.remainingCount());
		assertEquals(List.of("Collect a Pottery Sherd"), data.remaining().stream().map(c -> c.getString()).toList());
	}

	@Test
	void tracksLiveActiveEffectsForAllPotionsAndAllEffects() {
		Optional<AdvancementProgressData> potions = TrackedAdvancementResolver.resolveRaw(
				TrackedAdvancementResolver.ALL_POTIONS_ID,
				List.of(List.of("all_effects")),
				Set.of(),
				false,
				Set.of("minecraft:speed", "minecraft:fire_resistance", "minecraft:freezing"),
				key -> CriterionNameFormatter.format(TrackedAdvancementResolver.ALL_POTIONS_ID, key)
		);

		assertTrue(potions.isPresent());
		AdvancementProgressData potionData = potions.get();
		assertTrue(potionData.liveEffectTracking());
		assertEquals(18, potionData.totalCount());
		assertEquals(3, potionData.completedCount());
		assertEquals(15, potionData.remainingCount());
		assertTrue(potionData.completed().stream().anyMatch(c -> c.getString().equals("Freezing")));

		Optional<AdvancementProgressData> effectsDone = TrackedAdvancementResolver.resolveRaw(
				TrackedAdvancementResolver.ALL_EFFECTS_ID,
				List.of(List.of("all_effects")),
				Set.of("all_effects"),
				true,
				Set.of(),
				key -> CriterionNameFormatter.format(TrackedAdvancementResolver.ALL_EFFECTS_ID, key)
		);

		assertTrue(effectsDone.isPresent());
		assertEquals(35, effectsDone.get().totalCount());
		assertEquals(35, effectsDone.get().completedCount());
		assertTrue(effectsDone.get().isComplete());
	}

	@Test
	void ignoresSingleCriterionOrdinaryAdvancements() {
		Optional<AdvancementProgressData> result = TrackedAdvancementResolver.resolveRaw(
				"minecraft:story/mine_stone",
				List.of(List.of("get_stone")),
				Set.of(),
				false,
				Set.of(),
				key -> CriterionNameFormatter.format("minecraft:story/mine_stone", key)
		);

		assertTrue(result.isEmpty());
	}
}
