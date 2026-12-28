package com.jellyrekt.goldstandard.deposit;

/** What a deposit attempt came to, and what the player needs to be told about it. */
public final class DepositResult {

    public enum Outcome {
        SUCCESS,
        INVALID_AMOUNT,
        NOT_ENOUGH_ITEMS,
        ECONOMY_UNAVAILABLE,
        CURRENCY_UNAVAILABLE,
        ACCOUNT_UNAVAILABLE,
        COMMODITY_NOT_RECORDED,
        REJECTED
    }

    private final Outcome outcome;
    private final String formattedAmount;
    private final String formattedBalance;
    private final int held;
    private final String reason;

    private DepositResult(
            Outcome outcome, String formattedAmount, String formattedBalance, int held, String reason) {
        this.outcome = outcome;
        this.formattedAmount = formattedAmount;
        this.formattedBalance = formattedBalance;
        this.held = held;
        this.reason = reason;
    }

    private DepositResult(Outcome outcome) {
        this(outcome, null, null, 0, null);
    }

    public static DepositResult success(String formattedAmount, String formattedBalance) {
        return new DepositResult(Outcome.SUCCESS, formattedAmount, formattedBalance, 0, null);
    }

    public static DepositResult invalidAmount() {
        return new DepositResult(Outcome.INVALID_AMOUNT);
    }

    public static DepositResult notEnoughItems(int held) {
        return new DepositResult(Outcome.NOT_ENOUGH_ITEMS, null, null, held, null);
    }

    public static DepositResult economyUnavailable() {
        return new DepositResult(Outcome.ECONOMY_UNAVAILABLE);
    }

    public static DepositResult currencyUnavailable() {
        return new DepositResult(Outcome.CURRENCY_UNAVAILABLE);
    }

    public static DepositResult accountUnavailable() {
        return new DepositResult(Outcome.ACCOUNT_UNAVAILABLE);
    }

    public static DepositResult commodityNotRecorded() {
        return new DepositResult(Outcome.COMMODITY_NOT_RECORDED);
    }

    public static DepositResult rejected(String reason) {
        return new DepositResult(Outcome.REJECTED, null, null, 0, reason);
    }

    public Outcome outcome() {
        return outcome;
    }

    /** The amount that was deposited, in the provider's own words, for {@link Outcome#SUCCESS}. */
    public String formattedAmount() {
        return formattedAmount;
    }

    /** The balance after the deposit, in the provider's own words, for {@link Outcome#SUCCESS}. */
    public String formattedBalance() {
        return formattedBalance;
    }

    /** How much of the commodity the player actually held, for {@link Outcome#NOT_ENOUGH_ITEMS}. */
    public int held() {
        return held;
    }

    /** The provider's own explanation, for {@link Outcome#REJECTED}. */
    public String reason() {
        return reason;
    }
}
