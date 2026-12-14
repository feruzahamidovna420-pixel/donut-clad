package dev.nova.module.impl;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public class DiamondEsp extends BlockScanEsp {
    public DiamondEsp() {
        super("Diamond ESP", "Olmos rudasini belgilaydi");
    }

    @Override
    protected boolean matches(BlockState state) {
        return state.isOf(Blocks.DIAMOND_ORE) || state.isOf(Blocks.DEEPSLATE_DIAMOND_ORE);
    }

    @Override
    protected int color(BlockState state) {
        return 0xFF3DE8FF;
    }
}
