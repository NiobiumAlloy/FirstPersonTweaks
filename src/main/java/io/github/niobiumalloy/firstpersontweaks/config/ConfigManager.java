package io.github.niobiumalloy.firstpersontweaks.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.github.niobiumalloy.firstpersontweaks.FirstPersonTweaks;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("FirstPersonTweaks.json");

    public static void load() {
        File file = CONFIG_PATH.toFile();
        if (!file.exists()) {
            save();
            FirstPersonTweaks.LOGGER.info("FirstPersonTweaks config created.");
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            Config loaded = GSON.fromJson(reader, Config.class);
            if (loaded != null) {
                if (loaded.fastUseBlacklist == null) {
                    loaded.fastUseBlacklist = new ArrayList<>();
                }
                Config.INSTANCE = loaded;
            }
            FirstPersonTweaks.LOGGER.info("FirstPersonTweaks config loaded.");
        } catch (IOException e) {
            FirstPersonTweaks.LOGGER.error("Failed to load FirstPersonTweaks config", e);
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_PATH.toFile())) {
            GSON.toJson(Config.INSTANCE, writer);
        } catch (IOException e) {
            FirstPersonTweaks.LOGGER.error("Failed to save FirstPersonTweaks config", e);
        }
    }
}