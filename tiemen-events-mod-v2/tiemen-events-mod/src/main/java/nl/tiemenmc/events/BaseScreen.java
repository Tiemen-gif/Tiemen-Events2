package nl.tiemenmc.events;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public abstract class BaseScreen extends Screen {
    protected static final int PURPLE = 0xFF9146FF, GREEN = 0xFF1FA85A, RED = 0xFFD63B55,
            ORANGE = 0xFFE8871E, BLUE = 0xFF2D7FF9, PINK = 0xFFD9469A, GRAY = 0xFF4A4560;

    private record Btn(int x, int y, int w, String label, int color, Item icon, Runnable action) {
        boolean over(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + 20; }
    }

    private final List<Btn> buttons = new ArrayList<>();

    protected BaseScreen(String title) { super(Component.literal(title)); }

    @Override
    protected final void init() {
        buttons.clear();
        build();
    }

    protected abstract void build();
    protected abstract void content(GuiGraphicsExtractor g);

    protected void button(String label, int x, int y, int w, int color, Item icon, Runnable action) {
        buttons.add(new Btn(x, y, w, label, color, icon, action));
    }

    protected void text(GuiGraphicsExtractor g, String s, int y, int color) {
        g.centeredText(font, s, width / 2, y, color);
    }

    protected void bigIcon(GuiGraphicsExtractor g, Item item, int x, int y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.item(new ItemStack(item), 0, 0);
        g.pose().popMatrix();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int left = width / 2 - 162, right = width / 2 + 162;
        g.fill(left - 2, 4, right + 2, height - 4, PURPLE);                      // rand
        g.fillGradient(left, 6, right, height - 6, 0xF52A1650, 0xF50B1026);      // achtergrond
        g.fillGradient(left, 6, right, 34, 0xFF9146FF, 0xFF5B2BB5);              // titelbalk
        text(g, "§l" + getTitle().getString(), 16, 0xFFFFFFFF);
        bigIcon(g, Items.NETHER_STAR, left + 8, 10, 1.25f);
        bigIcon(g, Items.DIAMOND, right - 28, 10, 1.25f);
        content(g);
        for (Btn b : buttons) {
            boolean hover = b.over(mouseX, mouseY);
            g.fill(b.x - 1, b.y - 1, b.x + b.w + 1, b.y + 21, hover ? 0xFFFFFFFF : 0xFF000000);
            g.fill(b.x, b.y, b.x + b.w, b.y + 20, b.color);
            g.fill(b.x, b.y, b.x + b.w, b.y + 2, 0x55FFFFFF);
            g.fill(b.x, b.y + 17, b.x + b.w, b.y + 20, 0x44000000);
            g.centeredText(font, b.label, b.x + b.w / 2, b.y + 6, 0xFFFFFFFF);
            if (b.icon != null) g.item(new ItemStack(b.icon), b.x + 3, b.y + 2);
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Btn b : List.copyOf(buttons)) {
                if (b.over(event.x(), event.y())) {
                    b.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
