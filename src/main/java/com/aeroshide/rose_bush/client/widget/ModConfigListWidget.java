package com.aeroshide.rose_bush.client.widget;

import com.aeroshide.rose_bush.api.networking.updater.UpdateChecker;
import com.aeroshide.rose_bush.api.networking.updater.UpdateResult;
import com.aeroshide.rose_bush.api.client.RoseBushScreenProvider;
import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.client.screen.ModConfigScreen;
import com.aeroshide.rose_bush.core.dto.ModInfo;
import com.aeroshide.rose_bush.core.LogManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.network.chat.Component;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

//? if >=26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
//?} elif >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
*///?} elif >=1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
*///?} elif >=1.21.9 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} elif >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} elif >=1.17 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} elif >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?} else {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
*///?}

public final class ModConfigListWidget extends AbstractSelectionList<ModConfigListWidget.ModListEntry> {
    private static final int KEY_ENTER = 257;
    private static final int KEY_KP_ENTER = 335;
    //? if >=1.21.11 {
    private static final Identifier NO_MOD_ICON = GuiCompatAbstraction.vanillaId("textures/misc/unknown_server.png");

    private static final Identifier MOD_PLAY_ICON = GuiCompatAbstraction.vanillaId("world_list/join");
    private static final Identifier MOD_PLAY_ICON_HOVERED = GuiCompatAbstraction.vanillaId("world_list/join_highlighted");

    private static final Identifier MOD_ERROR = GuiCompatAbstraction.vanillaId("world_list/error");
    private static final Identifier MOD_ERROR_HOVERED = GuiCompatAbstraction.vanillaId("world_list/error_highlighted");

    private static final Identifier MOD_WARNING = GuiCompatAbstraction.vanillaId("world_list/warning");
    private static final Identifier MOD_WARNING_HOVERED = GuiCompatAbstraction.vanillaId("world_list/warning_highlighted");
    //?} elif >=1.20.2 {
    /*private static final ResourceLocation NO_MOD_ICON = GuiCompatAbstraction.vanillaId("textures/misc/unknown_server.png");
    private static final ResourceLocation MOD_PLAY_ICON = GuiCompatAbstraction.vanillaId("world_list/join");
    private static final ResourceLocation MOD_PLAY_ICON_HOVERED = GuiCompatAbstraction.vanillaId("world_list/join_highlighted");
    private static final ResourceLocation MOD_ERROR = GuiCompatAbstraction.vanillaId("world_list/error");
    private static final ResourceLocation MOD_ERROR_HOVERED = GuiCompatAbstraction.vanillaId("world_list/error_highlighted");
    private static final ResourceLocation MOD_WARNING = GuiCompatAbstraction.vanillaId("world_list/warning");
    private static final ResourceLocation MOD_WARNING_HOVERED = GuiCompatAbstraction.vanillaId("world_list/warning_highlighted");
    *///?} else {
    /*private static final ResourceLocation NO_MOD_ICON = GuiCompatAbstraction.vanillaId("textures/misc/unknown_server.png");
    private static final ResourceLocation WORLD_SELECTION_SHEET = GuiCompatAbstraction.vanillaId("textures/gui/world_selection.png");
    *///?}

    private final ModConfigScreen parent;
    private Component pendingTooltip;
    private int pendingTooltipX;
    private int pendingTooltipY;

    //? if >=1.20.3 {
    public ModConfigListWidget(Map<ModInfo, RoseBushScreenProvider> providers, ModConfigScreen parent, Minecraft mc, int width, int height, int y) {
        super(mc, width, height, y, 36);
        this.parent = parent;
        populate(providers);
    }
    //?} else {
    /*public ModConfigListWidget(Map<ModInfo, RoseBushScreenProvider> providers, ModConfigScreen parent, Minecraft mc, int width, int height, int y0, int y1) {
        super(mc, width, height, y0, y1, 36);
        this.parent = parent;
        populate(providers);
    }
    *///?}

    private void populate(Map<ModInfo, RoseBushScreenProvider> providers) {
        for (Map.Entry<ModInfo, RoseBushScreenProvider> entry : providers.entrySet()) {
            this.addEntry(new ModConfigEntry(entry.getKey(), entry.getValue()));
        }
        if (this.children().isEmpty()) {
            this.addEntry(new EmptyEntry());
        }
    }

    @Override
    public int getRowWidth() {
        return Math.min(this.width - 16, super.getRowWidth() + 50);
    }

    //? if <1.20.5 {
    /*@Override
    protected int getScrollbarPosition() {
        return Math.min(this.width - 6, this.width / 2 + this.getRowWidth() / 2 + 4);
    }
    *///?}

    public void clearPendingTooltip() {
        this.pendingTooltip = null;
    }

    void setPendingTooltip(Component tooltip, int mouseX, int mouseY) {
        this.pendingTooltip = tooltip;
        this.pendingTooltipX = mouseX;
        this.pendingTooltipY = mouseY;
    }

    public Component getPendingTooltip() {
        return this.pendingTooltip;
    }

    public int getPendingTooltipX() {
        return this.pendingTooltipX;
    }

    public int getPendingTooltipY() {
        return this.pendingTooltipY;
    }

    //? if >=1.20.3 {
    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
    //?} elif >=1.17 {
    /*@Override
    public void updateNarration(NarrationElementOutput output) {
    }
    *///?}

    public abstract static class ModListEntry extends AbstractSelectionList.Entry<ModListEntry> {
    }

    public final class ModConfigEntry extends ModListEntry {
        private final ModInfo modInfo;
        private final RoseBushScreenProvider provider;
        //? if >=1.21.11 {
        private final Identifier iconId;
        //?} else {
        /*private final ResourceLocation iconId;
        *///?}
        private final Component nameText;
        private final Component versionText;
        private final Component unavailableTooltip;
        private boolean hasIcon;
        private long lastClickMs;

        public ModConfigEntry(ModInfo modInfo, RoseBushScreenProvider provider) {
            this.modInfo = modInfo;
            this.provider = provider;
            this.iconId = GuiCompatAbstraction.id("rose_bush", "mods/" + modInfo.getModId() + "/icon");
            this.nameText = GuiCompatAbstraction.literal(modInfo.getName());
            String cleanVer = modInfo.getVersion() != null ? modInfo.getVersion().split("\\+")[0] : "";
            this.versionText = GuiCompatAbstraction.literal(cleanVer);
            String customUnavailable = modInfo.getModId() + ".config.unavailable";
            this.unavailableTooltip = GuiCompatAbstraction.hasTranslation(customUnavailable)
                    ? GuiCompatAbstraction.translatable(customUnavailable)
                    : GuiCompatAbstraction.translatable("rose_bush.gui.config.unavailable");
            this.loadIcon();
        }

        private void loadIcon() {
            try {
                Optional<InputStream> iconStream = this.modInfo.openIcon(32);
                if (iconStream.isPresent()) {
                    try (InputStream in = iconStream.get()) {
                        this.hasIcon = GuiCompatAbstraction.registerDynamicIcon(
                                ModConfigListWidget.this.minecraft,
                                this.iconId,
                                "rose_bush_icon_" + this.modInfo.getModId(),
                                in
                        );
                    }
                }
            } catch (Exception e) {
                LogManager.LOGGER.warn("Failed to load mod icon for {}: {}", this.modInfo.getModId(), e.getMessage());
            }
        }

        private boolean openConfig() {
            if (!this.provider.isAvailable()) {
                return false;
            }
            GuiCompatAbstraction.playClickSound(ModConfigListWidget.this.minecraft);
            GuiCompatAbstraction.setScreen(ModConfigListWidget.this.minecraft, this.provider.createConfigScreen(ModConfigListWidget.this.parent));
            return true;
        }

        private boolean handleUpdateBadgeClick(double mouseX, double mouseY, int rowLeft, int rowTop, int rowWidth) {
            Optional<UpdateResult> opt = UpdateChecker.getCachedResult(this.modInfo.getModId());
            if (!opt.isPresent() || !opt.get().hasUpdate()) {
                return false;
            }
            int badgeX = rowLeft + rowWidth - 22;
            int badgeY = rowTop + 8;
            if (mouseX >= badgeX && mouseX <= badgeX + 16 && mouseY >= badgeY && mouseY <= badgeY + 16) {
                String url = opt.get().getDownloadUrl();
                if (url != null && !url.isEmpty()) {
                    GuiCompatAbstraction.playClickSound(ModConfigListWidget.this.minecraft);
                    GuiCompatAbstraction.openUrl(url);
                    return true;
                }
            }
            return false;
        }

        private Component buildUpdateTooltip(UpdateResult res) {
            if (res.getMessage() != null && !res.getMessage().isEmpty()) {
                return GuiCompatAbstraction.hasTranslation(res.getMessage())
                        ? GuiCompatAbstraction.translatable(res.getMessage())
                        : GuiCompatAbstraction.literal(res.getMessage());
            }
            String ver = res.getLatestVersion() != null ? res.getLatestVersion() : "";
            String key = res.getStatus() == UpdateResult.Status.ALERT
                    ? "rose_bush.gui.update.alert"
                    : "rose_bush.gui.update.available";
            return GuiCompatAbstraction.translatable(key, ver);
        }

        //? if >=26.4 {
        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
            renderModernRow(graphics, this.getContentX(), this.getContentY(), this.getContentWidth(), graphics.mouseX(), graphics.mouseY(), hovered);
        }
        //?} elif >=26.1 {
        /*@Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            renderModernRow(graphics, this.getContentX(), this.getContentY(), this.getContentWidth(), mouseX, mouseY, hovered);
        }
        *///?} elif >=1.21.9 {
        /*@Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            renderModernRow(graphics, this.getContentX(), this.getContentY(), this.getContentWidth(), mouseX, mouseY, hovered);
        }
        *///?} elif >=1.20 {
        /*@Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            renderModernRow(graphics, left, top, width, mouseX, mouseY, hovered);
        }
        *///?} elif >=1.16 {
        /*@Override
        public void render(PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            Font font = ModConfigListWidget.this.minecraft.font;
            GuiCompatAbstraction.drawText(poseStack, font, this.nameText, left + 35, top + 1, 0xFFFFFF);
            GuiCompatAbstraction.drawText(poseStack, font, this.versionText, left + 39 + font.width(this.nameText), top + 1, 0x808080);

            int maxDescW = Math.max(40, width - 64);
            String desc = this.modInfo.getDescription();
            if (!desc.isEmpty()) {
                GuiCompatAbstraction.drawWrappedText(poseStack, font, GuiCompatAbstraction.literal(desc), left + 35, top + font.lineHeight + 3, maxDescW, 2, 0x808080);
            }

            GuiCompatAbstraction.blitTexture(poseStack, this.hasIcon ? this.iconId : NO_MOD_ICON, left, top, 32, 32);

            boolean inList = ModConfigListWidget.this.isMouseOver(mouseX, mouseY);
            if (hovered && inList) {
                boolean available = this.provider.isAvailable();
                boolean iconHover = mouseX >= left && mouseX - left < 32;
                GuiCompatAbstraction.fillRect(poseStack, left, top, left + 32, top + 32, -1601138544);
                GuiCompatAbstraction.blitWorldSheet(poseStack, WORLD_SELECTION_SHEET, left, top, available ? 0.0F : 96.0F, iconHover ? 32.0F : 0.0F, 32, 32);
                if (!available) {
                    ModConfigListWidget.this.setPendingTooltip(this.unavailableTooltip, mouseX, mouseY);
                }
            }

            Optional<UpdateResult> upd = UpdateChecker.getCachedResult(this.modInfo.getModId());
            if (upd.isPresent() && upd.get().hasUpdate()) {
                int badgeX = left + width - 22;
                int badgeY = top + 8;
                boolean badgeHover = inList && mouseX >= badgeX && mouseX <= badgeX + 16 && mouseY >= badgeY && mouseY <= badgeY + 16;
                boolean alert = upd.get().getStatus() == UpdateResult.Status.ALERT;
                GuiCompatAbstraction.blitWorldSheet(poseStack, WORLD_SELECTION_SHEET, badgeX, badgeY, alert ? 96.0F : 64.0F, badgeHover ? 32.0F : 0.0F, 16, 16);
                if (badgeHover) {
                    ModConfigListWidget.this.setPendingTooltip(buildUpdateTooltip(upd.get()), mouseX, mouseY);
                }
            }
        }
        *///?} else {
        /*@Override
        public void render(int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            Font font = ModConfigListWidget.this.minecraft.font;
            GuiCompatAbstraction.drawText(font, this.nameText, left + 35, top + 1, 0xFFFFFF);
            GuiCompatAbstraction.drawText(font, this.versionText, left + 39 + font.width(this.nameText.getColoredString()), top + 1, 0x808080);

            int maxDescW = Math.max(40, width - 64);
            String desc = this.modInfo.getDescription();
            if (!desc.isEmpty()) {
                GuiCompatAbstraction.drawWrappedText(font, GuiCompatAbstraction.literal(desc), left + 35, top + font.lineHeight + 3, maxDescW, 2, 0x808080);
            }

            GuiCompatAbstraction.blitTexture(this.hasIcon ? this.iconId : NO_MOD_ICON, left, top, 32, 32);

            boolean inList = ModConfigListWidget.this.isMouseOver(mouseX, mouseY);
            if (hovered && inList) {
                boolean available = this.provider.isAvailable();
                boolean iconHover = mouseX >= left && mouseX - left < 32;
                GuiCompatAbstraction.fillRect(left, top, left + 32, top + 32, -1601138544);
                GuiCompatAbstraction.blitWorldSheet(WORLD_SELECTION_SHEET, left, top, available ? 0.0F : 96.0F, iconHover ? 32.0F : 0.0F, 32, 32);
                if (!available) {
                    ModConfigListWidget.this.setPendingTooltip(this.unavailableTooltip, mouseX, mouseY);
                }
            }

            Optional<UpdateResult> upd = UpdateChecker.getCachedResult(this.modInfo.getModId());
            if (upd.isPresent() && upd.get().hasUpdate()) {
                int badgeX = left + width - 22;
                int badgeY = top + 8;
                boolean badgeHover = inList && mouseX >= badgeX && mouseX <= badgeX + 16 && mouseY >= badgeY && mouseY <= badgeY + 16;
                boolean alert = upd.get().getStatus() == UpdateResult.Status.ALERT;
                GuiCompatAbstraction.blitWorldSheet(WORLD_SELECTION_SHEET, badgeX, badgeY, alert ? 96.0F : 64.0F, badgeHover ? 32.0F : 0.0F, 16, 16);
                if (badgeHover) {
                    ModConfigListWidget.this.setPendingTooltip(buildUpdateTooltip(upd.get()), mouseX, mouseY);
                }
            }
        }
        *///?}

        //? if >=26.1 {
        private void renderModernRow(GuiGraphicsExtractor graphics, int left, int top, int width, int mouseX, int mouseY, boolean hovered) {
        //?} elif >=1.20 {
        /*private void renderModernRow(GuiGraphics graphics, int left, int top, int width, int mouseX, int mouseY, boolean hovered) {
        *///?}
        //? if >=1.20 {
            Font font = ModConfigListWidget.this.minecraft.font;
            GuiCompatAbstraction.drawText(graphics, font, this.nameText, left + 35, top + 1, 0xFFFFFF);
            GuiCompatAbstraction.drawText(graphics, font, this.versionText, left + 39 + font.width(this.nameText), top + 1, 0x808080);

            int maxDescW = Math.max(40, width - 64);
            String desc = this.modInfo.getDescription();
            if (!desc.isEmpty()) {
                GuiCompatAbstraction.drawWrappedText(graphics, font, GuiCompatAbstraction.literal(desc), left + 35, top + font.lineHeight + 3, maxDescW, 2, 0x808080);
            }

            GuiCompatAbstraction.blitTexture(graphics, this.hasIcon ? this.iconId : NO_MOD_ICON, left, top, 32, 32);

            boolean inList = ModConfigListWidget.this.isMouseOver(mouseX, mouseY);
            if (hovered && inList) {
                boolean available = this.provider.isAvailable();
                boolean iconHover = mouseX >= left && mouseX - left < 32;
                GuiCompatAbstraction.fillRect(graphics, left, top, left + 32, top + 32, -1601138544);
                //? if >=1.20.2 {
                GuiCompatAbstraction.blitSprite(graphics, available
                        ? (iconHover ? MOD_PLAY_ICON_HOVERED : MOD_PLAY_ICON)
                        : (iconHover ? MOD_ERROR_HOVERED : MOD_ERROR), left, top, 32, 32);
                //?} else {
                /*GuiCompatAbstraction.blitWorldSheet(graphics, WORLD_SELECTION_SHEET, left, top, available ? 0.0F : 96.0F, iconHover ? 32.0F : 0.0F, 32, 32);
                *///?}
                if (!available) {
                    ModConfigListWidget.this.setPendingTooltip(this.unavailableTooltip, mouseX, mouseY);
                }
            }

            Optional<UpdateResult> upd = UpdateChecker.getCachedResult(this.modInfo.getModId());
            if (upd.isPresent() && upd.get().hasUpdate()) {
                int badgeX = left + width - 22;
                int badgeY = top + 8;
                boolean badgeHover = inList && mouseX >= badgeX && mouseX <= badgeX + 16 && mouseY >= badgeY && mouseY <= badgeY + 16;
                boolean alert = upd.get().getStatus() == UpdateResult.Status.ALERT;
                //? if >=1.20.2 {
                GuiCompatAbstraction.blitSprite(graphics, alert
                        ? (badgeHover ? MOD_ERROR_HOVERED : MOD_ERROR)
                        : (badgeHover ? MOD_WARNING_HOVERED : MOD_WARNING), badgeX, badgeY, 16, 16);
                //?} else {
                /*GuiCompatAbstraction.blitWorldSheet(graphics, WORLD_SELECTION_SHEET, badgeX, badgeY, alert ? 96.0F : 64.0F, badgeHover ? 32.0F : 0.0F, 16, 16);
                *///?}
                if (badgeHover) {
                    ModConfigListWidget.this.setPendingTooltip(buildUpdateTooltip(upd.get()), mouseX, mouseY);
                }
            }
        }
        //?}

        //? if >=1.21.9 {
        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            ModConfigListWidget.this.setSelected(this);
            if (handleUpdateBadgeClick(event.x(), event.y(), this.getContentX(), this.getContentY(), this.getContentWidth())) {
                return true;
            }
            double relX = event.x() - ModConfigListWidget.this.getRowLeft();
            if ((relX >= 0.0 && relX <= 32.0) || doubleClick) {
                return this.openConfig();
            }
            long now = Util.getMillis();
            if (now - this.lastClickMs < 250L) {
                return this.openConfig();
            }
            this.lastClickMs = now;
            return false;
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (event.key() == KEY_ENTER || event.key() == KEY_KP_ENTER) {
                return this.openConfig();
            }
            return false;
        }
        //?} else {
        /*@Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            ModConfigListWidget.this.setSelected(this);
            int rowLeft = ModConfigListWidget.this.getRowLeft();
            int rowWidth = ModConfigListWidget.this.getRowWidth();
            if (mouseX >= rowLeft + rowWidth - 26 && mouseX <= rowLeft + rowWidth - 4) {
                Optional<UpdateResult> opt = UpdateChecker.getCachedResult(this.modInfo.getModId());
                if (opt.isPresent() && opt.get().hasUpdate() && opt.get().getDownloadUrl() != null) {
                    GuiCompatAbstraction.playClickSound(ModConfigListWidget.this.minecraft);
                    GuiCompatAbstraction.openUrl(opt.get().getDownloadUrl());
                    return true;
                }
            }
            double relX = mouseX - rowLeft;
            if (relX >= 0.0 && relX <= 32.0) {
                return this.openConfig();
            }
            long now = Util.getMillis();
            if (now - this.lastClickMs < 250L) {
                return this.openConfig();
            }
            this.lastClickMs = now;
            return false;
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (keyCode == KEY_ENTER || keyCode == KEY_KP_ENTER) {
                return this.openConfig();
            }
            return false;
        }
        *///?}

        //? if >=1.17 && <1.21.9 {
        /*public Component getNarration() {
            return this.nameText;
        }
        *///?}
    }

    public final class EmptyEntry extends ModListEntry {
        private final Component text = GuiCompatAbstraction.translatable("rose_bush.gui.config.no_configs");

        //? if >=26.4 {
        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
            GuiCompatAbstraction.drawCenteredText(graphics, ModConfigListWidget.this.minecraft.font, this.text,
                    this.getContentX() + this.getContentWidth() / 2,
                    this.getContentY() + (this.getContentHeight() - ModConfigListWidget.this.minecraft.font.lineHeight) / 2, 0xAAAAAA);
        }
        //?} elif >=26.1 {
        /*@Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(graphics, ModConfigListWidget.this.minecraft.font, this.text,
                    this.getContentX() + this.getContentWidth() / 2,
                    this.getContentY() + (this.getContentHeight() - ModConfigListWidget.this.minecraft.font.lineHeight) / 2, 0xAAAAAA);
        }
        *///?} elif >=1.21.9 {
        /*@Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(graphics, ModConfigListWidget.this.minecraft.font, this.text,
                    this.getContentX() + this.getContentWidth() / 2,
                    this.getContentY() + (this.getContentHeight() - ModConfigListWidget.this.minecraft.font.lineHeight) / 2, 0xAAAAAA);
        }
        *///?} elif >=1.20 {
        /*@Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(graphics, ModConfigListWidget.this.minecraft.font, this.text,
                    left + width / 2, top + (height - ModConfigListWidget.this.minecraft.font.lineHeight) / 2, 0xAAAAAA);
        }
        *///?} elif >=1.16 {
        /*@Override
        public void render(PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(poseStack, ModConfigListWidget.this.minecraft.font, this.text,
                    left + width / 2, top + (height - ModConfigListWidget.this.minecraft.font.lineHeight) / 2, 0xAAAAAA);
        }
        *///?} else {
        /*@Override
        public void render(int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(ModConfigListWidget.this.minecraft.font, this.text,
                    left + width / 2, top + (height - ModConfigListWidget.this.minecraft.font.lineHeight) / 2, 0xAAAAAA);
        }
        *///?}
    }
}
