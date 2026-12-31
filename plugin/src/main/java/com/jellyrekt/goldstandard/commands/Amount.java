package com.jellyrekt.goldstandard.commands;

/** How much a player asked for: a number of the commodity. */
public final class Amount {

    private final int requested;

    private Amount(int requested) {
        this.requested = requested;
    }

    public static Amount of(int requested) {
        return new Amount(requested);
    }

    public int requested() {
        return requested;
    }
}
