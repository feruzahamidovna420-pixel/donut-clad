package dev.nova.gui;

import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.module.impl.InfoModule;
import dev.nova.module.impl.Watermark;
import dev.nova.util.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public final class HudOverlay {
    private HudOverlay() {
    }

    public static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;

        List<String> lines = new ArrayList<>();
        for (Module m : ModuleManager.all()) {
            if (!m.isEnabled()) continue;
            m.onHud(ctx, mc);
            if (m instanceof InfoModule info) {
                lines.add(info.line(mc));
            }
        }
        if (lines.isEmpty()) return;

        Watermark wm = ModuleManager.get(Watermark.class);
        int y = (wm != null && wm.isEnabled()) ? 20 : 4;
        int width = 0;
        for (String s : lines) {
            width = Math.max(width, mc.textRenderer.getWidth(s));
        }
        int height = lines.size() * 11 + 3;
        ctx.fill(4, y, 4 + width + 10, y + height, Colors.PANEL);
        ctx.fill(4, y, 6, y + height, Colors.ACCENT);

        int ty = y + 3;
        for (String s : lines) {
            ctx.drawTextWithShadow(mc.textRenderer, s, 10, ty, Colors.WHITE);
            ty += 11;
        }
    }
}
