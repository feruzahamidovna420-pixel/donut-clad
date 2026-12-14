package dev.nova.module.impl;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.setting.BoolSetting;
import dev.nova.setting.NumberSetting;
import dev.nova.util.LineBatch;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class EntityEsp extends Module {
    private final BoolSetting hostile = add(new BoolSetting("Hostile mobs", true));
    private final BoolSetting passive = add(new BoolSetting("Passive mobs", true));
    private final NumberSetting range = add(new NumberSetting("Range", 8, 128, 4, 48));

    public EntityEsp() {
        super("Entity ESP", "Mob qutilari (faqat singleplayer)", Category.ESP);
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx, MinecraftClient mc) {
        if (!ModuleManager.isPrivateWorld(mc)) return;

        Vec3d cam = ctx.camera().getPos();
        float td = ctx.tickDelta();
        double maxSq = range.get() * range.get();
        LineBatch batch = new LineBatch(ctx.matrixStack().peek().getPositionMatrix());

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity) || e == mc.player || e.isInvisible()) continue;
            boolean isHostile = e instanceof Monster;
            if (isHostile ? !hostile.get() : !passive.get()) continue;
            if (e.squaredDistanceTo(mc.player) > maxSq) continue;

            double dx = MathHelper.lerp(td, e.prevX, e.getX()) - e.getX();
            double dy = MathHelper.lerp(td, e.prevY, e.getY()) - e.getY();
            double dz = MathHelper.lerp(td, e.prevZ, e.getZ()) - e.getZ();
            Box box = e.getBoundingBox().offset(dx - cam.x, dy - cam.y, dz - cam.z);
            batch.box(box, isHostile ? 0xFFFF3B6B : 0xFF4DFFB0);
        }
        batch.draw();
    }
}
