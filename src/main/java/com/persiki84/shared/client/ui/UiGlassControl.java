package com.persiki84.shared.client.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = "battlecraft", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class UiGlassControl {
    private static final ResourceLocation SHADER = ResourceLocation.fromNamespaceAndPath("battlecraft", "ui_glass_control");
    private static ShaderInstance program;

    private UiGlassControl() {}

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), SHADER, DefaultVertexFormat.POSITION_TEX),
                shader -> program = shader);
    }

    public static boolean active() {
        return program != null && UiGlassStyle.polished();
    }

    public static void toggle(GuiGraphics graphics, float x, float y, float width, float height, float travel,
                              float pressure, float focus, int color, float alpha) {
        draw(graphics, x, y, width, height, 12.0f, 0.0f, travel, pressure, focus, color, alpha,
                0.0f, 0.0f, 0.0f, 0.0f);
    }

    public static void slider(GuiGraphics graphics, float x, float y, float width, float height, float travel,
                              float pressure, float focus, int color, float alpha) {
        draw(graphics, x, y, width, height, 19.0f, 1.0f, travel, pressure, focus, color, alpha,
                0.0f, 0.0f, 0.0f, 0.0f);
    }

    public static void island(GuiGraphics graphics, float x, float y, float width, float height, float radius,
                              float opened, float focus, float alpha, float dx, float dy, float halfWidth, float r) {
        float pad = 24.0f + Math.max(0.0f, Math.max(Math.abs(dx) + halfWidth - width / 2.0f,
                Math.abs(dy) + r - height / 2.0f));
        draw(graphics, x, y, width, height, pad, 2.0f, radius, opened, focus, UiTheme.BLACK, alpha,
                dx, dy, halfWidth, r);
    }

    private static void draw(GuiGraphics graphics, float x, float y, float width, float height, float pad,
                             float kind, float value, float pressure, float focus, int color, float alpha,
                             float dx, float dy, float halfWidth, float r) {
        if (program == null || width <= 0.0f || height <= 0.0f || alpha <= 0.004f) return;
        graphics.flush();
        program.safeGetUniform("Bounds").set(width / 2.0f + pad, height / 2.0f + pad, width / 2.0f, height / 2.0f);
        program.safeGetUniform("Switch").set(UiGlassStyle.switchSquircle(), UiGlassStyle.switchLens());
        program.safeGetUniform("Satellite").set(dx, dy, halfWidth, r);
        program.safeGetUniform("State").set(kind, value, pressure, focus);
        program.safeGetUniform("Tint").set(((color >>> 16) & 255) / 255.0f, ((color >>> 8) & 255) / 255.0f,
                (color & 255) / 255.0f, alpha);
        UiRender.standardBlend();
        RenderSystem.disableCull();
        try {
            RenderSystem.setShader(() -> program);
            quad(graphics.pose().last().pose(), x - pad, y - pad, width + pad * 2.0f, height + pad * 2.0f);
        } finally {
            RenderSystem.enableCull();
            UiRender.standardBlend();
        }
    }

    private static void quad(Matrix4f matrix, float x, float y, float width, float height) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.vertex(matrix, x, y + height, 0.0f).uv(0.0f, 1.0f).endVertex();
        builder.vertex(matrix, x + width, y + height, 0.0f).uv(1.0f, 1.0f).endVertex();
        builder.vertex(matrix, x + width, y, 0.0f).uv(1.0f, 0.0f).endVertex();
        builder.vertex(matrix, x, y, 0.0f).uv(0.0f, 0.0f).endVertex();
        Tesselator.getInstance().end();
    }
}
