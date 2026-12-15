package com.mossshade.soullink.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mossshade.soullink.Constants;
import com.mossshade.soullink.pool.PoolAPI;
import com.mossshade.soullink.utils.LocalizedText;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;

public class Reset implements Command<CommandSourceStack> {

	public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
		root.then(Commands.literal(Constants.COMMAND_RESET)
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_MODERATORS))
				.executes(new Reset())
		);

	}

	@Override
	public int run(CommandContext<CommandSourceStack> context) {
		CommandSourceStack serverCommandSource = context.getSource();
		MinecraftServer minecraftServer = serverCommandSource.getServer();

		PoolAPI.get(minecraftServer).reset();

		serverCommandSource.sendSuccess(() -> LocalizedText.getTranslatableWithFallback(Constants.COMMAND_RESET_MESSAGE), false);

		return Command.SINGLE_SUCCESS;
	}

}
