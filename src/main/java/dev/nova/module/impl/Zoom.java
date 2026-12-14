package dev.nova.module.impl;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.setting.NumberSetting;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Zoom extends Module {
    private final KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.novaclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.novaclient"));
    private final NumberSetting factor = add(new NumberSetting("Zoom", 1.5, 10.0, 0.5, 4.0));

    public Zoom() {
        super("Zoom", "C tugmasini bosib turganda yaqinlashtiradi", Category.MOVEMENT);
    }

    /** FOV bo'luvchisi: zoom faol bo'lmasa 1. */
    public double divisor() {
        return isEnabled() && key.isPressed() ? factor.get() : 1.0;
    }
}
