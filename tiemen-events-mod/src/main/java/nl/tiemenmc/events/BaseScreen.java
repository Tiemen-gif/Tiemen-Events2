package nl.tiemenmc.events;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class BaseScreen extends Screen {
    protected BaseScreen(String title) { super(Component.literal(title)); }

    protected Button button(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    protected void text(GuiGraphicsExtractor g, String s, int y, int color) {
        g.centeredText(font, s, width / 2, y, color);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int left = width / 2 - 160;
        g.fill(left, 6, left + 320, height - 6, 0xE0141020);
        g.fill(left, 6, left + 320, 9, 0xFF9146FF); // Twitch paars
        text(g, getTitle().getString(), 16, 0xFFFFFFFF);
        content(g);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    protected abstract void content(GuiGraphicsExtractor g);

    @Override
    public boolean isPauseScreen() { return false; }
}
