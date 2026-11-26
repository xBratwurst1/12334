package com.spongebob.auktion.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class AuktionHud {
	private AuktionHud() {}

	public static void render(GuiGraphics g, DeltaTracker tracker) {
		if (!AuktionState.isActive()) return;
		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;

		int x = 6, y = 6, w = 200;
		int h = AuktionState.ended ? 92 : 80;

		g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF8B5A2B); // Hosen-Braun
		g.fill(x, y, x + w, y + h, 0xFFFFE135);                  // Schwamm-Gelb

		int tx = x + 28;
		int ty = y + 4;
		int dark = 0xFF3B2410;

		if (!AuktionState.item.isEmpty()) g.renderItem(AuktionState.item, x + 5, y + 14);

		g.drawString(font, "SpongeBob Auktion", x + 4, ty, 0xFF1E6FD9, false);
		line(g, font, tx, ty + 14, AuktionState.item.isEmpty() ? "(kein Item)" : AuktionState.item.getHoverName().getString(), dark);
		line(g, font, tx, ty + 24, "Wert: " + AuktionParser.format(AuktionState.value), dark);

		String time;
		if (AuktionState.ended) {
			time = "VORBEI!";
		} else {
			long s = AuktionState.remainingMs() / 1000;
			time = String.format("Zeit: %02d:%02d", s / 60, s % 60);
		}
		line(g, font, tx, ty + 34, time, AuktionState.ended ? 0xFFC0392B : dark);

		String bid = AuktionState.highestBid > 0
				? "Höchstes Gebot: " + AuktionParser.format(AuktionState.highestBid) + " (" + AuktionState.highestBidder + ")"
				: "Höchstes Gebot: -";
		line(g, font, x + 4, ty + 48, bid, dark);

		double p = AuktionState.profit();
		String sign = p >= 0 ? "+" : "-";
		line(g, font, x + 4, ty + 58, "Gewinn: " + sign + AuktionParser.format(Math.abs(p)), p >= 0 ? 0xFF1B7A2B : 0xFFC0392B);
		double t = AuktionState.totalProfit;
		line(g, font, x + 4, ty + 68, "Gesamtgewinn: " + (t >= 0 ? "+" : "-") + AuktionParser.format(Math.abs(t)), dark);

		if (AuktionState.ended) {
			String win = AuktionState.highestBid > 0 ? "Gewinner: " + AuktionState.highestBidder : "Kein Gewinner";
			line(g, font, x + 4, ty + 80, win, 0xFFC0392B);
		}
	}

	private static void line(GuiGraphics g, Font font, int x, int y, String text, int color) {
		g.drawString(font, text, x, y, color, false);
	}
}
