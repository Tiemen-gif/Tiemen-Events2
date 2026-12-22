package nl.tiemenmc.events;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Items;

public class RoundScreen extends BaseScreen {
    private int page = 0;
    private String shown = "";

    public RoundScreen() { super("LIVE ROUND"); }

    private String state() {
        return EventManager.round + " " + EventManager.collecting + " " + EventManager.pairs.size();
    }

    @Override
    protected void build() {
        shown = state();
        int x = width / 2 - 150, bottom = height - 32;
        int perPage = Math.max(1, (height - 130) / 22);
        int pages = Math.max(1, (EventManager.pairs.size() + perPage - 1) / perPage);
        page %= pages;

        for (int i = 0; i < perPage; i++) {
            int index = page * perPage + i;
            if (index >= EventManager.pairs.size()) break;
            String[] p = EventManager.pairs.get(index);
            for (int side = 0; side < 2; side++) {
                String user = p[side];
                String label = (user.equals(p[2]) ? "✔ " : "") + EventManager.ign(user);
                button(label, x + side * 152, 72 + i * 22, 148,
                        user.equals(p[2]) ? GREEN : side == 0 ? BLUE : PINK, Items.PLAYER_HEAD, () -> {
                    p[2] = user;
                    rebuildWidgets();
                });
            }
        }

        boolean done = EventManager.alive.size() < 2;
        if (!done) {
            if (EventManager.game.type == Game.Type.DUEL) {
                button("Next round", x, bottom, 148, GREEN, Items.ARROW, EventManager::finishPairs);
            } else if (EventManager.collecting) {
                button("End round now", x, bottom, 148, ORANGE, Items.CLOCK, EventManager::resolve);
            } else {
                button("Start round", x, bottom, 148, GREEN, Items.EMERALD, () -> {
                    EventManager.go();
                    rebuildWidgets();
                });
            }
            if (pages > 1) button("Page " + (page + 1) + "/" + pages, x, bottom - 22, 300, PURPLE, null, () -> {
                page++;
                rebuildWidgets();
            });
        }
        button("Stop event", x + 152, bottom, 148, RED, null, () -> {
            EventManager.stop();
            minecraft.gui.setScreen(new MenuScreen());
        });
    }

    @Override
    public void tick() {
        if (!state().equals(shown)) rebuildWidgets();
    }

    @Override
    protected void content(GuiGraphicsExtractor g) {
        text(g, EventManager.game.title + " - Round " + EventManager.round, 40, 0xFFFFDD55);
        text(g, EventManager.status, 62, 0xFF55FF55);
        if (EventManager.alive.size() < 2) {
            bigIcon(g, Items.CAKE, width / 2 - 32, 84, 4f);
            return;
        }
        bigIcon(g, EventManager.game.icon, width / 2 - 154, 40, 1.5f);
        text(g, EventManager.game.rules, 51, 0xFFFFFFFF);
        if (!EventManager.collecting) return;
        long now = System.currentTimeMillis();
        String q = EventManager.question;
        if (EventManager.game.type == Game.Type.REACTION) {
            q = now >= EventManager.signalAt ? "NOW!" : "Wait...";
        }
        String time = (EventManager.roundEnd - now) / 1000 + "s";
        text(g, q.isEmpty() ? time : q + "   (" + time + ")", height - 66, 0xFF55FFFF);
    }
}
