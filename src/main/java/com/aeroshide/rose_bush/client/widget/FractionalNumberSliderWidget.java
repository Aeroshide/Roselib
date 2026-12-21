package com.aeroshide.rose_bush.client.widget;

import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.core.option.FractionalNumberOptionImpl;
import net.minecraft.client.gui.components.AbstractSliderButton;

public final class FractionalNumberSliderWidget<N extends Number> extends AbstractSliderButton implements RefreshableOptionWidget {
    private final FractionalNumberOptionImpl<N> option;
    private final Runnable onValueChanged;

    public FractionalNumberSliderWidget(FractionalNumberOptionImpl<N> option, int width, Runnable onValueChanged) {
        //? if >=1.16 {
        super(0, 0, width, 20, GuiCompatAbstraction.optionValueText(option), toNormalized(option));
        //?} else {
        /*super(0, 0, width, 20, toNormalized(option));
        *///?}
        this.option = option;
        this.onValueChanged = onValueChanged;
        this.updateMessage();
    }

    private static <N extends Number> double toNormalized(FractionalNumberOptionImpl<N> option) {
        double min = option.getMin();
        double max = option.getMax();
        if (max <= min) {
            return 0.0;
        }
        double current = option.get() != null ? option.get().doubleValue() : min;
        double ratio = (current - min) / (max - min);
        return Math.max(0.0, Math.min(1.0, ratio));
    }

    @Override
    protected void updateMessage() {
        //? if >=1.16 {
        this.setMessage(GuiCompatAbstraction.optionValueText(this.option));
        //?} else {
        /*this.setMessage(GuiCompatAbstraction.optionValueText(this.option).getColoredString());
        *///?}
    }

    @Override
    protected void applyValue() {
        double min = this.option.getMin();
        double max = this.option.getMax();
        double raw = min + this.value * (max - min);
        this.option.set(this.option.castNumber(raw));
        this.updateMessage();
        if (this.onValueChanged != null) {
            this.onValueChanged.run();
        }
    }

    @Override
    public void refreshFromOption() {
        this.value = toNormalized(this.option);
        this.updateMessage();
    }
}
