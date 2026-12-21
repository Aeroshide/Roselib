package com.aeroshide.rose_bush.client.widget;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.api.client.ModClientRegistry;
import com.aeroshide.rose_bush.core.option.BooleanOptionImpl;
import com.aeroshide.rose_bush.core.option.EnumOptionImpl;
import com.aeroshide.rose_bush.core.option.FractionalNumberOptionImpl;
import com.aeroshide.rose_bush.core.option.StringOptionImpl;
import com.aeroshide.rose_bush.core.option.WholeNumberOptionImpl;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;

import java.util.function.Function;

public final class OptionWidgetFactory {
    public static final int DEFAULT_WIDGET_WIDTH = 130;

    private OptionWidgetFactory() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static AbstractWidget create(Font font, RoseOption<?> option, Runnable onValueChanged) {
        Function<RoseOption<?>, AbstractWidget> custom = ModClientRegistry.getCustomWidgetFactory(option);
        if (custom != null) {
            return custom.apply(option);
        }
        if (option instanceof BooleanOptionImpl) {
            return new BooleanOptionWidget((BooleanOptionImpl) option, DEFAULT_WIDGET_WIDTH, onValueChanged);
        }
        if (option instanceof EnumOptionImpl) {
            return new EnumOptionWidget((EnumOptionImpl) option, DEFAULT_WIDGET_WIDTH, onValueChanged);
        }
        if (option instanceof WholeNumberOptionImpl) {
            WholeNumberOptionImpl<?> whole = (WholeNumberOptionImpl<?>) option;
            if (whole.isUseTextField()) {
                return new NumberTextFieldWidget(font, whole, DEFAULT_WIDGET_WIDTH, onValueChanged);
            }
            return new WholeNumberSliderWidget(whole, DEFAULT_WIDGET_WIDTH, onValueChanged);
        }
        if (option instanceof FractionalNumberOptionImpl) {
            FractionalNumberOptionImpl<?> frac = (FractionalNumberOptionImpl<?>) option;
            if (frac.isUseTextField()) {
                return new NumberTextFieldWidget(font, frac, DEFAULT_WIDGET_WIDTH, onValueChanged);
            }
            return new FractionalNumberSliderWidget(frac, DEFAULT_WIDGET_WIDTH, onValueChanged);
        }
        if (option instanceof StringOptionImpl) {
            return new StringTextFieldWidget(font, (StringOptionImpl) option, DEFAULT_WIDGET_WIDTH, onValueChanged);
        }
        return null;
    }
}
