package com.spongebob.auktion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public final class AuktionState {
	public static ItemStack item = ItemStack.EMPTY;
	public static String valueText = "";
	public static String timeText = "5m";
	public static double value = 0;
	public static long endMs = 0;
	public static boolean running = false;
	public static boolean ended = false;
	public static double highestBid = 0;
	public static String highestBidder = "";
	public static double totalProfit = 0;

	private AuktionState() {}

	public static boolean isRunning() {
		return running && System.currentTimeMillis() < endMs;
	}

	public static boolean isActive() {
		return running || ended;
	}

	public static double profit() {
		return highestBid > 0 ? highestBid - value : 0;
	}

	public static long remainingMs() {
		return Math.max(0, endMs - System.currentTimeMillis());
	}

	public static void start(double itemValue, long durationMs) {
		value = itemValue;
		endMs = System.currentTimeMillis() + durationMs;
		highestBid = 0;
		highestBidder = "";
		running = true;
		ended = false;
		chat("§e§lIch bin bereit! §r§eAuktion gestartet.");
		playUi(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.8f);
	}

	public static void reset() {
		running = false;
		ended = false;
		highestBid = 0;
		highestBidder = "";
	}

	/** Neues Gebot. Zaehlt nur, solange die Zeit laeuft und der Betrag hoeher ist. */
	public static void onBid(String name, double amount) {
		if (!isRunning()) return;
		if (amount > highestBid) {
			highestBid = amount;
			highestBidder = name;
			playUi(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.2f);
		}
	}

	/** Jeden Tick aufrufen: beendet die Auktion, wenn die Zeit um ist. */
	public static void tick() {
		if (running && System.currentTimeMillis() >= endMs) {
			running = false;
			ended = true;
			if (highestBid > 0) {
				totalProfit += profit();
				chat("§e§lZeit ist um! §r§eGewinner: §6" + highestBidder + " §e(" + AuktionParser.format(highestBid) + ")");
			} else {
				chat("§e§lZeit ist um! §r§eKein Gebot abgegeben.");
			}
			playUi(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0f);
		}
	}

	public static void chat(String msg) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) mc.player.displayClientMessage(Component.literal(msg), false);
	}

	private static void playUi(net.minecraft.sounds.SoundEvent ev, float pitch) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ev, pitch, 1.0f));
	}
}
