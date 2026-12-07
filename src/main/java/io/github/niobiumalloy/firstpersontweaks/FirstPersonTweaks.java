package io.github.niobiumalloy.firstpersontweaks;

import io.github.niobiumalloy.firstpersontweaks.config.ConfigManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class FirstPersonTweaks implements ClientModInitializer {
    public static final String MOD_ID = "firstpersontweaks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ConfigManager.load();

        ClientCommandRegistrationCallback.EVENT.register(Commands::register);

        ClientTickEvents.END_CLIENT_TICK.register(ClientTickHandler::onTick);
    }
}
