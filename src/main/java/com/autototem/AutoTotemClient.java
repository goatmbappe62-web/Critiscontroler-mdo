package com.autototem;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutoTotemClient implements ClientModInitializer {

	public static final String MOD_ID = "autototem";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Slot de la mano secundaria como "boton" del click SWAP. */
	private static final int OFFHAND_BUTTON = 40;
	/** Los slots 36..44 del inventario del jugador son la hotbar. */
	private static final int HOTBAR_FIRST_SLOT = 36;

	public static AutoTotemConfig CONFIG;

	private static KeyBinding toggleKey;
	private int cooldown = 0;

	@Override
	public void onInitializeClient() {
		CONFIG = AutoTotemConfig.load();

		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.autototem.toggle",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_K,
			"key.categories.autototem"
		));

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
		LOGGER.info("AutoTotem Hotbar cargado");
	}

	private void onTick(MinecraftClient client) {
		ClientPlayerEntity player = client.player;

		while (toggleKey.wasPressed()) {
			CONFIG.enabled = !CONFIG.enabled;
			CONFIG.save();
			if (player != null) {
				player.sendMessage(Text.translatable(
					CONFIG.enabled ? "message.autototem.enabled" : "message.autototem.disabled"
				), true);
			}
		}

		if (!CONFIG.enabled || player == null || client.interactionManager == null) {
			return;
		}

		if (cooldown > 0) {
			cooldown--;
			return;
		}

		// No tocar nada si hay un inventario/cofre abierto.
		if (player.currentScreenHandler != player.playerScreenHandler) {
			return;
		}

		// Ya hay un totem en la mano secundaria.
		if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
			return;
		}

		// Modo "solo con poca vida".
		if (CONFIG.healthThreshold > 0
			&& player.getHealth() + player.getAbsorptionAmount() > CONFIG.healthThreshold) {
			return;
		}

		// Buscar un totem solo en la hotbar (slots 0..8).
		for (int i = 0; i < 9; i++) {
			if (player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
				client.interactionManager.clickSlot(
					player.playerScreenHandler.syncId,
					HOTBAR_FIRST_SLOT + i,
					OFFHAND_BUTTON,
					SlotActionType.SWAP,
					player
				);
				cooldown = CONFIG.delayTicks;
				return;
			}
		}
	}
}
