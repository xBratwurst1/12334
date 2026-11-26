package com.spongebob.auktion.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class AuktionScreen extends Screen {
	private EditBox valueBox;
	private EditBox timeBox;
	private String status = "";
	private int statusColor = 0xFFFFFFFF;

	public AuktionScreen() {
		super(Component.literal("SpongeBob Auktion"));
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int top = this.height / 2 - 80;

		valueBox = new EditBox(this.font, cx - 60, top + 50, 120, 20, Component.literal("Wert"));
		valueBox.setMaxLength(20);
		valueBox.setValue(AuktionState.valueText);
		this.addRenderableWidget(valueBox);

		timeBox = new EditBox(this.font, cx - 60, top + 90, 120, 20, Component.literal("Zeit"));
		timeBox.setMaxLength(20);
		timeBox.setValue(AuktionState.timeText);
		this.addRenderableWidget(timeBox);

		this.addRenderableWidget(Button.builder(Component.literal("Item aus Hand"), b -> takeItem())
				.pos(cx - 60, top + 118).size(120, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Start"), b -> start())
				.pos(cx - 60, top + 142).size(58, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Reset"), b -> {
			AuktionState.reset();
			setStatus("Zurückgesetzt.", 0xFFFFFFFF);
		}).pos(cx + 2, top + 142).size(58, 20).build());
	}

	private void takeItem() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		ItemStack hand = mc.player.getMainHandItem();
		if (hand.isEmpty()) {
			setStatus("Nimm erst ein Item in die Hand!", 0xFFFF5555);
			return;
		}
		AuktionState.item = hand.copy();
		setStatus("Item übernommen.", 0xFF55FF55);
	}

	private void start() {
		AuktionState.valueText = valueBox.getValue();
		AuktionState.timeText = timeBox.getValue();
		if (AuktionState.item.isEmpty()) {
			setStatus("Erst Item aus der Hand übernehmen!", 0xFFFF5555);
			return;
		}
		double value;
		long ms;
		try {
			value = AuktionParser.parseAmount(valueBox.getValue());
		} catch (Exception e) {
			setStatus("Ungültiger Wert (z.B. 1.5m, 250k, 5000).", 0xFFFF5555);
			return;
		}
		try {
			ms = AuktionParser.parseTimeMs(timeBox.getValue());
		} catch (Exception e) {
			setStatus("Ungültige Zeit (z.B. 90, 5m, 1h30m, 2:30).", 0xFFFF5555);
			return;
		}
		AuktionState.start(value, ms);
		this.onClose();
	}

	private void setStatus(String s, int color) {
		this.status = s;
		this.statusColor = color;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		this.renderBackground(g, mouseX, mouseY, delta);
		super.render(g, mouseX, mouseY, delta);

		int cx = this.width / 2;
		int top = this.height / 2 - 80;

		g.drawCenteredString(this.font, "SpongeBob Auktion", cx, top, 0xFFFFE135);

		if (!AuktionState.item.isEmpty()) {
			g.renderItem(AuktionState.item, cx - 60, top + 14);
			g.drawString(this.font, AuktionState.item.getHoverName().getString(), cx - 38, top + 18, 0xFFFFFFFF);
		} else {
			g.drawString(this.font, "Noch kein Item gewählt", cx - 60, top + 18, 0xFFAAAAAA);
		}

		g.drawString(this.font, "Item-Wert (z.B. 1.5m):", cx - 60, top + 40, 0xFFFFFFFF);
		g.drawString(this.font, "Zeit (z.B. 5m, 90, 2:30):", cx - 60, top + 80, 0xFFFFFFFF);

		if (!status.isEmpty()) {
			g.drawCenteredString(this.font, status, cx, top + 170, statusColor);
		}
	}
}
