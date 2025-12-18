package dev.fallow.autotemplate;

import dev.dfonline.flint.FlintAPI;
import dev.fallow.autotemplate.features.MainCommand;
import dev.fallow.autotemplate.features.PacketListener;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for the AutoTemplate mod.
 * Registers commands and initializes the Flint API integration.
 */
public class AutoTemplateClient implements ClientModInitializer {
    public static final String MOD_ID = "autotemplate";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        FlintAPI.confirmLocationWithLocate();
        FlintAPI.registerFeature(new MainCommand());
        FlintAPI.registerFeature(new PacketListener());
    }
}