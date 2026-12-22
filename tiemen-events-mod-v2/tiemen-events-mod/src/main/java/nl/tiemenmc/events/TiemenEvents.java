package nl.tiemenmc.events;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class TiemenEvents implements ClientModInitializer {
    public static final String CHANNEL = "tiemenmc";
    public static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("tiemen_events", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.tiemen_events.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) openCurrent();
            EventManager.tick();
        });
        new TwitchChat(CHANNEL).start();
    }

    public static void openCurrent() {
        Minecraft.getInstance().gui.setScreen(
                EventManager.running() ? new RoundScreen() : new MenuScreen());
    }

    public static void say(String text) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            client.player.sendSystemMessage(Component.literal("§d[Events] §f" + text));
        }
    }
}
