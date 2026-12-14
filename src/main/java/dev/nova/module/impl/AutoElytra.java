package dev.nova.module.impl;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.Vec3d;

/** Havoda elytra'ni o'zi ochadi; uchish paytida Shift bosilsa pastga tushiradi. Faqat singleplayer. */
public class AutoElytra extends Module {
    public AutoElytra() {
        super("Auto Elytra", "Uchishni davom ettiradi, Shift bilan tushadi (faqat singleplayer)", Category.AUTO);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || !ModuleManager.isPrivateWorld(mc)) return;

        if (p.isFallFlying()) {
            if (p.isSneaking()) {
                Vec3d v = p.getVelocity();
                p.setVelocity(v.x, v.y - 0.1, v.z);
            }
            return;
        }
        if (!p.isOnGround() && !p.isSneaking() && !p.hasVehicle()
                && p.getVelocity().y < 0 && p.checkFallFlying()) {
            p.networkHandler.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
        }
    }
}
