package com.aeroshide.rose_bush.mixin;

import com.aeroshide.rose_bush.api.ModPlatform;
import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.client.screen.ModConfigScreen;
import com.aeroshide.rose_bush.client.widget.RoseIconButton;
import com.aeroshide.rose_bush.core.RoseBushSelfConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21 {
import net.minecraft.client.gui.screens.options.OptionsScreen;
//?} else {
/*import net.minecraft.client.gui.screens.OptionsScreen;
*///?}

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
    @Unique
    private RoseIconButton roseBushConfigButton;

    protected OptionsScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private int roseBushButtonY() {
        //? if >=1.20.5 {
        int baseY = 29;
        //?} else {
        /*int baseY = this.height / 6 - 12;
        *///?}

        // I BOW DOWN TO MY LORD CONTARIA
        return ModPlatform.isModLoaded("speedrunapi") ? baseY + 24 : baseY;
    }

    @Unique
    private RoseIconButton createRoseBushButton() {
        final Screen self = this;
        return new RoseIconButton(
                GuiCompatAbstraction.vanillaId("textures/block/rose_bush_top.png"),
                this.width / 2 + 159,
                this.roseBushButtonY(),
                GuiCompatAbstraction.translatable("rose_bush.gui.config.button_hover"),
                new Button.OnPress() {
                    @Override
                    public void onPress(Button button) {
                        GuiCompatAbstraction.setScreen(minecraft, new ModConfigScreen(self));
                    }
                }
        );
    }

    //? if >=1.20.5 {
    @Unique
    private void syncRoseBushConfigButton() {
        if (!RoseBushSelfConfig.shouldShowOptionsButton()) {
            if (this.roseBushConfigButton != null) {
                this.removeWidget(this.roseBushConfigButton);
                this.roseBushConfigButton = null;
            }
            return;
        }
        if (this.roseBushConfigButton == null || !this.children().contains(this.roseBushConfigButton)) {
            this.roseBushConfigButton = this.addRenderableWidget(this.createRoseBushButton());
        } else {
            GuiCompatAbstraction.setWidgetPosition(this.roseBushConfigButton, this.width / 2 + 159, this.roseBushButtonY());
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addRoseBushConfigButton(CallbackInfo ci) {
        this.syncRoseBushConfigButton();
    }

    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void repositionRoseBushConfigButton(CallbackInfo ci) {
        this.syncRoseBushConfigButton();
    }
    //?} elif >=1.17 {
    /*@Inject(method = "init", at = @At("TAIL"))
    private void addRoseBushConfigButton(CallbackInfo ci) {
        if (!RoseBushSelfConfig.shouldShowOptionsButton()) {
            return;
        }
        this.roseBushConfigButton = this.addRenderableWidget(this.createRoseBushButton());
    }
    *///?} else {
    /*@Inject(method = "init", at = @At("TAIL"))
    private void addRoseBushConfigButton(CallbackInfo ci) {
        if (!RoseBushSelfConfig.shouldShowOptionsButton()) {
            return;
        }
        this.roseBushConfigButton = this.addButton(this.createRoseBushButton());
    }
    *///?}
}
