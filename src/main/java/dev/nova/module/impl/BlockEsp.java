package dev.nova.module.impl;

import dev.nova.setting.BlockListSetting;
import net.minecraft.block.BlockState;

/** Block ESP: Block Selector orqali tanlangan istalgan bloklarni belgilaydi. */
public class BlockEsp extends BlockScanEsp {
    private final BlockListSetting selector = add(new BlockListSetting("Block Selector"));

    public BlockEsp() {
        super("Block ESP", "Tanlagan bloklaringizni belgilaydi");
    }

    @Override
    protected boolean ready() {
        return !selector.isEmpty();
    }

    @Override
    protected boolean matches(BlockState state) {
        return selector.contains(state.getBlock());
    }

    @Override
    protected int color(BlockState state) {
        return 0xFFD34DFF;
    }
}
