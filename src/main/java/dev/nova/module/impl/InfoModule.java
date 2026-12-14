package dev.nova.module.impl;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.MinecraftClient;

import java.util.function.Function;

/** Chap yuqoridagi ma'lumot ro'yxatiga bitta qator qo'shadigan HUD moduli. */
public class InfoModule extends Module {
    private final Function<MinecraftClient, String> text;

    public InfoModule(String name, String description, Function<MinecraftClient, String> text) {
        super(name, description, Category.HUD);
        this.text = text;
    }

    public String line(MinecraftClient mc) {
        return text.apply(mc);
    }
}
