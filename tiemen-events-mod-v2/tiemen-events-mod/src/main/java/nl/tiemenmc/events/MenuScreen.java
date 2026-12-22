package nl.tiemenmc.events;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Items;
import net.minecraft.client.input.KeyEvent;

public class MenuScreen extends BaseScreen {
    private boolean waitingForKey = false;

    public MenuScreen() { super("TIEMEN EVENTS"); }

    @Override
    protected void build() {
        int x = width / 2 - 150, y = 62;
        button(EventManager.open ? "Close entries" : "Open entries", x, y, 148,
                EventManager.open ? RED : GREEN, Items.PLAYER_HEAD, () -> {
            EventManager.open = !EventManager.open;
            rebuildWidgets();
        });
        button("Clear list", x + 152, y, 148, GRAY, Items.BONE, EventManager.entries::clear);

        button("<", x, y + 24, 24, PURPLE, null, () -> cycle(-1));
        button(EventManager.game.title, x + 28, y + 24, 244, PINK, EventManager.game.icon, () -> cycle(1));
        button(">", x + 276, y + 24, 24, PURPLE, null, () -> cycle(1));

        button("- 1 min", x, y + 48, 70, GRAY, null, () -> delay(-1));
        button("+ 1 min", x + 230, y + 48, 70, GRAY, null, () -> delay(1));

        button("Start now", x, y + 72, 148, GREEN, Items.EMERALD,
                () -> minecraft.gui.setScreen(new ConfirmScreen(false)));
        button("Start in " + EventManager.delayMinutes + " min", x + 152, y + 72, 148, ORANGE, Items.CLOCK,
                () -> minecraft.gui.setScreen(new ConfirmScreen(true)));

        String key = waitingForKey ? "Press a key..."
                : "Keybind: " + TiemenEvents.menuKey.getTranslatedKeyMessage().getString();
        button(key, x, y + 96, 300, BLUE, Items.COMPASS, () -> {
            waitingForKey = true;
            rebuildWidgets();
        });
        if (EventManager.startAt > 0) {
            button("Cancel scheduled start", x, y + 120, 300, RED, null, () -> {
                EventManager.startAt = 0;
                rebuildWidgets();
            });
        }
    }

    private void cycle(int step) {
        Game[] all = Game.values();
        EventManager.game = all[Math.floorMod(EventManager.game.ordinal() + step, all.length)];
        rebuildWidgets();
    }

    private void delay(int step) {
        EventManager.delayMinutes = Math.max(1, Math.min(60, EventManager.delayMinutes + step));
        rebuildWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!waitingForKey) return super.keyPressed(event);
        if (!event.isEscape()) {
            TiemenEvents.menuKey.setKey(InputConstants.getKey(event));
            KeyMapping.resetMapping();
            minecraft.options.save();
        }
        waitingForKey = false;
        rebuildWidgets();
        return true;
    }

    @Override
    protected void content(GuiGraphicsExtractor g) {
        text(g, TwitchChat.connected ? "● Twitch connected: TiemenMC" : "Connecting to Twitch...", 38,
                TwitchChat.connected ? 0xFF55FF55 : 0xFFFF5555);
        text(g, "Players: " + EventManager.entries.size()
                + (EventManager.open ? "  (type !join <name>)" : "  (closed)"), 50, 0xFFFFDD55);
        if (EventManager.startAt > 0) {
            long s = Math.max(0, (EventManager.startAt - System.currentTimeMillis()) / 1000);
            text(g, "Starting in " + s / 60 + ":" + String.format("%02d", s % 60), 116, 0xFFFFFFFF);
        }
    }
}
