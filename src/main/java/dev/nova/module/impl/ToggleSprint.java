package dev.nova.module.impl;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class ToggleSprint extends Module {
    public ToggleSprint() {
        super("Toggle Sprint", "Oldinga yurganda avtomatik yugurish (oddiy o'yin mexanikasi)", Category.MOVEMENT);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        boolean canSprint = mc.options.forwardKey.isPressed()
                && !p.isSneaking()
                && !p.isUsingItem()
                && !p.horizontalCollision
                && (p.getHungerManager().getFoodLevel() > 6 || p.getAbilities().allowFlying);
        if (canSprint) {
            p.setSprinting(true);
        }
    }
}
