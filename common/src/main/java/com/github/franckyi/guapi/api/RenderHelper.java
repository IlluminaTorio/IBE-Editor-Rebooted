package com.github.franckyi.guapi.api;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public final class RenderHelper {
    private static Minecraft mc() {
        return Minecraft.getInstance();
    }

    private static Font font() {
        return mc().font;
    }

    public static int getFontHeight() {
        return font().lineHeight;
    }

    public static int getFontWidth(Component text) {
        return font().width(text);
    }

    public static void drawString(GuiGraphicsExtractor guiGraphics, Component text, float x, float y, int color, boolean shadow) {
        guiGraphics.text(font(), text, (int) x, (int) y, color | 0xff000000, shadow);
    }

    public static void fillRectangle(GuiGraphicsExtractor guiGraphics, int x0, int y0, int x1, int y1, int color) {
        guiGraphics.fill(x0, y0, x1, y1, color);
    }

    public static void drawVLine(GuiGraphicsExtractor guiGraphics, int x, int y0, int y1, int color) {
        fillRectangle(guiGraphics, x, y0, x + 1, y1, color);
    }

    public static void drawHLine(GuiGraphicsExtractor guiGraphics, int y, int x0, int x1, int color) {
        fillRectangle(guiGraphics, x0, y, x1, y + 1, color);
    }

    public static void drawRectangle(GuiGraphicsExtractor guiGraphics, int x0, int y0, int x1, int y1, int color) {
        drawHLine(guiGraphics, y0, x0, x1 - 1, color);
        drawVLine(guiGraphics, x1 - 1, y0, y1 - 1, color);
        drawHLine(guiGraphics, y1 - 1, x1, x0 + 1, color);
        drawVLine(guiGraphics, x0, y1, y0 + 1, color);
    }

    public static void drawTexture(GuiGraphicsExtractor guiGraphics, Identifier id, int x, int y, int width, int height, int imageX, int imageY, int imageWidth, int imageHeight) {
        guiGraphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, id, x, y, imageX, imageY, width, height, imageWidth, imageHeight);
    }

    public static void drawSprite(GuiGraphicsExtractor guiGraphics, TextureAtlasSprite sprite, int x, int y, int imageWidth, int imageHeight) {
        guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, sprite, x, y, imageWidth, imageHeight);
    }

    public static void drawTooltip(GuiGraphicsExtractor guiGraphics, List<Component> text, int x, int y) {
        guiGraphics.setComponentTooltipForNextFrame(font(), text, x, y);
    }

    public static void drawTooltip(GuiGraphicsExtractor guiGraphics, ItemStack itemStack, int x, int y) {
        guiGraphics.setTooltipForNextFrame(font(), itemStack, x, y);
    }

    public static void drawItem(GuiGraphicsExtractor guiGraphics, ItemStack itemStack, int x, int y) {
        guiGraphics.fakeItem(itemStack, x, y);
    }

    public static void drawItemDecorations(GuiGraphicsExtractor guiGraphics, ItemStack itemStack, int x, int y) {
        guiGraphics.itemDecorations(font(), itemStack, x, y);
    }
}
