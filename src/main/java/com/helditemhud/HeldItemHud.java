package com.helditemhud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class HeldItemHud implements ClientModInitializer {
	public static final String MOD_ID = "helditemhud";

	@Override
	public void onInitializeClient() {
		HudConfig.load();

		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(MOD_ID, "held_item"), HeldItemHud::extract);

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		KeyMapping openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.helditemhud.settings", InputConstants.Type.KEYSYM, InputConstants.KEY_K, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openKey.consumeClick()) {
				client.setScreen(new ConfigScreen(null));
			}
		});
	}

	private static void extract(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		// The settings screen draws its own live preview.
		if (!HudConfig.get().enabled || mc.player == null || mc.screen instanceof ConfigScreen) {
			return;
		}
		// Main hand only: the off hand is ignored on purpose.
		draw(graphics, mc.player.getMainHandItem());
	}

	/** Draws the stack centred on (crosshair + offset), scaled and rotated. */
	static void draw(GuiGraphicsExtractor graphics, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}
		HudConfig config = HudConfig.get();
		float centerX = graphics.guiWidth() / 2.0F + config.offsetX;
		float centerY = graphics.guiHeight() / 2.0F + config.offsetY;

		graphics.pose().pushMatrix();
		graphics.pose().translate(centerX, centerY);
		graphics.pose().rotate((float) Math.toRadians(config.rotation));
		graphics.pose().scale(config.scale, config.scale);
		graphics.pose().translate(-8.0F, -8.0F); // an item icon is 16x16
		graphics.item(stack, 0, 0);
		if (config.showCount) {
			graphics.itemDecorations(Minecraft.getInstance().font, stack, 0, 0);
		}
		graphics.pose().popMatrix();
	}
}
