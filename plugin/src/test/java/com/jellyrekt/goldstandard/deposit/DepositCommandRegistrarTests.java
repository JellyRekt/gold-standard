package com.jellyrekt.goldstandard.deposit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;

import com.jellyrekt.goldstandard.commands.CommandManagerFixture;
import io.leangen.geantyref.TypeToken;
import java.util.List;
import java.util.Optional;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.component.CommandComponent;
import org.incendo.cloud.execution.CommandExecutionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DepositCommandRegistrarTests {

    private CommandManagerFixture commandManager;
    private CommandExecutionHandler<Player> handler;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        commandManager = new CommandManagerFixture();
        handler = mock(CommandExecutionHandler.class);
        new DepositCommandRegistrar(commandManager, handler).register();
    }

    @Test
    void takesAnAmountAndRoutesItToTheHandler() {
        Command<?> command = commandManager.command("deposit");

        List<CommandComponent<?>> components = List.copyOf(command.components());
        assertEquals("deposit", components.get(0).name());
        assertEquals("amount", components.get(1).name());
        assertSame(handler, command.commandExecutionHandler());
    }

    @Test
    void requiresThePermission() {
        assertEquals("goldstandard.deposit", commandManager.command("deposit").commandPermission().permissionString());
    }

    @Test
    void acceptsOnlyPlayers() {
        assertEquals(
                Optional.of(TypeToken.get(Player.class)), commandManager.command("deposit").senderType());
    }
}
