package com.freelance.calculator.data;

import android.content.Context;
import com.freelance.calculator.model.Calculation;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CalculationRepository {

    private CalculationDao calculationDao;
    private ExecutorService executorService;

    public CalculationRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        calculationDao = db.calculationDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void insert(Calculation calculation) {
        executorService.execute(() -> calculationDao.insert(calculation));
    }

    public void getAllCalculations(OnDataLoadedListener<List<Calculation>> listener) {
        executorService.execute(() -> {
            List<Calculation> calculations = calculationDao.getAllCalculations();
            if (listener != null) {
                android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
                mainHandler.post(() -> listener.onDataLoaded(calculations));
            }
        });
    }

    public void delete(Calculation calculation) {
        executorService.execute(() -> calculationDao.delete(calculation));
    }

    public void deleteAll() {
        executorService.execute(() -> calculationDao.deleteAll());
    }

    public void getCount(OnDataLoadedListener<Integer> listener) {
        executorService.execute(() -> {
            int count = calculationDao.getCount();
            if (listener != null) {
                android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
                mainHandler.post(() -> listener.onDataLoaded(count));
            }
        });
    }

    public interface OnDataLoadedListener<T> {
        void onDataLoaded(T data);
    }
}