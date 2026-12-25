package com.aeroshide.rose_bush.client.screen;

import com.aeroshide.rose_bush.api.persistence.config.Config;
import com.aeroshide.rose_bush.api.persistence.config.RoseConfigRegistry;
import com.aeroshide.rose_bush.api.ModPlatform;
import com.aeroshide.rose_bush.api.client.ModClientRegistry;
import com.aeroshide.rose_bush.api.client.RoseBushScreenProvider;
import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.client.widget.ModConfigListWidget;
import com.aeroshide.rose_bush.core.dto.ModInfo;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Consumer;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} elif >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} elif >=1.16 {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}

public final class ModConfigScreen extends Screen {
    private final Screen parent;
    private ModConfigListWidget list;

    public ModConfigScreen(Screen parent) {
        super(GuiCompatAbstraction.translatable("rose_bush.gui.config.title"));
        this.parent = parent;
    }

    public static Map<ModInfo, RoseBushScreenProvider> collectProviders() {
        Map<ModInfo, RoseBushScreenProvider> providers = new TreeMap<ModInfo, RoseBushScreenProvider>(new Comparator<ModInfo>() {
            @Override
            public int compare(ModInfo a, ModInfo b) {
                int byName = a.getName().compareToIgnoreCase(b.getName());
                return byName != 0 ? byName : a.getModId().compareTo(b.getModId());
            }
        });

        for (Map.Entry<String, RoseBushScreenProvider> entry : ModClientRegistry.getCustomScreenProviders().entrySet()) {
            ModInfo info = resolveModInfo(entry.getKey());
            providers.put(info, entry.getValue());
        }

        for (final Config config : RoseConfigRegistry.getAll()) {
            if (!config.hasConfigScreen()) {
                continue;
            }
            ModInfo info = resolveModInfo(config.getModId());
            if (!providers.containsKey(info)) {
                providers.put(info, new RoseBushScreenProvider() {
                    @Override
                    public Screen createConfigScreen(Screen parentScreen) {
                        return new ConfigScreen(config, parentScreen);
                    }

                    @Override
                    public boolean isAvailable() {
                        return config.isScreenAvailable();
                    }
                });
            }
        }
        return providers;
    }

    private static ModInfo resolveModInfo(String modId) {
        Optional<ModInfo> opt = ModPlatform.getBridge().getModInfo(modId);
        if (opt.isPresent()) {
            return opt.get();
        }
        return new ModInfo(modId, modId, "", "", null, null);
    }

    @Override
    protected void init() {
        //? if >=1.20.3 {
        this.list = new ModConfigListWidget(collectProviders(), this, this.minecraft, this.width, this.height - 57, 25);
        //?} else {
        /*this.list = new ModConfigListWidget(collectProviders(), this, this.minecraft, this.width, this.height, 25, this.height - 32);
        *///?}
        Button doneBtn = GuiCompatAbstraction.createButton(this.width / 2 - 100, this.height - 27, 200, 20, GuiCompatAbstraction.doneComponent(), new Consumer<Button>() {
            @Override
            public void accept(Button b) {
                onClose();
            }
        });
        //? if >=1.17 {
        this.addRenderableWidget(this.list);
        this.addRenderableWidget(doneBtn);
        //?} else {
        /*this.children.add(this.list);
        this.addButton(doneBtn);
        *///?}
    }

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

    @Override
    public void onClose() {
        GuiCompatAbstraction.setScreen(this.minecraft, this.parent);
    }
}
