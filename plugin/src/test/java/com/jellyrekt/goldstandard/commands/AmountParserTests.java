package com.jellyrekt.goldstandard.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import org.bukkit.command.CommandSender;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AmountParserTests {

    @Test
    void parsesAPositiveWholeNumber() {
        Amount amount = parse("7").parsedValue().orElseThrow();

        assertFalse(amount.isAll());
        assertEquals(7, amount.requested());
    }

    @ParameterizedTest
    @ValueSource(strings = {"all", "ALL", "All"})
    void parsesTheLiteralWhateverItsCase(String input) {
        assertTrue(parse(input).parsedValue().orElseThrow().isAll());
    }

    @ParameterizedTest
    @ValueSource(strings = {"banana", "0", "-3", "1.5"})
    void rejectsAnythingElse(String input) {
        assertTrue(parse(input).failure().isPresent());
    }

    @SuppressWarnings("unchecked")
    private static ArgumentParseResult<Amount> parse(String input) {
        return AmountParser.<CommandSender>amountParser()
                .parser()
                .parse(mock(CommandContext.class), CommandInput.of(input));
    }
}
