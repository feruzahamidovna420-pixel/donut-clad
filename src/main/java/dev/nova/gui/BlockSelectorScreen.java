package dev.nova.gui;

import dev.nova.setting.BlockListSetting;
import dev.nova.util.Colors;
import net.minecraft.block.Block;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Minecraftdagi barcha bloklardan istalganini tanlash oynasi (qidiruv + scroll). */
public class BlockSelectorScreen extends Screen {
    private static final int ROW_H = 20;
    private static final int LIST_W = 280;

    private final BlockListSetting setting;
    private final Screen parent;
    private final List<Block> all = new ArrayList<>();
    private final List<Block> filtered = new ArrayList<>();
    private TextFieldWidget search;
    private int scroll;

    public BlockSelectorScreen(BlockListSetting setting, Screen parent) {
        super(Text.literal("Block Selector"));
        this.setting = setting;
        this.parent = parent;
        for (Block b : Registries.BLOCK) {
            String path = Registries.BLOCK.getId(b).getPath();
            if (!path.endsWith("air")) all.add(b);
        }
        all.sort((a, b) -> Registries.BLOCK.getId(a).getPath().compareTo(Registries.BLOCK.getId(b).getPath()));
    }

    private int listX() {
        return (width - LIST_W) / 2;
    }

    private int listTop() {
        return 46;
    }

    private int listBottom() {
        return height - 30;
    }

    private int visibleRows() {
        return Math.max(1, (listBottom() - listTop()) / ROW_H);
    }

    @Override
    protected void init() {
        search = new TextFieldWidget(textRenderer, listX(), 20, LIST_W, 18, Text.literal("Qidiruv"));
        search.setSuggestion("Blok nomini qidiring...");
        search.setChangedListener(s -> {
            search.setSuggestion(s.isEmpty() ? "Blok nomini qidiring..." : null);
            refilter();
        });
        addDrawableChild(search);
        setInitialFocus(search);
        refilter();
    }

    private void refilter() {
        String q = search == null ? "" : search.getText().toLowerCase(Locale.ROOT).trim();
        filtered.clear();
        for (Block b : all) {
            String id = Registries.BLOCK.getId(b).getPath();
            if (q.isEmpty() || id.contains(q) || b.getName().getString().toLowerCase(Locale.ROOT).contains(q)) {
                filtered.add(b);
            }
        }
        scroll = 0;
    }

    private void clampScroll() {
        int max = Math.max(0, filtered.size() - visibleRows());
        scroll = Math.max(0, Math.min(max, scroll));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xCC110022, 0xEE2A0A4A);
        ctx.drawCenteredTextWithShadow(textRenderer, "Block Selector", width / 2, 6, Colors.ACCENT_LIGHT);

        clampScroll();
        int x = listX();
        int y = listTop();
        ctx.fill(x - 1, y - 1, x + LIST_W + 1, listBottom() + 1, Colors.GLOW);
        ctx.fill(x, y, x + LIST_W, listBottom(), Colors.SETTING_BG);

        int rows = visibleRows();
        for (int i = 0; i < rows && scroll + i < filtered.size(); i++) {
            Block b = filtered.get(scroll + i);
            int ry = y + i * ROW_H;
            boolean selected = setting.contains(b);
            boolean hover = mouseX >= x && mouseX < x + LIST_W && mouseY >= ry && mouseY < ry + ROW_H;
            ctx.fill(x, ry, x + LIST_W, ry + ROW_H, selected ? Colors.ACCENT_DARK : (hover ? Colors.ROW_HOVER : Colors.ROW));
            if (selected) ctx.fill(x, ry, x + 2, ry + ROW_H, Colors.ACCENT);

            ItemStack icon = new ItemStack(b.asItem());
            if (!icon.isEmpty()) ctx.drawItem(icon, x + 4, ry + 2);
            ctx.drawTextWithShadow(textRenderer, b.getName().getString(), x + 26, ry + 6,
                    selected ? Colors.WHITE : Colors.TEXT_DIM);
        }

        String info = "Tanlangan: " + setting.size() + "  |  Chap klik: tanlash/bekor qilish  |  ESC: orqaga";
        ctx.drawCenteredTextWithShadow(textRenderer, info, width / 2, height - 22, Colors.ACCENT_LIGHT);

        // Tozalash tugmasi
        int bx = width / 2 - 40;
        int by = height - 12;
        boolean overClear = mouseX >= bx && mouseX < bx + 80 && mouseY >= by - 1 && mouseY < by + 10;
        ctx.fill(bx, by - 1, bx + 80, by + 10, overClear ? Colors.ACCENT_DARK : Colors.HEADER);
        ctx.drawCenteredTextWithShadow(textRenderer, "Tozalash", width / 2, by + 1, Colors.WHITE);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        int mx = (int) mouseX;
        int my = (int) mouseY;

        int bx = width / 2 - 40;
        int by = height - 12;
        if (mx >= bx && mx < bx + 80 && my >= by - 1 && my < by + 10) {
            setting.clear();
            return true;
        }

        if (button == 0 && mx >= listX() && mx < listX() + LIST_W && my >= listTop() && my < listBottom()) {
            int idx = scroll + (my - listTop()) / ROW_H;
            if (idx >= 0 && idx < filtered.size()) {
                setting.toggle(filtered.get(idx));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll -= (int) Math.signum(amount) * 3;
        clampScroll();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
