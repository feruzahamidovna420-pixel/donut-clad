package dev.nova.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferBuilder.BuiltBuffer;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;

/** Kamera-nisbiy koordinatalarda chiziqli qutilar chizadi (devor orqasidan ham ko'rinadi). */
public final class LineBatch {
    private final BufferBuilder buffer = Tessellator.getInstance().getBuffer();
    private final Matrix4f matrix;
    private int vertices;

    public LineBatch(Matrix4f matrix) {
        this.matrix = matrix;
        buffer.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
    }

    public void box(Box b, int argb) {
        float a = (argb >> 24 & 0xFF) / 255f;
        float r = (argb >> 16 & 0xFF) / 255f;
        float g = (argb >> 8 & 0xFF) / 255f;
        float bl = (argb & 0xFF) / 255f;

        float x1 = (float) b.minX, y1 = (float) b.minY, z1 = (float) b.minZ;
        float x2 = (float) b.maxX, y2 = (float) b.maxY, z2 = (float) b.maxZ;

        // pastki yuz
        line(x1, y1, z1, x2, y1, z1, r, g, bl, a);
        line(x2, y1, z1, x2, y1, z2, r, g, bl, a);
        line(x2, y1, z2, x1, y1, z2, r, g, bl, a);
        line(x1, y1, z2, x1, y1, z1, r, g, bl, a);
        // yuqori yuz
        line(x1, y2, z1, x2, y2, z1, r, g, bl, a);
        line(x2, y2, z1, x2, y2, z2, r, g, bl, a);
        line(x2, y2, z2, x1, y2, z2, r, g, bl, a);
        line(x1, y2, z2, x1, y2, z1, r, g, bl, a);
        // tik qirralar
        line(x1, y1, z1, x1, y2, z1, r, g, bl, a);
        line(x2, y1, z1, x2, y2, z1, r, g, bl, a);
        line(x2, y1, z2, x2, y2, z2, r, g, bl, a);
        line(x1, y1, z2, x1, y2, z2, r, g, bl, a);
    }

    private void line(float x1, float y1, float z1, float x2, float y2, float z2,
                      float r, float g, float b, float a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a).next();
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a).next();
        vertices += 2;
    }

    public void draw() {
        BuiltBuffer built = buffer.end();
        if (vertices == 0) {
            built.release();
            return;
        }
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.lineWidth(2.0f);
        BufferRenderer.drawWithGlobalProgram(built);
        RenderSystem.lineWidth(1.0f);
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }
}
