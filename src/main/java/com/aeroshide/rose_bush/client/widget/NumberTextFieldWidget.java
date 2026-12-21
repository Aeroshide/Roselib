package com.aeroshide.rose_bush.client.widget;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.core.option.FractionalNumberOptionImpl;
import com.aeroshide.rose_bush.core.option.WholeNumberOptionImpl;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;

import java.util.function.Consumer;

public final class NumberTextFieldWidget<N extends Number> extends EditBox implements RefreshableOptionWidget {
    private final RoseOption<N> option;
    private final boolean fractional;
    private boolean updating;

    public NumberTextFieldWidget(Font font, final RoseOption<N> option, int width, final Runnable onValueChanged) {
        //? if >=1.16 {
        super(font, 0, 0, width, 20, GuiCompatAbstraction.optionName(option));
        //?} else {
        /*super(font, 0, 0, width, 20, GuiCompatAbstraction.optionName(option).getColoredString());
        *///?}
        this.option = option;
        this.fractional = option instanceof FractionalNumberOptionImpl<?>;
        this.setMaxLength(24);
        this.refreshFromOption();
        this.setResponder(new Consumer<String>() {
            @Override
            public void accept(String text) {
                if (updating || text == null || text.isEmpty() || "-".equals(text) || ".".equals(text) || "-.".equals(text)) {
                    return;
                }
                try {
                    if (fractional) {
                        double parsed = Double.parseDouble(text);
                        @SuppressWarnings("unchecked")
                        FractionalNumberOptionImpl<N> fracOpt = (FractionalNumberOptionImpl<N>) option;
                        fracOpt.set(fracOpt.castNumber(parsed));
                    } else {
                        long parsed = Long.parseLong(text);
                        @SuppressWarnings("unchecked")
                        WholeNumberOptionImpl<N> wholeOpt = (WholeNumberOptionImpl<N>) option;
                        wholeOpt.set(wholeOpt.castNumber(parsed));
                    }
                    if (onValueChanged != null) {
                        onValueChanged.run();
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        });
    }

    @Override
    public void refreshFromOption() {
        this.updating = true;
        try {
            N val = this.option.get();
            this.setValue(val != null ? val.toString() : "0");
        } finally {
            this.updating = false;
        }
    }
}
