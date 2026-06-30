package com.freelance.calculator.model;

public enum FreelancePlatform {
    KWORK("Kwork", 0.05, "5% комиссия + 2% за вывод"),
    FL_RU("fl.ru", 0.10, "10% комиссия за проект"),
    PROFI("Profi.ru", 0.15, "15% комиссия за заказ"),
    DIRECT("Прямой заказ", 0.00, "Без комиссии");

    private final String displayName;
    private final double commission;
    private final String description;

    FreelancePlatform(String displayName, double commission, String description) {
        this.displayName = displayName;
        this.commission = commission;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getCommission() {
        return commission;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }
}