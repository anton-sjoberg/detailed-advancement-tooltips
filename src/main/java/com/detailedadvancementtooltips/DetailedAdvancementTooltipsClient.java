package com.detailedadvancementtooltips;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint for Detailed Advancement Tooltips.
 */
public final class DetailedAdvancementTooltipsClient implements ClientModInitializer {
	public static final String MOD_ID = "detailed-advancement-tooltips";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LOGGER.debug("Detailed Advancement Tooltips initialized for Minecraft 26.4");
	}
}
