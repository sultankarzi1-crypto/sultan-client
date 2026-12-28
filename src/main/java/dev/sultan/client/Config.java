package dev.sultan.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public final class Config {
    public static final class State {
        public boolean on;
        public int x, y, color = 0xFFFFFFFF;
        public float scale = 1f;
    }

    public static final class Data {
        public Map<Mod, State> mods = new EnumMap<>(Mod.class);
        public boolean multiplayerScan = false;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("sultan_client.json");
    public static Data data = new Data();

    public static State of(Mod mod) {
        return data.mods.computeIfAbsent(mod, m -> {
            State s = new State();
            s.on = m.defaultOn;
            s.x = m.ordinal() < 7 ? 6 : 130;
            s.y = 6 + (m.ordinal() % 7) * 36;
            return s;
        });
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data loaded = GSON.fromJson(Files.readString(FILE), Data.class);
            if (loaded != null && loaded.mods != null) {
                data = loaded;
                data.mods.values().removeIf(s -> s == null);
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[SULTAN] Config load failed: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[SULTAN] Config save failed: " + e.getMessage());
        }
    }

    public static void reset() { data = new Data(); save(); }
}
