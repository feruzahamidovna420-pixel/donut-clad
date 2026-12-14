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
import net.minecraft.entity.mob.StriderEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.CamelEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Transport ESP: minecart, boat, chest boat va minib yuriladigan mob'lar. Yerdagi itemlar kirmaydi. */
public class VehicleEsp extends Module {
    private final BoolSetting minecarts = add(new BoolSetting("Minecart", true));
    private final BoolSetting boats = add(new BoolSetting("Boat", true));
    private final BoolSetting chestBoats = add(new BoolSetting("Chest Boat", true));
    private final BoolSetting rideable = add(new BoolSetting("Other transport", false));
    private final NumberSetting range = add(new NumberSetting("Range", 8, 128, 4, 64));

    public VehicleEsp() {
        super("Vehicle ESP", "Minecart, boat va boshqa transport (faqat singleplayer)", Category.ESP);
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx, MinecraftClient mc) {
        if (!ModuleManager.isPrivateWorld(mc)) return;

        Vec3d cam = ctx.camera().getPos();
        float td = ctx.tickDelta();
        double maxSq = range.get() * range.get();
        LineBatch batch = new LineBatch(ctx.matrixStack().peek().getPositionMatrix());

        for (Entity e : mc.world.getEntities()) {
            int color;
            if (e instanceof ChestBoatEntity) {
                if (!chestBoats.get()) continue;
                color = 0xFFFFE23D;
            } else if (e instanceof BoatEntity) {
                if (!boats.get()) continue;
                color = 0xFF3DE8FF;
            } else if (e instanceof AbstractMinecartEntity) {
                if (!minecarts.get()) continue;
                color = 0xFFFFA23D;
            } else if (e instanceof AbstractHorseEntity || e instanceof PigEntity
                    || e instanceof StriderEntity || e instanceof CamelEntity) {
                if (!rideable.get()) continue;
                color = 0xFF4DFFB0;
            } else {
                continue;
            }
            if (e.squaredDistanceTo(mc.player) > maxSq) continue;

            double dx = MathHelper.lerp(td, e.prevX, e.getX()) - e.getX();
            double dy = MathHelper.lerp(td, e.prevY, e.getY()) - e.getY();
            double dz = MathHelper.lerp(td, e.prevZ, e.getZ()) - e.getZ();
            batch.box(e.getBoundingBox().offset(dx - cam.x, dy - cam.y, dz - cam.z), color);
        }
        batch.draw();
    }
}
