package dev.itemstyles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.itemstyles.Style;
import dev.itemstyles.StyleCategory;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public final class StyleConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<StyleCategory, Style> SELECTED = new EnumMap<StyleCategory, Style>(StyleCategory.class);

    private StyleConfig() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("itemstyles.json");
    }

    public static Style get(StyleCategory cat) {
        return SELECTED.getOrDefault((Object)cat, Style.STANDARD);
    }

    public static Map<StyleCategory, Style> snapshot() {
        EnumMap<StyleCategory, Style> copy = new EnumMap<StyleCategory, Style>(StyleCategory.class);
        for (StyleCategory c : StyleCategory.values()) {
            copy.put(c, StyleConfig.get(c));
        }
        return copy;
    }

    public static void setAll(Map<StyleCategory, Style> values) {
        SELECTED.clear();
        SELECTED.putAll(values);
        StyleConfig.save();
    }

    public static void load() {
        SELECTED.clear();
        Path f = StyleConfig.file();
        if (!Files.exists(f, new LinkOption[0])) {
            return;
        }
        try {
            JsonObject obj = JsonParser.parseString((String)Files.readString(f, StandardCharsets.UTF_8)).getAsJsonObject();
            for (StyleCategory c : StyleCategory.values()) {
                if (!obj.has(c.name())) continue;
                SELECTED.put(c, Style.byName(obj.get(c.name()).getAsString()));
            }
        }
        catch (Exception e) {
            ItemStyles.LOGGER.warn("[ItemStyles] Config kaputt, starte mit Standard", (Throwable)e);
        }
    }

    public static void save() {
        JsonObject obj = new JsonObject();
        for (StyleCategory c : StyleCategory.values()) {
            obj.addProperty(c.name(), StyleConfig.get(c).name());
        }
        try {
            Files.createDirectories(StyleConfig.file().getParent(), new FileAttribute[0]);
            Files.writeString(StyleConfig.file(), (CharSequence)GSON.toJson((JsonElement)obj), StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException e) {
            ItemStyles.LOGGER.warn("[ItemStyles] Config konnte nicht gespeichert werden", (Throwable)e);
        }
    }
}

