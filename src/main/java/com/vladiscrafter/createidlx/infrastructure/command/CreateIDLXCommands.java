package com.vladiscrafter.createidlx.infrastructure.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.vladiscrafter.createidlx.config.CIDLXServer;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.function.Function;

public class CreateIDLXCommands {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("createidlx")
			.requires(cs -> cs.hasPermission(0))
                .then(GlobalDisplayLinkManagementCommands.register())
				/*.then(TargetedDisplayLinkManagementCommands.register())*/;

		dispatcher.register(root);
	}

	/*public static MutableComponent prefixed(MutableComponent message, boolean failure) {
		return Component.empty().append(Component.literal("[Create: IDLX]: ")
						.withStyle(ChatFormatting.BOLD, (failure ? ChatFormatting.RED : ChatFormatting.GOLD)))
				.append(message.withStyle(ChatFormatting.RESET, failure ? ChatFormatting.RED : ChatFormatting.WHITE));
	}*/
}
