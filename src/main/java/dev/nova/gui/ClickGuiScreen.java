package dev.nova.gui;

import dev.nova.NovaClient;
import dev.nova.config.ConfigManager;
import dev.nova.module.Category;
import dev.nova.util.Colors;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    /** Panel joylashuvi GUI qayta ochilganda saqlanib qoladi. */
    private static final List<Panel> PANELS = new ArrayList<>();

    private static boolean placed;

    public ClickGuiScreen() {
        super(Text.literal(NovaClient.NAME));
        if (PANELS.isEmpty()) {
            for (Category c : Category.values()) {
                PANELS.add(new Panel(c, 0, 0));
            }
        }
    }

    @Override
    protected void init() {
        if (placed) return;
        placed = true;
        // Panellarni ekran kengligiga qarab qatorlab joylaymiz.
        int x = 8;
        int y = 8;
        int rowHeight = 0;
        for (Panel p : PANELS) {
            if (x + Panel.WIDTH > width - 8 && x > 8) {
                x = 8;
                y += rowHeight + 10;
                rowHeight = 0;
            }
            p.setPosition(x, y);
            rowHeight = Math.max(rowHeight, p.height());
            x += Panel.WIDTH + 8;
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0x99110022, 0xCC2A0A4A);
        for (Panel p : PANELS) {
            p.render(ctx, textRenderer, mouseX, mouseY);
        }
        String hint = NovaClient.NAME + "  |  Chap klik: yoqish/o'chirish  |  O'ng klik: sozlamalar  |  F12 / ESC: yopish";
        ctx.drawCenteredTextWithShadow(textRenderer, hint, width / 2, height - 14, Colors.ACCENT_LIGHT);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // yuqoridagi (oxirgi chizilgan) panel birinchi tekshiriladi
        for (int i = PANELS.size() - 1; i >= 0; i--) {
            if (PANELS.get(i).mouseClicked(mouseX, mouseY, button)) return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (button == 0) {
            for (Panel p : PANELS) p.mouseDragged(mouseX, mouseY);
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Panel p : PANELS) p.mouseReleased();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_F12) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        ConfigManager.save();
        super.removed();
    }
}
