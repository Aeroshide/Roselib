package com.aeroshide.rose_bush.api.client;

import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.client.screen.ModConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class ModClientRegistry {
    private static final Map<String, RoseBushScreenProvider> CUSTOM_SCREENS = new ConcurrentHashMap<String, RoseBushScreenProvider>();
    private static final Map<RoseOption<?>, Function<RoseOption<?>, AbstractWidget>> CUSTOM_WIDGETS =
            new ConcurrentHashMap<RoseOption<?>, Function<RoseOption<?>, AbstractWidget>>();

    private ModClientRegistry() {
    }

    public static void registerScreenProvider(String modId, RoseBushScreenProvider provider) {
        if (modId == null || provider == null) {
            throw new IllegalArgumentException("modId and provider cannot be null");
        }
        CUSTOM_SCREENS.put(modId, provider);
    }

    public static Map<String, RoseBushScreenProvider> getCustomScreenProviders() {
        return Collections.unmodifiableMap(CUSTOM_SCREENS);
    }

    @SuppressWarnings("unchecked")
    public static <T> void registerCustomWidget(RoseOption<T> option, Function<RoseOption<T>, AbstractWidget> factory) {
        if (option == null || factory == null) {
            throw new IllegalArgumentException("option and factory cannot be null");
        }
        CUSTOM_WIDGETS.put(option, new Function<RoseOption<?>, AbstractWidget>() {
            @Override
            public AbstractWidget apply(RoseOption<?> opt) {
                return factory.apply((RoseOption<T>) opt);
            }
        });
    }

    public static Function<RoseOption<?>, AbstractWidget> getCustomWidgetFactory(RoseOption<?> option) {
        return CUSTOM_WIDGETS.get(option);
    }

    public static Screen createModConfigsScreen(Screen parent) {
        return new ModConfigScreen(parent);
    }

    public static void openModConfigsScreen(Screen parent) {
        GuiCompatAbstraction.setScreen(Minecraft.getInstance(), createModConfigsScreen(parent));
    }
}
