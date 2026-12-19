package dev.itemstyles;

import dev.itemstyles.StyleCategory;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

public final class VanillaTextures {
    private static final String ROOT = "assets/minecraft/textures/";
    private static Map<StyleCategory, List<String>> cache;

    private VanillaTextures() {
    }

    private static ClassLoader loader() {
        return VanillaTextures.class.getClassLoader();
    }

    public static synchronized Map<StyleCategory, List<String>> byCategory() {
        if (cache != null) {
            return cache;
        }
        EnumMap<StyleCategory, Set> found = new EnumMap<StyleCategory, Set>(StyleCategory.class);
        for (StyleCategory cat : StyleCategory.values()) {
            found.put(cat, new LinkedHashSet());
        }
        for (String path : VanillaTextures.listAllTextures()) {
            for (StyleCategory cat : StyleCategory.values()) {
                if (!cat.matches(path)) continue;
                ((Set)found.get((Object)cat)).add(path);
            }
        }
        for (StyleCategory cat : StyleCategory.values()) {
            for (String p : cat.fallbackPaths()) {
                if (!VanillaTextures.exists(p)) continue;
                ((Set)found.get((Object)cat)).add(p);
            }
        }
        EnumMap<StyleCategory, List<String>> result = new EnumMap<StyleCategory, List<String>>(StyleCategory.class);
        found.forEach((k, v) -> result.put((StyleCategory)((Object)k), new ArrayList(v)));
        cache = result;
        for (Map.Entry e : result.entrySet()) {
            ItemStyles.LOGGER.info("[ItemStyles] {}: {} Texturen", (Object)((StyleCategory)((Object)e.getKey())).displayName, (Object)((List)e.getValue()).size());
        }
        return result;
    }

    public static boolean exists(String texturePath) {
        return VanillaTextures.loader().getResource(ROOT + texturePath) != null;
    }

    public static BufferedImage read(String texturePath) throws IOException {
        try (InputStream in = VanillaTextures.loader().getResourceAsStream(ROOT + texturePath);){
            if (in == null) {
                BufferedImage bufferedImage = null;
                return bufferedImage;
            }
            BufferedImage bufferedImage = ImageIO.read(in);
            return bufferedImage;
        }
    }

    public static InputStream openRoot(String name) {
        return VanillaTextures.loader().getResourceAsStream(name);
    }

    private static List<String> listAllTextures() {
        ArrayList<String> out = new ArrayList<String>();
        try {
            Path texturesDir;
            URL marker = VanillaTextures.loader().getResource("assets/minecraft/textures/block/glowstone.png");
            if (marker == null) {
                return out;
            }
            URI uri = marker.toURI();
            if ("jar".equals(uri.getScheme())) {
                FileSystem fs;
                try {
                    fs = FileSystems.newFileSystem(uri, Map.of());
                }
                catch (FileSystemAlreadyExistsException e) {
                    fs = FileSystems.getFileSystem(uri);
                }
                texturesDir = fs.getPath("/assets/minecraft/textures/", new String[0]);
            } else {
                texturesDir = Path.of(uri).getParent().getParent();
            }
            try (Stream<Path> walk = Files.walk(texturesDir, new FileVisitOption[0]);){
                walk.filter(p -> p.toString().endsWith(".png")).forEach(p -> {
                    String rel = texturesDir.relativize((Path)p).toString().replace('\\', '/');
                    out.add(rel);
                });
            }
        }
        catch (Exception e) {
            ItemStyles.LOGGER.warn("[ItemStyles] Konnte Texturen nicht durchsuchen, nutze bekannte Pfade", (Throwable)e);
        }
        return out;
    }
}

