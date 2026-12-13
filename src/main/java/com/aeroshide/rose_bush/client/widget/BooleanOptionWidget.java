package com.aeroshide.rose_bush.client.widget;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import net.minecraft.client.gui.components.Button;

//? if >=1.21.11 {
public final class BooleanOptionWidget extends Button.Plain implements RefreshableOptionWidget {
//?} else {
/*public final class BooleanOptionWidget extends Button implements RefreshableOptionWidget {
*///?}
    private final RoseOption<Boolean> option;

    public BooleanOptionWidget(final RoseOption<Boolean> option, int width, final Runnable onValueChanged) {
        //? if >=1.19.3 {
        super(0, 0, width, 20, GuiCompatAbstraction.optionValueText(option), new OnPress() {
            @Override
            public void onPress(Button button) {
                option.set(!Boolean.TRUE.equals(option.get()));
                button.setMessage(GuiCompatAbstraction.optionValueText(option));
                if (onValueChanged != null) {
                    onValueChanged.run();
                }
            }
        }, DEFAULT_NARRATION);
        //?} elif >=1.16 {
        /*super(0, 0, width, 20, GuiCompatAbstraction.optionValueText(option), new OnPress() {
            @Override
            public void onPress(Button button) {
                option.set(!Boolean.TRUE.equals(option.get()));
                button.setMessage(GuiCompatAbstraction.optionValueText(option));
                if (onValueChanged != null) {
                    onValueChanged.run();
                }
            }
        });
        *///?} else {
        /*super(0, 0, width, 20, GuiCompatAbstraction.optionValueText(option).getColoredString(), new OnPress() {
            @Override
            public void onPress(Button button) {
                option.set(!Boolean.TRUE.equals(option.get()));
                button.setMessage(GuiCompatAbstraction.optionValueText(option).getColoredString());
                if (onValueChanged != null) {
                    onValueChanged.run();
                }
            }
        });
        *///?}
        this.option = option;
    }

    @Override
    public void refreshFromOption() {
        //? if >=1.16 {
        this.setMessage(GuiCompatAbstraction.optionValueText(this.option));
        //?} else {
        /*this.setMessage(GuiCompatAbstraction.optionValueText(this.option).getColoredString());
        *///?}
    }
}
