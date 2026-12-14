package dev.nova.module.impl;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.setting.NumberSetting;
import dev.nova.util.LineBatch;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Atrofdagi bloklarni skanerlab, qutilar bilan belgilaydigan ESP moduli uchun asos.
 * Faqat shaxsiy singleplayer dunyoda ishlaydi.
 */
public abstract class BlockScanEsp extends Module {
    private static final int MAX_FOUND = 512;
    private static final int SCAN_INTERVAL = 20;

    private record Hit(BlockPos pos, int color) {
    }

    protected final NumberSetting radius = add(new NumberSetting("Radius", 8, 32, 1, 16));
    private final List<Hit> found = new ArrayList<>();
    private int timer;

    protected BlockScanEsp(String name, String description) {
        super(name, description + " (faqat singleplayer)", Category.ESP);
    }

    protected abstract boolean matches(BlockState state);

    protected abstract int color(BlockState state);

    /** Skanerlashga tayyormi (masalan, hech narsa tanlanmagan bo'lsa false). */
    protected boolean ready() {
        return true;
    }

    @Override
    protected void onDisable() {
        found.clear();
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!ModuleManager.isPrivateWorld(mc) || !ready()) {
            found.clear();
            return;
        }
        if (++timer < SCAN_INTERVAL) return;
        timer = 0;
        scan(mc);
    }

    private void scan(MinecraftClient mc) {
        found.clear();
        int r = radius.getInt();
        BlockPos center = mc.player.getBlockPos();
        int minY = Math.max(mc.world.getBottomY(), center.getY() - r);
        int maxY = Math.min(mc.world.getTopY() - 1, center.getY() + r);
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int x = center.getX() - r; x <= center.getX() + r; x++) {
            for (int z = center.getZ() - r; z <= center.getZ() + r; z++) {
                for (int y = minY; y <= maxY; y++) {
                    pos.set(x, y, z);
                    BlockState state = mc.world.getBlockState(pos);
                    if (!state.isAir() && matches(state)) {
                        found.add(new Hit(pos.toImmutable(), color(state)));
                        if (found.size() >= MAX_FOUND) return;
                    }
                }
            }
        }
    }

    @Override
    public void onWorldRender(WorldRenderContext ctx, MinecraftClient mc) {
        if (found.isEmpty() || !ModuleManager.isPrivateWorld(mc)) return;

        Vec3d cam = ctx.camera().getPos();
        LineBatch batch = new LineBatch(ctx.matrixStack().peek().getPositionMatrix());
        for (Hit h : found) {
            batch.box(new Box(h.pos()).offset(-cam.x, -cam.y, -cam.z), h.color());
        }
        batch.draw();
    }
}
