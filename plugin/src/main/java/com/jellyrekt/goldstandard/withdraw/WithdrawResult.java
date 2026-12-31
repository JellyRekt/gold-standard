package com.jellyrekt.goldstandard.withdraw;

/** What a withdrawal attempt came to, and what the player needs to be told about it. */
public final class WithdrawResult {

    public enum Outcome {
        SUCCESS,
        INVALID_AMOUNT
    }

    private final Outcome outcome;
    private final String formattedAmount;
    private final String formattedBalance;

    private WithdrawResult(Outcome outcome, String formattedAmount, String formattedBalance) {
        this.outcome = outcome;
        this.formattedAmount = formattedAmount;
        this.formattedBalance = formattedBalance;
    }

    public static WithdrawResult success(String formattedAmount, String formattedBalance) {
        return new WithdrawResult(Outcome.SUCCESS, formattedAmount, formattedBalance);
    }

    public static WithdrawResult invalidAmount() {
        return new WithdrawResult(Outcome.INVALID_AMOUNT, null, null);
    }

    public Outcome outcome() {
        return outcome;
    }

    /** The amount that was withdrawn, in the provider's own words, for {@link Outcome#SUCCESS}. */
    public String formattedAmount() {
        return formattedAmount;
    }

    /** The balance after the withdrawal, in the provider's own words, for {@link Outcome#SUCCESS}. */
    public String formattedBalance() {
        return formattedBalance;
    }
}
