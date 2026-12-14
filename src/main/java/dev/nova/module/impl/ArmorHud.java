package dev.nova.module.impl;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class ArmorHud extends Module {
    public ArmorHud() {
        super("Armor HUD", "Zirh holatini o'ng tomonda ko'rsatadi", Category.HUD);
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        int x = mc.getWindow().getScaledWidth() - 24;
        int y = mc.getWindow().getScaledHeight() / 2 - 36;
        // armor ro'yxati: 0 = etik ... 3 = shlem. Tepadan pastga shlemdan boshlaymiz.
        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.player.getInventory().armor.get(i);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x, y);
                ctx.drawItemInSlot(mc.textRenderer, stack, x, y);
            }
            y += 18;
        }
    }
}
