package nl.tiemenmc.events;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;

public class MenuScreen extends BaseScreen {
    private boolean waitingForKey = false;

    public MenuScreen() { super("TIEMEN EVENTS"); }

    @Override
    protected void init() {
        int x = width / 2 - 150, y = 52;
        button(EventManager.open ? "Entries sluiten" : "Entries openen", x, y, 148, () -> {
            EventManager.open = !EventManager.open;
            rebuildWidgets();
        });
        button("Lijst leegmaken", x + 152, y, 148, EventManager.entries::clear);

        button("<", x, y + 26, 24, () -> cycle(-1));
        button(EventManager.game.title, x + 28, y + 26, 244, () -> cycle(1));
        button(">", x + 276, y + 26, 24, () -> cycle(1));

        button("- 1 min", x, y + 52, 70, () -> delay(-1));
        button("+ 1 min", x + 230, y + 52, 70, () -> delay(1));

        button("Start nu", x, y + 78, 148, () -> minecraft.gui.setScreen(new ConfirmScreen(false)));
        button("Start over " + EventManager.delayMinutes + " min", x + 152, y + 78, 148,
                () -> minecraft.gui.setScreen(new ConfirmScreen(true)));

        String key = waitingForKey ? "Druk nu op een toets..."
                : "Keybind: " + TiemenEvents.menuKey.getTranslatedKeyMessage().getString();
        button(key, x, y + 108, 300, () -> {
            waitingForKey = true;
            rebuildWidgets();
        });
        if (EventManager.startAt > 0) {
            button("Geplande start annuleren", x, y + 134, 300, () -> {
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
        text(g, TwitchChat.connected ? "Twitch verbonden: TiemenMC" : "Twitch verbinden...", 28,
                TwitchChat.connected ? 0xFF55FF55 : 0xFFFF5555);
        text(g, "Spelers: " + EventManager.entries.size()
                + (EventManager.open ? "  (typ !join <naam>)" : "  (gesloten)"), 40, 0xFFFFDD55);
        if (EventManager.startAt > 0) {
            long s = Math.max(0, (EventManager.startAt - System.currentTimeMillis()) / 1000);
            text(g, "Start over " + s / 60 + ":" + String.format("%02d", s % 60), 110, 0xFFFFFFFF);
        }
    }
}
