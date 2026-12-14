package dev.nova.module.impl;

import dev.nova.NovaClient;
import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.util.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Watermark extends Module {
    public Watermark() {
        super("Watermark", "Yuqori chapdagi logo", Category.HUD);
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        String text = NovaClient.NAME;
        int w = mc.textRenderer.getWidth(text);
        ctx.fill(4, 4, 4 + w + 10, 16, Colors.PANEL);
        ctx.fill(4, 4, 6, 16, Colors.ACCENT);
        ctx.drawTextWithShadow(mc.textRenderer, text, 10, 6, Colors.ACCENT_LIGHT);
    }
}
