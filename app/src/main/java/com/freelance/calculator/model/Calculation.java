package com.freelance.calculator.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "calculations")
public class Calculation {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private double orderAmount;
    private String taxSystem;
    private String platform;
    private double hoursSpent;
    private double hourlyRate;
    private double netProfit;
    private double realProfit;
    private double profitability;
    private Date calculationDate;

    // Пустой конструктор для Room
    public Calculation() {
    }

    // Конструктор для создания записи
    @Ignore
    public Calculation(double orderAmount, String taxSystem, String platform,
                       double hoursSpent, double hourlyRate,
                       double netProfit, double realProfit, double profitability) {
        this.orderAmount = orderAmount;
        this.taxSystem = taxSystem;
        this.platform = platform;
        this.hoursSpent = hoursSpent;
        this.hourlyRate = hourlyRate;
        this.netProfit = netProfit;
        this.realProfit = realProfit;
        this.profitability = profitability;
        this.calculationDate = new Date();
    }

    // Геттеры
    public int getId() { return id; }
    public double getOrderAmount() { return orderAmount; }
    public String getTaxSystem() { return taxSystem; }
    public String getPlatform() { return platform; }
    public double getHoursSpent() { return hoursSpent; }
    public double getHourlyRate() { return hourlyRate; }
    public double getNetProfit() { return netProfit; }
    public double getRealProfit() { return realProfit; }
    public double getProfitability() { return profitability; }
    public Date getCalculationDate() { return calculationDate; }

    // Сеттеры
    public void setId(int id) { this.id = id; }
    public void setOrderAmount(double orderAmount) { this.orderAmount = orderAmount; }
    public void setTaxSystem(String taxSystem) { this.taxSystem = taxSystem; }
    public void setPlatform(String platform) { this.platform = platform; }
    public void setHoursSpent(double hoursSpent) { this.hoursSpent = hoursSpent; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
    public void setNetProfit(double netProfit) { this.netProfit = netProfit; }
    public void setRealProfit(double realProfit) { this.realProfit = realProfit; }
    public void setProfitability(double profitability) { this.profitability = profitability; }
    public void setCalculationDate(Date calculationDate) { this.calculationDate = calculationDate; }
}
