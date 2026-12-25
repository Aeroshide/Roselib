package com.aeroshide.rose_bush.client.screen;

import com.aeroshide.rose_bush.api.persistence.config.Config;
import com.aeroshide.rose_bush.api.ModPlatform;
import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.client.widget.RoseOptionListWidget;
import com.aeroshide.rose_bush.core.config.RoseConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.Consumer;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
//?} elif >=1.21.9 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
*///?} elif >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} elif >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}

public final class ConfigScreen extends Screen {
    private static final int KEY_F = 70;
    private final Config config;
    private final Screen parent;
    private RoseOptionListWidget list;
    private EditBox searchField;
    private boolean searchOpen;

    public ConfigScreen(Config config, Screen parent) {
        super(GuiCompatAbstraction.literal(ModPlatform.getModName(config.getModId()).orElse(config.getModId())));
        this.config = config;
        this.parent = parent;
    }

    public RoseOptionListWidget getOptionList() {
        return this.list;
    }

    public void setSearchFilter(String filter) {
        if (this.searchField != null) {
            this.searchField.setValue(filter != null ? filter : "");
        }
        if (this.list != null) {
            this.list.updateEntries(filter != null ? filter : "");
        }
    }

    private void toggleSearch() {
        this.searchOpen = !this.searchOpen;
        this.searchField.setVisible(this.searchOpen);
        if (this.searchOpen) {
            this.setFocused(this.searchField);
            //? if >=1.19.4 {
            this.searchField.setFocused(true);
            //?} else {
            /*this.searchField.setFocus(true);
            *///?}
            this.searchField.setCanLoseFocus(true);
            //? if >=1.20.5 {
            this.list.updateSizeAndPosition(this.width, this.height - 82, 50);
            //?} elif >=1.20.3 {
            /*this.list.setY(50);
            this.list.setHeight(this.height - 82);
            *///?} else {
            /*this.list.updateSize(this.width, this.height, 50, this.height - 32);
            *///?}
        } else {
            this.searchField.setValue("");
            //? if >=1.19.4 {
            this.searchField.setFocused(false);
            //?} else {
            /*this.searchField.setFocus(false);
            *///?}
            //? if >=1.20.5 {
            this.list.updateSizeAndPosition(this.width, this.height - 57, 25);
            //?} elif >=1.20.3 {
            /*this.list.setY(25);
            this.list.setHeight(this.height - 57);
            *///?} else {
            /*this.list.updateSize(this.width, this.height, 25, this.height - 32);
            *///?}
        }
    }

    @Override
    protected void init() {
        //? if >=1.16 {
        this.searchField = new EditBox(this.font, this.width / 2 - 100, 25, 200, 20, this.searchField, GuiCompatAbstraction.translatable("rose_bush.gui.config.search"));
        //?} else {
        /*this.searchField = new EditBox(this.font, this.width / 2 - 100, 25, 200, 20, this.searchField, GuiCompatAbstraction.translatable("rose_bush.gui.config.search").getColoredString());
        *///?}
        this.searchField.setVisible(this.searchOpen);
        this.searchField.setResponder(new Consumer<String>() {
            @Override
            public void accept(String text) {
                if (list != null) {
                    list.updateEntries(text);
                }
            }
        });

        //? if >=1.20.3 {
        this.list = new RoseOptionListWidget(this.config, this.minecraft, this.width, this.searchOpen ? this.height - 82 : this.height - 57, this.searchOpen ? 50 : 25, this.searchField.getValue());
        //?} else {
        /*this.list = new RoseOptionListWidget(this.config, this.minecraft, this.width, this.height, this.searchOpen ? 50 : 25, this.height - 32, this.searchField.getValue());
        *///?}

        Button doneBtn = GuiCompatAbstraction.createButton(this.width / 2 - 100, this.height - 27, 200, 20, GuiCompatAbstraction.doneComponent(), new Consumer<Button>() {
            @Override
            public void accept(Button b) {
                onClose();
            }
        });

        //? if >=1.17 {
        this.addRenderableWidget(this.list);
        this.addRenderableWidget(this.searchField);
        this.addRenderableWidget(doneBtn);
        //?} else {
        /*this.children.add(this.list);
        this.children.add(this.searchField);
        this.addButton(doneBtn);
        *///?}
    }

    //? if <1.20.2 {
    /*@Override
    public void tick() {
        super.tick();
        if (this.searchField != null) {
            this.searchField.tick();
        }
        if (this.list != null) {
            this.list.tickEntries();
        }
    }
    *///?}

    //? if >=26.4 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        if (this.list != null) {
            this.list.clearPendingTooltip();
        }
        super.extractRenderState(graphics);
        GuiCompatAbstraction.drawCenteredText(graphics, this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        if (this.list != null && this.list.getPendingTooltip() != null) {
            GuiCompatAbstraction.drawScreenTooltip(this, graphics, this.font, this.list.getPendingTooltip(), this.list.getPendingTooltipX(), this.list.getPendingTooltipY());
        }
    }
    //?} elif >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (this.list != null) {
            this.list.clearPendingTooltip();
        }
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        GuiCompatAbstraction.drawCenteredText(graphics, this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        if (this.list != null && this.list.getPendingTooltip() != null) {
            GuiCompatAbstraction.drawScreenTooltip(this, graphics, this.font, this.list.getPendingTooltip(), this.list.getPendingTooltipX(), this.list.getPendingTooltipY());
        }
    }
    *///?} elif >=1.20 {
    /*@Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (this.list != null) {
            this.list.clearPendingTooltip();
        }
        //? if <1.20.2 {
        this.renderBackground(graphics);
        //?}
        super.render(graphics, mouseX, mouseY, delta);
        GuiCompatAbstraction.drawCenteredText(graphics, this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        if (this.list != null && this.list.getPendingTooltip() != null) {
            GuiCompatAbstraction.drawScreenTooltip(this, graphics, this.font, this.list.getPendingTooltip(), this.list.getPendingTooltipX(), this.list.getPendingTooltipY());
        }
    }
    *///?} elif >=1.16 {
    /*@Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        if (this.list != null) {
            this.list.clearPendingTooltip();
        }
        this.renderBackground(poseStack);
        //? if <1.17 {
        this.list.render(poseStack, mouseX, mouseY, delta);
        this.searchField.render(poseStack, mouseX, mouseY, delta);
        //?}
        super.render(poseStack, mouseX, mouseY, delta);
        GuiCompatAbstraction.drawCenteredText(poseStack, this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        if (this.list != null && this.list.getPendingTooltip() != null) {
            GuiCompatAbstraction.drawScreenTooltip(this, poseStack, this.font, this.list.getPendingTooltip(), this.list.getPendingTooltipX(), this.list.getPendingTooltipY());
        }
    }
    *///?} else {
    /*@Override
    public void render(int mouseX, int mouseY, float delta) {
        if (this.list != null) {
            this.list.clearPendingTooltip();
        }
        this.renderBackground();
        this.list.render(mouseX, mouseY, delta);
        this.searchField.render(mouseX, mouseY, delta);
        super.render(mouseX, mouseY, delta);
        GuiCompatAbstraction.drawCenteredText(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        if (this.list != null && this.list.getPendingTooltip() != null) {
            GuiCompatAbstraction.drawScreenTooltip(this, this.font, this.list.getPendingTooltip(), this.list.getPendingTooltipX(), this.list.getPendingTooltipY());
        }
    }
    *///?}

    //? if >=1.20.2 && <1.20.5 {
    /*@Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderDirtBackground(graphics);
    }
    *///?}

    //? if >=1.21.9 {
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == KEY_F && event.hasControlDown()) {
            this.toggleSearch();
            return true;
        }
        return super.keyPressed(event);
    }
    //?} else {
    /*@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == KEY_F && Screen.hasControlDown()) {
            this.toggleSearch();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    *///?}

    @Override
    public void onClose() {
        GuiCompatAbstraction.setScreen(this.minecraft, this.parent);
        if (this.config instanceof RoseConfig) {
            ((RoseConfig) this.config).fireOnScreenClose();
        }
    }

    @Override
    public void removed() {
        this.config.save();
    }
}
