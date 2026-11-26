package com.spongebob.auktion.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AuktionParser {
	// Standard-Muster. Benoetigen die benannten Gruppen "name" und "amount".
	private static final Pattern DEFAULT_A = Pattern.compile(
			"(?i)(?<name>[A-Za-z0-9_]{3,16})\\s+(?:bid|bids|bidded|bietet|hat geboten|placed a bid|raised the bid)\\D{0,30}?(?<amount>[0-9][0-9.,]*\\s?[kKmMbB]?)");
	private static final Pattern DEFAULT_B = Pattern.compile(
			"(?i)(?<amount>\\$?[0-9][0-9.,]*\\s?[kKmMbB]?)\\s*(?:bid\\s+)?(?:by|von)\\s+(?<name>[A-Za-z0-9_]{3,16})");

	private AuktionParser() {}

	public static boolean isValidRegex(String regex) {
		try {
			Pattern p = Pattern.compile(regex);
			return p.pattern().contains("(?<name>") && p.pattern().contains("(?<amount>");
		} catch (Exception e) {
			return false;
		}
	}

	private static List<Pattern> patterns() {
		List<Pattern> list = new ArrayList<>();
		if (!AuktionConfig.bidRegex.isBlank()) {
			try {
				list.add(Pattern.compile(AuktionConfig.bidRegex));
				return list;
			} catch (Exception ignored) {
			}
		}
		list.add(DEFAULT_A);
		list.add(DEFAULT_B);
		return list;
	}

	/** Prueft eine Chatnachricht und meldet ein Gebot an den State. */
	public static void handleChat(String text) {
		if (!AuktionState.isRunning()) return;
		for (Pattern p : patterns()) {
			Matcher m = p.matcher(text);
			if (m.find()) {
				try {
					String name = m.group("name");
					double amount = parseAmount(m.group("amount"));
					AuktionState.onBid(name, amount);
					return;
				} catch (Exception ignored) {
				}
			}
		}
	}

	/** "1.5k", "2,5M", "$1,200", "1500" -> Zahl. */
	public static double parseAmount(String raw) {
		String s = raw.trim().toLowerCase(Locale.ROOT).replace("$", "").replace(" ", "");
		double mult = 1;
		if (s.endsWith("k")) { mult = 1e3; s = s.substring(0, s.length() - 1); }
		else if (s.endsWith("m")) { mult = 1e6; s = s.substring(0, s.length() - 1); }
		else if (s.endsWith("b")) { mult = 1e9; s = s.substring(0, s.length() - 1); }
		if (s.isEmpty()) throw new NumberFormatException("leer");
		if (mult != 1) {
			s = s.replace(',', '.');
		} else if (s.matches("\\d{1,3}(,\\d{3})+(\\.\\d+)?")) {
			s = s.replace(",", "");
		} else if (s.matches("\\d{1,3}(\\.\\d{3})+(,\\d+)?")) {
			s = s.replace(".", "").replace(',', '.');
		} else {
			s = s.replace(',', '.');
		}
		return Double.parseDouble(s) * mult;
	}

	/** "300" (Sekunden), "5m", "1h30m", "2:30" (min:sek) -> Millisekunden. */
	public static long parseTimeMs(String raw) {
		String s = raw.trim().toLowerCase(Locale.ROOT);
		long seconds = 0;
		if (s.matches("\\d+")) {
			seconds = Long.parseLong(s);
		} else if (s.matches("\\d+:\\d{1,2}")) {
			String[] parts = s.split(":");
			seconds = Long.parseLong(parts[0]) * 60 + Long.parseLong(parts[1]);
		} else {
			Matcher m = Pattern.compile("(\\d+)\\s*([hms])").matcher(s);
			while (m.find()) {
				long n = Long.parseLong(m.group(1));
				switch (m.group(2)) {
					case "h" -> seconds += n * 3600;
					case "m" -> seconds += n * 60;
					default -> seconds += n;
				}
			}
		}
		if (seconds <= 0) throw new NumberFormatException("keine Zeit");
		return seconds * 1000L;
	}

	public static String format(double v) {
		double a = Math.abs(v);
		String s;
		if (a >= 1e9) s = trim(v / 1e9) + "B";
		else if (a >= 1e6) s = trim(v / 1e6) + "M";
		else if (a >= 1e3) s = trim(v / 1e3) + "K";
		else s = trim(v);
		return s;
	}

	private static String trim(double v) {
		String s = String.format(Locale.ROOT, "%.2f", v);
		if (s.contains(".")) s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
		return s;
	}
}
