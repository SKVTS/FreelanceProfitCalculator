package com.freelance.calculator.model;

public enum TaxSystem {
    SELF_EMPLOYED("Самозанятый (НПД)", 0.06, "6% от дохода, без страховых взносов"),
    USN_INCOME("УСН Доходы", 0.06, "6% от дохода, требуется регистрация ИП"),
    USN_INCOME_EXPENSE("УСН Доходы-Расходы", 0.15, "15% от разницы между доходами и расходами");

    private final String displayName;
    private final double rate;
    private final String description;

    TaxSystem(String displayName, double rate, String description) {
        this.displayName = displayName;
        this.rate = rate;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getRate() {
        return rate;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }
}