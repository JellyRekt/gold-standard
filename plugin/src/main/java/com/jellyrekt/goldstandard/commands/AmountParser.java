package com.jellyrekt.goldstandard.commands;

import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.parser.standard.IntegerParser;

/** Reads a positive whole number, or {@value #ALL} for as much as the player can have. */
public final class AmountParser<C> implements ArgumentParser<C, Amount> {

    public static final String ALL = "all";

    private final IntegerParser<C> numbers = new IntegerParser<>(1, Integer.MAX_VALUE);

    public static <C> ParserDescriptor<C, Amount> amountParser() {
        return ParserDescriptor.of(new AmountParser<>(), Amount.class);
    }

    @Override
    public ArgumentParseResult<Amount> parse(CommandContext<C> context, CommandInput input) {
        if (ALL.equalsIgnoreCase(input.peekString())) {
            input.readString();
            return ArgumentParseResult.success(Amount.all());
        }
        return numbers.parse(context, input).mapSuccess(Amount::of);
    }
}
