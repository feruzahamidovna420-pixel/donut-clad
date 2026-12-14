package dev.nova.module.impl;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Qo'ldagi ovqatni och qolganda yeydi. Faqat singleplayer. */
public class AutoEat extends Module {
    private final NumberSetting threshold = add(new NumberSetting("Hunger <=", 1, 19, 1, 14));
    private boolean eating;

    public AutoEat() {
        super("Auto Eat", "Qo'ldagi ovqatni avtomatik yeydi (faqat singleplayer)", Category.AUTO);
    }

    @Override
    protected void onDisable() {
        stopEating(MinecraftClient.getInstance());
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        if (!ModuleManager.isPrivateWorld(mc)) {
            stopEating(mc);
            return;
        }
        boolean hungry = p.getHungerManager().getFoodLevel() <= threshold.getInt();
        boolean holdingFood = p.getMainHandStack().isFood();
        if (mc.currentScreen == null && holdingFood && (hungry || (eating && p.getHungerManager().getFoodLevel() < 20 && p.isUsingItem()))) {
            mc.options.useKey.setPressed(true);
            eating = true;
        } else {
            stopEating(mc);
        }
    }

    private void stopEating(MinecraftClient mc) {
        if (eating && mc != null) {
            mc.options.useKey.setPressed(false);
        }
        eating = false;
    }
}
