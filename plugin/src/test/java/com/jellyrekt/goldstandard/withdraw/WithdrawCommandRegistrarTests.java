package com.jellyrekt.goldstandard.withdraw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;

import com.jellyrekt.goldstandard.commands.Amount;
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

class WithdrawCommandRegistrarTests {

    private CommandManagerFixture commandManager;
    private CommandExecutionHandler<Player> handler;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        commandManager = new CommandManagerFixture();
        handler = mock(CommandExecutionHandler.class);
        new WithdrawCommandRegistrar(commandManager, handler).register();
    }

    @Test
    void takesAnAmountAndRoutesItToTheHandler() {
        Command<?> command = commandManager.command("withdraw");

        List<CommandComponent<?>> components = List.copyOf(command.components());
        assertEquals("withdraw", components.get(0).name());
        assertEquals("amount", components.get(1).name());
        assertEquals(TypeToken.get(Amount.class), components.get(1).valueType());
        assertSame(handler, command.commandExecutionHandler());
    }

    @Test
    void requiresThePermission() {
        assertEquals(
                "goldstandard.withdraw", commandManager.command("withdraw").commandPermission().permissionString());
    }

    @Test
    void acceptsOnlyPlayers() {
        assertEquals(Optional.of(TypeToken.get(Player.class)), commandManager.command("withdraw").senderType());
    }
}
