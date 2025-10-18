package com.onepercent.one_percent.models;

public class MonthAmount {
    private final int month;     // 1..12
    private final double amount; // revenue or cost

    public MonthAmount(int month, double amount) {
        this.month = month;
        this.amount = amount;
    }

    public int getMonth() { return month; }
    public double getAmount() { return amount; }
}
