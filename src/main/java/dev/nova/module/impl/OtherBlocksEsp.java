package dev.nova.module.impl;

import dev.nova.setting.ModeSetting;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.registry.Registries;

/** Boshqa bloklar ESP: tayyor guruhlardan birini tanlaysiz. */
public class OtherBlocksEsp extends BlockScanEsp {
    private final ModeSetting group = add(new ModeSetting("Group",
            "All Ores", "Ancient Debris", "Chests", "Spawners"));

    public OtherBlocksEsp() {
        super("Other Blocks ESP", "Tayyor guruhlar: ruda, sandiq, spawner...");
    }

    @Override
    protected boolean matches(BlockState state) {
        Block b = state.getBlock();
        return switch (group.get()) {
            case "All Ores" -> Registries.BLOCK.getId(b).getPath().endsWith("_ore");
            case "Ancient Debris" -> b == Blocks.ANCIENT_DEBRIS;
            case "Chests" -> b instanceof ChestBlock || b instanceof EnderChestBlock || b instanceof BarrelBlock;
            default -> b == Blocks.SPAWNER;
        };
    }

    @Override
    protected int color(BlockState state) {
        return switch (group.get()) {
            case "Ancient Debris" -> 0xFFFFA23D;
            case "Chests" -> 0xFFFFE23D;
            case "Spawners" -> 0xFFFF3B6B;
            default -> 0xFFD34DFF;
        };
    }
}
