package gg.moonflower.etched.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Simple JSON backed configuration. Field names are kept from the original config screen layout.
 */
public class EtchedConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static class BooleanValue {
        private boolean value;

        public BooleanValue(boolean value) {
            this.value = value;
        }

        public boolean get() {
            return this.value;
        }

        public void set(boolean value) {
            this.value = value;
        }
    }

    public static class Client {
        public final BooleanValue forceStereo = new BooleanValue(false);
        public final BooleanValue smoothParrotAnimation = new BooleanValue(true);

        public void load(Path path) {
            JsonObject json = read(path);
            if (json != null) {
                if (json.has("forceStereo")) this.forceStereo.set(json.get("forceStereo").getAsBoolean());
                if (json.has("smoothParrotAnimation")) this.smoothParrotAnimation.set(json.get("smoothParrotAnimation").getAsBoolean());
            }
        }
    }

    public static class Server {
        public final BooleanValue useBoomboxMenu = new BooleanValue(false);
        public final BooleanValue useAlbumCoverMenu = new BooleanValue(false);

        public void load(Path path) {
            JsonObject json = read(path);
            if (json != null) {
                if (json.has("useBoomboxMenu")) this.useBoomboxMenu.set(json.get("useBoomboxMenu").getAsBoolean());
                if (json.has("useAlbumCoverMenu")) this.useAlbumCoverMenu.set(json.get("useAlbumCoverMenu").getAsBoolean());
            }
        }
    }

    private static JsonObject read(Path path) {
        try {
            if (!Files.exists(path)) {
                return null;
            }
            return GSON.fromJson(Files.readString(path), JsonObject.class);
        } catch (IOException e) {
            Etched.LOGGER.warn("Failed to read config {}", path, e);
            return null;
        }
    }
}
