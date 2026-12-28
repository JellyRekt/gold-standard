package com.jellyrekt.goldstandard.deposit;

import java.math.BigDecimal;

/** What a deposit attempt came to, and what the player needs to be told about it. */
public final class DepositResult {

    public enum Outcome {
        SUCCESS,
        COMMODITY_NOT_RECORDED
    }

    private final Outcome outcome;
    private final BigDecimal balance;

    private DepositResult(Outcome outcome, BigDecimal balance) {
        this.outcome = outcome;
        this.balance = balance;
    }

    public static DepositResult success(BigDecimal balance) {
        return new DepositResult(Outcome.SUCCESS, balance);
    }

    public static DepositResult commodityNotRecorded() {
        return new DepositResult(Outcome.COMMODITY_NOT_RECORDED, null);
    }

    public Outcome outcome() {
        return outcome;
    }

    public BigDecimal balance() {
        return balance;
    }
}
