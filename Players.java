package dev.multiclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Lädt alle 60 Sekunden die Liste der Multiclient-Spieler vom Multiclient-Dienst. */
public final class Players {
	public static final String SERVICE = "https://lmulticlient.po7lu77.workers.dev";

	public record Entry(String badge, String cape) {}

	/** Capes, die in der Mod als Bild eingebaut sind. */
	public static final Set<String> CAPES = Set.of("cape_plus", "cape_phoenix", "cape_gold", "cape_void", "cape_glitch",
			"cape_galaxy", "cape_frost", "cape_toxic", "cape_camo", "cape_ozean", "cape_multiclient");

	private static volatile Map<String, Entry> players = Collections.emptyMap();

	private Players() {}

	public static Entry get(String name) {
		if (name == null) return null;
		return players.get(name.toLowerCase(Locale.ROOT));
	}

	/** Name aus einem GameProfile (je nach Version name() oder getName()). */
	public static String nameOf(Object profile) {
		if (profile == null) return null;
		for (String m : new String[] { "name", "getName" }) {
			try {
				Object r = profile.getClass().getMethod(m).invoke(profile);
				if (r instanceof String s) return s;
			} catch (Exception ignored) {}
		}
		return null;
	}

	static void start() {
		Thread t = new Thread(Players::loop, "Multiclient-Spielerliste");
		t.setDaemon(true);
		t.start();
	}

	private static void loop() {
		HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
		while (true) {
			try {
				HttpRequest req = HttpRequest.newBuilder(URI.create(SERVICE + "/all"))
						.timeout(Duration.ofSeconds(15)).header("User-Agent", "multiclient-mod").GET().build();
				HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
				if (res.statusCode() == 200) {
					JsonObject all = JsonParser.parseString(res.body()).getAsJsonObject();
					Map<String, Entry> next = new HashMap<>();
					for (Map.Entry<String, JsonElement> e : all.entrySet()) {
						if (!e.getValue().isJsonObject()) continue;
						JsonObject o = e.getValue().getAsJsonObject();
						String badge = o.has("b") ? o.get("b").getAsString() : "multi";
						String cape = o.has("c") ? o.get("c").getAsString() : null;
						if (cape != null && !CAPES.contains(cape)) cape = null;
						next.put(e.getKey().toLowerCase(Locale.ROOT), new Entry(badge, cape));
					}
					players = next;
				}
			} catch (Exception ignored) {
				// Kein Internet oder Dienst nicht erreichbar: alte Liste behalten
			}
			try { Thread.sleep(60_000); } catch (InterruptedException e) { return; }
		}
	}
}
