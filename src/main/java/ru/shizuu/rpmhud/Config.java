package ru.shizuu.rpmhud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    /** Сдвиг от стандартного места и масштаб блока. */
    public static class Place {
        public int dx, dy;
        public float scale = 1f;
        public int spacing = 18;
    }

    public int palette = 0;
    public boolean noDim = false;
    public Map<String, Integer> colors = new HashMap<>();
    public Map<String, Place> blocks = new HashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("rpmhud.json");
    }

    public static Config get() {
        if (instance == null) {
            try {
                instance = GSON.fromJson(Files.readString(file()), Config.class);
            } catch (Exception e) {
                instance = null;
            }
            if (instance == null) instance = new Config();
            if (instance.blocks == null) instance.blocks = new HashMap<>();
            if (instance.colors == null) instance.colors = new HashMap<>();
        }
        return instance;
    }

    public Place place(String id) {
        return blocks.computeIfAbsent(id, k -> new Place());
    }

    public void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("RPM HUD: не удалось сохранить настройки: " + e);
        }
    }
}
