package com.aeroshide.rose_bush.client.toast;

import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

//? if >=1.21.2 {
import net.minecraft.client.gui.components.toasts.ToastManager;
//?}
//? if >=1.20 {
import net.minecraft.util.FormattedCharSequence;
import java.util.List;
//?}

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
//?} elif >=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
*///?} elif >=1.21.2 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.resources.ResourceLocation;
*///?} elif >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.toasts.ToastComponent;
*///?} else {
/*import net.minecraft.client.gui.components.toasts.ToastComponent;
*///?}

public final class ConfigErrorToast implements Toast {
    //? if >=1.21.11 {
    private static final Identifier TEXTURE = GuiCompatAbstraction.vanillaId("toast/advancement");
    //?} elif >=1.20.2 {
    /*private static final ResourceLocation TEXTURE = GuiCompatAbstraction.vanillaId("toast/advancement");
    *///?}

    private final Component title;
    private final Component description;
    private Screen firstScreen;
    private boolean fadeOut;

    public ConfigErrorToast(Component title, Component description) {
        this.title = title;
        this.description = description;
    }

    //? if >=1.21.2 {
    @Override
    public Visibility getWantedVisibility() {
        return this.fadeOut ? Visibility.HIDE : Visibility.SHOW;
    }

    @Override
    public void update(ToastManager manager, long time) {
        Minecraft mc = Minecraft.getInstance();
        Screen current = GuiCompatAbstraction.getCurrentScreen(mc);
        if (this.firstScreen == null) {
            this.firstScreen = current;
        } else if (this.firstScreen != current || time > 5000L) {
            this.fadeOut = true;
        }
    }
    //?}

    //? if >=26.1 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, Font font, long time) {
        List<FormattedCharSequence> lines = font.split(this.description, this.width() - 14);
        int h = Math.max(this.height(), 22 + lines.size() * 10);
        GuiCompatAbstraction.blitSprite(graphics, TEXTURE, 0, 0, this.width(), h);
        GuiCompatAbstraction.drawShadowText(graphics, font, this.title, 7, 7, 0xFFFF55);
        int y = 18;
        for (FormattedCharSequence line : lines) {
            GuiCompatAbstraction.drawSeqText(graphics, font, line, 7, y, 0xFFFFFF);
            y += 10;
        }
    }
    //?} elif >=1.21.2 {
    /*@Override
    public void render(GuiGraphics graphics, Font font, long time) {
        List<FormattedCharSequence> lines = font.split(this.description, this.width() - 14);
        int h = Math.max(this.height(), 22 + lines.size() * 10);
        GuiCompatAbstraction.blitSprite(graphics, TEXTURE, 0, 0, this.width(), h);
        GuiCompatAbstraction.drawShadowText(graphics, font, this.title, 7, 7, 0xFFFF55);
        int y = 18;
        for (FormattedCharSequence line : lines) {
            GuiCompatAbstraction.drawSeqText(graphics, font, line, 7, y, 0xFFFFFF);
            y += 10;
        }
    }
    *///?} elif >=1.20 {
    /*@Override
    public Visibility render(GuiGraphics graphics, ToastComponent manager, long time) {
        Minecraft mc = manager.getMinecraft();
        if (this.firstScreen == null) {
            this.firstScreen = mc.screen;
        } else if (this.firstScreen != mc.screen || time > 5000L) {
            this.fadeOut = true;
        }
        Font font = mc.font;
        List<FormattedCharSequence> lines = font.split(this.description, this.width() - 14);
        //? if >=1.20.2 {
        GuiCompatAbstraction.blitSprite(graphics, TEXTURE, 0, 0, this.width(), Math.max(this.height(), 22 + lines.size() * 10));
        //?} else {
        graphics.blit(TEXTURE, 0, 0, 0, 0, this.width(), this.height());
        //?}
        GuiCompatAbstraction.drawShadowText(graphics, font, this.title, 7, 7, 0xFFFF55);
        int y = 18;
        for (FormattedCharSequence line : lines) {
            GuiCompatAbstraction.drawSeqText(graphics, font, line, 7, y, 0xFFFFFF);
            y += 10;
        }
        return this.fadeOut ? Visibility.HIDE : Visibility.SHOW;
    }
    *///?} elif >=1.16 {
    /*@Override
    public Visibility render(PoseStack poseStack, ToastComponent manager, long time) {
        Minecraft mc = manager.getMinecraft();
        if (this.firstScreen == null) {
            this.firstScreen = mc.screen;
        } else if (this.firstScreen != mc.screen || time > 5000L) {
            this.fadeOut = true;
        }
        GuiCompatAbstraction.fillRect(poseStack, 0, 0, 160, 32, 0xEE1A1A1A);
        GuiCompatAbstraction.drawShadowText(poseStack, mc.font, this.title, 7, 7, 0xFFFF55);
        GuiCompatAbstraction.drawText(poseStack, mc.font, this.description, 7, 18, 0xFFFFFF);
        return this.fadeOut ? Visibility.HIDE : Visibility.SHOW;
    }
    *///?} else {
    /*@Override
    public Visibility render(ToastComponent manager, long time) {
        Minecraft mc = manager.getMinecraft();
        if (this.firstScreen == null) {
            this.firstScreen = mc.screen;
        } else if (this.firstScreen != mc.screen || time > 5000L) {
            this.fadeOut = true;
        }
        GuiCompatAbstraction.fillRect(0, 0, 160, 32, 0xEE1A1A1A);
        GuiCompatAbstraction.drawShadowText(mc.font, this.title, 7, 7, 0xFFFF55);
        GuiCompatAbstraction.drawText(mc.font, this.description, 7, 18, 0xFFFFFF);
        return this.fadeOut ? Visibility.HIDE : Visibility.SHOW;
    }
    *///?}
}
