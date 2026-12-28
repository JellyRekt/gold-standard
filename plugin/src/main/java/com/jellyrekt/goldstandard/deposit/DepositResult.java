package com.jellyrekt.goldstandard.deposit;

import java.math.BigDecimal;

/** What a deposit attempt came to, and what the player needs to be told about it. */
public final class DepositResult {

    public enum Outcome {
        SUCCESS,
        INVALID_AMOUNT,
        NOT_ENOUGH_ITEMS,
        ECONOMY_UNAVAILABLE,
        CURRENCY_UNAVAILABLE,
        ACCOUNT_UNAVAILABLE,
        REJECTED,
        COMMODITY_NOT_RECORDED
    }

    private final Outcome outcome;
    private final BigDecimal balance;
    private final int held;
    private final String reason;

    private DepositResult(Outcome outcome, BigDecimal balance, int held, String reason) {
        this.outcome = outcome;
        this.balance = balance;
        this.held = held;
        this.reason = reason;
    }

    private DepositResult(Outcome outcome) {
        this(outcome, null, 0, null);
    }

    public static DepositResult success(BigDecimal balance) {
        return new DepositResult(Outcome.SUCCESS, balance, 0, null);
    }

    public static DepositResult invalidAmount() {
        return new DepositResult(Outcome.INVALID_AMOUNT);
    }

    public static DepositResult notEnoughItems(int held) {
        return new DepositResult(Outcome.NOT_ENOUGH_ITEMS, null, held, null);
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

    public static DepositResult rejected(String reason) {
        return new DepositResult(Outcome.REJECTED, null, 0, reason);
    }

    public static DepositResult commodityNotRecorded() {
        return new DepositResult(Outcome.COMMODITY_NOT_RECORDED);
    }

    public Outcome outcome() {
        return outcome;
    }

    public BigDecimal balance() {
        return balance;
    }

    /** The provider's own explanation, for {@link Outcome#REJECTED}. */
    public String reason() {
        return reason;
    }

    /** How much of the commodity the player actually held, for {@link Outcome#NOT_ENOUGH_ITEMS}. */
    public int held() {
        return held;
    }
}
