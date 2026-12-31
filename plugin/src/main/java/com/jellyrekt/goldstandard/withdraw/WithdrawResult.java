package com.jellyrekt.goldstandard.withdraw;

/** What a withdrawal attempt came to, and what the player needs to be told about it. */
public final class WithdrawResult {

    public enum Outcome {
        INVALID_AMOUNT
    }

    private final Outcome outcome;

    private WithdrawResult(Outcome outcome) {
        this.outcome = outcome;
    }

    public static WithdrawResult invalidAmount() {
        return new WithdrawResult(Outcome.INVALID_AMOUNT);
    }

    public Outcome outcome() {
        return outcome;
    }
}
