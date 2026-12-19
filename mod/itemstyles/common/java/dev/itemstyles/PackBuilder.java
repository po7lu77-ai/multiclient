package dev.itemstyles;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.itemstyles.Recolor;
import dev.itemstyles.Style;
import dev.itemstyles.StyleCategory;
import dev.itemstyles.VanillaTextures;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;

public final class PackBuilder {
    public static final String FOLDER = "ItemStyles-Generated";
    public static final String PACK_ID = "file/ItemStyles-Generated";
    private static final AtomicBoolean BUSY = new AtomicBoolean(false);

    private PackBuilder() {
    }

    public static boolean isBusy() {
        return BUSY.get();
    }

    private static Path packDir() {
        return FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(FOLDER);
    }

    public static void applyAsync(Map<StyleCategory, Style> selection, Consumer<String> status) {
        if (!BUSY.compareAndSet(false, true)) {
            return;
        }
        status.accept("Erstelle Texturen...");
        Thread t = new Thread(() -> {
            try {
                int written = PackBuilder.build(selection);
                ItemStyles.bridge.runOnClient(() -> {
                    try {
                        ItemStyles.bridge.activatePack(PACK_ID);
                        status.accept("Angewendet ✔ (" + written + " Texturen)");
                    }
                    catch (Throwable e) {
                        ItemStyles.LOGGER.error("[ItemStyles] Pack konnte nicht aktiviert werden", e);
                        status.accept("Fehler: Pack manuell unter Resource Packs aktivieren");
                    }
                    finally {
                        BUSY.set(false);
                    }
                });
            }
            catch (Throwable e) {
                ItemStyles.LOGGER.error("[ItemStyles] Pack konnte nicht gebaut werden", e);
                status.accept("Fehler beim Erstellen, siehe Log");
                BUSY.set(false);
            }
        }, "ItemStyles-Builder");
        t.setDaemon(true);
        t.start();
    }

    public static int build(Map<StyleCategory, Style> selection) throws IOException {
        Path dir = PackBuilder.packDir();
        Path assets = dir.resolve("assets");
        if (Files.exists(assets, new LinkOption[0])) {
            try (Stream<Path> walk = Files.walk(assets, new FileVisitOption[0]);){
                walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
        Files.createDirectories(dir, new FileAttribute[0]);
        Files.writeString(dir.resolve("pack.mcmeta"), (CharSequence)PackBuilder.packMeta(), StandardCharsets.UTF_8, new OpenOption[0]);
        int written = 0;
        Map<StyleCategory, List<String>> textures = VanillaTextures.byCategory();
        for (StyleCategory cat : StyleCategory.values()) {
            Style style = selection.getOrDefault((Object)cat, Style.STANDARD);
            if (style == Style.STANDARD) continue;
            for (String path : textures.getOrDefault((Object)cat, List.of())) {
                BufferedImage img = VanillaTextures.read(path);
                if (img == null) continue;
                int w = img.getWidth();
                int h = img.getHeight();
                int[] px = img.getRGB(0, 0, w, h, null, 0, w);
                int[] recolored = Recolor.apply(px, w, h, style);
                BufferedImage out = new BufferedImage(w, h, 2);
                out.setRGB(0, 0, w, h, recolored, 0, w);
                Path target = assets.resolve("minecraft/textures/" + path);
                Files.createDirectories(target.getParent(), new FileAttribute[0]);
                ImageIO.write((RenderedImage)out, "png", target.toFile());
                ++written;
            }
        }
        return written;
    }

    private static String packMeta() {
        int format = 100;
        try (InputStream in = VanillaTextures.openRoot("version.json");){
            if (in != null) {
                JsonObject v = JsonParser.parseString((String)new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
                JsonElement pv = v.get("pack_version");
                if (pv != null && pv.isJsonObject()) {
                    JsonObject o = pv.getAsJsonObject();
                    if (o.has("resource_major")) {
                        format = o.get("resource_major").getAsInt();
                    } else if (o.has("resource")) {
                        format = o.get("resource").getAsInt();
                    }
                } else if (pv != null && pv.isJsonPrimitive()) {
                    format = pv.getAsInt();
                }
            }
        }
        catch (Exception e) {
            ItemStyles.LOGGER.warn("[ItemStyles] version.json nicht lesbar, nutze Pack-Format {}", (Object)format);
        }
        return "{\n  \"pack\": {\n    \"description\": \"Von der Item Styles Mod erstellt\",\n    \"pack_format\": " + format + ",\n    \"min_format\": " + format + ",\n    \"max_format\": " + format + "\n  }\n}\n";
    }
}

