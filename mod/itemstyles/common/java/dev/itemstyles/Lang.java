package dev.itemstyles;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Texte des Item-Styles-Menüs in der Sprache, die in Minecraft eingestellt ist.
 * Die Sprache wird aus options.txt gelesen, damit es in jeder Minecraft-Version gleich funktioniert.
 * Englisch ist Standard; dazu Deutsch, Französisch, Italienisch und Türkisch.
 */
public final class Lang {
	private static final String[] CODES = { "en", "de", "fr", "it", "tr" };
	private static final Map<String, String[]> T = new HashMap<>();

	private static void put(String key, String en, String de, String fr, String it, String tr) {
		T.put(key, new String[] { en, de, fr, it, tr });
	}

	static {
		// Menü
		put("active", "%d active", "%d aktiv", "%d actifs", "%d attivi", "%d aktif");
		put("styles", "%s  \u00b7  %d styles", "%s  \u00b7  %d Styles", "%s  \u00b7  %d styles", "%s  \u00b7  %d stili", "%s  \u00b7  %d stil");
		put("chosen", "Selected: %s", "Gew\u00e4hlt: %s", "Choisi : %s", "Scelto: %s", "Se\u00e7ili: %s");
		put("hint", "Click = select, then Apply", "Klick = ausw\u00e4hlen, dann Anwenden", "Clic = choisir, puis Appliquer", "Clic = scegli, poi Applica", "T\u0131kla = se\u00e7, sonra Uygula");
		put("apply", "Apply", "Anwenden", "Appliquer", "Applica", "Uygula");
		put("resetAll", "Reset all", "Alles zur\u00fccksetzen", "Tout r\u00e9initialiser", "Ripristina tutto", "Hepsini s\u0131f\u0131rla");
		put("done", "Done", "Fertig", "Termin\u00e9", "Fatto", "Bitti");
		put("notApplied", "Not applied", "Nicht angewendet", "Non appliqu\u00e9", "Non applicato", "Uygulanmad\u0131");
		put("loading", "Loading...", "L\u00e4dt...", "Chargement...", "Caricamento...", "Y\u00fckleniyor...");
		// Texturpaket
		put("building", "Creating textures...", "Erstelle Texturen...", "Cr\u00e9ation des textures...", "Creazione texture...", "Dokular olu\u015fturuluyor...");
		put("applied", "Applied \u2714 (%d textures)", "Angewendet \u2714 (%d Texturen)", "Appliqu\u00e9 \u2714 (%d textures)", "Applicato \u2714 (%d texture)", "Uyguland\u0131 \u2714 (%d doku)");
		put("errActivate", "Error: enable the pack manually under Resource Packs", "Fehler: Pack manuell unter Resource Packs aktivieren", "Erreur : active le pack dans Packs de ressources", "Errore: attiva il pacchetto in Pacchetti di risorse", "Hata: paketi Kaynak Paketleri'nden elle etkinle\u015ftir");
		put("errBuild", "Error while creating, see log", "Fehler beim Erstellen, siehe Log", "Erreur lors de la cr\u00e9ation, voir le journal", "Errore durante la creazione, vedi log", "Olu\u015fturma hatas\u0131, g\u00fcnl\u00fc\u011fe bak");
		// Kategorien
		put("cat.CRYSTALS", "Crystals", "Crystals", "Cristaux", "Cristalli", "Kristaller");
		put("cat.ANCHORS", "Anchors", "Anchors", "Ancres", "Ancore", "\u00c7apalar");
		put("cat.GLOWSTONE", "Glowstone", "Glowstone", "Pierre lumineuse", "Pietra luminosa", "I\u015f\u0131lta\u015f\u0131");
		put("cat.PEARLS", "Pearls", "Perlen", "Perles", "Perle", "\u0130nciler");
		put("cat.TOTEMS", "Totems", "Totems", "Totems", "Totem", "Totemler");
		put("cat.GAPPLES", "Gapples", "Gapples", "Pommes dor\u00e9es", "Mele d'oro", "Alt\u0131n elmalar");
		put("cat.XP", "XP Bottles", "XP-Flaschen", "Fioles d'XP", "Bottiglie XP", "XP \u015fi\u015feleri");
		put("cat.SWORDS", "Swords", "Schwerter", "\u00c9p\u00e9es", "Spade", "K\u0131l\u0131\u00e7lar");
		put("cat.AXES", "Axes", "\u00c4xte", "Haches", "Asce", "Baltalar");
		put("cat.PICKAXES", "Pickaxes", "Spitzhacken", "Pioches", "Picconi", "Kazmalar");
		put("cat.ARMOR", "Armor", "R\u00fcstung", "Armure", "Armatura", "Z\u0131rh");
		put("cat.ELYTRA", "Elytra", "Elytren", "\u00c9lytres", "Elitre", "Elitralar");
		put("cat.SHIELDS", "Shields", "Schilde", "Boucliers", "Scudi", "Kalkanlar");
		put("cat.MACES", "Maces", "Maces", "Masses", "Mazze", "Topuzlar");
		// Styles
		put("style.STANDARD", "Default", "Standard", "Par d\u00e9faut", "Predefinito", "Varsay\u0131lan");
		put("style.ROT", "Red", "Rot", "Rouge", "Rosso", "K\u0131rm\u0131z\u0131");
		put("style.ORANGE", "Orange", "Orange", "Orange", "Arancione", "Turuncu");
		put("style.GOLD", "Gold", "Gold", "Or", "Oro", "Alt\u0131n");
		put("style.GELB", "Yellow", "Gelb", "Jaune", "Giallo", "Sar\u0131");
		put("style.LIMETTE", "Lime", "Limette", "Citron vert", "Lime", "Misket");
		put("style.GRUEN", "Green", "Gr\u00fcn", "Vert", "Verde", "Ye\u015fil");
		put("style.MINT", "Mint", "Mint", "Menthe", "Menta", "Nane");
		put("style.TUERKIS", "Turquoise", "T\u00fcrkis", "Turquoise", "Turchese", "Turkuaz");
		put("style.CYAN", "Cyan", "Cyan", "Cyan", "Ciano", "Camg\u00f6be\u011fi");
		put("style.HIMMEL", "Sky Blue", "Himmelblau", "Bleu ciel", "Azzurro", "G\u00f6k mavisi");
		put("style.BLAU", "Blue", "Blau", "Bleu", "Blu", "Mavi");
		put("style.INDIGO", "Indigo", "Indigo", "Indigo", "Indaco", "\u00c7ivit");
		put("style.LILA", "Purple", "Lila", "Violet", "Viola", "Mor");
		put("style.MAGENTA", "Magenta", "Magenta", "Magenta", "Magenta", "Eflatun");
		put("style.PINK", "Pink", "Pink", "Rose", "Rosa", "Pembe");
		put("style.PASTELL", "Pastel", "Pastell", "Pastel", "Pastello", "Pastel");
		put("style.EIS", "Ice", "Eis", "Glace", "Ghiaccio", "Buz");
		put("style.SCHATTEN", "Shadow", "Schatten", "Ombre", "Ombra", "G\u00f6lge");
		put("style.REGENBOGEN", "Rainbow", "Regenbogen", "Arc-en-ciel", "Arcobaleno", "G\u00f6kku\u015fa\u011f\u0131");
		put("style.INVERTIERT", "Inverted", "Invertiert", "Invers\u00e9", "Invertito", "Ters");
	}

	private static int idx = 0;
	private static long checked = 0;

	/** Liest die Spielsprache aus options.txt (höchstens alle 2 Sekunden). */
	private static int index() {
		long now = System.currentTimeMillis();
		if (now - checked < 2000) return idx;
		checked = now;
		try {
			Path opts = FabricLoader.getInstance().getGameDir().resolve("options.txt");
			if (Files.exists(opts)) {
				List<String> lines = Files.readAllLines(opts, StandardCharsets.UTF_8);
				for (String l : lines) {
					if (!l.startsWith("lang:")) continue;
					String code = l.substring(5).trim().toLowerCase(Locale.ROOT);
					idx = 0;
					for (int i = 0; i < CODES.length; i++) if (code.startsWith(CODES[i] + "_")) idx = i;
					break;
				}
			}
		} catch (Exception ignored) {}
		return idx;
	}

	public static String t(String key, Object... args) {
		String[] v = T.get(key);
		if (v == null) return key;
		String s = v[index()];
		return args.length == 0 ? s : String.format(Locale.ROOT, s, args);
	}

	public static String cat(StyleCategory c) { return t("cat." + c.name()); }

	public static String style(Style s) { return t("style." + s.name()); }

	private Lang() {}
}
