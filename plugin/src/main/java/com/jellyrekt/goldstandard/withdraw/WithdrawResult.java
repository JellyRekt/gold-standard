package com.jellyrekt.goldstandard.withdraw;

/** What a withdrawal attempt came to, and what the player needs to be told about it. */
public final class WithdrawResult {

    public enum Outcome {
        SUCCESS,
        INVALID_AMOUNT,
        NOTHING_TO_WITHDRAW,
        NO_ACCOUNT,
        ECONOMY_UNAVAILABLE,
        CURRENCY_UNAVAILABLE,
        COMMODITY_NOT_RECORDED,
        REJECTED,
        ITEMS_NOT_GIVEN
    }

    /** What held a withdrawal below what was asked for. */
    public enum Cap {
        NONE,
        BALANCE,
        INVENTORY
    }

    private final Outcome outcome;
    private final String formattedAmount;
    private final String formattedBalance;
    private final Cap cap;
    private final String reason;

    private WithdrawResult(
            Outcome outcome, String formattedAmount, String formattedBalance, Cap cap, String reason) {
        this.outcome = outcome;
        this.formattedAmount = formattedAmount;
        this.formattedBalance = formattedBalance;
        this.cap = cap;
        this.reason = reason;
    }

    private WithdrawResult(Outcome outcome, String formattedAmount, String formattedBalance, Cap cap) {
        this(outcome, formattedAmount, formattedBalance, cap, null);
    }

    public static WithdrawResult rejected(String reason) {
        return new WithdrawResult(Outcome.REJECTED, null, null, Cap.NONE, reason);
    }

    public static WithdrawResult success(String formattedAmount, String formattedBalance, Cap cap) {
        return new WithdrawResult(Outcome.SUCCESS, formattedAmount, formattedBalance, cap);
    }

    public static WithdrawResult nothingToWithdraw(Cap cap) {
        return new WithdrawResult(Outcome.NOTHING_TO_WITHDRAW, null, null, cap);
    }

    public static WithdrawResult noAccount() {
        return new WithdrawResult(Outcome.NO_ACCOUNT, null, null, Cap.NONE);
    }

    public static WithdrawResult itemsNotGiven() {
        return new WithdrawResult(Outcome.ITEMS_NOT_GIVEN, null, null, Cap.NONE);
    }

    public static WithdrawResult economyUnavailable() {
        return new WithdrawResult(Outcome.ECONOMY_UNAVAILABLE, null, null, Cap.NONE);
    }

    public static WithdrawResult currencyUnavailable() {
        return new WithdrawResult(Outcome.CURRENCY_UNAVAILABLE, null, null, Cap.NONE);
    }

    public static WithdrawResult commodityNotRecorded() {
        return new WithdrawResult(Outcome.COMMODITY_NOT_RECORDED, null, null, Cap.NONE);
    }

    public static WithdrawResult invalidAmount() {
        return new WithdrawResult(Outcome.INVALID_AMOUNT, null, null, Cap.NONE);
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

    /**
     * What held the withdrawal below what was asked for, for {@link Outcome#SUCCESS}, and what left
     * nothing to withdraw at all, for {@link Outcome#NOTHING_TO_WITHDRAW}.
     */
    public Cap cap() {
        return cap;
    }

    /** The provider's own explanation, for {@link Outcome#REJECTED}. */
    public String reason() {
        return reason;
    }
}
