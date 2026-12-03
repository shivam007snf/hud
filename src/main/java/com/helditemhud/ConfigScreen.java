package com.helditemhud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

public class ConfigScreen extends Screen {
	private static final int WIDGET_WIDTH = 200;
	private final Screen parent;

	public ConfigScreen(Screen parent) {
		super(Component.literal("Held Item HUD"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		HudConfig config = HudConfig.get();
		int x = this.width / 2 - WIDGET_WIDTH / 2;
		// Controls sit at the bottom so the area around the crosshair stays visible.
		int y = Math.max(20, this.height - 150);
		int rangeX = Math.max(1, this.width / 2);
		int rangeY = Math.max(1, this.height / 2);

		addRenderableWidget(new Slider(x, y, 0.5, 8.0, config.scale,
				v -> String.format("Size: %.1fx", v), v -> config.scale = (float) v));
		addRenderableWidget(new Slider(x, y + 22, -rangeX, rangeX, config.offsetX,
				v -> "X position: " + Math.round(v), v -> config.offsetX = (int) Math.round(v)));
		addRenderableWidget(new Slider(x, y + 44, -rangeY, rangeY, config.offsetY,
				v -> "Y position: " + Math.round(v), v -> config.offsetY = (int) Math.round(v)));
		addRenderableWidget(new Slider(x, y + 66, -180, 180, config.rotation,
				v -> "Rotation: " + Math.round(v) + "°", v -> config.rotation = (int) Math.round(v)));

		addRenderableWidget(Button.builder(onOff("HUD", config.enabled), button -> {
			config.enabled = !config.enabled;
			button.setMessage(onOff("HUD", config.enabled));
		}).bounds(x, y + 88, 98, 20).build());
		addRenderableWidget(Button.builder(onOff("Count", config.showCount), button -> {
			config.showCount = !config.showCount;
			button.setMessage(onOff("Count", config.showCount));
		}).bounds(x + 102, y + 88, 98, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Reset"), button -> {
			HudConfig.reset();
			rebuildWidgets();
		}).bounds(x, y + 110, 98, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
				.bounds(x + 102, y + 110, 98, 20).build());
	}

	private static Component onOff(String name, boolean value) {
		return Component.literal(name + ": " + (value ? "ON" : "OFF"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		graphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
		if (HudConfig.get().enabled) {
			ItemStack stack = this.minecraft.player == null ? ItemStack.EMPTY : this.minecraft.player.getMainHandItem();
			HeldItemHud.draw(graphics, stack.isEmpty() ? new ItemStack(Items.MACE) : stack);
		}
	}

	@Override
	public void onClose() {
		HudConfig.save();
		this.minecraft.setScreen(this.parent);
	}

	@Override
	public void removed() {
		HudConfig.save();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private static class Slider extends AbstractSliderButton {
		private final double min;
		private final double max;
		private final DoubleFunction<String> label;
		private final DoubleConsumer setter;

		Slider(int x, int y, double min, double max, double current,
				DoubleFunction<String> label, DoubleConsumer setter) {
			super(x, y, WIDGET_WIDTH, 20, Component.empty(),
					Math.clamp((current - min) / (max - min), 0.0, 1.0));
			this.min = min;
			this.max = max;
			this.label = label;
			this.setter = setter;
			updateMessage();
		}

		private double actual() {
			return min + this.value * (max - min);
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(label.apply(actual())));
		}

		@Override
		protected void applyValue() {
			setter.accept(actual());
		}
	}
}
