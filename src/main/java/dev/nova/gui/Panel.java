package dev.nova.gui;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.setting.BlockListSetting;
import dev.nova.setting.BoolSetting;
import dev.nova.setting.ModeSetting;
import dev.nova.setting.NumberSetting;
import dev.nova.setting.Setting;
import dev.nova.util.Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.List;
import java.util.Locale;

/** ClickGUI'dagi bitta kategoriya paneli. */
public class Panel {
    public static final int WIDTH = 120;
    private static final int HEAD = 18;
    private static final int ROW = 16;
    private static final int SROW = 14;

    private final Category category;
    private final List<Module> modules;
    private int x;
    private int y;
    private boolean collapsed;
    private boolean dragging;
    private int dragOffX;
    private int dragOffY;
    private NumberSetting sliding;

    public Panel(Category category, int x, int y) {
        this.category = category;
        this.modules = ModuleManager.byCategory(category);
        this.x = x;
        this.y = y;
    }

    public int height() {
        return totalHeight();
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    private int totalHeight() {
        int h = HEAD;
        if (collapsed) return h;
        for (Module m : modules) {
            h += ROW;
            if (m.guiExpanded) h += SROW * m.getSettings().size();
        }
        return h;
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public void render(DrawContext ctx, TextRenderer tr, int mx, int my) {
        // glow
        ctx.fill(x - 1, y - 1, x + WIDTH + 1, y + totalHeight() + 1, Colors.GLOW);
        // header
        ctx.fill(x, y, x + WIDTH, y + HEAD, Colors.HEADER);
        ctx.fill(x, y + HEAD - 1, x + WIDTH, y + HEAD, Colors.ACCENT);
        ctx.drawTextWithShadow(tr, category.label, x + 6, y + 5, Colors.ACCENT_LIGHT);
        ctx.drawTextWithShadow(tr, collapsed ? "+" : "-", x + WIDTH - 10, y + 5, Colors.TEXT_DIM);
        if (collapsed) return;

        int cy = y + HEAD;
        for (Module m : modules) {
            boolean hover = inside(mx, my, x, cy, WIDTH, ROW);
            int bg = m.isEnabled() ? Colors.ACCENT_DARK : (hover ? Colors.ROW_HOVER : Colors.ROW);
            ctx.fill(x, cy, x + WIDTH, cy + ROW, bg);
            if (m.isEnabled()) ctx.fill(x, cy, x + 2, cy + ROW, Colors.ACCENT);
            ctx.drawTextWithShadow(tr, m.getName(), x + 7, cy + 4,
                    m.isEnabled() ? Colors.WHITE : Colors.TEXT_DIM);
            if (!m.getSettings().isEmpty()) {
                ctx.drawTextWithShadow(tr, m.guiExpanded ? "v" : ">", x + WIDTH - 10, cy + 4, Colors.TEXT_DIM);
            }
            cy += ROW;

            if (m.guiExpanded) {
                for (Setting s : m.getSettings()) {
                    renderSetting(ctx, tr, s, cy);
                    cy += SROW;
                }
            }
        }
    }

    private void renderSetting(DrawContext ctx, TextRenderer tr, Setting s, int cy) {
        ctx.fill(x, cy, x + WIDTH, cy + SROW, Colors.SETTING_BG);
        if (s instanceof BoolSetting b) {
            ctx.drawTextWithShadow(tr, b.getName(), x + 9, cy + 3, Colors.TEXT_DIM);
            int bx = x + WIDTH - 16;
            ctx.fill(bx, cy + 3, bx + 8, cy + 11, b.get() ? Colors.ACCENT : 0xFF2A1550);
        } else if (s instanceof NumberSetting n) {
            int sx = x + 4;
            int sw = WIDTH - 8;
            ctx.fill(sx, cy + SROW - 3, sx + sw, cy + SROW - 1, 0xFF2A1550);
            ctx.fill(sx, cy + SROW - 3, sx + (int) (sw * n.ratio()), cy + SROW - 1, Colors.ACCENT);
            String text = n.getName() + ": " + String.format(Locale.ROOT, "%.1f", n.get());
            ctx.drawTextWithShadow(tr, text, x + 9, cy + 1, Colors.TEXT_DIM);
        } else if (s instanceof ModeSetting mo) {
            ctx.drawTextWithShadow(tr, mo.getName() + ": " + mo.get(), x + 9, cy + 3, Colors.TEXT_DIM);
        } else if (s instanceof BlockListSetting bl) {
            ctx.drawTextWithShadow(tr, bl.getName() + " (" + bl.size() + ")", x + 9, cy + 3, Colors.ACCENT_LIGHT);
        }
    }

    public boolean mouseClicked(double dmx, double dmy, int button) {
        int mx = (int) dmx;
        int my = (int) dmy;

        if (inside(mx, my, x, y, WIDTH, HEAD)) {
            if (button == 0) {
                dragging = true;
                dragOffX = mx - x;
                dragOffY = my - y;
            } else if (button == 1) {
                collapsed = !collapsed;
            }
            return true;
        }
        if (collapsed) return false;

        int cy = y + HEAD;
        for (Module m : modules) {
            if (inside(mx, my, x, cy, WIDTH, ROW)) {
                if (button == 0) m.toggle();
                else if (button == 1 && !m.getSettings().isEmpty()) m.guiExpanded = !m.guiExpanded;
                return true;
            }
            cy += ROW;
            if (m.guiExpanded) {
                for (Setting s : m.getSettings()) {
                    if (inside(mx, my, x, cy, WIDTH, SROW)) {
                        clickSetting(s, mx, button);
                        return true;
                    }
                    cy += SROW;
                }
            }
        }
        return false;
    }

    private void clickSetting(Setting s, int mx, int button) {
        if (button != 0) return;
        if (s instanceof BoolSetting b) {
            b.toggle();
        } else if (s instanceof ModeSetting mo) {
            mo.cycle();
        } else if (s instanceof NumberSetting n) {
            sliding = n;
            updateSlider(mx);
        } else if (s instanceof BlockListSetting bl) {
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.setScreen(new BlockSelectorScreen(bl, mc.currentScreen));
        }
    }

    private void updateSlider(int mx) {
        if (sliding == null) return;
        sliding.setFromRatio((mx - (x + 4)) / (double) (WIDTH - 8));
    }

    public void mouseDragged(double dmx, double dmy) {
        if (dragging) {
            x = (int) dmx - dragOffX;
            y = (int) dmy - dragOffY;
        }
        updateSlider((int) dmx);
    }

    public void mouseReleased() {
        dragging = false;
        sliding = null;
    }
}
