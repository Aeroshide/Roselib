package com.aeroshide.rose_bush.api.compat;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

@FunctionalInterface
public interface CommandRegistrar {
    void register(CommandDispatcher<CommandSourceStack> dispatcher);
}
