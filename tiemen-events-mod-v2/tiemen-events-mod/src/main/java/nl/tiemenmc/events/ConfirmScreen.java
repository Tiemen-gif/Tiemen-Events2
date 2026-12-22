package nl.tiemenmc.events;

import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Items;

public class ConfirmScreen extends BaseScreen {
    private final boolean delayed;

    public ConfirmScreen(boolean delayed) {
        super("CONFIRM");
        this.delayed = delayed;
    }

    @Override
    protected void build() {
        int x = width / 2 - 150;
        button("Confirm", x, 124, 96, GREEN, Items.EMERALD, () -> {
            if (delayed) {
                EventManager.startAt = System.currentTimeMillis() + EventManager.delayMinutes * 60_000L;
                EventManager.open = true;
                minecraft.gui.setScreen(new MenuScreen());
            } else if (EventManager.entries.size() >= 2) {
                EventManager.start();
            } else {
                TiemenEvents.say("You need at least 2 players.");
            }
        });
        button("Reroll", x + 102, 124, 96, ORANGE, Items.ENDER_PEARL, () -> {
            Game[] all = Game.values();
            int step = 1 + new Random().nextInt(all.length - 1);
            EventManager.game = all[(EventManager.game.ordinal() + step) % all.length];
            rebuildWidgets();
        });
        button("Back", x + 204, 124, 96, RED, null, () -> minecraft.gui.setScreen(new MenuScreen()));
    }

    @Override
    protected void content(GuiGraphicsExtractor g) {
        bigIcon(g, EventManager.game.icon, width / 2 - 16, 40, 2f);
        text(g, "§l" + EventManager.game.title, 78, 0xFFFFDD55);
        text(g, EventManager.game.rules, 92, 0xFFFFFFFF);
        text(g, "Players: " + EventManager.entries.size(), 106, 0xFFAAAAAA);
        if (delayed) text(g, "Starts in " + EventManager.delayMinutes + " min", 150, 0xFFAAAAAA);
    }
}
