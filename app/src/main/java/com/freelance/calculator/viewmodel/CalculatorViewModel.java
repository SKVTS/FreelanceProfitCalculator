package com.freelance.calculator.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.freelance.calculator.data.CalculationRepository;
import com.freelance.calculator.model.Calculation;
import com.freelance.calculator.model.FreelancePlatform;
import com.freelance.calculator.model.ProfitResult;
import com.freelance.calculator.model.TaxSystem;
import java.util.List;

public class CalculatorViewModel extends AndroidViewModel {

    private CalculationRepository repository;
    private MutableLiveData<ProfitResult> lastCalculation = new MutableLiveData<>();
    private MutableLiveData<Double> lastOrderAmount = new MutableLiveData<>();
    private MutableLiveData<TaxSystem> lastTaxSystem = new MutableLiveData<>();
    private MutableLiveData<FreelancePlatform> lastPlatform = new MutableLiveData<>();
    private MutableLiveData<Double> lastHoursSpent = new MutableLiveData<>();
    private MutableLiveData<Double> lastHourlyRate = new MutableLiveData<>();

    private MutableLiveData<List<Calculation>> calculationsLiveData = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public CalculatorViewModel(Application application) {
        super(application);
        repository = new CalculationRepository(application);
    }

    // Сохранение расчета в историю
    public void saveCalculation(Calculation calculation) {
        repository.insert(calculation);
    }

    // Получение всех расчетов (асинхронно через LiveData)
    public void loadAllCalculations() {
        isLoading.setValue(true);
        repository.getAllCalculations(calculations -> {
            calculationsLiveData.setValue(calculations);
            isLoading.setValue(false);
        });
    }

    public LiveData<List<Calculation>> getCalculations() {
        return calculationsLiveData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // Удаление расчета
    public void deleteCalculation(Calculation calculation) {
        repository.delete(calculation);
        // После удаления перезагружаем список
        loadAllCalculations();
    }

    // Удаление всех расчетов
    public void deleteAllCalculations() {
        repository.deleteAll();
        // После удаления перезагружаем список
        loadAllCalculations();
    }

    // Геттеры и сеттеры для последнего расчета
    public MutableLiveData<ProfitResult> getLastCalculation() {
        return lastCalculation;
    }

    public void setLastCalculation(ProfitResult result) {
        lastCalculation.setValue(result);
    }

    public MutableLiveData<Double> getLastOrderAmount() {
        return lastOrderAmount;
    }

    public void setLastOrderAmount(double amount) {
        lastOrderAmount.setValue(amount);
    }

    public MutableLiveData<TaxSystem> getLastTaxSystem() {
        return lastTaxSystem;
    }

    public void setLastTaxSystem(TaxSystem taxSystem) {
        lastTaxSystem.setValue(taxSystem);
    }

    public MutableLiveData<FreelancePlatform> getLastPlatform() {
        return lastPlatform;
    }

    public void setLastPlatform(FreelancePlatform platform) {
        lastPlatform.setValue(platform);
    }

    public MutableLiveData<Double> getLastHoursSpent() {
        return lastHoursSpent;
    }

    public void setLastHoursSpent(double hours) {
        lastHoursSpent.setValue(hours);
    }

    public MutableLiveData<Double> getLastHourlyRate() {
        return lastHourlyRate;
    }

    public void setLastHourlyRate(double rate) {
        lastHourlyRate.setValue(rate);
    }
}