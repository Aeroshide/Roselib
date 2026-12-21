package com.aeroshide.rose_bush.client;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.core.LogManager;
import com.aeroshide.rose_bush.core.option.AbstractOptionImpl;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

//? if >=1.16.2 {
import net.minecraft.util.FormattedCharSequence;
//?} elif =1.16.1 {
/*import net.minecraft.network.chat.FormattedText;
*///?}

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.function.Consumer;

//? if >=26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
//?} elif >=26.3 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
*///?} elif >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
*///?} elif >=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
*///?} elif >=1.21.6 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} elif >=1.21.2 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} elif >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} elif >=1.19 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} elif >=1.17 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} elif >=1.16 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} elif >=1.15 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} else {
/*import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?}

public final class GuiCompatAbstraction {


    private GuiCompatAbstraction() {
    }

    public static void setScreen(Minecraft mc, Screen screen) {
        if (mc == null) {
            return;
        }
        //? if >=26.2 {
        if (mc.gui != null) {
            mc.gui.setScreen(screen);
        }
        //?} else {
        /*mc.setScreen(screen);
        *///?}
    }

    public static Screen getCurrentScreen(Minecraft mc) {
        if (mc == null) {
            return null;
        }
        //? if >=26.2 {
        return mc.gui != null ? mc.gui.screen() : null;
        //?} else {
        /*return mc.screen;
        *///?}
    }

    public static boolean hasLoadingOverlay(Minecraft mc) {
        if (mc == null) {
            return true;
        }
        //? if >=26.2 {
        return mc.gui == null || mc.gui.overlay() != null;
        //?} else {
        /*return mc.getOverlay() != null;
        *///?}
    }

    public static void addToast(Minecraft mc, Toast toast) {
        if (mc == null || toast == null) {
            return;
        }
        //? if >=26.2 {
        if (mc.gui != null && mc.gui.toastManager() != null) {
            mc.gui.toastManager().addToast(toast);
        }
        //?} elif >=1.21.2 {
        /*mc.getToastManager().addToast(toast);
        *///?} else {
        /*mc.getToasts().addToast(toast);
        *///?}
    }

    public static void playClickSound(Minecraft mc) {
        if (mc != null) {
            //? if >=26.4 {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
            //?} else {
            /*mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            *///?}
        }
    }

    public static void openUrl(String url) {
        if (url == null || url.isEmpty()) {
            return;
        }
        try {
            //? if >=26.3 {
            URI uri = new URI(url);
            String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ENGLISH);
            if (os.contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", uri.toString()).start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", uri.toString()).start();
            } else {
                new ProcessBuilder("xdg-open", uri.toString()).start();
            }
            //?} elif >=1.20.5 {
            /*Util.getPlatform().openUri(new URI(url));
            *///?} else {
            /*Util.getPlatform().openUri(url);
            *///?}
        } catch (Exception e) {
            LogManager.LOGGER.warn("Failed to open URL {}: {}", url, e.getMessage());
        }
    }

    //? if >=1.21.11 {
    public static Identifier id(String namespace, String path) {
        return Identifier.tryParse(namespace + ":" + path);
    }

    public static Identifier vanillaId(String path) {
        return Identifier.tryParse("minecraft:" + path);
    }
    //?} elif >=1.20.5 {
    /*public static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.tryParse(namespace + ":" + path);
    }

    public static ResourceLocation vanillaId(String path) {
        return ResourceLocation.tryParse("minecraft:" + path);
    }
    *///?} else {
    /*public static ResourceLocation id(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    public static ResourceLocation vanillaId(String path) {
        return new ResourceLocation("minecraft", path);
    }
    *///?}

    public static Component literal(String text) {
        String safe = text != null ? text : "";
        //? if >=1.19 {
        return Component.literal(safe);
        //?} else {
        /*return new TextComponent(safe);
        *///?}
    }

    public static Component translatable(String key, Object... args) {
        //? if >=1.19 {
        return Component.translatable(key, args);
        //?} else {
        /*return new TranslatableComponent(key, args);
        *///?}
    }

    public static Component doneComponent() {
        //? if >=1.16 {
        return CommonComponents.GUI_DONE;
        //?} else {
        /*return translatable("gui.done");
        *///?}
    }

    public static Component onOffComponent(boolean value) {
        //? if >=1.16 {
        return value ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
        //?} else {
        /*return translatable(value ? "options.on" : "options.off");
        *///?}
    }

    public static boolean hasTranslation(String key) {
        if (key == null) {
            return false;
        }
        //? if >=1.16 {
        return Language.getInstance().has(key);
        //?} else {
        /*return net.minecraft.client.resources.language.I18n.exists(key);
        *///?}
    }

    public static Component optionName(RoseOption<?> option) {
        String key = option.getNameKey();
        if (hasTranslation(key)) {
            return translatable(key);
        }
        return literal(option.getId());
    }

    public static Component optionDescription(RoseOption<?> option) {
        String key = option.getDescriptionKey();
        if (hasTranslation(key)) {
            return translatable(key);
        }
        return null;
    }

    public static Component optionValueText(RoseOption<?> option) {
        if (option instanceof AbstractOptionImpl<?> && ((AbstractOptionImpl<?>) option).hasCustomValueFormatter()) {
            String formatted = option.formatValue();
            return hasTranslation(formatted) ? translatable(formatted) : literal(formatted);
        }
        Object raw = option.get();
        String baseKey = option.getNameKey() + ".value";
        if (raw != null) {
            String specificKey = baseKey + "." + raw.toString();
            if (hasTranslation(specificKey)) {
                return translatable(specificKey);
            }
        }
        if (hasTranslation(baseKey)) {
            return translatable(baseKey, raw);
        }
        if (raw instanceof Boolean) {
            return onOffComponent(Boolean.TRUE.equals(raw));
        }
        return literal(raw != null ? raw.toString() : "");
    }

    public static Button createButton(int x, int y, int width, int height, Component label, final Consumer<Button> onPress) {
        //? if >=1.19.3 {
        return Button.builder(label, new Button.OnPress() {
            @Override
            public void onPress(Button button) {
                onPress.accept(button);
            }
        }).bounds(x, y, width, height).build();
        //?} elif >=1.16 {
        /*return new Button(x, y, width, height, label, new Button.OnPress() {
            @Override
            public void onPress(Button button) {
                onPress.accept(button);
            }
        });
        *///?} else {
        /*return new Button(x, y, width, height, label.getColoredString(), new Button.OnPress() {
            @Override
            public void onPress(Button button) {
                onPress.accept(button);
            }
        });
        *///?}
    }

    public static int getWidgetX(AbstractWidget widget) {
        //? if >=1.19.3 {
        return widget.getX();
        //?} else {
        /*return widget.x;
        *///?}
    }

    public static int getWidgetY(AbstractWidget widget) {
        //? if >=1.19.3 {
        return widget.getY();
        //?} else {
        /*return widget.y;
        *///?}
    }

    public static void setWidgetPosition(AbstractWidget widget, int x, int y) {
        //? if >=1.19.3 {
        widget.setPosition(x, y);
        //?} else {
        /*widget.x = x;
        widget.y = y;
        *///?}
    }

    //? if >=1.21.11 {
    public static boolean registerDynamicIcon(Minecraft mc, Identifier id, final String debugName, InputStream in) throws IOException {
    //?} else {
    /*public static boolean registerDynamicIcon(Minecraft mc, ResourceLocation id, final String debugName, InputStream in) throws IOException {
    *///?}
        NativeImage image = NativeImage.read(in);
        //? if >=26.4 {
        TextureResources resources = TextureResources.from2dImage(new java.util.function.Supplier<String>() {
            @Override
            public String get() {
                return debugName;
            }
        }, image);
        mc.getTextureManager().registerProvider(id, new ExternalTextureProvider(resources));
        return true;
        //?} elif >=1.21.5 {
        /*mc.getTextureManager().register(id, new DynamicTexture(new java.util.function.Supplier<String>() {
            @Override
            public String get() {
                return debugName;
            }
        }, image));
        return true;
        *///?} else {
        /*mc.getTextureManager().register(id, new DynamicTexture(image));
        return true;
        *///?}
    }

    //? if >=26.1 {
    public static void drawText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        graphics.text(font, text, x, y, color | 0xFF000000, true);
    }

    public static void drawShadowText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        graphics.text(font, text, x, y, color | 0xFF000000, true);
    }

    public static void drawSeqText(GuiGraphicsExtractor graphics, Font font, FormattedCharSequence seq, int x, int y, int color) {
        graphics.text(font, seq, x, y, color | 0xFF000000, true);
    }

    public static void drawCenteredText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        graphics.centeredText(font, text, x, y, color | 0xFF000000);
    }

    public static void fillRect(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color) {
        graphics.fill(x1, y1, x2, y2, color);
    }

    public static void blitTexture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int w, int h) {
        //? if >=26.4 {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0.0F, 0.0F, w, h, w, h);
        //?} else {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, w, h, w, h);
        *///?}
    }

    public static void blitSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int w, int h) {
        //? if >=26.4 {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, w, h);
        //?} else {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h);
        *///?}
    }

    public static void drawWrappedText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int maxWidth, int maxLines, int color) {
        List<FormattedCharSequence> lines = font.split(text, maxWidth);
        int yOff = 0;
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            drawSeqText(graphics, font, lines.get(i), x, y + yOff, color);
            yOff += font.lineHeight;
        }
    }

    public static void drawTooltip(GuiGraphicsExtractor graphics, Font font, List<FormattedCharSequence> lines, int mouseX, int mouseY) {
        graphics.setTooltipForNextFrame(font, lines, mouseX, mouseY);
    }

    public static void drawScreenTooltip(Screen screen, GuiGraphicsExtractor graphics, Font font, Component tooltip, int mouseX, int mouseY) {
        if (tooltip != null) {
            graphics.setTooltipForNextFrame(font, font.split(tooltip, 200), mouseX, mouseY);
        }
    }
    //?} elif >=1.20 {
    /*public static void drawText(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        //? if >=1.20.5 {
        graphics.drawString(font, text, x, y, color | 0xFF000000, true);
        //?} else {
        graphics.drawString(font, text, x, y, color | 0xFF000000, false);
        //?}
    }

    public static void drawShadowText(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x, y, color | 0xFF000000, true);
    }

    public static void drawSeqText(GuiGraphics graphics, Font font, FormattedCharSequence seq, int x, int y, int color) {
        //? if >=1.20.5 {
        graphics.drawString(font, seq, x, y, color | 0xFF000000, true);
        //?} else {
        graphics.drawString(font, seq, x, y, color | 0xFF000000, false);
        //?}
    }

    public static void drawCenteredText(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        graphics.drawCenteredString(font, text, x, y, color | 0xFF000000);
    }

    public static void fillRect(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        graphics.fill(x1, y1, x2, y2, color);
    }

    //? if >=1.21.11 {
    public static void blitTexture(GuiGraphics graphics, Identifier texture, int x, int y, int w, int h) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, w, h, w, h);
    }

    public static void blitSprite(GuiGraphics graphics, Identifier sprite, int x, int y, int w, int h) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h);
    }
    //?} elif >=1.21.6 {
    public static void blitTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y, int w, int h) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, w, h, w, h);
    }

    public static void blitSprite(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int w, int h) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h);
    }
    //?} elif >=1.21.2 {
    public static void blitTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y, int w, int h) {
        graphics.blit(RenderType::guiTextured, texture, x, y, 0.0F, 0.0F, w, h, w, h);
    }

    public static void blitSprite(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int w, int h) {
        graphics.blitSprite(RenderType::guiTextured, sprite, x, y, w, h);
    }
    //?} elif >=1.20.2 {
    public static void blitTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y, int w, int h) {
        graphics.blit(texture, x, y, 0.0F, 0.0F, w, h, w, h);
    }

    public static void blitSprite(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int w, int h) {
        graphics.blitSprite(sprite, x, y, w, h);
    }
    //?} else {
    public static void blitTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y, int w, int h) {
        graphics.blit(texture, x, y, 0.0F, 0.0F, w, h, w, h);
    }

    public static void blitWorldSheet(GuiGraphics graphics, ResourceLocation sheet, int x, int y, float u, float v, int w, int h) {
        graphics.blit(sheet, x, y, w, h, u, v, 32, 32, 256, 256);
    }
    //?}

    public static void drawWrappedText(GuiGraphics graphics, Font font, Component text, int x, int y, int maxWidth, int maxLines, int color) {
        List<FormattedCharSequence> lines = font.split(text, maxWidth);
        int yOff = 0;
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            drawSeqText(graphics, font, lines.get(i), x, y + yOff, color);
            yOff += font.lineHeight;
        }
    }

    public static void drawTooltip(GuiGraphics graphics, Font font, List<FormattedCharSequence> lines, int mouseX, int mouseY) {
        //? if >=1.21.6 {
        graphics.setTooltipForNextFrame(font, lines, mouseX, mouseY);
        //?} else {
        graphics.renderTooltip(font, lines, mouseX, mouseY);
        //?}
    }

    public static void drawScreenTooltip(Screen screen, GuiGraphics graphics, Font font, Component tooltip, int mouseX, int mouseY) {
        if (tooltip != null) {
            drawTooltip(graphics, font, font.split(tooltip, 200), mouseX, mouseY);
        }
    }
    *///?} elif >=1.16 {
    /*public static void drawText(PoseStack poseStack, Font font, Component text, int x, int y, int color) {
        font.draw(poseStack, text, (float) x, (float) y, color);
    }

    public static void drawShadowText(PoseStack poseStack, Font font, Component text, int x, int y, int color) {
        font.drawShadow(poseStack, text, (float) x, (float) y, color);
    }

    public static void drawCenteredText(PoseStack poseStack, Font font, Component text, int x, int y, int color) {
        font.drawShadow(poseStack, text, (float) (x - font.width(text) / 2), (float) y, color);
    }

    public static void fillRect(PoseStack poseStack, int x1, int y1, int x2, int y2, int color) {
        GuiComponent.fill(poseStack, x1, y1, x2, y2, color);
    }

    public static void blitTexture(PoseStack poseStack, ResourceLocation texture, int x, int y, int w, int h) {
        //? if >=1.17 {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, texture);
        //?} else {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getInstance().getTextureManager().bind(texture);
        //?}
        RenderSystem.enableBlend();
        GuiComponent.blit(poseStack, x, y, 0.0F, 0.0F, w, h, w, h);
        RenderSystem.disableBlend();
    }

    public static void blitWorldSheet(PoseStack poseStack, ResourceLocation sheet, int x, int y, float u, float v, int w, int h) {
        //? if >=1.17 {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, sheet);
        //?} else {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getInstance().getTextureManager().bind(sheet);
        //?}
        RenderSystem.enableBlend();
        GuiComponent.blit(poseStack, x, y, w, h, u, v, 32, 32, 256, 256);
        RenderSystem.disableBlend();
    }

    public static void drawWrappedText(PoseStack poseStack, Font font, Component text, int x, int y, int maxWidth, int maxLines, int color) {
        //? if >=1.16.2 {
        List<FormattedCharSequence> lines = font.split(text, maxWidth);
        int yOff = 0;
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            font.draw(poseStack, lines.get(i), (float) x, (float) (y + yOff), color);
            yOff += font.lineHeight;
        }
        //?} else {
        List<FormattedText> lines = font.split(text, maxWidth);
        int yOff = 0;
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            font.draw(poseStack, lines.get(i), (float) x, (float) (y + yOff), color);
            yOff += font.lineHeight;
        }
        //?}
    }

    public static void drawScreenTooltip(Screen screen, PoseStack poseStack, Font font, Component tooltip, int mouseX, int mouseY) {
        if (tooltip != null) {
            screen.renderTooltip(poseStack, font.split(tooltip, 200), mouseX, mouseY);
        }
    }
    *///?} else {
    /*public static void drawText(Font font, Component text, int x, int y, int color) {
        font.draw(text.getColoredString(), (float) x, (float) y, color);
    }

    public static void drawShadowText(Font font, Component text, int x, int y, int color) {
        font.drawShadow(text.getColoredString(), (float) x, (float) y, color);
    }

    public static void drawCenteredText(Font font, Component text, int x, int y, int color) {
        font.drawShadow(text.getColoredString(), (float) (x - font.width(text.getColoredString()) / 2), (float) y, color);
    }

    public static void fillRect(int x1, int y1, int x2, int y2, int color) {
        GuiComponent.fill(x1, y1, x2, y2, color);
    }

    public static void blitTexture(ResourceLocation texture, int x, int y, int w, int h) {
        Minecraft.getInstance().getTextureManager().bind(texture);
        //? if >=1.15 {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        GuiComponent.blit(x, y, 0.0F, 0.0F, w, h, w, h);
        RenderSystem.disableBlend();
        //?} else {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        GuiComponent.blit(x, y, 0.0F, 0.0F, w, h, w, h);
        GlStateManager.disableBlend();
        //?}
    }

    public static void blitWorldSheet(ResourceLocation sheet, int x, int y, float u, float v, int w, int h) {
        Minecraft.getInstance().getTextureManager().bind(sheet);
        //? if >=1.15 {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        GuiComponent.blit(x, y, w, h, u, v, 32, 32, 256, 256);
        RenderSystem.disableBlend();
        //?} else {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        GuiComponent.blit(x, y, w, h, u, v, 32, 32, 256, 256);
        GlStateManager.disableBlend();
        //?}
    }

    public static void drawWrappedText(Font font, Component text, int x, int y, int maxWidth, int maxLines, int color) {
        List<String> lines = font.split(text.getColoredString(), maxWidth);
        int yOff = 0;
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            font.draw(lines.get(i), (float) x, (float) (y + yOff), color);
            yOff += font.lineHeight;
        }
    }

    public static void drawScreenTooltip(Screen screen, Font font, Component tooltip, int mouseX, int mouseY) {
        if (tooltip != null) {
            screen.renderTooltip(font.split(tooltip.getColoredString(), 200), mouseX, mouseY);
        }
    }
    *///?}
}
