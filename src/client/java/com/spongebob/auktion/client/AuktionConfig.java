package com.spongebob.auktion.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Speichert nur das eigene Gebots-Muster (Regex) in config/spongebob-auktion.properties. */
public final class AuktionConfig {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("spongebob-auktion.properties");
	public static String bidRegex = "";

	private AuktionConfig() {}

	public static void load() {
		if (!Files.exists(FILE)) return;
		try (Reader r = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
			Properties p = new Properties();
			p.load(r);
			bidRegex = p.getProperty("bidRegex", "");
		} catch (IOException ignored) {
		}
	}

	public static void save() {
		try (Writer w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
			Properties p = new Properties();
			p.setProperty("bidRegex", bidRegex);
			p.store(w, "SpongeBob Auktion");
		} catch (IOException ignored) {
		}
	}
}
