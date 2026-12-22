package nl.tiemenmc.events;

import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class ConfirmScreen extends BaseScreen {
    private final boolean delayed;

    public ConfirmScreen(boolean delayed) {
        super("BEVESTIGEN");
        this.delayed = delayed;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        button("§aConfirm", x, 110, 96, () -> {
            if (delayed) {
                EventManager.startAt = System.currentTimeMillis() + EventManager.delayMinutes * 60_000L;
                EventManager.open = true; // mensen kunnen joinen tot de start
                minecraft.gui.setScreen(new MenuScreen());
            } else if (EventManager.entries.size() >= 2) {
                EventManager.start();
            } else {
                TiemenEvents.say("Minimaal 2 spelers nodig.");
            }
        });
        button("§eReroll", x + 102, 110, 96, () -> {
            Game[] all = Game.values();
            int step = 1 + new Random().nextInt(all.length - 1);
            EventManager.game = all[(EventManager.game.ordinal() + step) % all.length];
        });
        button("§cTerug", x + 204, 110, 96, () -> minecraft.gui.setScreen(new MenuScreen()));
    }

    @Override
    protected void content(GuiGraphicsExtractor g) {
        text(g, EventManager.game.title, 45, 0xFFFFDD55);
        text(g, EventManager.game.rules, 62, 0xFFFFFFFF);
        text(g, "Spelers: " + EventManager.entries.size(), 79, 0xFFAAAAAA);
        if (delayed) text(g, "Start over " + EventManager.delayMinutes + " min", 93, 0xFFAAAAAA);
    }
}
