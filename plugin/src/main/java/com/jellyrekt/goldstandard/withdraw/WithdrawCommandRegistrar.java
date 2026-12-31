package com.jellyrekt.goldstandard.withdraw;

import com.jellyrekt.goldstandard.commands.AmountParser;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.execution.CommandExecutionHandler;
import org.incendo.cloud.permission.Permission;

public final class WithdrawCommandRegistrar {

    public static final String PERMISSION = "goldstandard.withdraw";

    private final CommandManager<CommandSender> commandManager;
    private final CommandExecutionHandler<Player> handler;

    public WithdrawCommandRegistrar(
            CommandManager<CommandSender> commandManager, CommandExecutionHandler<Player> handler) {
        this.commandManager = commandManager;
        this.handler = handler;
    }

    public void register() {
        commandManager.command(commandManager.commandBuilder("withdraw")
                .senderType(Player.class)
                .required(WithdrawCommandHandler.AMOUNT_ARGUMENT, AmountParser.amountParser())
                .permission(Permission.of(PERMISSION))
                .handler(handler));
    }
}
