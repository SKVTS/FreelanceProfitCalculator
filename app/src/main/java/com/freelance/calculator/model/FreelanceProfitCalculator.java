package com.freelance.calculator.model;

import java.text.DecimalFormat;

public class FreelanceProfitCalculator {

    private static final double WITHDRAWAL_FEE = 0.02; // 2% комиссия за вывод

    /**
     * Рассчитывает чистую прибыль (без учета времени)
     */
    public ProfitResult calculateNetProfit(double orderAmount, TaxSystem taxSystem, FreelancePlatform platform) {
        return calculate(orderAmount, taxSystem, platform, 0, 0);
    }

    /**
     * Полный расчет с учетом времени (для Premium)
     */
    public ProfitResult calculate(double orderAmount, TaxSystem taxSystem, FreelancePlatform platform,
                                  double hoursSpent, double hourlyRate) {
        // 1. Расчет налогов
        double taxAmount = orderAmount * taxSystem.getRate();

        // 2. Расчет комиссии площадки
        double platformCommission = orderAmount * platform.getCommission();

        // 3. Расчет комиссии за вывод средств
        double withdrawalAmount = orderAmount * WITHDRAWAL_FEE;

        // 4. Чистая прибыль (без учета времени)
        double netProfit = orderAmount - taxAmount - platformCommission - withdrawalAmount;

        // 5. Расчет реальной прибыли (с учетом стоимости времени)
        double opportunityCost = hoursSpent * hourlyRate;
        double realProfit = netProfit - opportunityCost;

        // 6. Рентабельность
        double profitability = 0;
        if (opportunityCost > 0) {
            profitability = (realProfit / opportunityCost) * 100;
        }

        double totalCommission = platformCommission + withdrawalAmount;

        return new ProfitResult(
                roundToTwoDecimals(netProfit),
                roundToTwoDecimals(realProfit),
                roundToTwoDecimals(profitability),
                roundToTwoDecimals(taxAmount),
                roundToTwoDecimals(totalCommission)
        );
    }

    /**
     * Округление до 2 знаков после запятой
     */
    private double roundToTwoDecimals(double value) {
        DecimalFormat df = new DecimalFormat("#.##");
        return Double.parseDouble(df.format(value).replace(",", "."));
    }
}
