package dev.nova.module;

import dev.nova.module.impl.ArmorHud;
import dev.nova.module.impl.AutoEat;
import dev.nova.module.impl.AutoElytra;
import dev.nova.module.impl.BedrockEsp;
import dev.nova.module.impl.BlockEsp;
import dev.nova.module.impl.DiamondEsp;
import dev.nova.module.impl.EntityEsp;
import dev.nova.module.impl.InfoModule;
import dev.nova.module.impl.Keystrokes;
import dev.nova.module.impl.OtherBlocksEsp;
import dev.nova.module.impl.ToggleSprint;
import dev.nova.module.impl.VehicleEsp;
import dev.nova.module.impl.Watermark;
import dev.nova.module.impl.Zoom;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    private ModuleManager() {
    }

    public static void init() {
        if (!MODULES.isEmpty()) return;

        // ESP
        register(new BlockEsp());
        register(new BedrockEsp());
        register(new DiamondEsp());
        register(new OtherBlocksEsp());
        register(new EntityEsp());
        register(new VehicleEsp());

        // AUTO (faqat singleplayer)
        register(new AutoEat());
        register(new AutoElytra());

        // HUD
        Module watermark = register(new Watermark());
        Module fps = register(new InfoModule("FPS", "FPS ko'rsatkichi",
                mc -> "FPS: " + mc.getCurrentFps()));
        Module coords = register(new InfoModule("Coordinates", "X Y Z koordinatalar",
                mc -> String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                        mc.player.getX(), mc.player.getY(), mc.player.getZ())));
        register(new InfoModule("Direction", "Qaysi tomonga qarayotganingiz",
                mc -> {
                    String d = mc.player.getHorizontalFacing().asString();
                    return "Yo'nalish: " + Character.toUpperCase(d.charAt(0)) + d.substring(1);
                }));
        register(new InfoModule("Ping", "Ping (ms)", mc -> {
            if (mc.getNetworkHandler() == null) return "Ping: -";
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return "Ping: " + (entry == null ? "-" : entry.getLatency() + " ms");
        }));
        register(new InfoModule("Clock", "Hozirgi vaqt", mc -> "Vaqt: " + LocalTime.now().format(CLOCK)));
        Module keys = register(new Keystrokes());
        register(new ArmorHud());

        // Movement
        register(new ToggleSprint());
        register(new Zoom());

        watermark.setEnabled(true);
        fps.setEnabled(true);
        coords.setEnabled(true);
        keys.setEnabled(true);
    }

    private static <T extends Module> T register(T module) {
        MODULES.add(module);
        return module;
    }

    public static List<Module> all() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> byCategory(Category category) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) {
            if (m.getCategory() == category) out.add(m);
        }
        return out;
    }

    public static <T extends Module> T get(Class<T> type) {
        for (Module m : MODULES) {
            if (type.isInstance(m)) return type.cast(m);
        }
        return null;
    }

    public static void tick(MinecraftClient mc) {
        for (Module m : MODULES) {
            if (m.isEnabled()) m.onTick(mc);
        }
    }

    public static void renderWorld(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        for (Module m : MODULES) {
            if (m.isEnabled()) m.onWorldRender(ctx, mc);
        }
    }

    /**
     * Render vositalari (ESP) faqat o'zingizning singleplayer dunyongizda ishlaydi:
     * serverga ulanganda yoki LAN'ga ochilganda o'chiq turadi.
     */
    public static boolean isPrivateWorld(MinecraftClient mc) {
        if (!mc.isInSingleplayer()) return false;
        var server = mc.getServer();
        return server != null && !server.isRemote();
    }
}
