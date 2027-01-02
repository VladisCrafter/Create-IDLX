package com.vladiscrafter.createidlx.infrastructure.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.vladiscrafter.createidlx.config.CIDLXConfigs;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

@SuppressWarnings("SpellCheckingInspection")
public class GlobalDisplayLinkManagementCommands {
    public static ArgumentBuilder<CommandSourceStack, ?> register() {
        return Commands.literal("displaylinks")
                .requires(ctx -> ctx.hasPermission(3))
                .executes(ctx -> getPassiveUpdatesSuppressionState(ctx.getSource()))
                .then(Commands.literal("passiveupdates")
                        .executes(ctx -> getPassiveUpdatesSuppressionState(ctx.getSource()))
                        .then(Commands.literal("suppress")
                                .executes(ctx ->
                                        setPassiveUpdatesSuppressionState(ctx.getSource(), true)))
                        .then(Commands.literal("reactivate")
                                .executes(ctx ->
                                        setPassiveUpdatesSuppressionState(ctx.getSource(), false)))
                        .then(Commands.literal("set")
                                .then(Commands.argument("enable", BoolArgumentType.bool())
                                        .executes(ctx ->
                                                setPassiveUpdatesSuppressionState(ctx.getSource(), !BoolArgumentType.getBool(ctx, "enable")))))
                        .then(Commands.literal("query")
                                .executes(ctx -> getPassiveUpdatesSuppressionState(ctx.getSource()))));
    }

    private static boolean getPassiveUpdatesSuppressionStateBool() {
        return CIDLXConfigs.server.suppressPassiveDisplayLinkUpdates.get();
    }

    public static int getPassiveUpdatesSuppressionState(CommandSourceStack css) {
        boolean suppressed = getPassiveUpdatesSuppressionStateBool();
        css.sendSuccess(() -> Component.translatable("command.createidlx.displaylinks.passiveupdates.query."
                        + (suppressed ? "suppressed" : "active") + ".success"), false);
        return 1;
    }

    public static int setPassiveUpdatesSuppressionState(CommandSourceStack css, boolean suppress) {
        boolean suppressed = getPassiveUpdatesSuppressionStateBool();
        if (suppress == suppressed) {
            css.sendFailure(Component.translatable("command.createidlx.displaylinks.passiveupdates." + (suppressed ? "suppress" : "reactivate") + ".failure"));
        } else {
            CIDLXConfigs.server.suppressPassiveDisplayLinkUpdates.set(suppress);
            css.sendSuccess(() -> Component.translatable("command.createidlx.displaylinks.passiveupdates." + (suppress ? "suppress" : "reactivate") + ".success"), false);
        }
        return suppress != suppressed ? 1 : 0;
    }
}