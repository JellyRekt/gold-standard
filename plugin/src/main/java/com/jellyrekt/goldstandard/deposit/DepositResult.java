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
        COMMODITY_NOT_RECORDED
    }

    private final Outcome outcome;
    private final BigDecimal balance;
    private final int held;

    private DepositResult(Outcome outcome, BigDecimal balance, int held) {
        this.outcome = outcome;
        this.balance = balance;
        this.held = held;
    }

    public static DepositResult success(BigDecimal balance) {
        return new DepositResult(Outcome.SUCCESS, balance, 0);
    }

    public static DepositResult invalidAmount() {
        return new DepositResult(Outcome.INVALID_AMOUNT, null, 0);
    }

    public static DepositResult notEnoughItems(int held) {
        return new DepositResult(Outcome.NOT_ENOUGH_ITEMS, null, held);
    }

    public static DepositResult economyUnavailable() {
        return new DepositResult(Outcome.ECONOMY_UNAVAILABLE, null, 0);
    }

    public static DepositResult currencyUnavailable() {
        return new DepositResult(Outcome.CURRENCY_UNAVAILABLE, null, 0);
    }

    public static DepositResult commodityNotRecorded() {
        return new DepositResult(Outcome.COMMODITY_NOT_RECORDED, null, 0);
    }

    public Outcome outcome() {
        return outcome;
    }

    public BigDecimal balance() {
        return balance;
    }

    /** How much of the commodity the player actually held, for {@link Outcome#NOT_ENOUGH_ITEMS}. */
    public int held() {
        return held;
    }
}
