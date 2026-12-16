package it.hurts.shatterbyte.shatterlib.module.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import it.hurts.shatterbyte.shatterlib.module.config.ConfigManager;
import it.hurts.shatterbyte.shatterlib.module.config.network.TestScreenPacket;
import it.hurts.shatterbyte.shatterlib.module.network.ShatterLibNetwork;
import it.hurts.shatterbyte.shatterlib.platform.ShatterLibServices;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.Permissions;

public class ShatterLibCommand {
    private static final PermissionProviderCheck<CommandSourceStack> ADMIN = new PermissionProviderCheck<>(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext, Commands.CommandSelection commandSelection) {
        dispatcher.register(getBuilder());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> getBuilder() {
        LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal("shatterlib").requires(ADMIN)
                .then(Commands.literal("config")
                        .then(Commands.literal("reload")
                                .then(Commands.literal("all")
                                        .executes(context -> {
                                            int counter = 0;
                                            //boolean isAdmin = context.getSource().permissions().hasPermission(Permissions.COMMANDS_OWNER);

                                            for (String path : ConfigManager.getCommonAndServerPaths()) {
                                                if (!ConfigManager.reload(path, context.getSource().getServer())) {
                                                    context.getSource().sendFailure(Component.literal("Failed to reload: ").append(Component.literal("["+path+"]").withStyle(ChatFormatting.GRAY)));
                                                    continue;
                                                }

                                                counter++;
                                            }

                                            context.getSource().sendSystemMessage(Component.literal(counter + " configs reloaded successfully!"));
                                            return Command.SINGLE_SUCCESS;
                                        }))
                                .then(Commands.argument("path", StringArgument.string())
                                        .suggests(SuggestionProviders.serverOnly((server, context, suggestions) -> SuggestionContext.suggest(ConfigManager.getCommonAndServerPaths().stream().map(string -> '"'+string+'"'), suggestions)))
                                        .executes(context -> {
                                            String path = StringArgument.getString(context, "path");
                                            if (!ConfigManager.reload(path, context.getSource().getServer())) {
                                                context.getSource().sendFailure(Component.literal("Failed to reload: "+path));
                                                return 0;
                                            }

                                            context.getSource().sendSystemMessage(Component.literal("["+path+"]").withStyle(ChatFormatting.GRAY).append(Component.literal(" reloaded successfully!").withStyle(ChatFormatting.WHITE)));
                                            return Command.SINGLE_SUCCESS;
                                        })))
                );

        if (ShatterLibServices.platform().isDevelopmentEnvironment()) {
            builder.then(Commands.literal("animatorSystemTestScreen")
                    .executes(component -> {
                        if (component.getSource().getPlayer() == null) {
                            component.getSource().sendFailure(Component.literal("This command should be ran by a player.").withStyle(ChatFormatting.RED));
                        }

                        ShatterLibNetwork.sendToPlayer(component.getSource().getPlayer(), new TestScreenPacket());
                        return Command.SINGLE_SUCCESS;
                    }));
        }

        return builder;
    }
}
