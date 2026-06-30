package com.freelance.calculator.model;

public class ProfitResult {
    private double netProfit;          // Чистая прибыль
    private double realProfit;         // Реальная прибыль (с учетом времени)
    private double profitability;      // Рентабельность %
    private double taxAmount;          // Сумма налога
    private double commissionAmount;   // Сумма комиссий

    public ProfitResult(double netProfit, double realProfit, double profitability,
                        double taxAmount, double commissionAmount) {
        this.netProfit = netProfit;
        this.realProfit = realProfit;
        this.profitability = profitability;
        this.taxAmount = taxAmount;
        this.commissionAmount = commissionAmount;
    }

    // Геттеры
    public double getNetProfit() { return netProfit; }
    public double getRealProfit() { return realProfit; }
    public double getProfitability() { return profitability; }
    public double getTaxAmount() { return taxAmount; }
    public double getCommissionAmount() { return commissionAmount; }

    // Сеттеры (если понадобятся)
    public void setNetProfit(double netProfit) { this.netProfit = netProfit; }
    public void setRealProfit(double realProfit) { this.realProfit = realProfit; }
    public void setProfitability(double profitability) { this.profitability = profitability; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }
    public void setCommissionAmount(double commissionAmount) { this.commissionAmount = commissionAmount; }
}