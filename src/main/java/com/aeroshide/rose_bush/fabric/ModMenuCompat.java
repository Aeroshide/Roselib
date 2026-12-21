package com.aeroshide.rose_bush.fabric;

import com.aeroshide.rose_bush.api.persistence.config.Config;
import com.aeroshide.rose_bush.api.persistence.config.RoseConfigRegistry;
import com.aeroshide.rose_bush.api.client.ModClientRegistry;
import com.aeroshide.rose_bush.api.client.RoseBushScreenProvider;
import com.aeroshide.rose_bush.client.screen.ConfigScreen;
import com.aeroshide.rose_bush.core.RoseBushSelfConfig;
import net.minecraft.client.gui.screens.Screen;

import java.util.HashMap;
import java.util.Map;

//? if >=1.16.5 {
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
//?} elif >=1.15.2 {
/*import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
*///?} else {
/*import io.github.prospector.modmenu.api.ModMenuApi;
import java.util.function.Function;
*///?}

public final class ModMenuCompat implements ModMenuApi {
    //? if <1.16 {
    /*@Override
    public String getModId() {
        return "rose_bush";
    }
    *///?}

    //? if >=1.15.2 {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return new ConfigScreenFactory<Screen>() {
            @Override
            public Screen create(Screen parent) {
                if (RoseBushSelfConfig.CONFIG != null) {
                    return new ConfigScreen(RoseBushSelfConfig.CONFIG, parent);
                }
                return ModClientRegistry.createModConfigsScreen(parent);
            }
        };
    }

    @Override
    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        Map<String, ConfigScreenFactory<?>> factories = new HashMap<String, ConfigScreenFactory<?>>();

        for (final Map.Entry<String, RoseBushScreenProvider> entry : ModClientRegistry.getCustomScreenProviders().entrySet()) {
            factories.put(entry.getKey(), new ConfigScreenFactory<Screen>() {
                @Override
                public Screen create(Screen parent) {
                    if (!entry.getValue().isAvailable()) {
                        return null;
                    }
                    return entry.getValue().createConfigScreen(parent);
                }
            });
        }

        for (final Config config : RoseConfigRegistry.getAll()) {
            if (!config.hasConfigScreen() || "rose_bush".equals(config.getModId())) {
                continue;
            }
            if (!factories.containsKey(config.getModId())) {
                factories.put(config.getModId(), new ConfigScreenFactory<Screen>() {
                    @Override
                    public Screen create(Screen parent) {
                        if (!config.isScreenAvailable()) {
                            return null;
                        }
                        return new ConfigScreen(config, parent);
                    }
                });
            }
        }

        return factories;
    }
    //?} else {
    /*@Override
    public Function<Screen, ? extends Screen> getConfigScreenFactory() {
        return new Function<Screen, Screen>() {
            @Override
            public Screen apply(Screen parent) {
                if (RoseBushSelfConfig.CONFIG != null) {
                    return new ConfigScreen(RoseBushSelfConfig.CONFIG, parent);
                }
                return ModClientRegistry.createModConfigsScreen(parent);
            }
        };
    }
    *///?}
}
