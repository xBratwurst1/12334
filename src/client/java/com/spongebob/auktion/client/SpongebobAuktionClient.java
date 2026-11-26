package com.spongebob.auktion.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class SpongebobAuktionClient implements ClientModInitializer {
	public static final String MOD_ID = "spongebobauktion";

	@Override
	public void onInitializeClient() {
		AuktionConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		KeyMapping openKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.spongebobauktion.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			AuktionState.tick();
			while (openKey.consumeClick()) {
				if (client.screen == null && client.player != null) {
					client.setScreen(new AuktionScreen());
				}
			}
		});

		HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
				Identifier.fromNamespaceAndPath(MOD_ID, "hud"), AuktionHud::render);

		// Gebote aus dem Chat lesen (Server-Nachrichten kommen je nach Server als GAME oder CHAT an)
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (!overlay) AuktionParser.handleChat(message.getString());
		});
		ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) ->
				AuktionParser.handleChat(message.getString()));

		// /auktion gebot <name> <betrag>   -> zum Testen
		// /auktion regex <muster>          -> eigenes Muster mit (?<name>..) und (?<amount>..)
		// /auktion regex_reset             -> zurueck zu den Standard-Mustern
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommandManager.literal("auktion")
						.then(ClientCommandManager.literal("gebot")
								.then(ClientCommandManager.argument("name", StringArgumentType.word())
										.then(ClientCommandManager.argument("betrag", StringArgumentType.word())
												.executes(ctx -> {
													try {
														double a = AuktionParser.parseAmount(StringArgumentType.getString(ctx, "betrag"));
														AuktionState.onBid(StringArgumentType.getString(ctx, "name"), a);
													} catch (Exception e) {
														ctx.getSource().sendFeedback(Component.literal("Ungültiger Betrag."));
													}
													return Command.SINGLE_SUCCESS;
												}))))
						.then(ClientCommandManager.literal("regex")
								.then(ClientCommandManager.argument("muster", StringArgumentType.greedyString())
										.executes(ctx -> {
											String r = StringArgumentType.getString(ctx, "muster");
											if (AuktionParser.isValidRegex(r)) {
												AuktionConfig.bidRegex = r;
												AuktionConfig.save();
												ctx.getSource().sendFeedback(Component.literal("Muster gespeichert."));
											} else {
												ctx.getSource().sendFeedback(Component.literal("Ungültig: braucht (?<name>...) und (?<amount>...)."));
											}
											return Command.SINGLE_SUCCESS;
										})))
						.then(ClientCommandManager.literal("regex_reset")
								.executes(ctx -> {
									AuktionConfig.bidRegex = "";
									AuktionConfig.save();
									ctx.getSource().sendFeedback(Component.literal("Standard-Muster aktiv."));
									return Command.SINGLE_SUCCESS;
								}))));
	}
}
