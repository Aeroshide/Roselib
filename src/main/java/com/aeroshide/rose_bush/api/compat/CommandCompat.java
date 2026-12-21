package com.aeroshide.rose_bush.api.compat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Predicate;

//? if >=1.20 {
import java.util.function.Supplier;
//?}

//? if >=1.19 {
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandBuildContext;
//?} else {
/*import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
*///?}

//? if >=26.4 {
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.server.permissions.PermissionCheck;
//?} elif >=1.21.11 {
/*import net.minecraft.server.permissions.PermissionCheck;
*///?}

//? if <26.4 {
/*import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
*///?}

public final class CommandCompat {
    private CommandCompat() {
    }

    public static void register(final CommandRegistrar registrar) {
        if (registrar == null) {
            throw new IllegalArgumentException("registrar cannot be null");
        }
        //? if >=1.19 {
        CommandRegistrationCallback.EVENT.register(new CommandRegistrationCallback() {
            @Override
            public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment) {
                registrar.register(dispatcher);
            }
        });
        //?} else {
        /*CommandRegistrationCallback.EVENT.register(new CommandRegistrationCallback() {
            @Override
            public void register(CommandDispatcher<CommandSourceStack> dispatcher, boolean dedicated) {
                registrar.register(dispatcher);
            }
        });
        *///?}
    }

    public static LiteralArgumentBuilder<CommandSourceStack> literal(String name) {
        return Commands.literal(name);
    }

    public static <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(String name, ArgumentType<T> type) {
        return Commands.argument(name, type);
    }

    public static ArgumentType<EntitySelector> playerArgument() {
        return EntityArgument.player();
    }

    public static ArgumentType<Double> doubleArgument() {
        //? if >=26.4 {
        return DoubleArgument.doubleArg();
        //?} else {
        /*return DoubleArgumentType.doubleArg();
        *///?}
    }

    public static ArgumentType<Double> doubleArgument(double min) {
        //? if >=26.4 {
        return DoubleArgument.doubleArg(min);
        //?} else {
        /*return DoubleArgumentType.doubleArg(min);
        *///?}
    }

    public static ArgumentType<Double> doubleArgument(double min, double max) {
        //? if >=26.4 {
        return DoubleArgument.doubleArg(min, max);
        //?} else {
        /*return DoubleArgumentType.doubleArg(min, max);
        *///?}
    }

    public static double getDouble(CommandContext<CommandSourceStack> ctx, String name) {
        //? if >=26.4 {
        return DoubleArgument.getDouble(ctx, name);
        //?} else {
        /*return DoubleArgumentType.getDouble(ctx, name);
        *///?}
    }

    public static ArgumentType<Integer> integerArgument() {
        //? if >=26.4 {
        return IntegerArgument.integer();
        //?} else {
        /*return IntegerArgumentType.integer();
        *///?}
    }

    public static ArgumentType<Integer> integerArgument(int min) {
        //? if >=26.4 {
        return IntegerArgument.integer(min);
        //?} else {
        /*return IntegerArgumentType.integer(min);
        *///?}
    }

    public static ArgumentType<Integer> integerArgument(int min, int max) {
        //? if >=26.4 {
        return IntegerArgument.integer(min, max);
        //?} else {
        /*return IntegerArgumentType.integer(min, max);
        *///?}
    }

    public static int getInteger(CommandContext<CommandSourceStack> ctx, String name) {
        //? if >=26.4 {
        return IntegerArgument.getInteger(ctx, name);
        //?} else {
        /*return IntegerArgumentType.getInteger(ctx, name);
        *///?}
    }

    public static ArgumentType<Boolean> boolArgument() {
        //? if >=26.4 {
        return BooleanArgument.bool();
        //?} else {
        /*return BoolArgumentType.bool();
        *///?}
    }

    public static boolean getBool(CommandContext<CommandSourceStack> ctx, String name) {
        //? if >=26.4 {
        return BooleanArgument.getBool(ctx, name);
        //?} else {
        /*return BoolArgumentType.getBool(ctx, name);
        *///?}
    }

    public static ServerPlayer getPlayer(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException {
        return EntityArgument.getPlayer(ctx, name);
    }

    public static MinecraftServer getServer(CommandContext<CommandSourceStack> ctx) {
        return ctx.getSource().getServer();
    }

    public static Predicate<CommandSourceStack> requirePermission(final int level) {
        //? if >=1.21.11 {
        return Commands.hasPermission(permissionCheckForLevel(level));
        //?} else {
        /*return new Predicate<CommandSourceStack>() {
            @Override
            public boolean test(CommandSourceStack source) {
                return source.hasPermission(level);
            }
        };
        *///?}
    }

    //? if >=1.21.11 {
    private static PermissionCheck permissionCheckForLevel(int level) {
        //? if >=26.4 {
        if (level <= 0) {
            return CommandPermissionLevels.LEVEL_ALL;
        }
        if (level == 1) {
            return CommandPermissionLevels.LEVEL_MODERATORS;
        }
        if (level == 2) {
            return CommandPermissionLevels.LEVEL_GAMEMASTERS;
        }
        if (level == 3) {
            return CommandPermissionLevels.LEVEL_ADMINS;
        }
        return CommandPermissionLevels.LEVEL_OWNERS;
        //?} else {
        /*if (level <= 0) {
            return Commands.LEVEL_ALL;
        }
        if (level == 1) {
            return Commands.LEVEL_MODERATORS;
        }
        if (level == 2) {
            return Commands.LEVEL_GAMEMASTERS;
        }
        if (level == 3) {
            return Commands.LEVEL_ADMINS;
        }
        return Commands.LEVEL_OWNERS;
        *///?}
    }
    //?}

    public static void sendSuccess(CommandContext<CommandSourceStack> ctx, final Component message, boolean broadcast) {
        //? if >=1.20 {
        ctx.getSource().sendSuccess(new Supplier<Component>() {
            @Override
            public Component get() {
                return message;
            }
        }, broadcast);
        //?} else {
        /*ctx.getSource().sendSuccess(message, broadcast);
        *///?}
    }

    public static void sendSuccess(CommandContext<CommandSourceStack> ctx, String literal, boolean broadcast) {
        sendSuccess(ctx, TextCompat.literal(literal), broadcast);
    }

    public static void sendSuccessTranslatable(CommandContext<CommandSourceStack> ctx, String key, boolean broadcast, Object... args) {
        sendSuccess(ctx, TextCompat.translatable(key, args), broadcast);
    }

    public static void sendFailure(CommandContext<CommandSourceStack> ctx, Component message) {
        ctx.getSource().sendFailure(message);
    }

    public static void sendFailure(CommandContext<CommandSourceStack> ctx, String literal) {
        sendFailure(ctx, TextCompat.literal(literal));
    }

    public static void sendFailureTranslatable(CommandContext<CommandSourceStack> ctx, String key, Object... args) {
        sendFailure(ctx, TextCompat.translatable(key, args));
    }

    public static void executeAsServer(MinecraftServer server, String command) {
        if (server == null || command == null) {
            throw new IllegalArgumentException("server and command cannot be null");
        }
        //? if >=26.4 {
        String prefixed = command.startsWith("/") ? command : "/" + command;
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), prefixed);
        //?} else {
        /*String raw = command.startsWith("/") ? command.substring(1) : command;
        try {
            server.getCommands().getDispatcher().execute(raw, server.createCommandSourceStack());
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException("Failed to execute server command: " + command, e);
        }
        *///?}
    }
}
