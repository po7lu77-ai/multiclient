package dev.multiclient.menu;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Texte in der Spielsprache: Englisch (Standard), Deutsch, Französisch, Italienisch, Türkisch. */
public final class L {
	private static final String[] CODES = { "en", "de", "fr", "it", "tr" };
	private static final Map<String, String[]> T = new HashMap<>();

	private static void p(String key, String en, String de, String fr, String it, String tr) {
		T.put(key, new String[] { en, de, fr, it, tr });
	}

	static {
		// Seiten und Menü
		p("nav.mods", "Mods", "Mods", "Mods", "Mod", "Modlar");
		p("nav.hud", "Edit HUD", "HUD bearbeiten", "Modifier le HUD", "Modifica HUD", "HUD'u d\u00fczenle");
		p("nav.settings", "Settings", "Einstellungen", "Param\u00e8tres", "Impostazioni", "Ayarlar");
		p("tab.all", "All", "Alle", "Tous", "Tutti", "T\u00fcm\u00fc");
		p("tab.hud", "HUD", "HUD", "HUD", "HUD", "HUD");
		p("tab.game", "Gameplay", "Spiel", "Jeu", "Gioco", "Oyun");
		p("tab.plus", "Multi+", "Multi+", "Multi+", "Multi+", "Multi+");
		p("search", "Search mods", "Mods suchen", "Chercher", "Cerca mod", "Mod ara");
		p("none", "No mod matches your search", "Keine Mod passt zur Suche", "Aucun mod trouv\u00e9", "Nessuna mod trovata", "Arama ile e\u015fle\u015fen mod yok");
		p("hint", "Click to turn on or off. Right-click or \u2699 for settings.", "Klick schaltet ein oder aus. Rechtsklick oder \u2699 f\u00fcr Einstellungen.", "Clic pour activer. Clic droit ou \u2699 pour les r\u00e9glages.", "Clic per attivare. Tasto destro o \u2699 per le impostazioni.", "A\u00e7/kapat i\u00e7in t\u0131kla. Ayarlar i\u00e7in sa\u011f t\u0131k veya \u2699.");
		p("back", "Back", "Zur\u00fcck", "Retour", "Indietro", "Geri");
		p("enabled", "Enabled", "Eingeschaltet", "Activ\u00e9", "Attivo", "A\u00e7\u0131k");
		p("on", "On", "An", "Activ\u00e9", "Attivo", "A\u00e7\u0131k");
		p("off", "Off", "Aus", "D\u00e9sactiv\u00e9", "Spento", "Kapal\u0131");
		p("plusOnly", "This mod is only for Multi+ players", "Diese Mod gibt es nur mit Multi+", "Ce mod est r\u00e9serv\u00e9 \u00e0 Multi+", "Questa mod \u00e8 solo per Multi+", "Bu mod sadece Multi+ i\u00e7in");
		p("free", "Free", "Free", "Gratuit", "Gratis", "\u00dccretsiz");
		p("open", "Open", "\u00d6ffnen", "Ouvrir", "Apri", "A\u00e7");
		p("isMissing", "Turn on Item Styles in the launcher (Multi+ mods), then restart the game.", "Schalte Item Styles im Launcher unter Multi+ ein und starte das Spiel neu.", "Active Item Styles dans le launcher (Multi+), puis red\u00e9marre le jeu.", "Attiva Item Styles nel launcher (Multi+), poi riavvia il gioco.", "Item Styles'\u0131 ba\u015flat\u0131c\u0131da (Multi+) a\u00e7, sonra oyunu yeniden ba\u015flat.");
		p("keyMenu", "Open menu", "Men\u00fc \u00f6ffnen", "Ouvrir le menu", "Apri men\u00f9", "Men\u00fcy\u00fc a\u00e7");
		p("keyZoom", "Zoom", "Zoom", "Zoom", "Zoom", "Yak\u0131nla\u015ft\u0131r");
		p("keyRShift", "Right Shift", "Rechte Umschalttaste", "Maj droite", "Maiusc destro", "Sa\u011f Shift");
		p("keyHint", "Change keys under Options > Controls > Key Binds.", "Tasten \u00e4ndern unter Optionen > Steuerung > Tastenbelegung.", "Modifier sous Options > Commandes > Touches.", "Cambia in Opzioni > Controlli > Tasti.", "Se\u00e7enekler > Kontroller > Tu\u015f Atamalar\u0131'ndan de\u011fi\u015ftir.");
		p("hudColor", "HUD text color", "HUD-Textfarbe", "Couleur du texte", "Colore del testo", "HUD yaz\u0131 rengi");
		p("hudBg", "HUD background", "HUD-Hintergrund", "Fond du HUD", "Sfondo HUD", "HUD arka plan\u0131");
		p("reset", "Reset everything", "Alles zur\u00fccksetzen", "Tout r\u00e9initialiser", "Ripristina tutto", "Her \u015feyi s\u0131f\u0131rla");
		p("resetSure", "Sure? Click again", "Sicher? Nochmal klicken", "S\u00fbr ? Clique encore", "Sicuro? Clicca di nuovo", "Emin misin? Tekrar t\u0131kla");
		p("resetDone", "Everything was reset", "Alles wurde zur\u00fcckgesetzt", "Tout a \u00e9t\u00e9 r\u00e9initialis\u00e9", "Tutto ripristinato", "Her \u015fey s\u0131f\u0131rland\u0131");
		p("hudEditHint", "Drag the displays with the mouse", "Ziehe die Anzeigen mit der Maus", "D\u00e9place les affichages \u00e0 la souris", "Trascina gli elementi col mouse", "G\u00f6stergeleri fareyle s\u00fcr\u00fckle");
		p("hudEmpty", "Turn on a HUD mod first", "Schalte zuerst eine HUD-Mod ein", "Active d'abord un mod HUD", "Attiva prima una mod HUD", "\u00d6nce bir HUD modu a\u00e7");
		p("done", "Done", "Fertig", "Termin\u00e9", "Fatto", "Bitti");
		p("resetPos", "Reset positions", "Positionen zur\u00fccksetzen", "R\u00e9initialiser", "Ripristina posizioni", "Konumlar\u0131 s\u0131f\u0131rla");
		p("turnedOn", "%s turned on", "%s eingeschaltet", "%s activ\u00e9", "%s attivata", "%s a\u00e7\u0131ld\u0131");
		p("turnedOff", "%s turned off", "%s ausgeschaltet", "%s d\u00e9sactiv\u00e9", "%s disattivata", "%s kapat\u0131ld\u0131");
		// Farben
		p("c.white", "White", "Wei\u00df", "Blanc", "Bianco", "Beyaz");
		p("c.blue", "Blue", "Blau", "Bleu", "Blu", "Mavi");
		p("c.cyan", "Cyan", "Cyan", "Cyan", "Ciano", "Camg\u00f6be\u011fi");
		p("c.gold", "Gold", "Gold", "Or", "Oro", "Alt\u0131n");
		p("c.green", "Green", "Gr\u00fcn", "Vert", "Verde", "Ye\u015fil");
		p("c.pink", "Pink", "Pink", "Rose", "Rosa", "Pembe");
		// Mods: Name und Beschreibung
		p("mod.autosprint", "Auto Sprint", "Auto Sprint", "Sprint auto", "Scatto auto", "Otomatik Ko\u015fu");
		p("desc.autosprint", "You always sprint when you walk forward.", "Du sprintest immer, wenn du nach vorne l\u00e4ufst.", "Tu sprintes toujours en avan\u00e7ant.", "Scatti sempre quando vai avanti.", "\u0130leri y\u00fcr\u00fcrken hep ko\u015farsun.");
		p("mod.fullbright", "Fullbright", "Fullbright", "Fullbright", "Fullbright", "Tam Parlakl\u0131k");
		p("desc.fullbright", "Everything stays bright, even in caves and at night.", "Alles bleibt hell, auch in H\u00f6hlen und nachts.", "Tout reste clair, m\u00eame dans les grottes et la nuit.", "Tutto resta luminoso, anche nelle grotte e di notte.", "Ma\u011faralarda ve gece bile her \u015fey ayd\u0131nl\u0131k.");
		p("mod.zoom", "Zoom", "Zoom", "Zoom", "Zoom", "Yak\u0131nla\u015ft\u0131rma");
		p("desc.zoom", "Hold C to zoom in.", "Halte C gedr\u00fcckt, um heranzuzoomen.", "Maintiens C pour zoomer.", "Tieni premuto C per zoomare.", "Yak\u0131nla\u015ft\u0131rmak i\u00e7in C'yi bas\u0131l\u0131 tut.");
		p("mod.fps", "FPS", "FPS", "FPS", "FPS", "FPS");
		p("desc.fps", "Shows your frames per second.", "Zeigt deine Bilder pro Sekunde.", "Affiche tes images par seconde.", "Mostra i fotogrammi al secondo.", "Saniyedeki kare say\u0131n\u0131 g\u00f6sterir.");
		p("mod.cps", "CPS", "CPS", "CPS", "CPS", "CPS");
		p("desc.cps", "Shows your clicks per second.", "Zeigt deine Klicks pro Sekunde.", "Affiche tes clics par seconde.", "Mostra i clic al secondo.", "Saniyedeki t\u0131klamalar\u0131n\u0131 g\u00f6sterir.");
		p("mod.ping", "Ping", "Ping", "Ping", "Ping", "Ping");
		p("desc.ping", "Shows your connection delay to the server.", "Zeigt die Verz\u00f6gerung zum Server.", "Affiche le d\u00e9lai vers le serveur.", "Mostra il ritardo verso il server.", "Sunucuya gecikmeni g\u00f6sterir.");
		p("mod.coords", "Coordinates", "Koordinaten", "Coordonn\u00e9es", "Coordinate", "Koordinatlar");
		p("desc.coords", "Shows where you are and which way you look.", "Zeigt, wo du bist und wohin du schaust.", "Affiche ta position et ta direction.", "Mostra dove sei e dove guardi.", "Nerede oldu\u011funu ve nereye bakt\u0131\u011f\u0131n\u0131 g\u00f6sterir.");
		p("mod.speed", "Speed", "Tempo", "Vitesse", "Velocit\u00e0", "H\u0131z");
		p("desc.speed", "Shows how fast you move in blocks per second.", "Zeigt, wie schnell du bist, in Bl\u00f6cken pro Sekunde.", "Affiche ta vitesse en blocs par seconde.", "Mostra la velocit\u00e0 in blocchi al secondo.", "Saniyede ka\u00e7 blok gitti\u011fini g\u00f6sterir.");
		p("mod.clock", "Clock", "Uhr", "Horloge", "Orologio", "Saat");
		p("desc.clock", "Shows the real time.", "Zeigt die echte Uhrzeit.", "Affiche l'heure r\u00e9elle.", "Mostra l'ora reale.", "Ger\u00e7ek saati g\u00f6sterir.");
		p("mod.keystrokes", "Keystrokes", "Keystrokes", "Touches", "Tasti", "Tu\u015f G\u00f6sterge");
		p("desc.keystrokes", "Shows which keys and mouse buttons you press.", "Zeigt, welche Tasten und Maustasten du dr\u00fcckst.", "Affiche les touches que tu appuies.", "Mostra i tasti che premi.", "Bast\u0131\u011f\u0131n tu\u015flar\u0131 g\u00f6sterir.");
		p("mod.itemstyles", "Item Styles", "Item Styles", "Item Styles", "Item Styles", "Item Styles");
		p("desc.itemstyles", "Recolor crystals, totems, pearls, swords and more.", "F\u00e4rbt Crystals, Totems, Perlen, Schwerter und mehr um.", "Recolore cristaux, totems, perles, \u00e9p\u00e9es et plus.", "Ricolora cristalli, totem, perle, spade e altro.", "Kristal, totem, inci, k\u0131l\u0131\u00e7 ve daha fazlas\u0131n\u0131 boyar.");
		p("mod.rainbow", "Rainbow HUD", "Regenbogen-HUD", "HUD arc-en-ciel", "HUD arcobaleno", "G\u00f6kku\u015fa\u011f\u0131 HUD");
		p("desc.rainbow", "All HUD displays shine in rainbow colors.", "Alle HUD-Anzeigen leuchten in Regenbogenfarben.", "Tous les affichages brillent en arc-en-ciel.", "Tutti gli elementi brillano arcobaleno.", "T\u00fcm HUD g\u00f6stergeleri g\u00f6kku\u015fa\u011f\u0131 renginde.");
		// Einstellungen der Mods
		p("s.strength", "Zoom strength", "Zoom-St\u00e4rke", "Force du zoom", "Forza zoom", "Yak\u0131nla\u015ft\u0131rma g\u00fcc\u00fc");
		p("s.cinematic", "Smooth camera", "Weiche Kamera", "Cam\u00e9ra fluide", "Camera fluida", "Yumu\u015fak kamera");
		p("s.slowmouse", "Slower mouse", "Langsamere Maus", "Souris plus lente", "Mouse pi\u00f9 lento", "Daha yava\u015f fare");
		p("s.right", "Show right click", "Rechtsklick zeigen", "Afficher clic droit", "Mostra clic destro", "Sa\u011f t\u0131k\u0131 g\u00f6ster");
		p("s.facing", "Show direction", "Richtung zeigen", "Afficher direction", "Mostra direzione", "Y\u00f6n\u00fc g\u00f6ster");
		p("s.h24", "24-hour clock", "24-Stunden-Uhr", "Format 24 h", "Formato 24 ore", "24 saat");
		p("s.mouse", "Show mouse buttons", "Maustasten zeigen", "Afficher la souris", "Mostra tasti mouse", "Fare tu\u015flar\u0131n\u0131 g\u00f6ster");
		p("s.space", "Show space bar", "Leertaste zeigen", "Afficher espace", "Mostra spazio", "Bo\u015fluk tu\u015funu g\u00f6ster");
		p("s.speed", "Speed", "Tempo", "Vitesse", "Velocit\u00e0", "H\u0131z");
		// HUD-Texte
		p("h.bps", "%s blocks/s", "%s Bl\u00f6cke/s", "%s blocs/s", "%s blocchi/s", "%s blok/sn");
		p("dir.0", "South", "S\u00fcden", "Sud", "Sud", "G\u00fcney");
		p("dir.1", "West", "Westen", "Ouest", "Ovest", "Bat\u0131");
		p("dir.2", "North", "Norden", "Nord", "Nord", "Kuzey");
		p("dir.3", "East", "Osten", "Est", "Est", "Do\u011fu");
	}

	private static int idx = 0;
	private static long checked = 0;

	/** Liest die Spielsprache aus options.txt (höchstens alle 2 Sekunden). */
	private static int index() {
		long now = System.currentTimeMillis();
		if (now - checked < 2000 || Core.game == null) return idx;
		checked = now;
		try {
			Path opts = Core.game.gameDir().resolve("options.txt");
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

	/** Nur für die Vorschau: Sprache fest setzen. */
	public static void force(int i) { idx = i; checked = Long.MAX_VALUE / 2; }

	public static String t(String key, Object... args) {
		String[] v = T.get(key);
		if (v == null) return key;
		String s = v[index()];
		return args.length == 0 ? s : String.format(Locale.ROOT, s, args);
	}

	private L() {}
}
