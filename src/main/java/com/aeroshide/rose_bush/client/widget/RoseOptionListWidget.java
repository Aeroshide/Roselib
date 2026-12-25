package com.aeroshide.rose_bush.client.widget;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.api.persistence.config.Config;
import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

//? if >=26.4 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratableEntry;
//?} elif >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratableEntry;
*///?} elif >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratableEntry;
*///?} elif >=1.17 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.narration.NarratableEntry;
*///?} elif >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}
//? if <1.20.2 {
/*import net.minecraft.client.gui.components.EditBox;
*///?}

public final class RoseOptionListWidget extends ContainerObjectSelectionList<RoseOptionListWidget.OptionListEntry> {
    private static final Component RESET_TOOLTIP = GuiCompatAbstraction.translatable("rose_bush.gui.config.reset");
    private final Config config;
    private Component pendingTooltip;
    private int pendingTooltipX;
    private int pendingTooltipY;

    //? if >=1.20.3 {
    public RoseOptionListWidget(Config config, Minecraft mc, int width, int height, int y, String filter) {
        super(mc, width, height, y, 30);
        this.config = config;
        this.updateEntries(filter);
    }
    //?} else {
    /*public RoseOptionListWidget(Config config, Minecraft mc, int width, int height, int y0, int y1, String filter) {
        super(mc, width, height, y0, y1, 30);
        this.config = config;
        this.updateEntries(filter);
    }
    *///?}

    public void updateEntries(String rawFilter) {
        this.clearEntries();
        String filter = rawFilter != null ? rawFilter.toLowerCase(Locale.ENGLISH) : "";

        Map<String, Set<RoseOption<?>>> categorized = new LinkedHashMap<String, Set<RoseOption<?>>>();
        for (RoseOption<?> option : this.config.getOptions()) {
            if (!option.isVisible()) {
                continue;
            }
            Component name = GuiCompatAbstraction.optionName(option);
            if (!filter.isEmpty() && !name.getString().toLowerCase(Locale.ENGLISH).contains(filter)) {
                continue;
            }
            String category = option.getCategory();
            if (category != null) {
                Set<RoseOption<?>> bucket = categorized.get(category);
                if (bucket == null) {
                    bucket = new LinkedHashSet<RoseOption<?>>();
                    categorized.put(category, bucket);
                }
                bucket.add(option);
                continue;
            }
            addOptionEntry(option);
        }

        for (Map.Entry<String, Set<RoseOption<?>>> entry : categorized.entrySet()) {
            String categoryId = entry.getKey();
            if (!this.config.isCategoryVisible(categoryId)) {
                continue;
            }
            String catKey = this.config.getModId() + ".category." + categoryId;
            Component catTitle = GuiCompatAbstraction.hasTranslation(catKey)
                    ? GuiCompatAbstraction.translatable(catKey)
                    : (GuiCompatAbstraction.hasTranslation(categoryId) ? GuiCompatAbstraction.translatable(categoryId) : GuiCompatAbstraction.literal(categoryId));
            this.addEntry(new CategoryEntry(catTitle));
            for (RoseOption<?> option : entry.getValue()) {
                addOptionEntry(option);
            }
        }

        //? if >=1.21.4 {
        this.setScrollAmount(0.0);
        //?} else {
        /*this.setScrollAmount(0.0);
        *///?}
    }

    private void addOptionEntry(RoseOption<?> option) {
        OptionRowEntry row = OptionRowEntry.create(this, option);
        if (row != null) {
            this.addEntry(row);
        }
    }

    @Override
    public int getRowWidth() {
        return Math.min(this.width - 16, 320);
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

    //? if <1.20.2 {
    /*public void tickEntries() {
        for (OptionListEntry entry : this.children()) {
            if (entry instanceof OptionRowEntry) {
                AbstractWidget w = ((OptionRowEntry) entry).widget;
                if (w instanceof EditBox) {
                    ((EditBox) w).tick();
                }
            }
        }
    }
    *///?}

    public abstract static class OptionListEntry extends ContainerObjectSelectionList.Entry<OptionListEntry> {
    }

    public static final class OptionRowEntry extends OptionListEntry {
        private final RoseOptionListWidget list;
        private final RoseOption<?> option;
        private final RoseTextWidget label;
        private final AbstractWidget widget;
        private final Button resetButton;

        private OptionRowEntry(final RoseOptionListWidget list, final RoseOption<?> option, AbstractWidget widget, Button resetButton) {
            this.list = list;
            this.option = option;
            this.label = new RoseTextWidget(list.minecraft.font, GuiCompatAbstraction.optionName(option), GuiCompatAbstraction.optionDescription(option));
            this.widget = widget;
            this.resetButton = resetButton;
            this.resetButton.active = !option.isDefault();
        }

        static OptionRowEntry create(final RoseOptionListWidget list, final RoseOption<?> option) {
            final Button[] resetHolder = new Button[1];
            final AbstractWidget[] widgetHolder = new AbstractWidget[1];

            Runnable onChanged = new Runnable() {
                @Override
                public void run() {
                    if (resetHolder[0] != null) {
                        resetHolder[0].active = !option.isDefault();
                    }
                }
            };

            AbstractWidget widget = OptionWidgetFactory.create(list.minecraft.font, option, onChanged);
            if (widget == null) {
                return null;
            }
            widgetHolder[0] = widget;

            Button resetButton = GuiCompatAbstraction.createButton(0, 0, 20, 20, GuiCompatAbstraction.literal("R"), new Consumer<Button>() {
                @Override
                public void accept(Button b) {
                    option.reset();
                    if (widgetHolder[0] instanceof RefreshableOptionWidget) {
                        ((RefreshableOptionWidget) widgetHolder[0]).refreshFromOption();
                    }
                    b.active = !option.isDefault();
                }
            });
            resetHolder[0] = resetButton;

            return new OptionRowEntry(list, option, widget, resetButton);
        }

        public RoseOption<?> getOption() {
            return this.option;
        }

        public Button getResetButton() {
            return this.resetButton;
        }

        private void layoutRow(int left, int top, int width, int height) {
            int widgetY = top + (height - 20) / 2;
            this.label.x = left + 5;
            this.label.y = widgetY + (20 - this.list.minecraft.font.lineHeight) / 2;
            int resetX = left + width - 25;
            int widgetX = resetX - this.widget.getWidth() - 4;
            GuiCompatAbstraction.setWidgetPosition(this.widget, widgetX, widgetY);
            GuiCompatAbstraction.setWidgetPosition(this.resetButton, resetX, widgetY);
        }

        private void updateHoverTooltip(int left, int top, int width, int height, int mouseX, int mouseY) {
            if (!this.list.isMouseOver(mouseX, mouseY)) {
                return;
            }
            if (mouseY < top || mouseY >= top + height || mouseX < left || mouseX >= left + width) {
                return;
            }
            int resetX = GuiCompatAbstraction.getWidgetX(this.resetButton);
            int resetY = GuiCompatAbstraction.getWidgetY(this.resetButton);
            if (mouseX >= resetX && mouseX < resetX + this.resetButton.getWidth()
                    && mouseY >= resetY && mouseY < resetY + 20) {
                this.list.setPendingTooltip(RESET_TOOLTIP, mouseX, mouseY);
            } else if (this.label.getTooltip() != null && this.label.isMouseOver(mouseX, mouseY)) {
                this.list.setPendingTooltip(this.label.getTooltip(), mouseX, mouseY);
            }
        }

        //? if >=26.4 {
        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
            int left = this.getContentX();
            int top = this.getContentY();
            int width = this.getContentWidth();
            int height = this.getContentHeight();
            layoutRow(left, top, width, height);
            this.label.renderText(graphics);
            this.widget.extractRenderState(graphics);
            this.resetButton.extractRenderState(graphics);
            updateHoverTooltip(left, top, width, height, graphics.mouseX(), graphics.mouseY());
        }
        //?} elif >=26.1 {
        /*@Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            int left = this.getContentX();
            int top = this.getContentY();
            int width = this.getContentWidth();
            int height = this.getContentHeight();
            layoutRow(left, top, width, height);
            this.label.renderText(graphics);
            this.widget.extractRenderState(graphics, mouseX, mouseY, delta);
            this.resetButton.extractRenderState(graphics, mouseX, mouseY, delta);
            updateHoverTooltip(left, top, width, height, mouseX, mouseY);
        }
        *///?} elif >=1.21.9 {
        /*@Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            int left = this.getContentX();
            int top = this.getContentY();
            int width = this.getContentWidth();
            int height = this.getContentHeight();
            layoutRow(left, top, width, height);
            this.label.renderText(graphics);
            this.widget.render(graphics, mouseX, mouseY, delta);
            this.resetButton.render(graphics, mouseX, mouseY, delta);
            updateHoverTooltip(left, top, width, height, mouseX, mouseY);
        }
        *///?} elif >=1.20 {
        /*@Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            layoutRow(left, top, width, height);
            this.label.renderText(graphics);
            this.widget.render(graphics, mouseX, mouseY, delta);
            this.resetButton.render(graphics, mouseX, mouseY, delta);
            updateHoverTooltip(left, top, width, height, mouseX, mouseY);
        }
        *///?} elif >=1.16 {
        /*@Override
        public void render(PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            layoutRow(left, top, width, height);
            this.label.renderText(poseStack);
            this.widget.render(poseStack, mouseX, mouseY, delta);
            this.resetButton.render(poseStack, mouseX, mouseY, delta);
            updateHoverTooltip(left, top, width, height, mouseX, mouseY);
        }
        *///?} else {
        /*@Override
        public void render(int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            layoutRow(left, top, width, height);
            this.label.renderText();
            this.widget.render(mouseX, mouseY, delta);
            this.resetButton.render(mouseX, mouseY, delta);
            updateHoverTooltip(left, top, width, height, mouseX, mouseY);
        }
        *///?}

        @Override
        public List<? extends GuiEventListener> children() {
            return Arrays.<GuiEventListener>asList(this.widget, this.resetButton);
        }

        //? if >=1.17 {
        @Override
        public List<? extends NarratableEntry> narratables() {
            return Arrays.<NarratableEntry>asList(this.widget, this.resetButton);
        }
        //?}
    }

    public final class CategoryEntry extends OptionListEntry {
        private final Component title;

        public CategoryEntry(Component title) {
            this.title = title;
        }

        //? if >=26.4 {
        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
            GuiCompatAbstraction.drawCenteredText(graphics, RoseOptionListWidget.this.minecraft.font, this.title,
                    this.getContentX() + this.getContentWidth() / 2,
                    this.getContentY() + (this.getContentHeight() - RoseOptionListWidget.this.minecraft.font.lineHeight) / 2, 0xFFFFFF);
        }
        //?} elif >=26.1 {
        /*@Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(graphics, RoseOptionListWidget.this.minecraft.font, this.title,
                    this.getContentX() + this.getContentWidth() / 2,
                    this.getContentY() + (this.getContentHeight() - RoseOptionListWidget.this.minecraft.font.lineHeight) / 2, 0xFFFFFF);
        }
        *///?} elif >=1.21.9 {
        /*@Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(graphics, RoseOptionListWidget.this.minecraft.font, this.title,
                    this.getContentX() + this.getContentWidth() / 2,
                    this.getContentY() + (this.getContentHeight() - RoseOptionListWidget.this.minecraft.font.lineHeight) / 2, 0xFFFFFF);
        }
        *///?} elif >=1.20 {
        /*@Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(graphics, RoseOptionListWidget.this.minecraft.font, this.title,
                    left + width / 2, top + (height - RoseOptionListWidget.this.minecraft.font.lineHeight) / 2, 0xFFFFFF);
        }
        *///?} elif >=1.16 {
        /*@Override
        public void render(PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(poseStack, RoseOptionListWidget.this.minecraft.font, this.title,
                    left + width / 2, top + (height - RoseOptionListWidget.this.minecraft.font.lineHeight) / 2, 0xFFFFFF);
        }
        *///?} else {
        /*@Override
        public void render(int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            GuiCompatAbstraction.drawCenteredText(RoseOptionListWidget.this.minecraft.font, this.title,
                    left + width / 2, top + (height - RoseOptionListWidget.this.minecraft.font.lineHeight) / 2, 0xFFFFFF);
        }
        *///?}

        @Override
        public List<? extends GuiEventListener> children() {
            return Collections.emptyList();
        }

        //? if >=1.17 {
        @Override
        public List<? extends NarratableEntry> narratables() {
            return Collections.emptyList();
        }
        //?}
    }
}
