package com.webhitbox;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public final class WebHitboxConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("webhitbox");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("webhitbox.json");

    private static Data data = new Data();

    private static final class Data {
        boolean enabled = true;
        Set<String> blocks = new HashSet<>(Set.of("minecraft:cobweb"));
    }

    private WebHitboxConfig() {}

    public static boolean isEnabled() {
        return data.enabled;
    }

    public static void toggle() {
        data.enabled = !data.enabled;
        save();
    }

    public static boolean isSelected(String blockId) {
        return data.blocks.contains(blockId);
    }

    public static void toggleBlock(String blockId) {
        if (!data.blocks.remove(blockId)) data.blocks.add(blockId);
        save();
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
            if (loaded != null) {
                if (loaded.blocks == null) loaded.blocks = new Data().blocks;
                data = loaded;
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}, using defaults", FILE, e);
        }
    }

    private static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            LOGGER.warn("Could not save {}", FILE, e);
        }
    }
}
