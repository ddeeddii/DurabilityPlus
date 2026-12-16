package com.d3d1.durabilityplus.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClientInitializer implements ClientModInitializer {
	public static final String MOD_ID = "durabilityplus";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		ModConfig.get();
		LOGGER.info("[DurabilityPlus:main] Mod initialized.");
	}
}