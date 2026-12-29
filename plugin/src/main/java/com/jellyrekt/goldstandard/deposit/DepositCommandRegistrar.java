package com.jellyrekt.goldstandard.deposit;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.execution.CommandExecutionHandler;
import org.incendo.cloud.parser.standard.IntegerParser;
import org.incendo.cloud.permission.Permission;

public final class DepositCommandRegistrar {

    public static final String PERMISSION = "goldstandard.deposit";

    private final CommandManager<CommandSender> commandManager;
    private final CommandExecutionHandler<Player> handler;

    public DepositCommandRegistrar(
            CommandManager<CommandSender> commandManager, CommandExecutionHandler<Player> handler) {
        this.commandManager = commandManager;
        this.handler = handler;
    }

    public void register() {
        commandManager.command(commandManager.commandBuilder("deposit")
                .senderType(Player.class)
                .required(DepositCommandHandler.AMOUNT_ARGUMENT, IntegerParser.integerParser(1))
                .permission(Permission.of(PERMISSION))
                .handler(handler));
    }
}
