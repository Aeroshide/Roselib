package com.aeroshide.rose_bush.client.widget;

import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} elif >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} elif >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}

public final class RoseTextWidget {
    private final Font font;
    private final Component text;
    private final Component tooltip;
    public int x;
    public int y;

    public RoseTextWidget(Font font, Component text, Component tooltip) {
        this.font = font;
        this.text = text;
        this.tooltip = tooltip;
    }

    public int getWidth() {
        //? if >=1.16 {
        return this.font.width(this.text);
        //?} else {
        /*return this.font.width(this.text.getColoredString());
        *///?}
    }

    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= this.x && mouseX <= this.x + this.getWidth()
                && mouseY >= this.y && mouseY <= this.y + this.font.lineHeight;
    }

    public Component getTooltip() {
        return this.tooltip;
    }

    //? if >=26.1 {
    public void renderText(GuiGraphicsExtractor graphics) {
        GuiCompatAbstraction.drawText(graphics, this.font, this.text, this.x, this.y, 0xFFFFFF);
    }
    //?} elif >=1.20 {
    /*public void renderText(GuiGraphics graphics) {
        GuiCompatAbstraction.drawText(graphics, this.font, this.text, this.x, this.y, 0xFFFFFF);
    }
    *///?} elif >=1.16 {
    /*public void renderText(PoseStack poseStack) {
        GuiCompatAbstraction.drawText(poseStack, this.font, this.text, this.x, this.y, 0xFFFFFF);
    }
    *///?} else {
    /*public void renderText() {
        GuiCompatAbstraction.drawText(this.font, this.text, this.x, this.y, 0xFFFFFF);
    }
    *///?}
}
