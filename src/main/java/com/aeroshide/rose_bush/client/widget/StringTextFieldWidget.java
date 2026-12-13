package com.aeroshide.rose_bush.client.widget;

import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.core.option.StringOptionImpl;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;

import java.util.function.Consumer;

public final class StringTextFieldWidget extends EditBox implements RefreshableOptionWidget {
    private final StringOptionImpl option;
    private boolean updating;

    public StringTextFieldWidget(Font font, final StringOptionImpl option, int width, final Runnable onValueChanged) {
        //? if >=1.16 {
        super(font, 0, 0, width, 20, GuiCompatAbstraction.optionName(option));
        //?} else {
        /*super(font, 0, 0, width, 20, GuiCompatAbstraction.optionName(option).getColoredString());
        *///?}
        this.option = option;
        this.setMaxLength(option.getMaxChars());
        this.refreshFromOption();
        this.setResponder(new Consumer<String>() {
            @Override
            public void accept(String text) {
                if (updating) {
                    return;
                }
                option.set(text);
                if (onValueChanged != null) {
                    onValueChanged.run();
                }
            }
        });
    }

    @Override
    public void refreshFromOption() {
        this.updating = true;
        try {
            String val = this.option.get();
            this.setValue(val != null ? val : "");
        } finally {
            this.updating = false;
        }
    }
}
