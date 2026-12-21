package com.aeroshide.rose_bush.client.widget;

import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

//? if >=26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
//?} elif >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
*///?} elif >=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
*///?} elif >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
*///?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

public final class RoseIconButton extends Button {
    //? if >=1.21.11 {
    private final Identifier texture;
    //?} else {
    /*private final ResourceLocation texture;
    *///?}
    private final Component tooltipLabel;

    //? if >=1.21.11 {
    public RoseIconButton(Identifier texture, int x, int y, Component tooltipLabel, OnPress onPress) {
    //?} else {
    /*public RoseIconButton(ResourceLocation texture, int x, int y, Component tooltipLabel, OnPress onPress) {
    *///?}
        //? if >=1.19.3 {
        super(x, y, 20, 20, GuiCompatAbstraction.literal(""), onPress, DEFAULT_NARRATION);
        //?} elif >=1.16 {
        /*super(x, y, 20, 20, GuiCompatAbstraction.literal(""), onPress);
        *///?} else {
        /*super(x, y, 20, 20, "", onPress);
        *///?}
        this.texture = texture;
        this.tooltipLabel = tooltipLabel;
    }

    //? if >=26.4 {
    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        this.extractDefaultSprite(graphics);
        GuiCompatAbstraction.blitTexture(graphics, this.texture, this.getX() + 2, this.getY() + 2, 16, 16);
        if (this.isHovered()) {
            GuiCompatAbstraction.drawCenteredText(graphics, Minecraft.getInstance().font, this.tooltipLabel, this.getX() + this.getWidth() / 2, this.getY() - 12, 0xFFFFFF);
        }
    }
    //?} elif >=26.1 {
    /*@Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.extractDefaultSprite(graphics);
        GuiCompatAbstraction.blitTexture(graphics, this.texture, this.getX() + 2, this.getY() + 2, 16, 16);
        if (this.isMouseOver(mouseX, mouseY)) {
            GuiCompatAbstraction.drawCenteredText(graphics, Minecraft.getInstance().font, this.tooltipLabel, this.getX() + this.getWidth() / 2, this.getY() - 12, 0xFFFFFF);
        }
    }
    *///?} elif >=1.21.11 {
    /*@Override
    protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderDefaultSprite(graphics);
        GuiCompatAbstraction.blitTexture(graphics, this.texture, this.getX() + 2, this.getY() + 2, 16, 16);
        if (this.isMouseOver(mouseX, mouseY)) {
            GuiCompatAbstraction.drawCenteredText(graphics, Minecraft.getInstance().font, this.tooltipLabel, this.getX() + this.getWidth() / 2, this.getY() - 12, 0xFFFFFF);
        }
    }
    *///?} elif >=1.20.3 {
    /*@Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.renderWidget(graphics, mouseX, mouseY, delta);
        GuiCompatAbstraction.blitTexture(graphics, this.texture, this.getX() + 2, this.getY() + 2, 16, 16);
        if (this.isMouseOver(mouseX, mouseY)) {
            GuiCompatAbstraction.drawCenteredText(graphics, Minecraft.getInstance().font, this.tooltipLabel, this.getX() + this.getWidth() / 2, this.getY() - 12, 0xFFFFFF);
        }
    }
    *///?} elif >=1.20 {
    /*@Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.renderWidget(graphics, mouseX, mouseY, delta);
        GuiCompatAbstraction.blitTexture(graphics, this.texture, this.getX() + 2, this.getY() + 2, 16, 16);
        if (this.isMouseOver(mouseX, mouseY)) {
            GuiCompatAbstraction.drawCenteredText(graphics, Minecraft.getInstance().font, this.tooltipLabel, this.getX() + this.getWidth() / 2, this.getY() - 12, 0xFFFFFF);
        }
    }
    *///?} elif >=1.19.4 {
    /*@Override
    public void renderWidget(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        super.renderWidget(poseStack, mouseX, mouseY, delta);
        int bx = GuiCompatAbstraction.getWidgetX(this);
        int by = GuiCompatAbstraction.getWidgetY(this);
        GuiCompatAbstraction.blitTexture(poseStack, this.texture, bx + 2, by + 2, 16, 16);
        if (this.isMouseOver(mouseX, mouseY)) {
            GuiCompatAbstraction.drawCenteredText(poseStack, Minecraft.getInstance().font, this.tooltipLabel, bx + this.getWidth() / 2, by - 12, 0xFFFFFF);
        }
    }
    *///?} elif >=1.16 {
    /*@Override
    public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        super.renderButton(poseStack, mouseX, mouseY, delta);
        int bx = GuiCompatAbstraction.getWidgetX(this);
        int by = GuiCompatAbstraction.getWidgetY(this);
        GuiCompatAbstraction.blitTexture(poseStack, this.texture, bx + 2, by + 2, 16, 16);
        if (this.isMouseOver(mouseX, mouseY)) {
            GuiCompatAbstraction.drawCenteredText(poseStack, Minecraft.getInstance().font, this.tooltipLabel, bx + this.getWidth() / 2, by - 12, 0xFFFFFF);
        }
    }
    *///?} else {
    /*@Override
    public void renderButton(int mouseX, int mouseY, float delta) {
        super.renderButton(mouseX, mouseY, delta);
        GuiCompatAbstraction.blitTexture(this.texture, this.x + 2, this.y + 2, 16, 16);
        if (this.isMouseOver(mouseX, mouseY)) {
            GuiCompatAbstraction.drawCenteredText(Minecraft.getInstance().font, this.tooltipLabel, this.x + this.width / 2, this.y - 12, 0xFFFFFF);
        }
    }
    *///?}
}
