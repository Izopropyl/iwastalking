package net.kingidk.iwastalking.client;

import net.kingidk.iwastalking.client.mixin.ChatScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;

public class IWasTalkingClient implements ClientModInitializer {
    private String draft = "";
	private boolean closedByUser = false;

	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof ChatScreen) {
				ScreenKeyboardEvents.beforeKeyPress(screen).register((s, event) -> {
					if (event.isEscape() || event.isConfirmation()) closedByUser = true;
				});
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Screen screen = client.gui.screen();

			if (screen instanceof ChatScreen chat) {
				draft = ((ChatScreenAccessor) chat).getInput().getValue();
				closedByUser = false;
				return;
			}

			if (closedByUser || screen instanceof TitleScreen
			|| screen instanceof JoinMultiplayerScreen) {
				draft = "";
				closedByUser = false;
				return;
			}

			if (screen == null && !draft.isEmpty()
			&& client.level != null && client.player != null) {
				client.gui.setScreen(new ChatScreen(draft, false));
			}
		});
	}
}