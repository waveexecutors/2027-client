package dev.twentyseven.client;

import dev.twentyseven.client.emote.EmoteManager;
import dev.twentyseven.client.emote.EmoteWheelScreen;
import dev.twentyseven.client.music.MusicPlayerScreen;
import dev.twentyseven.client.module.ModuleRegistry;
import dev.twentyseven.client.ui.ClientMainMenuScreen;
import dev.twentyseven.client.ui.ClickGuiScreen;
import dev.twentyseven.client.ui.HudOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class TwentySevenClient implements ClientModInitializer {
    public static final String MOD_ID = "twentyseven";
    private static KeyBinding openGuiKey, emoteKey, musicKey;

    @Override public void onInitializeClient() {
        ClientSettings.load();
        ModuleRegistry.registerDefaults();
        HudOverlay.register();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openGuiKey = register("key.twentyseven.open_gui", GLFW.GLFW_KEY_RIGHT_SHIFT, category);
        emoteKey = register("key.twentyseven.emotes", GLFW.GLFW_KEY_G, category);
        musicKey = register("key.twentyseven.music", GLFW.GLFW_KEY_N, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen instanceof TitleScreen) client.setScreen(new ClientMainMenuScreen());
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen instanceof ClickGuiScreen) client.setScreen(null);
                else client.setScreen(new ClickGuiScreen());
            }
            while (emoteKey.wasPressed()) {
                if (client.currentScreen instanceof EmoteWheelScreen) client.currentScreen.close();
                else client.setScreen(new EmoteWheelScreen(client.currentScreen));
            }
            while (musicKey.wasPressed()) {
                if (client.currentScreen instanceof MusicPlayerScreen) client.currentScreen.close();
                else client.setScreen(new MusicPlayerScreen(client.currentScreen));
            }
            ModuleRegistry.tick(client);
            EmoteManager.tick(client);
        });
    }

    private static KeyBinding register(String key, int code, KeyBinding.Category category) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(key, InputUtil.Type.KEYSYM, code, category));
    }
}
