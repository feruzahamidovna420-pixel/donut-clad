package dev.nova.module.impl;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.util.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;

public class Keystrokes extends Module {
    private static final int SIZE = 18;
    private static final int GAP = 2;

    public Keystrokes() {
        super("Keystrokes", "WASD va Space tugmalari holati", Category.HUD);
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        GameOptions o = mc.options;
        int step = SIZE + GAP;
        int x = 8;
        int y = mc.getWindow().getScaledHeight() - (step * 3 + 8);

        key(ctx, mc, o.forwardKey, "W", x + step, y);
        key(ctx, mc, o.leftKey, "A", x, y + step);
        key(ctx, mc, o.backKey, "S", x + step, y + step);
        key(ctx, mc, o.rightKey, "D", x + step * 2, y + step);

        // Space: uch katak kengligida
        boolean jump = o.jumpKey.isPressed();
        int sw = step * 3 - GAP;
        ctx.fill(x, y + step * 2, x + sw, y + step * 2 + 10, jump ? Colors.ACCENT_ALPHA : Colors.PANEL);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, "-", x + sw / 2, y + step * 2 + 1, Colors.WHITE);
    }

    private void key(DrawContext ctx, MinecraftClient mc, KeyBinding binding, String label, int x, int y) {
        boolean down = binding.isPressed();
        ctx.fill(x, y, x + SIZE, y + SIZE, down ? Colors.ACCENT_ALPHA : Colors.PANEL);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, label, x + SIZE / 2, y + 5,
                down ? Colors.WHITE : Colors.TEXT_DIM);
    }
}
