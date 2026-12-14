package dev.nova.module.impl;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public class BedrockEsp extends BlockScanEsp {
    public BedrockEsp() {
        super("Bedrock ESP", "Bedrock bloklarini belgilaydi");
    }

    @Override
    protected boolean matches(BlockState state) {
        return state.isOf(Blocks.BEDROCK);
    }

    @Override
    protected int color(BlockState state) {
        return 0xFFB0B0C8;
    }
}
