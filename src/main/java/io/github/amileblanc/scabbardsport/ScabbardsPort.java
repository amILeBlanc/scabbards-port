package io.github.amileblanc.scabbardsport;

import io.github.amileblanc.scabbardsport.component.ModDataComponents;
import io.github.amileblanc.scabbardsport.item.ModItems;
import io.github.amileblanc.scabbardsport.network.ModNetworking;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ScabbardsPort implements ModInitializer {
	public static final String MOD_ID = "scabbards-port";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModDataComponents.initialize();
		ModItems.initialize();
		ModNetworking.initialize();

		LOGGER.info("Hello Fabric world!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
