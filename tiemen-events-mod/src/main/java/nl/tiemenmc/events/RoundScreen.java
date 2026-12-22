package nl.tiemenmc.events;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class RoundScreen extends BaseScreen {
    private int page = 0;
    private String shown = "";

    public RoundScreen() { super("RONDE"); }

    private String state() {
        return EventManager.round + " " + EventManager.collecting + " " + EventManager.pairs.size();
    }

    @Override
    protected void init() {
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
                String label = (user.equals(p[2]) ? "§a✔ " : "") + EventManager.ign(user);
                button(label, x + side * 152, 72 + i * 22, 148, () -> {
                    p[2] = user;
                    rebuildWidgets();
                });
            }
        }

        boolean done = EventManager.alive.size() < 2;
        if (!done) {
            if (EventManager.game.type == Game.Type.DUEL) {
                button("Volgende ronde", x, bottom, 148, EventManager::finishPairs);
            } else if (EventManager.collecting) {
                button("Stop ronde nu", x, bottom, 148, EventManager::resolve);
            } else {
                button("§aStart ronde", x, bottom, 148, () -> {
                    EventManager.go();
                    rebuildWidgets();
                });
            }
            if (pages > 1) button("Pagina " + (page + 1) + "/" + pages, x, bottom - 22, 300, () -> {
                page++;
                rebuildWidgets();
            });
        }
        button("Event stoppen", x + 152, bottom, 148, () -> {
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
        text(g, EventManager.game.title + " - ronde " + EventManager.round, 28, 0xFFFFDD55);
        text(g, EventManager.status, 58, 0xFF55FF55);
        if (EventManager.alive.size() < 2) return;
        text(g, EventManager.game.rules, 40, 0xFFFFFFFF);
        if (!EventManager.collecting) return;
        long now = System.currentTimeMillis();
        String q = EventManager.question;
        if (EventManager.game.type == Game.Type.REACTION) {
            q = now >= EventManager.signalAt ? "NU!" : "Wacht...";
        }
        String time = (EventManager.roundEnd - now) / 1000 + "s";
        text(g, q.isEmpty() ? time : q + "   (" + time + ")", height - 66, 0xFF55FFFF);
    }
}
