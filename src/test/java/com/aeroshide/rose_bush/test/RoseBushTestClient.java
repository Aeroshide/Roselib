package com.aeroshide.rose_bush.test;

import com.aeroshide.rose_bush.api.compat.CommandCompat;
import com.aeroshide.rose_bush.api.compat.TextCompat;
import com.aeroshide.rose_bush.api.networking.updater.UpdateChecker;
import com.aeroshide.rose_bush.api.networking.updater.UpdateContext;
import com.aeroshide.rose_bush.api.networking.updater.UpdateProvider;
import com.aeroshide.rose_bush.api.networking.updater.UpdateResult;
import com.aeroshide.rose_bush.api.persistence.world.WorldConfig;
import com.aeroshide.rose_bush.api.persistence.world.WorldOption;
import com.aeroshide.rose_bush.api.persistence.world.builders.WorldConfigBuilder;
import com.aeroshide.rose_bush.core.world.WorldPathResolver;
import com.aeroshide.rose_bush.client.GuiCompatAbstraction;
import com.aeroshide.rose_bush.client.screen.ConfigScreen;
import com.aeroshide.rose_bush.client.screen.ModConfigScreen;
import com.aeroshide.rose_bush.core.RoseBushSelfConfig;
import com.aeroshide.rose_bush.core.LogManager;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

//? if >=1.21 {
import net.minecraft.client.gui.screens.options.OptionsScreen;
//?} else {
/*import net.minecraft.client.gui.screens.OptionsScreen;
*///?}

public final class RoseBushTestClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        if (!"true".equalsIgnoreCase(System.getProperty("rosebush.test.enabled"))) {
            return;
        }
        arm();
    }

    private static void arm() {
        Thread watcher = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    long deadline = System.currentTimeMillis() + 90000L;
                    int readyTicks = 0;
                    final AtomicBoolean ran = new AtomicBoolean(false);
                    while (System.currentTimeMillis() < deadline && !ran.get()) {
                        final Minecraft mc = Minecraft.getInstance();
                        if (mc != null && GuiCompatAbstraction.getCurrentScreen(mc) != null && !GuiCompatAbstraction.hasLoadingOverlay(mc)) {
                            readyTicks++;
                            if (readyTicks >= 8) {
                                mc.execute(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (GuiCompatAbstraction.hasLoadingOverlay(mc)) {
                                            return;
                                        }
                                        if (ran.compareAndSet(false, true)) {
                                            runAssertions(mc);
                                        }
                                    }
                                });
                                Thread.sleep(500L);
                                if (ran.get()) {
                                    return;
                                }
                                readyTicks = 0;
                                continue;
                            }
                        } else {
                            readyTicks = 0;
                        }
                        Thread.sleep(250L);
                    }
                    if (!ran.get()) {
                        LogManager.LOGGER.error("ROSEBUSH_TEST_FAILED: timed out waiting for title screen");
                    }
                } catch (Throwable t) {
                    LogManager.LOGGER.error("ROSEBUSH_TEST_FAILED: {}", t.getMessage(), t);
                }
            }
        }, "RoseBush-Test");
        watcher.setDaemon(true);
        watcher.start();
    }

    private static void runAssertions(Minecraft mc) {
        try {
            Path cfgPath = RoseBushSelfConfig.CONFIG.getConfigPath();
            if (!Files.exists(cfgPath)) {
                throw new AssertionError("Missing config file: " + cfgPath);
            }
            String json = new String(Files.readAllBytes(cfgPath), StandardCharsets.UTF_8);
            if (!json.contains("\".apiVersion\"") || !json.contains("\".modVersion\"") || !json.contains("\".dataVersion\"")) {
                throw new AssertionError("Config JSON missing metadata headers: " + json);
            }
            if (!json.contains("\"optionsButton\"") || !json.contains("\"checkForUpdates\"")) {
                throw new AssertionError("Config JSON missing self-config fields: " + json);
            }

            String translated = I18n.get("rose_bush.gui.config.title");
            if (!"Rose Bush Config Menu".equals(translated)) {
                throw new AssertionError("Fallback lang resolution failed, got: " + translated);
            }

            Screen titleScreen = GuiCompatAbstraction.getCurrentScreen(mc);
            //? if >=26.1 && <26.3 {
            /*OptionsScreen optionsScreen = new OptionsScreen(titleScreen, mc.options, false);
            *///?} else {
            OptionsScreen optionsScreen = new OptionsScreen(titleScreen, mc.options);
            //?}
            GuiCompatAbstraction.setScreen(mc, optionsScreen);

            ModConfigScreen modListScreen = new ModConfigScreen(optionsScreen);
            GuiCompatAbstraction.setScreen(mc, modListScreen);

            ConfigScreen configScreen = new ConfigScreen(RoseBushSelfConfig.CONFIG, modListScreen);
            GuiCompatAbstraction.setScreen(mc, configScreen);
            configScreen.setSearchFilter("button");
            configScreen.setSearchFilter("");

            RoseBushSelfConfig.OPTIONS_BUTTON.set(RoseBushSelfConfig.OptionsButtonMode.HIDDEN);
            if (RoseBushSelfConfig.OPTIONS_BUTTON.isDefault()) {
                throw new AssertionError("Expected OPTIONS_BUTTON not to be default after set(HIDDEN)");
            }
            RoseBushSelfConfig.OPTIONS_BUTTON.reset();
            if (!RoseBushSelfConfig.OPTIONS_BUTTON.isDefault()) {
                throw new AssertionError("Expected OPTIONS_BUTTON to be default after reset()");
            }
            configScreen.onClose();

            if (Boolean.TRUE.equals(RoseBushSelfConfig.CHECK_FOR_UPDATES.get())) {
                throw new AssertionError("Expected CHECK_FOR_UPDATES to default to false");
            }
            RoseBushSelfConfig.CHECK_FOR_UPDATES.set(true);
            UpdateChecker.register("rose_bush", new UpdateProvider() {
                @Override
                public UpdateResult check(UpdateContext context) {
                    return UpdateResult.available("9.9.9", "https://example.com/rose_bush");
                }
            });
            UpdateChecker.refreshAllAsync();
            long waitEnd = System.currentTimeMillis() + 5000L;
            Optional<UpdateResult> res = Optional.empty();
            while (System.currentTimeMillis() < waitEnd) {
                res = UpdateChecker.getCachedResult("rose_bush");
                if (res.isPresent()) {
                    break;
                }
                Thread.sleep(50L);
            }
            RoseBushSelfConfig.CHECK_FOR_UPDATES.reset();
            if (!res.isPresent() || res.get().getStatus() != UpdateResult.Status.UPDATE_AVAILABLE) {
                throw new AssertionError("Update checker did not cache expected UPDATE_AVAILABLE result");
            }

            if (!"ok".equals(TextCompat.literal("ok").getString())) {
                throw new AssertionError("TextCompat.literal failed");
            }
            if (TextCompat.translatable("rose_bush.gui.config.title") == null) {
                throw new AssertionError("TextCompat.translatable returned null");
            }
            if (CommandCompat.requirePermission(2) == null || CommandCompat.playerArgument() == null) {
                throw new AssertionError("CommandCompat helpers returned null");
            }
            WorldConfigBuilder worldBuilder = WorldConfig.builder("rose_bush_test_world").file("test_world.json").dataVersion(1);
            WorldOption<Double> worldMult = worldBuilder.doubleOption("mult", 2.5).bounds(0.0, 100.0).register();
            WorldConfig worldCfg = worldBuilder.buildAndRegister();
            if (!"test_world.json".equals(worldCfg.getRelativePath()) || !Double.valueOf(2.5).equals(worldMult.getDefault())) {
                throw new AssertionError("WorldConfig builder registration failed");
            }
            boolean rejectedEscape = false;
            try {
                WorldPathResolver.resolveSafePath(cfgPath.getParent(), "../escape.json");
            } catch (IllegalArgumentException expected) {
                rejectedEscape = true;
            }
            if (!rejectedEscape) {
                throw new AssertionError("WorldPathResolver failed to reject path traversal");
            }

            LogManager.LOGGER.info("ROSEBUSH_TEST_PASSED");
            mc.stop();
        } catch (Throwable t) {
            LogManager.LOGGER.error("ROSEBUSH_TEST_FAILED: {}", t.getMessage(), t);
            mc.stop();
        }
    }
}
