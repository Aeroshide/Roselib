package com.aeroshide.rose_bush.api.compat;

import net.minecraft.network.chat.Component;
//? if <1.19 {
/*import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
*///?}

public final class TextCompat {
    private TextCompat() {
    }

    public static Component literal(String text) {
        String safe = text != null ? text : "";
        //? if >=1.19 {
        return Component.literal(safe);
        //?} else {
        /*return new TextComponent(safe);
        *///?}
    }

    public static Component translatable(String key, Object... args) {
        //? if >=1.19 {
        return Component.translatable(key, args);
        //?} else {
        /*return new TranslatableComponent(key, args);
        *///?}
    }

    public static Component empty() {
        return literal("");
    }
}
