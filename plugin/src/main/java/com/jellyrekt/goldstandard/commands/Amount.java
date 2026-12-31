package com.jellyrekt.goldstandard.commands;

/** How much a player asked for: a number of the commodity, or as much as they can have. */
public final class Amount {

    private static final Amount ALL = new Amount(null);

    private final Integer requested;

    private Amount(Integer requested) {
        this.requested = requested;
    }

    public static Amount all() {
        return ALL;
    }

    public static Amount of(int requested) {
        return new Amount(requested);
    }

    public boolean isAll() {
        return requested == null;
    }

    /**
     * @throws NullPointerException if this is {@link #all()}, which names no number
     */
    public int requested() {
        return requested;
    }

    public int orAtMost(int maximum) {
        return isAll() ? maximum : Math.min(requested, maximum);
    }
}
